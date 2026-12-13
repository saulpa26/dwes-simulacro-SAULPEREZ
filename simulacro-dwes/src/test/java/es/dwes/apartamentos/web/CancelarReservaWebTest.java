package es.dwes.apartamentos.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** ◆S Simulacro: el botón y el servlet de cancelación. */
class CancelarReservaWebTest extends BaseServletTest {

    @Test
    void cancelarCambiaElEstadoYRedirigeALasReservasDeSuApartamento() throws Exception {
        var respuesta = enviarFormulario("/reservas/cancelar", "reserva", "1");
        assertEquals(302, respuesta.statusCode());
        assertTrue(respuesta.headers().firstValue("Location").orElse("").endsWith("/reservas?apartamento=1&ok=cancelada"));
        assertEquals("CANCELADA", reservas().delApartamento(1).get(0).estado());
    }

    @Test
    void laVistaMuestraLosIngresosDelApartamento() throws Exception {
        assertTrue(get("/reservas?apartamento=1").body().contains("id=\"ingresos\">270.00 €"));
    }

    @Test
    void laVistaMarcaLaCanceladaYYaNoOfreceCancelarla() throws Exception {
        enviarFormulario("/reservas/cancelar", "reserva", "1");
        String html = get("/reservas?apartamento=1").body();
        assertTrue(html.contains("cancelada"), html);
        assertTrue(html.contains("id=\"ingresos\">0 €") || html.contains("id=\"ingresos\">0.00 €"), html);
        assertFalse(html.contains("/reservas/cancelar"), "Una cancelada ya no ofrece cancelarse: " + html);
    }

    @Test
    void sinIdONoNumericoEsUn400() throws Exception {
        assertEquals(400, enviarFormulario("/reservas/cancelar", "otro", "1").statusCode());
        assertEquals(400, enviarFormulario("/reservas/cancelar", "reserva", "x").statusCode());
    }

    @Test
    void unaQueNoExisteEsUn404() throws Exception {
        assertEquals(404, enviarFormulario("/reservas/cancelar", "reserva", "99").statusCode());
    }

    @Test
    void cancelarUnaYaCanceladaEsUn400() throws Exception {
        enviarFormulario("/reservas/cancelar", "reserva", "1");
        assertEquals(400, enviarFormulario("/reservas/cancelar", "reserva", "1").statusCode());
    }

    @Test
    void unaVezCanceladaSePuedeBorrar() throws Exception {
        enviarFormulario("/reservas/cancelar", "reserva", "1");
        var respuesta = enviarFormulario("/reservas", "id", "1");
        assertEquals(302, respuesta.statusCode());
        assertEquals(1, reservas().todas().size());
    }

    @Test
    void cancelarPorGetNoEstaPermitido() throws Exception {
        assertEquals(405, get("/reservas/cancelar").statusCode());
    }
}
