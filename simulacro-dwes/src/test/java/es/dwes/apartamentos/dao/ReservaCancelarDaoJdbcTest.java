package es.dwes.apartamentos.dao;

/** El contrato de ReservaCancelarDao, probado con la implementación "jdbc". */
class ReservaCancelarDaoJdbcTest extends ReservaCancelarContratoTest {

    @Override
    String modo() {
        return "jdbc";
    }
}
