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
    
    @rpc(String, String, String, _returns=String)
    def emitirFactura(ctx, folioPago, rfc, razonSocial):
        if folioPago not in pagos:
            raise Fault(
                faultcode="Client.PagoInexistente",
                faultstring="Pago inexistente"
            )
        if pagos[folioPago]["estado"] != "APROBADO":
            raise Fault(
                faultcode="Client.PagoNoFacturable",
                faultstring="Pago no facturable"
            )
        if not patron_rfc.match(rfc):
            raise Fault(
                faultcode="Client.RfcInvalido",
                faultstring="RFC invalido"
            )
        if pagos[folioPago]["factura"] is not None:
            raise Fault(
                faultcode="Client.FacturaDuplicada",
                faultstring="Factura duplicada"
            )
        global contador_facturas
        contador_facturas = contador_facturas + 1
        folio_factura = "FAC-" + str(contador_facturas).zfill(6)
        pagos[folioPago]["factura"] = folio_factura
        return folio_factura
    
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
    print("WSDL en http://localhost:8002/?wsdl")
    server.serve_forever()