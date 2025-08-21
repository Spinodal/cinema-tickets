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
        validateWithException(new TicketTypeRequest(INFANT, 1));
        validateWithException(new TicketTypeRequest(CHILD, 1));
        validateWithException(new TicketTypeRequest(CHILD, 1), new TicketTypeRequest(INFANT, 1));
    }

    @Test
    void validRequests() {
        underTest.validate(new TicketTypeRequest(ADULT, 1));
        underTest.validate(new TicketTypeRequest(ADULT, 1), new TicketTypeRequest(CHILD, 1));
        underTest.validate(new TicketTypeRequest(ADULT, 1), new TicketTypeRequest(INFANT, 1));
        underTest.validate(new TicketTypeRequest(ADULT, 1),
                new TicketTypeRequest(CHILD, 1),
                new TicketTypeRequest(INFANT, 1));

        underTest.validate(new TicketTypeRequest(INFANT, 1),
                new TicketTypeRequest(CHILD, 1),
                new TicketTypeRequest(ADULT, 1));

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