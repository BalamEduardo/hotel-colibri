import re
from decimal import Decimal
from spyne import (Application,ServiceBase,rpc,Unicode,Boolean,Decimal as SpyneDecimal,Fault)
from spyne.protocol.soap import Soap11
from spyne.server.wsgi import WsgiApplication
from wsgiref.simple_server import make_server
from itertools import count

monedas_soportadas = {"MXN", "USD", "EUR", "CAD"}
tokens_validos = {"tok_aprobada", "tok_rechazada", "tok_fondos_insuficientes"}

pagos = {}
facturas = {}

contador_pagos = count(1)
contador_facturas = count(1)

def validar_monto(monto):
    if monto <= 0:
        raise Fault(
            faultcode="Client.MontoInvalido",
            faultstring="Monto Invalido"
        )


def autorizarPago(referencia, monto, moneda, tokenTarjeta):

    validar_monto(monto)

    moneda_normalizada = moneda.strip().upper()

    if moneda_normalizada not in monedas_soportadas:
        raise Fault(
            faultcode="Client.MonedaNoSoportada",
            faultstring="Moneda no soportada"
        )

    if tokenTarjeta not in tokens_validos:
        raise Fault(
            faultcode="Client.TokenInvalido",
            faultstring="Token invalido"
        )

    if tokenTarjeta != "tok_aprobada":
        raise Fault(
            faultcode="Client.PagoRechazado",
            faultstring="Pago rechazado")

    for pago in pagos.values():
        if pago["referencia"] == referencia and pago["estado"] == "APROBADO":
            raise Fault(
                faultcode="Client.PagoDuplicado",
                faultstring="Pago duplicado"
            )

    folio = f"PAG-{next(contador_pagos):06d}"

    pagos[folio] = {
        "referencia": referencia,
        "monto": monto,
        "moneda": moneda_normalizada,
        "estado": "APROBADO",
        "folio_factura": None
    }

    return folio

def obtener_pago(folioPago):
    pago = pagos.get(folioPago)

    if pago is None:
        raise Fault(
            faultcode = "Client.PagoInexistente",
            faultstring = "Pago inexistente"
        )
    return pago

def consultarPago(folioPago):

    pago = obtener_pago(folioPago)

    return pago["estado"]


def reembolsarPago(folioPago):

    pago = obtener_pago(folioPago)

    if pago["estado"] == "REEMBOLSADO":
        raise Fault(
            faultcode = "Client.PagoYaReembolsado",
            faultstring = "Pago ya reembolsado"
        )

    pago["estado"] = "REEMBOLSADO"

    return True


def emitirFactura(folioPago, rfc, razonSocial):

    rfc_normalizado = rfc.strip().upper()
    patron_rfc = r"[A-Z]{3,4}[0-9]{6}[A-Z0-9]{3}"

    pago = obtener_pago(folioPago)

    if pago["estado"] != "APROBADO":
        raise Fault(
            faultcode = "Client.PagoNoFacturable",
            faultstring = "Pago No Facturable"
        )

    if not re.fullmatch(patron_rfc, rfc_normalizado):
        raise Fault(
            faultcode="Client.RfcInvalido",
            faultstring="RFC invalido"
        )

    if pago["folio_factura"] is not None:
        raise Fault(
            faultcode="Client.FacturaDuplicada",
            faultstring="Factura duplicada"
        )


    folio = f"FAC-{next(contador_facturas):06d}"

    facturas[folio] = {
        "folio_pago": folioPago,
        "rfc": rfc_normalizado,
        "razon_social": razonSocial
    }

    pago["folio_factura"] = folio

    return folio

class PagosService(ServiceBase):

    @rpc(Unicode(min_occurs=1, nillable=False),SpyneDecimal(min_occurs=1, nillable=False),Unicode(min_occurs=1, nillable=False),Unicode(min_occurs=1, nillable=False),_returns=Unicode)
    def autorizarPago(ctx, referencia, monto, moneda, tokenTarjeta):
        return autorizarPago(referencia, monto, moneda, tokenTarjeta)

    @rpc(Unicode(min_occurs=1, nillable=False), _returns=Unicode)
    def consultarPago(ctx, folioPago):
        return consultarPago(folioPago)

    @rpc(Unicode(min_occurs=1, nillable=False), _returns=Boolean)
    def reembolsarPago(ctx, folioPago):
        return reembolsarPago(folioPago)

    @rpc(Unicode(min_occurs=1, nillable=False),Unicode(min_occurs=1, nillable=False), Unicode(min_occurs=1, nillable=False), _returns=Unicode)
    def emitirFactura(ctx, folioPago, rfc, razonSocial):
        return emitirFactura(folioPago, rfc, razonSocial)

application = Application(
    [PagosService],
    tns="http://hotelcolibri.mx/pagos",
    name="Pagos",
    in_protocol=Soap11(validator="lxml"),
    out_protocol=Soap11()
)

wsgi_application = WsgiApplication(application)

if __name__ == "__main__":
    server = make_server("localhost", 8002, wsgi_application)

    print("Servicio de pagos funcionando en 8002")

    server.serve_forever()