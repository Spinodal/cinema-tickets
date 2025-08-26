package uk.gov.dwp.uc.pairtest.pricing;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import uk.gov.dwp.uc.pairtest.domain.TicketTypeRequest;
import uk.gov.dwp.uc.pairtest.exception.UnknownTicketTypeException;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static uk.gov.dwp.uc.pairtest.domain.TicketTypeRequest.Type.*;

class PricingServiceTest {

    private PricingService underTest;

    public static final double ADULT_PRICE = 25d;
    public static final double CHILD_PRICE = 15d;
    public static final double INFANT_PRICE = 0d;

    @BeforeEach
    void setUp() {
        underTest = new PricingService();
        underTest.updatePricing(Map.of(
                TicketTypeRequest.Type.ADULT, ADULT_PRICE,
                TicketTypeRequest.Type.CHILD, CHILD_PRICE,
                TicketTypeRequest.Type.INFANT, INFANT_PRICE
        ));
    }

    @Test
    void calculate() {
        assertEquals(BigDecimal.valueOf(ADULT_PRICE), underTest.calculate(new TicketTypeRequest(ADULT, 1)));
        assertEquals(BigDecimal.valueOf(ADULT_PRICE * 10), underTest.calculate(new TicketTypeRequest(ADULT, 10)));

        assertEquals(BigDecimal.valueOf(CHILD_PRICE), underTest.calculate(new TicketTypeRequest(CHILD, 1)));
        assertEquals(BigDecimal.valueOf(CHILD_PRICE * 10), underTest.calculate(new TicketTypeRequest(CHILD, 10)));

        assertEquals(BigDecimal.valueOf(INFANT_PRICE), underTest.calculate(new TicketTypeRequest(INFANT, 1)));
        assertEquals(BigDecimal.valueOf(INFANT_PRICE * 10), underTest.calculate(new TicketTypeRequest(INFANT, 10)));
    }

    @Test
    void testUnknownType() {
        underTest.updatePricing(new HashMap<>()); // Remove all entries from pricing map
        assertThrows(UnknownTicketTypeException.class,
                () -> underTest.calculate(new TicketTypeRequest(INFANT, 1)),
                "Expected UnknownTicketTypeException but was not thrown");
    }
}