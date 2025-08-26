package uk.gov.dwp.uc.pairtest.validation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import uk.gov.dwp.uc.pairtest.domain.TicketTypeRequest;
import uk.gov.dwp.uc.pairtest.exception.InvalidPurchaseException;

import static org.junit.jupiter.api.Assertions.*;
import static uk.gov.dwp.uc.pairtest.domain.TicketTypeRequest.Type.*;

class TicketTypeRequestsTypeValidatorTest {
    private TicketTypeRequestsTypeValidator underTest;

    @BeforeEach
    void setUp() {
        underTest = new TicketTypeRequestsTypeValidator();
    }

    @Test
    void invalidRequests() {
        // only infant with no adult
        validateWithException(new TicketTypeRequest(INFANT, 1));
        // Only child with no adult
        validateWithException(new TicketTypeRequest(CHILD, 1));
        // infant and child with no adult
        validateWithException(new TicketTypeRequest(CHILD, 1), new TicketTypeRequest(INFANT, 1));

    }

    @Test
    void validRequests() {
        // only adult
        underTest.validate(new TicketTypeRequest(ADULT, 1));
        // Multiple types of tickets
        underTest.validate(new TicketTypeRequest(ADULT, 1), new TicketTypeRequest(CHILD, 1));
        underTest.validate(new TicketTypeRequest(ADULT, 1), new TicketTypeRequest(INFANT, 1));
        underTest.validate(new TicketTypeRequest(ADULT, 1),
                new TicketTypeRequest(CHILD, 1),
                new TicketTypeRequest(INFANT, 1));

        // ensure order of requests doesn't matter
        underTest.validate(new TicketTypeRequest(INFANT, 1),
                new TicketTypeRequest(CHILD, 1),
                new TicketTypeRequest(ADULT, 1));

        // multiple requests of same type is allowed
        underTest.validate(new TicketTypeRequest(CHILD, 1),
                new TicketTypeRequest(CHILD, 1),
                new TicketTypeRequest(INFANT, 1),
                new TicketTypeRequest(INFANT, 1),
                new TicketTypeRequest(ADULT, 1));
    }

    private void validateWithException(TicketTypeRequest... requests) {
        assertThrows(InvalidPurchaseException.class,
                () -> underTest.validate(requests),
                "Expected invalid Purchase Exception was not thrown");
    }
}