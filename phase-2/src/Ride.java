/** Common ride details are fixed once the system assigns the ID. */
public abstract class Ride implements IRide {
    private final int rideId;
    private final String pickupLocation;
    private final String dropoffLocation;
    private final ITimeSlot timeSlot;
    private final IDriver driver;

    protected Ride(int rideId, String pickupLocation, String dropoffLocation,
                   ITimeSlot timeSlot, IDriver driver) {
        if (!validDetails(pickupLocation, dropoffLocation, timeSlot) || driver == null) {
            throw new IllegalArgumentException("A ride needs locations, a valid slot and a driver");
        }
        this.rideId = rideId;
        this.pickupLocation = pickupLocation.trim();
        this.dropoffLocation = dropoffLocation.trim();
        this.timeSlot = timeSlot;
        this.driver = driver;
    }

    static boolean validDetails(String pickup, String dropoff, ITimeSlot slot) {
        return pickup != null && !pickup.trim().isEmpty()
                && dropoff != null && !dropoff.trim().isEmpty()
                && slot != null && slot.getStart() != null && slot.getEnd() != null
                && slot.getStart().compareTo(slot.getEnd()) < 0;
    }

    @Override
    public int getRideId() {
        return rideId;
    }

    @Override
    public String getPickupLocation() {
        return pickupLocation;
    }

    @Override
    public String getDropoffLocation() {
        return dropoffLocation;
    }

    @Override
    public ITimeSlot getTimeSlot() {
        return timeSlot;
    }

    @Override
    public IDriver getDriver() {
        return driver;
    }

    @Override
    public int compareTo(IRide other) {
        return Integer.compare(rideId, other.getRideId());
    }

    @Override
    public String toString() {
        return "ride #" + rideId + " | " + pickupLocation + " -> " + dropoffLocation
                + " | " + timeSlot + " | Driver " + driver.getId() + " (" + driver.getName() + ")";
    }
}
