package uk.gov.dwp.uc.pairtest.validation;

import uk.gov.dwp.uc.pairtest.domain.TicketTypeRequest;
import uk.gov.dwp.uc.pairtest.exception.InvalidPurchaseException;

import java.util.logging.Logger;

/**
 * Validator to check the number of requested tickets is a suitable number >0
 */
public class TicketTypeRequestQuantityValidator implements Validator<TicketTypeRequest[]> {
    private static final Logger LOGGER = Logger.getLogger(TicketTypeRequestQuantityValidator.class.getName());

    @Override
    public void validate(TicketTypeRequest... ticketTypeRequests) {
        for (TicketTypeRequest ticketTypeRequest : ticketTypeRequests) {
            int numberOfTickets = ticketTypeRequest.getNoOfTickets();
            if (numberOfTickets <= 0) {
                LOGGER.severe("Attempt to purchase invalid amount [%d] of [%s] tickets".formatted(numberOfTickets, ticketTypeRequest.getTicketType()));
                throw new InvalidPurchaseException();
            }
        }
    }
}
