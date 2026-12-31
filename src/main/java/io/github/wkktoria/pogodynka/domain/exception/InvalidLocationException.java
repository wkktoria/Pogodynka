package io.github.wkktoria.pogodynka.domain.exception;

public class InvalidLocationException extends Exception {
    public InvalidLocationException() {
        super("Invalid location");
    }

    public InvalidLocationException(String message) {
        super(message);
    }
}
