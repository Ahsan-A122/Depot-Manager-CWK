package model;

/**
 * Represents a depot worker: the class responsible for processing
 * customers from the queue, calculating the collection fee for their
 * parcel, and releasing (marking as collected) that parcel.
 *
 * Fee formula (fixed and deterministic, for testability):
 *   fee = (weight * 0.5) + (volume * 0.1) + (daysInDepot * 0.2)
 *   if the parcel ID starts with 'X', a 10% discount is then applied
 *   the result is rounded to 2 decimal places
 */
public class Worker {

    private static final double WEIGHT_RATE = 0.5;
    private static final double VOLUME_RATE = 0.1;
    private static final double DAY_RATE = 0.2;
    private static final double DISCOUNT_RATE = 0.1;
    private static final String DISCOUNT_PREFIX = "X";

    private final String name;

    /**
     * Creates a worker.
     *
     * @param name the worker's name (must not be null or blank)
     * @throws IllegalArgumentException if name is null or blank
     */
    public Worker(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Worker name must not be blank");
        }
        this.name = name;
    }

    /**
     * @return the worker's name
     */
    public String getName() {
        return name;
    }

    /**
     * Calculates the collection fee for the given parcel using the fixed
     * formula described in the class documentation above.
     */
    public double calculateFee(Parcel parcel) {
        if (parcel == null) {
            throw new IllegalArgumentException("Parcel must not be null");
        }
        double fee = parcel.getWeight() * WEIGHT_RATE
                + parcel.getVolume() * VOLUME_RATE
                + parcel.getDaysInDepot() * DAY_RATE;
        if (parcel.getId().startsWith(DISCOUNT_PREFIX)) {
            fee *= 1 - DISCOUNT_RATE;
        }
        return Math.round(fee * 100.0) / 100.0;
    }

    /**
     * Processes the customer at the front of the queue: looks up their
     * parcel, calculates the fee, marks the parcel as collected, logs the
     * event, and returns a ProcessingResult describing what happened.
     *
     * Returns a failure ProcessingResult (never null, never throws) if the
     * queue is empty, if the customer's parcel cannot be found, or if that
     * parcel has already been collected.
     */
    public ProcessingResult processNextCustomer(CustomerQueue queue, ParcelMap parcels) {
        if (queue == null || parcels == null) {
            throw new IllegalArgumentException("Queue and parcels must not be null");
        }
        Customer customer = queue.dequeue();
        if (customer == null) {
            return fail("No customer in queue to process");
        }
        Parcel parcel = parcels.getParcel(customer.getParcelId());
        if (parcel == null) {
            return fail("Parcel " + customer.getParcelId() + " not found for " + customer.getName());
        }
        if (parcel.isCollected()) {
            return fail("Parcel " + parcel.getId() + " already collected, cannot release to " + customer.getName());
        }
        double fee = calculateFee(parcel);
        parcel.setCollected(true);
        ProcessingResult result = ProcessingResult.success(customer, parcel, fee);
        Log.getInstance().logEvent(name + " processed customer " + customer.getName() + ": " + result.getMessage());
        return result;
    }

    private ProcessingResult fail(String message) {
        Log.getInstance().logEvent(name + ": " + message);
        return ProcessingResult.failure(message);
    }
}
