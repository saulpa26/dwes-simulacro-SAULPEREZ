package es.dwes.apartamentos.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

/** ◆S Simulacro: cancelar e ingresos. */
class ReservaCancelarServiceTest extends BaseServicioTest {

    private ReservaService servicio() {
        return new ReservaService(apartamentos, reservas);
    }

    @Test
    void cancelarDevuelveLaReservaCancelada() {
        ReservaDto reservada = servicio().reservar(1, dic(10), dic(12), 2);
        ReservaDto cancelada = servicio().cancelar(reservada.id());
        assertEquals("CANCELADA", cancelada.estado());
        assertEquals("CANCELADA", servicio().delApartamento(1).get(0).estado());
    }

    @Test
    void cancelarUnaYaCanceladaEsUnError() {
        ReservaDto reservada = servicio().reservar(1, dic(10), dic(12), 2);
        servicio().cancelar(reservada.id());
        assertEquals("La reserva ya estaba cancelada.", mensaje(() -> servicio().cancelar(reservada.id())));
    }

    @Test
    void cancelarUnaQueNoExisteEsNoEncontrado() {
        assertThrows(NoEncontradoException.class, () -> servicio().cancelar(99));
    }

    @Test
    void cancelarLiberaLasFechas() {
        ReservaDto primera = servicio().reservar(1, dic(10), dic(13), 2);
        servicio().cancelar(primera.id());
        servicio().reservar(1, dic(11), dic(12), 2);
    }

    @Test
    void losIngresosSumanSoloLasConfirmadas() {
        servicio().reservar(1, dic(10), dic(12), 2);                       // 2 noches: 180
        ReservaDto otra = servicio().reservar(1, dic(14), dic(15), 2);      // 1 noche: 90 (se cancela)
        servicio().reservar(1, dic(20), dic(23), 2);                       // 3 noches: 270
        servicio().cancelar(otra.id());
        servicio().reservar(2, dic(10), dic(12), 2);                       // otro apartamento: no cuenta
        assertEquals(0, new BigDecimal("450.00").compareTo(servicio().ingresosDelApartamento(1)));
    }

    @Test
    void sinReservasLosIngresosSonCeroYUnApartamentoInexistenteEsNoEncontrado() {
        assertEquals(0, BigDecimal.ZERO.compareTo(servicio().ingresosDelApartamento(1)));
        assertThrows(NoEncontradoException.class, () -> servicio().ingresosDelApartamento(99));
    }
}
