package uk.gov.dwp.uc.pairtest;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import thirdparty.paymentgateway.TicketPaymentService;
import thirdparty.paymentgateway.TicketPaymentServiceImpl;
import thirdparty.seatbooking.SeatReservationService;
import thirdparty.seatbooking.SeatReservationServiceImpl;
import uk.gov.dwp.uc.pairtest.domain.TicketTypeRequest;
import uk.gov.dwp.uc.pairtest.exception.InvalidPurchaseException;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static uk.gov.dwp.uc.pairtest.domain.TicketTypeRequest.Type.*;

class TicketServiceImplTest {

    private TicketServiceImpl underTest;
    private final Long accountId = 1L;
    private TicketPaymentService mockTicketPaymentService;
    private SeatReservationService mockSeatReservationService;

    @BeforeEach
    void setUp() {
        underTest = new TicketServiceImpl();

        mockTicketPaymentService = mock(TicketPaymentServiceImpl.class);
        underTest.setTicketPaymentService(mockTicketPaymentService);

        mockSeatReservationService = mock(SeatReservationServiceImpl.class);
        underTest.setSeatReservationService(mockSeatReservationService);
    }

    @AfterEach
    void tearDown() {
        Mockito.reset(mockSeatReservationService);
        Mockito.reset(mockTicketPaymentService);
    }

    @Test
    void purchaseAdultTicket() {
        // purchase adult ticket, expecting 1 seat
        underTest.purchaseTickets(accountId, new TicketTypeRequest(ADULT, 1));
        Mockito.verify(mockTicketPaymentService).makePayment(accountId, 25);
        Mockito.verify(mockSeatReservationService).reserveSeat(accountId, 1);
    }

    @Test
    void purchaseChildTicket() {
        // purchase adult with child ticket, expecting 2 seats
        underTest.purchaseTickets(accountId, new TicketTypeRequest(ADULT, 1), new TicketTypeRequest(CHILD, 1));
        Mockito.verify(mockTicketPaymentService).makePayment(accountId, 40);
        Mockito.verify(mockSeatReservationService).reserveSeat(accountId, 2);
    }

    @Test
    void purchaseInfantTicket() {
        // purchase adult with infant ticket, expect only 1 seat
        underTest.purchaseTickets(accountId, new TicketTypeRequest(INFANT, 1), new TicketTypeRequest(ADULT, 1));
        Mockito.verify(mockTicketPaymentService).makePayment(accountId, 25);
        Mockito.verify(mockSeatReservationService).reserveSeat(accountId, 1);
    }

    @Test
    void invalidTickets() {
        // no tickets  to purchase
        purchaseTicketWithExpectedException(accountId);

        // null ticket to purchase
        TicketTypeRequest[] invalidTickets = null;
        purchaseTicketWithExpectedException(accountId, invalidTickets);

        // valid an null requests
        invalidTickets = new TicketTypeRequest[]{new TicketTypeRequest(ADULT, 1), null, new TicketTypeRequest(CHILD, 1)};
        purchaseTicketWithExpectedException(accountId, invalidTickets);

        // Adult ticket, quantity 0
        TicketTypeRequest invalidTicketRequest = new TicketTypeRequest(ADULT, 0);
        purchaseTicketWithExpectedException(accountId, invalidTicketRequest);

        // negative quantity
        invalidTicketRequest = new TicketTypeRequest(ADULT, -1);
        purchaseTicketWithExpectedException(accountId, invalidTicketRequest);

        // mix of valid and invalid tickets purchased simultaneously
        invalidTickets = new TicketTypeRequest[]{new TicketTypeRequest(ADULT, 1), new TicketTypeRequest(CHILD, -5)};
        purchaseTicketWithExpectedException(accountId, invalidTickets);
    }

    @Test
    void invalidUser() {
        TicketTypeRequest ticketTypeRequest = new TicketTypeRequest(ADULT, 1);

        // zero account id
        purchaseTicketWithExpectedException(0L, ticketTypeRequest);

        // negative account id
        purchaseTicketWithExpectedException(-1L, ticketTypeRequest);
    }

    private void purchaseTicketWithExpectedException(Long accountid, TicketTypeRequest... ticketTypeRequests) {
        assertThrows(InvalidPurchaseException.class,
                () -> underTest.purchaseTickets(accountid, ticketTypeRequests),
                "Expected invalid Purchase Exception was not thrown");
        // ensure no payments or seats reserved when invalid requests are sent
        Mockito.verifyNoInteractions(mockTicketPaymentService, mockSeatReservationService);
    }
}