package uk.gov.dwp.uc.pairtest.pricing;

import uk.gov.dwp.uc.pairtest.domain.TicketTypeRequest;
import uk.gov.dwp.uc.pairtest.exception.UnknownTicketTypeException;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Service to "retrieve" pricing structure and calculate costs associated to a specific request.
 * <br />
 * By default, Adult tickets cost 25, Child tickets cost 15, Infants cost 0
 */
public class PricingService {
    private Map<TicketTypeRequest.Type, Double> priceMap;

    public PricingService() {
        priceMap = Map.of(
                TicketTypeRequest.Type.ADULT, 25d,
                TicketTypeRequest.Type.CHILD, 15d,
                TicketTypeRequest.Type.INFANT, 0d
        );
    }

    /**
     * Calculates costs for a given request
     *
     * @param request the request to sum up costs
     * @return total costs
     */
    public BigDecimal calculate(TicketTypeRequest request) {
        if (!priceMap.containsKey(request.getTicketType())) {
            throw new UnknownTicketTypeException("Unknown ticket type: [%s]".formatted(request.getTicketType()));
        }
        BigDecimal costPerTicket = BigDecimal.valueOf(priceMap.get(request.getTicketType()));
        BigDecimal quantity = BigDecimal.valueOf(request.getNoOfTickets());
        return costPerTicket.multiply(quantity);
    }

    /**
     * Refresh pricing model
     *
     * @param priceMap the updated pricing model
     */
    public void updatePricing(Map<TicketTypeRequest.Type, Double> priceMap) {
        this.priceMap = priceMap;
    }


}
