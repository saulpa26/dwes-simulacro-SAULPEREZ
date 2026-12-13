package es.dwes.apartamentos.dao;

import es.dwes.apartamentos.modelo.Reserva;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/** Qué se puede hacer con las reservas. Hay tres implementaciones: memoria, JDBC y JPA. */
public interface ReservaDao {

    /** Guarda la reserva y la devuelve con su id. */
    Reserva guardar(Reserva reserva);

    /** La reserva con ese id, con su apartamento ya cargado. */
    Optional<Reserva> buscar(long id);

    /** Todas las reservas de todos los apartamentos (confirmadas y canceladas), ordenadas por entrada y luego por id. */
    List<Reserva> todas();

    /** Guarda los cambios de una reserva que ya existe (el id manda) y la devuelve. */
    Reserva actualizar(Reserva reserva);

    /** Borra la reserva. {@code false} si no existe. */
    boolean borrar(long id);

    /** Todas las reservas de ese apartamento (confirmadas y canceladas), ordenadas por entrada y luego por id. */
    List<Reserva> delApartamento(long apartamentoId);

    /** Las reservas CONFIRMADAS de ese apartamento que se pisan con [entrada, salida), ordenadas por entrada. */
    List<Reserva> confirmadasQueSolapan(long apartamentoId, LocalDate entrada, LocalDate salida);

    /**
     * Cancela TODAS las reservas confirmadas del apartamento o NINGUNA: si algo falla a medias, no queda
     * ninguna cancelada. Devuelve cuántas ha cancelado.
     */
    int cancelarTodasDelApartamento(long apartamentoId);

    // TODO A: si tu enunciado pide un método nuevo en esta clase (apartado A), escríbelo aquí.
    //         Cuando lo tengas, borra esta marca. Si no lo pide, déjala como está.
}
