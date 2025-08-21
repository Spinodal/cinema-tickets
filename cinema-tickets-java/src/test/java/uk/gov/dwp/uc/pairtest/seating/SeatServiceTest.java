package uk.gov.dwp.uc.pairtest.seating;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import uk.gov.dwp.uc.pairtest.domain.TicketTypeRequest;
import uk.gov.dwp.uc.pairtest.exception.UnknownTicketTypeException;

import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static uk.gov.dwp.uc.pairtest.domain.TicketTypeRequest.Type.*;

class SeatServiceTest {
    private SeatService underTest;

    @BeforeEach
    void setUp() {
        underTest = new SeatService();
    }

    @Test
    void calculateNumberOfSeats() {
        assertEquals(1, underTest.calculateNumberOfSeats(new TicketTypeRequest(ADULT, 1)));
        assertEquals(100, underTest.calculateNumberOfSeats(new TicketTypeRequest(ADULT, 100)));

        assertEquals(1, underTest.calculateNumberOfSeats(new TicketTypeRequest(CHILD, 1)));
        assertEquals(100, underTest.calculateNumberOfSeats(new TicketTypeRequest(CHILD, 100)));

        assertEquals(0, underTest.calculateNumberOfSeats(new TicketTypeRequest(INFANT, 1)));
        assertEquals(0, underTest.calculateNumberOfSeats(new TicketTypeRequest(INFANT, 100)));

    }

    @Test
    void testUnknownType() {
        underTest.updateSeatAllocation(new HashMap<>());
        assertThrows(UnknownTicketTypeException.class,
                () -> underTest.calculateNumberOfSeats(new TicketTypeRequest(INFANT, 1)),
                "Expected UnknownTicketTypeException but was not thrown");
    }
}