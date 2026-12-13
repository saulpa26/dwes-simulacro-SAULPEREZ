package es.dwes.apartamentos.dao;

/** El contrato de ReservaCancelarDao, probado con la implementación "jpa". */
class ReservaCancelarDaoJpaTest extends ReservaCancelarContratoTest {

    @Override
    String modo() {
        return "jpa";
    }
}
