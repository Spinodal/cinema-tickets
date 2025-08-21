package uk.gov.dwp.uc.pairtest.seating;

import uk.gov.dwp.uc.pairtest.domain.TicketTypeRequest;
import uk.gov.dwp.uc.pairtest.exception.UnknownTicketTypeException;


import java.util.Map;

/**
 * Service to "retrieve" seat allocation structure and calculate total seats required for a given request.
 * <br />
 * by default allocates 1 seat for each Adult and Child, none will be allocated for Infants
 */
public class SeatService {

    private Map<TicketTypeRequest.Type, Integer> seatAllocationMap;

    public SeatService() {
        seatAllocationMap = Map.of(TicketTypeRequest.Type.ADULT, 1,
                TicketTypeRequest.Type.CHILD, 1,
                TicketTypeRequest.Type.INFANT, 0);
    }

    /**
     * Calculates the total required seats for a given request
     *
     * @param request The request to calculate seats for
     * @return the total number of required seats for this request
     */
    public int calculateNumberOfSeats(TicketTypeRequest request) {
        if (!seatAllocationMap.containsKey(request.getTicketType())) {
            throw new UnknownTicketTypeException("Unknown ticket type: [%s]".formatted(request.getTicketType()));
        }
        int quantity = request.getNoOfTickets();
        int typeAllocation = seatAllocationMap.get(request.getTicketType());
        return typeAllocation * quantity;
    }

    /**
     * Updates the seat allocation map
     *
     * @param seatAllocationMap the updated seat allocation map
     */
    public void updateSeatAllocation(Map<TicketTypeRequest.Type, Integer> seatAllocationMap) {
        this.seatAllocationMap = seatAllocationMap;
    }
}
