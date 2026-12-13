package es.dwes.apartamentos.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import es.dwes.apartamentos.modelo.EstadoReserva;
import es.dwes.apartamentos.modelo.Reserva;
import org.junit.jupiter.api.Test;

/** ◆S Simulacro: cancelar reservas. */
abstract class ReservaCancelarContratoTest extends ContratoBase {

    @Test
    void cancelarCambiaElEstadoYPersiste() {
        Reserva r = reservas.guardar(new Reserva(casaRio, dic(14), dic(16), 2));
        assertTrue(reservas.cancelar(r.getId()));
        assertEquals(EstadoReserva.CANCELADA, reservas.buscar(r.getId()).orElseThrow().getEstado());
    }

    @Test
    void cancelarUnaQueNoExisteDevuelveFalse() {
        assertFalse(reservas.cancelar(9999));
    }
}
