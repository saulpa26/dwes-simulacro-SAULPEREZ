package es.dwes.apartamentos.web;

/** La misma web, con los datos accedidos en modo "jdbc". */
class CancelarReservaWebJdbcTest extends CancelarReservaWebTest {

    @Override
    String modo() {
        return "jdbc";
    }
}
