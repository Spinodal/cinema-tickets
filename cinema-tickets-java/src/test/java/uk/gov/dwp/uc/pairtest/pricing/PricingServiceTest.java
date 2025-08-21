package uk.gov.dwp.uc.pairtest.pricing;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import uk.gov.dwp.uc.pairtest.domain.TicketTypeRequest;
import uk.gov.dwp.uc.pairtest.exception.UnknownTicketTypeException;

import java.math.BigDecimal;
import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static uk.gov.dwp.uc.pairtest.domain.TicketTypeRequest.Type.*;

class PricingServiceTest {

    private PricingService underTest;

    @BeforeEach
    void setUp() {
        underTest = new PricingService();
    }

    @Test
    void calculate() {
        assertEquals(BigDecimal.valueOf(25d), underTest.calculate(new TicketTypeRequest(ADULT, 1)));
        assertEquals(BigDecimal.valueOf(250d), underTest.calculate(new TicketTypeRequest(ADULT, 10)));

        assertEquals(BigDecimal.valueOf(15d), underTest.calculate(new TicketTypeRequest(CHILD, 1)));
        assertEquals(BigDecimal.valueOf(150d), underTest.calculate(new TicketTypeRequest(CHILD, 10)));

        assertEquals(BigDecimal.valueOf(0d), underTest.calculate(new TicketTypeRequest(INFANT, 1)));
        assertEquals(BigDecimal.valueOf(0d), underTest.calculate(new TicketTypeRequest(INFANT, 10)));
    }

    @Test
    void testUnknownType() {
        underTest.updatePricing(new HashMap<>()); // Remove all entries from pricing map
        assertThrows(UnknownTicketTypeException.class,
                () -> underTest.calculate(new TicketTypeRequest(INFANT, 1)),
                "Expected UnknownTicketTypeException but was not thrown");
    }
}