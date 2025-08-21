package uk.gov.dwp.uc.pairtest.validation;

import uk.gov.dwp.uc.pairtest.domain.TicketTypeRequest;
import uk.gov.dwp.uc.pairtest.exception.InvalidPurchaseException;

import java.util.Arrays;
import java.util.logging.Logger;

/**
 * Validator to check that the total amount of purchasable tickets is not exceeded.
 * <br />
 * By default, this limit is 25
 */
public class TicketTypeRequestTotalValidator implements Validator<TicketTypeRequest[]> {
    private static final Logger LOGGER = Logger.getLogger(TicketTypeRequestTotalValidator.class.getName());

    public static final int MAX_PURCHASABLE_TICKETS = 25;

    @Override
    public void validate(TicketTypeRequest... toValidate) {
        int totalTickets = Arrays.stream(toValidate)
                .map(TicketTypeRequest::getNoOfTickets)
                .mapToInt(Integer::intValue)
                .sum();

        if (totalTickets > MAX_PURCHASABLE_TICKETS) {
            LOGGER.severe("Total purchased tickets exceeds maximum allowed");
            throw new InvalidPurchaseException();
        }
    }
}
