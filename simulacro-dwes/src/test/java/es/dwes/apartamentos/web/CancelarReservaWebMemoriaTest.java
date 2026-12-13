package es.dwes.apartamentos.web;

/** La misma web, con los datos accedidos en modo "memoria". */
class CancelarReservaWebMemoriaTest extends CancelarReservaWebTest {

    @Override
    String modo() {
        return "memoria";
    }
}
