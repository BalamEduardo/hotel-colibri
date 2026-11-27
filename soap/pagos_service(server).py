from spyne import Application, rpc, ServiceBase, String, Float, Boolean, Fault
from spyne.protocol.soap import Soap11
from spyne.server.wsgi import WsgiApplication
from wsgiref.simple_server import make_server

monedas= ["MXN", "USD", "EUR", "CAD"]
pagos ={}
#esta variable de contador es para simular el AUTOincrement de las db para no tener que escribir el folio manual en cada formulario
contador=0

class pagos_service(ServiceBase):
    @rpc(String, Float, String, String, _returns=String)
    def autorizarPago (ctx, referencia, monto, moneda, tokenTarjeta ):
        if monto<=0:
            raise Fault(
                faultcode="Client.MontoInvalido",
                faultstring="monto invalido"
            )
            
        if moneda not in monedas:
            raise Fault(
                faultcode="Client.MonedaNoSoportada",
                faultstring="moneda invalida"
            )
            
        if tokenTarjeta == "tok_fondos_insuficientes" or tokenTarjeta =="tok_rechazada":
            raise Fault(
                faultcode="Client.PagoRechazado",
                faultString="pago rechazado"
            )
            
        if tokenTarjeta != "tok_aprobada":
            raise Fault(
                faultcode="Client.TokenInvalido",
                faultstring="tarjeta no aprobada"
            )
        
        for folio, datos in pagos.items():
            if datos["referencia"] == referencia and datos["estado"] =="APROBADO":
                raise Fault(
                    faultcode="Client.PagoDuplicado",
                    faultstring="pago duplicado"
                )
                
        global contador
        contador =contador +1
        folio= "PAG-" + str(contador).zfill(6)        
        
        pagos[folio]={
            "referencia": referencia,
            "monto":monto,
            "moneda":moneda,
            "estado":"APROBADO",
            "factura": None
        }
        
        return folio
    