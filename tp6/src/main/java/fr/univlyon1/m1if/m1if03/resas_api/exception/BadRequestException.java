package fr.univlyon1.m1if.m1if03.resas_api.exception;

public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) {
        super(message);
    }
}
