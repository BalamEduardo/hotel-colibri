#Servicio Soap de divisas

import logging
from decimal import Decimal, ROUND_HALF_UP
from wsgiref.simple_server import make_server
from spyne import Application, ServiceBase, rpc, Unicode, Array
from spyne.model.primitive import Decimal as DecimalXsd
from spyne.error import Fault
from spyne.protocol.soap import Soap11
from spyne.server.wsgi import WsgiApplication

NAMESPACE = "http://hotelcolibri.mx/divisas"
HOST = "127.0.0.1"
PORT = 8001

TASAS = {
    "MXN": Decimal("1.00"),
    "USD": Decimal("18.00"),
}

DOS_DECIMALES = Decimal("0.01")
SEIS_DECIMALES = Decimal("0.000001")

class MonedaNoSoportada(Fault):
    __type_name__ = "MonedaNoSoportada"

    def __init__(self, codigo):
        super().__init__(
            faultcode="Client.MonedaNoSoportada",
            faultstring=f"La moneda '{codigo}' no es soportada",
        )


class MontoInvalido(Fault):
    __type_name__ = "MontoInvalido"

    def __init__(self, monto):
        super().__init__(
            faultcode="Client.MontoInvalido",
            faultstring=f"El monto '{monto}' no es valido",
        )


def _tasa(codigo):
    clave = codigo.strip().upper() if codigo is not None else ""
    if clave not in TASAS:
        raise MonedaNoSoportada(codigo)
    return TASAS[clave]


def calcular_tipo_cambio(origen, destino):
    tasa_origen = _tasa(origen)
    tasa_destino = _tasa(destino)
    return (tasa_origen / tasa_destino).quantize(SEIS_DECIMALES, rounding=ROUND_HALF_UP)


def calcular_conversion(monto, origen, destino):
    tasa_origen = _tasa(origen)
    tasa_destino = _tasa(destino)
    if monto is None or monto <= 0:
        raise MontoInvalido(monto)
    return (monto * tasa_origen / tasa_destino).quantize(DOS_DECIMALES, rounding=ROUND_HALF_UP)


class DivisasService(ServiceBase):
    @rpc(_returns=Array(Unicode))
    def listarMonedas(ctx):
        return list(TASAS.keys())

    @rpc(
        Unicode(min_occurs=1, nillable=False),
        Unicode(min_occurs=1, nillable=False),
        _returns=DecimalXsd,
        _throws=[MonedaNoSoportada],
    )
    def obtenerTipoCambio(ctx, origen, destino):
        return calcular_tipo_cambio(origen, destino)


aplicacion = Application(
    [DivisasService],
    tns=NAMESPACE,
    name="Divisas",
    in_protocol=Soap11(validator="lxml"),
    out_protocol=Soap11(),
)


if __name__ == "__main__":
    logging.basicConfig(level=logging.INFO)
    servidor = make_server(HOST, PORT, WsgiApplication(aplicacion))
    logging.info("Servicio de divisas en http://localhost:%d/?wsdl", PORT)
    servidor.serve_forever()