package es.dwes.apartamentos.dao;

/** El contrato de ReservaCancelarDao, probado con la implementación "memoria". */
class ReservaCancelarDaoMemoriaTest extends ReservaCancelarContratoTest {

    @Override
    String modo() {
        return "memoria";
    }
}
