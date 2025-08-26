package uk.gov.dwp.uc.pairtest;

import org.apache.commons.lang3.ArrayUtils;
import thirdparty.paymentgateway.TicketPaymentService;
import thirdparty.paymentgateway.TicketPaymentServiceImpl;
import thirdparty.seatbooking.SeatReservationService;
import thirdparty.seatbooking.SeatReservationServiceImpl;
import uk.gov.dwp.uc.pairtest.domain.TicketTypeRequest;
import uk.gov.dwp.uc.pairtest.exception.InvalidPurchaseException;
import uk.gov.dwp.uc.pairtest.pricing.PricingService;
import uk.gov.dwp.uc.pairtest.seating.SeatService;
import uk.gov.dwp.uc.pairtest.validation.*;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.logging.Logger;

public class TicketServiceImpl implements TicketService {
    private static final Logger LOGGER = Logger.getLogger(TicketServiceImpl.class.getName());

    private TicketPaymentService ticketPaymentService;
    private SeatReservationService seatReservationService;
    private final AccountValidator accountValidator;
    private final List<Validator<TicketTypeRequest[]>> ticketTypeRequestValidators;
    private final PricingService pricingService;
    private final SeatService seatService;

    public TicketServiceImpl() {
        ticketPaymentService = new TicketPaymentServiceImpl();
        seatReservationService = new SeatReservationServiceImpl();
        accountValidator = new AccountValidator();
        ticketTypeRequestValidators = List.of(new TicketTypeRequestQuantityValidator(),
                new TicketTypeRequestsTypeValidator(),
                new TicketTypeRequestTotalValidator());
        pricingService = new PricingService();
        seatService = new SeatService();
    }

    /**
     * Should only have private methods other than the one below.
     */

    @Override
    public void purchaseTickets(Long accountId, TicketTypeRequest... ticketTypeRequests) throws InvalidPurchaseException {
        accountValidator.validate(accountId);
        LOGGER.info("Processing request for account [%d]".formatted(accountId));

        if (ArrayUtils.isEmpty(ticketTypeRequests)) {
            LOGGER.severe("No ticket requests submitted for account [%d]".formatted(accountId));
            throw new InvalidPurchaseException();
        } else if (Arrays.asList(ticketTypeRequests).contains(null)) {
            LOGGER.severe("One or more ticket requests were null from account [%d]".formatted(accountId));
            throw new InvalidPurchaseException();

        }
        ticketTypeRequestValidators.forEach(v -> v.validate(ticketTypeRequests));

        // Everything should now be valid

        BigDecimal totalCost = BigDecimal.ZERO;
        int totalSeats = 0;
        for (TicketTypeRequest request : ticketTypeRequests) {
            totalCost = totalCost.add(pricingService.calculate(request));
            totalSeats += seatService.calculateNumberOfSeats(request);
        }

        LOGGER.info("Processing payment for account [%d] of cost [%d]".formatted(accountId, totalCost.intValue()));
        ticketPaymentService.makePayment(accountId, totalCost.intValue());
        LOGGER.info("Reserving [%d] seats for account [%d]".formatted(totalSeats, accountId));
        seatReservationService.reserveSeat(accountId, totalSeats);
    }

    void setTicketPaymentService(TicketPaymentService ticketPaymentService) {
        this.ticketPaymentService = ticketPaymentService;
    }

    void setSeatReservationService(SeatReservationService seatReservationService) {
        this.seatReservationService = seatReservationService;
    }
}
