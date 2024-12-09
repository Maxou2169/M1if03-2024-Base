package fr.univlyon1.m1if.m1if03.resas_api.exception;

/**
 * Exception à utiliser lorsqu'une réservation n'est pas trouvée.
 */
public class ReservationNotFoundException extends RuntimeException {
    public ReservationNotFoundException(String message) {
        super(message);
    }
}
