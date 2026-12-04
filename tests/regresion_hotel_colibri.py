"""Regresion REST/SOAP real sobre una instalacion de pruebas aislada."""
import json
import os
import sys
import subprocess
import socket
import time
from pathlib import Path
from datetime import datetime, date
from urllib.request import Request, urlopen
from urllib.error import HTTPError
from urllib.parse import urlencode
from xml.etree import ElementTree as ET
from xml.sax.saxutils import escape

ROOT = Path.cwd()
BASE = 'http://127.0.0.1:18080/api/v1'
SOAP_DIR = ROOT / 'soap'
PYTHON = SOAP_DIR / '.venv' / 'Scripts' / 'python.exe'
OUT = ROOT.parent / ('regresion_colibri_' + datetime.now().strftime('%Y%m%d_%H%M%S_%f'))
records, passed, children, handles = [], [], {}, []

def require(condition, message):
    if not condition:
        raise RuntimeError(message)

def git(*args):
    return subprocess.check_output(['git', *args], cwd=ROOT, text=True).strip()

def save():
    (OUT / 'resultados.json').write_text(json.dumps({'commit': commit, 'base_url': BASE, 'casos_aprobados': passed, 'peticiones': records}, ensure_ascii=False, indent=2) + '\n', encoding='utf-8')

def request(label, method, url, data=None, headers=None):
    payload = json.dumps(data).encode('utf-8') if isinstance(data, dict) else data
    req = Request(url, data=payload, headers=headers or {'Content-Type':'application/json'}, method=method)
    try:
        with urlopen(req, timeout=15) as r:
            status, hdr, raw = r.status, dict(r.headers), r.read().decode('utf-8', errors='replace')
    except HTTPError as e:
        status, hdr, raw = e.code, dict(e.headers), e.read().decode('utf-8', errors='replace')
    try: body = json.loads(raw)
    except ValueError: body = raw
    records.append({'caso': label, 'fecha': datetime.now().astimezone().isoformat(), 'metodo':method, 'url':url, 'solicitud':data if not isinstance(data, bytes) else data.decode('utf-8'), 'http':status,'cabeceras':hdr,'respuesta':body})
    save()
    print(f'{label}: HTTP {status}', flush=True)
    return status, hdr, body

def rest(label, method, path, expected, data=None):
    status, headers, body = request(label, method, BASE + path, data)
    require(status == expected, f'{label}: se esperaba {expected}; recibido {status}: {body}')
    if expected >= 400:
        require(isinstance(body,dict) and body.get('status') == expected, f'{label}: ProblemDetail incoherente: {body}')
    return headers, body

def ok(n):
    passed.append(n); save(); print(f'CASO {n:02d}: APROBADO', flush=True)

def port_open(port):
    with socket.socket() as s:
        s.settimeout(.3)
        return s.connect_ex(('127.0.0.1',port)) == 0

def start_soap(module, port):
    require(not port_open(port), f'Puerto {port} ocupado; no se detendra ningun servicio ajeno.')
    f = (OUT / f'{module}.log').open('ab'); handles.append(f)
    code = f'from {module} import wsgi_application; from wsgiref.simple_server import make_server; make_server("127.0.0.1", {port}, wsgi_application).serve_forever()'
    p = subprocess.Popen([str(PYTHON), '-u', '-c', code], cwd=SOAP_DIR, stdout=f, stderr=subprocess.STDOUT)
    children[module] = p
    for _ in range(100):
        require(p.poll() is None, f'{module} termino; revisar {f.name}')
        if port_open(port): return
        time.sleep(.1)
    raise RuntimeError(f'{module} no inicio en {port}')

def stop_soap(module):
    p = children.pop(module, None)
    if p is not None and p.poll() is None:
        p.terminate()
        try: p.wait(timeout=5)
        except subprocess.TimeoutExpired: p.kill(); p.wait()

def reserva(h, g, entrada, salida, cantidad=2):
    return dict(habitacionId=h,huespedId=g,fechaEntrada=entrada,fechaSalida=salida,numeroHuespedes=cantidad)

def run():
    require(date.today() <= date(2027,1,15), 'Las fechas originales ya pasaron; ajustar el guion antes de ejecutar.')
    start_soap('divisas_service',18001); start_soap('pagos_service',18002)
    _, rooms = rest('PRE habitaciones','GET','/habitaciones',200)
    _, reservations = rest('PRE reservas','GET','/reservas',200)
    _, guests = rest('PRE huespedes','GET','/huespedes',200)
    require(reservations == [] and guests == [], 'La base no esta limpia. No se modificaran reservas ni huespedes existentes.')
    require(isinstance(rooms,list) and len(rooms)==3 and {x['numero'] for x in rooms}=={'101','102','201'}, 'Se esperaban solo las tres habitaciones iniciales.')
    room=next(x for x in rooms if x['numero']=='102'); h=room['id']
    require(room['activa'] is True and room['capacidad']==2 and room['precioPorNoche']==1800,'Habitacion 102 no coincide con los datos iniciales.')
    _, gbody=rest('PRE crear huesped','POST','/huespedes',201,dict(nombre='Ana Torres',correo='ana.regresion@example.com',telefono='2291234567')); g=int(gbody['identifier'])
    _, b=rest('01','GET','/divisas',200); require(set(b)=={'MXN','USD','EUR','CAD'},'Monedas incorrectas'); ok(1)
    a=reserva(h,g,'2027-01-15','2027-01-18'); overlap=reserva(h,g,'2027-01-17','2027-01-19')
    hdr,b=rest('02','POST','/reservas',201,a); rid=b['id']; r=f'/reservas/{rid}'
    require(b['estadoHotel']=='PENDIENTE' and b['totalMxn']==5400 and b['priceCurrency']=='MXN' and any(k.lower()=='location' and v.endswith(r) for k,v in hdr.items()),'Reserva inicial, total o Location incorrectos'); ok(2)
    rest('03','POST','/reservas',409,overlap); ok(3)
    rest('04','POST','/reservas',400,reserva(h,g,'2027-01-25','2027-01-22')); ok(4)
    rest('05','POST','/reservas',422,reserva(h,g,'2027-01-20','2027-01-23',4)); ok(5)
    for currency, amount in [('USD',300),('EUR',257.14),('CAD',415.38)]:
        _,b=rest('06 '+currency,'GET',r+'/cotizacion?moneda='+currency,200); require(b['price']==amount and b['priceCurrency']==currency and b['totalMxn']==5400,'Cotizacion incorrecta')
    ok(6)
    rest('07','GET',r+'/cotizacion?moneda=JPY',400); ok(7)
    rest('08','PATCH',r+'/estado',409,{'estado':'EN_CURSO'}); ok(8)
    pay={'moneda':'USD','tokenTarjeta':'tok_aprobada'}
    _,b=rest('09','POST',r+'/pago',200,pay); folio=b['folioPago']; require(b['estadoHotel']=='CONFIRMADA' and bool(folio) and b['montoPagado']==300 and b['monedaPago']=='USD','Pago incorrecto'); ok(9)
    rest('10','POST',r+'/pago',409,pay); ok(10)
    _,b=rest('11 PRE','POST','/reservas',201,reserva(h,g,'2027-01-20','2027-01-23')); r2=f"/reservas/{b['id']}"
    rest('11a','POST',r2+'/pago',422,{'moneda':'USD','tokenTarjeta':'tok_fondos_insuficientes'}); _,b=rest('11b','GET',r2,200); require(b['estadoHotel']=='PENDIENTE' and b['folioPago'] is None,'Reserva no sigue pendiente'); ok(11)
    _,b=rest('12','POST',r+'/factura',200,{'rfc':'XAXX010101000','razonSocial':'Publico en general'}); require(bool(b['folioFactura']),'No hay folio de factura'); ok(12)
    _,b=rest('13 PRE','POST',r2+'/pago',200,{'moneda':'MXN','tokenTarjeta':'tok_aprobada'}); require(b['estadoHotel']=='CONFIRMADA','Segunda reserva no confirmada')
    rest('13','POST',r2+'/factura',400,{'rfc':'ABC123','razonSocial':'Publico en general'}); ok(13)
    _,b=rest('14','GET','/habitaciones/disponibles?'+urlencode({'fechaEntrada':a['fechaEntrada'],'fechaSalida':a['fechaSalida'],'numeroHuespedes':2}),200)
    require({x['identifier'] for x in b}=={'201'},'Disponibilidad incorrecta'); ok(14)
    _,b=rest('15a','PATCH',r+'/estado',200,{'estado':'CANCELADA'}); require(b['estadoHotel']=='CANCELADA','Reserva no cancelada')
    xml=f'<soap:Envelope xmlns:soap="http://schemas.xmlsoap.org/soap/envelope/" xmlns:p="http://hotelcolibri.mx/pagos"><soap:Body><p:consultarPago><p:folioPago>{escape(folio)}</p:folioPago></p:consultarPago></soap:Body></soap:Envelope>'
    status,_,body=request('15b','POST','http://127.0.0.1:18002/',xml.encode(),{'Content-Type':'text/xml; charset=utf-8','SOAPAction':'"consultarPago"'})
    require(status==200 and any(e.tag.split('}')[-1]=='consultarPagoResult' and e.text=='REEMBOLSADO' for e in ET.fromstring(body).iter()),'SOAP no confirma reembolso'); ok(15)
    _,b=rest('16','POST','/reservas',201,overlap); require(b['totalMxn']==3600 and b['estadoHotel']=='PENDIENTE','Nueva reserva incorrecta'); ok(16)
    _,b=rest('17','GET',r,200); require(b['@context']=='https://schema.org' and b['@type']=='LodgingReservation' and b['underName']['@type']=='Person' and b['reservationFor']['@type']=='HotelRoom','JSON-LD incompleto'); ok(17)
    stop_soap('divisas_service'); require(not port_open(18001),'Divisas de prueba sigue activo'); rest('18','GET',r+'/cotizacion?moneda=USD',503); ok(18)

if __name__ == '__main__':
    commit = git('rev-parse','HEAD')
    expected_commit = os.environ.get('EXPECTED_COMMIT', '').strip()
    require(git('status','--porcelain')=='','El repositorio debe estar limpio antes de ejecutar.')
    if expected_commit:
        require(commit.startswith(expected_commit),f'Se esperaba el commit {expected_commit}; actual: {commit}. Revisar version antes de probar.')
    require(PYTHON.is_file(),f'No se encontro {PYTHON}')
    require(port_open(18080),'Arranca primero la API de pruebas en 18080 con la base separada.')
    OUT.mkdir(); save()
    try:
        run()
        print(f'REGRESION EXITOSA: {len(passed)}/18 casos. Evidencia: {OUT}',flush=True)
    except Exception as e:
        print(f'REGRESION INTERRUMPIDA: {len(passed)}/18 casos. {e}\nEvidencia: {OUT}',file=sys.stderr,flush=True)
        sys.exit(1)
    finally:
        for module in list(children): stop_soap(module)
        for f in handles: f.close()
