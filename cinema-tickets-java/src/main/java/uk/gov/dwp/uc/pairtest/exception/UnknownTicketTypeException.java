package uk.gov.dwp.uc.pairtest.exception;

public class UnknownTicketTypeException extends RuntimeException {
    public UnknownTicketTypeException(String message) {
        super(message);
    }
}
