from decimal import Decimal, ROUND_HALF_UP
from spyne import (Application,ServiceBase,rpc,Unicode,Array,Decimal as SpyneDecimal,Fault)
from spyne.protocol.soap import Soap11
from spyne.server.wsgi import WsgiApplication
from wsgiref.simple_server import make_server

divisas = {
    "MXN": Decimal("1.00"),
    "USD": Decimal("18.00"),
    "EUR": Decimal("21.00"),
    "CAD": Decimal("13.00")
}

def listarMonedas():
    lista = list(divisas.keys())

    return lista

def validar_moneda(moneda):

    moneda_normalizada = moneda.strip().upper()

    if moneda_normalizada not in divisas:
        raise Fault(
            faultcode = "Client.MonedaNoSoportada",
            faultstring = "Moneda no soportada"
        )

    return moneda_normalizada


def obtenerTipoCambio(origen, destino):

    origen = validar_moneda(origen)
    destino = validar_moneda(destino)

    tasa_origen = divisas[origen]
    tasa_destino = divisas[destino]

    tipo_cambio = tasa_origen / tasa_destino

    return tipo_cambio.quantize(
        Decimal("0.000001"),
        rounding=ROUND_HALF_UP
    )

def validar_monto(monto):
    if monto <= 0:
        raise Fault(
            faultcode="Client.MontoInvalido",
            faultstring="Monto Invalido"
        )

def convertir(monto, origen, destino):

    validar_monto(monto)

    origen = validar_moneda(origen)
    destino = validar_moneda(destino)

    tasa_origen = divisas[origen]
    tasa_destino = divisas[destino]

    monto_convertido = monto * tasa_origen / tasa_destino

    monto_redondeado = monto_convertido.quantize(
        Decimal("0.01"),
        rounding=ROUND_HALF_UP
    )

    return monto_redondeado, destino


class DivisasService(ServiceBase):

    @rpc(_returns=Array(Unicode))
    def listarMonedas(ctx):
        return listarMonedas()

    @rpc(Unicode(min_occurs=1, nillable=False), Unicode(min_occurs=1, nillable=False), _returns=SpyneDecimal)
    def obtenerTipoCambio(ctx, origen, destino):
        return obtenerTipoCambio(origen, destino)

    @rpc(
        SpyneDecimal(min_occurs=1, nillable=False),
        Unicode(min_occurs=1, nillable=False),
        Unicode(min_occurs=1, nillable=False),
        _returns=(SpyneDecimal, Unicode),
        _out_variable_names=("convertirResult", "monedaDestino")
    )
    def convertir(ctx, monto, origen, destino):
        return convertir(monto, origen, destino)

application = Application(
    [DivisasService],
    tns="http://hotelcolibri.mx/divisas",
    name="Divisas",
    in_protocol=Soap11(validator="lxml"),
    out_protocol=Soap11()
)

wsgi_application = WsgiApplication(application)
if __name__ == "__main__":
    server = make_server("localhost", 8001, wsgi_application)
    print("Servicio de divisas funcionando en 8001")
    server.serve_forever()