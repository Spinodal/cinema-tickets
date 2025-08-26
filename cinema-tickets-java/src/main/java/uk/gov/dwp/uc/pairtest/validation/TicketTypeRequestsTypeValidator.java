package uk.gov.dwp.uc.pairtest.validation;

import uk.gov.dwp.uc.pairtest.domain.TicketTypeRequest;
import uk.gov.dwp.uc.pairtest.exception.InvalidPurchaseException;

import java.util.Arrays;
import java.util.Optional;
import java.util.logging.Logger;

/**
 * Validator to check that of all the requested tickets, there is at least one adult to supervise children and infants
 */
public class TicketTypeRequestsTypeValidator implements Validator<TicketTypeRequest[]> {
    private static final Logger LOGGER = Logger.getLogger(TicketTypeRequestsTypeValidator.class.getName());

    @Override
    public void validate(TicketTypeRequest... requests) {
        Optional<TicketTypeRequest> adultTicket = Arrays.stream(requests).filter(r -> r.getTicketType() == TicketTypeRequest.Type.ADULT).findAny();
        if (adultTicket.isEmpty()) {
            LOGGER.severe("Purchase requires 1 or more adult tickets, but none were found");
            throw new InvalidPurchaseException();
        }

    }
}
