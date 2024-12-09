package fr.univlyon1.m1if.m1if03.resas_api.exception;

/**
 * Exception à utiliser lorsqu'une tentative d'accès à une ressource nécessite une authentification.
 */
public class UnauthorizedException extends RuntimeException {
    public UnauthorizedException(String message) {
        super(message);
    }
}

