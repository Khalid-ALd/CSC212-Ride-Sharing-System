/** The indexes all point to the same rider, driver and ride objects. */
public class RideSharingSystem implements IRideSharingSystem {
    private final IBST<Integer, IRider> ridersById = new BST<>();
    private final IBST<String, IBST<Integer, IRider>> ridersByName = new BST<>();
    private final IBST<String, IBST<Integer, IRider>> ridersByHomeCity = new BST<>();

    private final IBST<Integer, IDriver> driversById = new BST<>();
    private final IBST<String, IDriver> driversByPlate = new BST<>();
    private final IBST<VehicleType, IBST<Integer, IDriver>> driversByType = new BST<>();

    private final IBST<Integer, IRide> ridesById = new BST<>();
    private final IBST<String, IBST<Integer, IRide>> ridesByPickup = new BST<>();
    private final IBST<IDateTime, IBST<Integer, IRide>> ridesByPickupTime = new BST<>();
    private int nextRideId = 1;

    public RideSharingSystem() {
    }

    private static <K extends Comparable<K>, T> T lookup(IBST<K, T> tree, K key) {
        return key != null && tree.findKey(key) ? tree.retrieve() : null;
    }

    // A repeated outer key gets one inner tree, ordered by the object's ID.
    private static <K extends Comparable<K>, T> void addToGroup(
            IBST<K, IBST<Integer, T>> index, K key, int id, T value) {
        IBST<Integer, T> group = lookup(index, key);
        if (group == null) {
            group = new BST<>();
            index.insert(key, group);
        }
        group.insert(id, value);
    }

    private static <K extends Comparable<K>, T> void removeFromGroup(
            IBST<K, IBST<Integer, T>> index, K key, int id) {
        IBST<Integer, T> group = lookup(index, key);
        if (group != null) {
            group.removeKey(id);
            if (group.empty()) {
                index.removeKey(key);
            }
        }
    }

    private static <K extends Comparable<K>, T> LinkedList<T> groupValues(
            IBST<K, IBST<Integer, T>> index, K key) {
        IBST<Integer, T> group = lookup(index, key);
        return group == null ? new LinkedList<T>() : group.inOrder();
    }

    // The outer traversal sets the primary order; the inner traversal breaks ties by ID.
    private static <T> LinkedList<T> flatten(LinkedList<IBST<Integer, T>> groups) {
        LinkedList<T> result = new LinkedList<>();
        if (groups.empty()) {
            return result;
        }
        groups.findFirst();
        while (true) {
            LinkedList<T> values = groups.retrieve().inOrder();
            values.findFirst();
            while (true) {
                result.insert(values.retrieve());
                if (values.last()) {
                    break;
                }
                values.findNext();
            }
            if (groups.last()) {
                break;
            }
            groups.findNext();
        }
        return result;
    }

    @Override
    public boolean addRider(IRider rider) {
        if (rider == null || rider.getName() == null || rider.getHomeCity() == null
                || !ridersById.insert(rider.getId(), rider)) {
            return false;
        }
        addToGroup(ridersByName, rider.getName(), rider.getId(), rider);
        addToGroup(ridersByHomeCity, rider.getHomeCity(), rider.getId(), rider);
        return true;
    }

    @Override
    public IRider searchRiderById(int riderId) {
        return lookup(ridersById, riderId);
    }

    @Override
    public LinkedList<IRider> searchRidersByName(String fullName) {
        return groupValues(ridersByName, fullName);
    }

    @Override
    public LinkedList<IRider> searchRidersByHomeCity(String homeCity) {
        return groupValues(ridersByHomeCity, homeCity);
    }

    @Override
    public LinkedList<IRider> getAllRiders() {
        return ridersById.inOrder();
    }

    @Override
    public boolean addDriver(IDriver driver) {
        if (driver == null || driver.getVehiclePlate() == null || driver.getVehicleType() == null
                || driversByPlate.findKey(driver.getVehiclePlate())
                || !driversById.insert(driver.getId(), driver)) {
            return false;
        }
        driversByPlate.insert(driver.getVehiclePlate(), driver);
        addToGroup(driversByType, driver.getVehicleType(), driver.getId(), driver);
        return true;
    }

    @Override
    public IDriver searchDriverById(int driverId) {
        return lookup(driversById, driverId);
    }

    @Override
    public LinkedList<IDriver> searchDriversByVehicleType(VehicleType vehicleType) {
        return groupValues(driversByType, vehicleType);
    }

    @Override
    public LinkedList<IDriver> getAllDrivers() {
        return driversById.inOrder();
    }

    private static boolean isAvailable(IPerson person, ITimeSlot slot) {
        return person != null && !person.getSchedule().findKey(slot);
    }

    @Override
    public int schedulePrivateRide(String pickupLocation, String dropoffLocation, ITimeSlot timeSlot,
                                   int riderId, int driverId) {
        if (!Ride.validDetails(pickupLocation, dropoffLocation, timeSlot)) {
            return -1;
        }
        IRider rider = searchRiderById(riderId);
        IDriver driver = searchDriverById(driverId);
        if (!isAvailable(rider, timeSlot) || !isAvailable(driver, timeSlot)) {
            return -1;
        }
        IRide ride = new PrivateRide(nextRideId, pickupLocation, dropoffLocation, timeSlot, rider, driver);
        rider.getSchedule().insert(timeSlot, ride);
        return registerRide(ride);
    }

    @Override
    public int scheduleSharedRide(String pickupLocation, String dropoffLocation, ITimeSlot timeSlot,
                                  int[] riderIds, int driverId) {
        if (riderIds == null || riderIds.length < 2
                || !Ride.validDetails(pickupLocation, dropoffLocation, timeSlot)) {
            return -1;
        }
        IDriver driver = searchDriverById(driverId);
        if (!isAvailable(driver, timeSlot)) {
            return -1;
        }

        // Build the new ride privately. A failed check leaves all live schedules and indexes intact.
        SharedRide ride = new SharedRide(nextRideId, pickupLocation, dropoffLocation, timeSlot, driver);
        for (int id : riderIds) {
            IRider rider = searchRiderById(id);
            if (!isAvailable(rider, timeSlot) || !ride.addParticipant(rider)) {
                return -1;
            }
        }
        LinkedList<IRider> participants = ride.getParticipants();
        participants.findFirst();
        while (true) {
            participants.retrieve().getSchedule().insert(timeSlot, ride);
            if (participants.last()) {
                break;
            }
            participants.findNext();
        }
        return registerRide(ride);
    }

    private int registerRide(IRide ride) {
        int id = ride.getRideId();
        ridesById.insert(id, ride);
        addToGroup(ridesByPickup, ride.getPickupLocation(), id, ride);
        addToGroup(ridesByPickupTime, ride.getTimeSlot().getStart(), id, ride);
        ride.getDriver().getSchedule().insert(ride.getTimeSlot(), ride);
        nextRideId++;
        return id;
    }

    @Override
    public boolean cancelRide(int rideId) {
        IRide ride = lookup(ridesById, rideId);
        if (ride == null) {
            return false;
        }
        ITimeSlot slot = ride.getTimeSlot();
        if (ride instanceof IPrivateRide) {
            ((IPrivateRide) ride).getRider().getSchedule().removeKey(slot);
        } else {
            ISharedRide shared = (ISharedRide) ride;
            LinkedList<IRider> participants = shared.getParticipants();
            if (!participants.empty()) {
                participants.findFirst();
                while (true) {
                    IRider rider = participants.retrieve();
                    rider.getSchedule().removeKey(slot);
                    shared.removeParticipantById(rider.getId());
                    if (participants.last()) {
                        break;
                    }
                    participants.findNext();
                }
            }
        }
        ride.getDriver().getSchedule().removeKey(slot);
        removeFromGroup(ridesByPickup, ride.getPickupLocation(), rideId);
        removeFromGroup(ridesByPickupTime, slot.getStart(), rideId);
        ridesById.removeKey(rideId);
        return true;
    }

    @Override
    public boolean removeRider(int riderId) {
        IRider rider = searchRiderById(riderId);
        if (rider == null) {
            return false;
        }

        // Walk a traversal result so that deleting a ride cannot disturb the next visit.
        LinkedList<IRide> schedule = rider.getSchedule().inOrder();
        if (!schedule.empty()) {
            schedule.findFirst();
            while (true) {
                IRide ride = schedule.retrieve();
                if (ride instanceof ISharedRide) {
                    ISharedRide shared = (ISharedRide) ride;
                    shared.removeParticipantById(riderId);
                    rider.getSchedule().removeKey(ride.getTimeSlot());
                    if (shared.isEmpty()) {
                        cancelRide(ride.getRideId());
                    }
                } else {
                    cancelRide(ride.getRideId());
                }
                if (schedule.last()) {
                    break;
                }
                schedule.findNext();
            }
        }
        removeFromGroup(ridersByName, rider.getName(), riderId);
        removeFromGroup(ridersByHomeCity, rider.getHomeCity(), riderId);
        ridersById.removeKey(riderId);
        return true;
    }

    @Override
    public boolean removeDriver(int driverId) {
        IDriver driver = searchDriverById(driverId);
        if (driver == null) {
            return false;
        }
        LinkedList<IRide> schedule = driver.getSchedule().inOrder();
        if (!schedule.empty()) {
            schedule.findFirst();
            while (true) {
                cancelRide(schedule.retrieve().getRideId());
                if (schedule.last()) {
                    break;
                }
                schedule.findNext();
            }
        }
        driversByPlate.removeKey(driver.getVehiclePlate());
        removeFromGroup(driversByType, driver.getVehicleType(), driverId);
        driversById.removeKey(driverId);
        return true;
    }

    @Override
    public LinkedList<IRide> searchRidesByPickupLocation(String pickupLocation) {
        return groupValues(ridesByPickup, pickupLocation);
    }

    @Override
    public LinkedList<IRide> searchRidesByRiderName(String riderName) {
        IBST<Integer, IRide> matches = new BST<>();
        LinkedList<IRider> riders = searchRidersByName(riderName);
        if (riders.empty()) {
            return new LinkedList<>();
        }
        riders.findFirst();
        while (true) {
            collectRides(riders.retrieve().getSchedule().inOrder(), matches);
            if (riders.last()) {
                break;
            }
            riders.findNext();
        }
        return matches.inOrder();
    }

    private static void collectRides(LinkedList<IRide> schedule, IBST<Integer, IRide> matches) {
        if (schedule.empty()) {
            return;
        }
        schedule.findFirst();
        while (true) {
            IRide ride = schedule.retrieve();
            matches.insert(ride.getRideId(), ride);
            if (schedule.last()) {
                return;
            }
            schedule.findNext();
        }
    }

    @Override
    public LinkedList<IRider> getSharedRideParticipants(int rideId) {
        IRide ride = lookup(ridesById, rideId);
        if (ride instanceof ISharedRide) {
            return ((ISharedRide) ride).getParticipants();
        }
        return new LinkedList<>();
    }

    @Override
    public LinkedList<IRide> getAllRidesAlphabetically() {
        return flatten(ridesByPickup.inOrder());
    }

    @Override
    public LinkedList<IRide> searchRidesByPickupTimeRange(IDateTime from, IDateTime to) {
        if (from == null || to == null) {
            return new LinkedList<>();
        }
        return flatten(ridesByPickupTime.rangeSearch(from, to));
    }

    @Override
    public LinkedList<IDriver> findAvailableDrivers(ITimeSlot timeSlot, VehicleType vehicleType) {
        LinkedList<IDriver> available = new LinkedList<>();
        if (timeSlot == null) {
            return available;
        }
        LinkedList<IDriver> candidates = searchDriversByVehicleType(vehicleType);
        if (candidates.empty()) {
            return available;
        }
        candidates.findFirst();
        while (true) {
            IDriver driver = candidates.retrieve();
            if (isAvailable(driver, timeSlot)) {
                available.insert(driver);
            }
            if (candidates.last()) {
                break;
            }
            candidates.findNext();
        }
        return available;
    }

    private IBST<?, ?> getIndex(IndexName index) {
        switch (index) {
            case RIDERS_BY_ID: return ridersById;
            case RIDERS_BY_NAME: return ridersByName;
            case RIDERS_BY_HOME_CITY: return ridersByHomeCity;
            case DRIVERS_BY_ID: return driversById;
            case DRIVERS_BY_PLATE: return driversByPlate;
            case DRIVERS_BY_VEHICLE_TYPE: return driversByType;
            case RIDES_BY_ID: return ridesById;
            case RIDES_BY_PICKUP_LOCATION: return ridesByPickup;
            case RIDES_BY_PICKUP_TIME: return ridesByPickupTime;
            default: throw new IllegalArgumentException("Unknown index");
        }
    }

    @Override
    public int indexSize(IndexName index) {
        return getIndex(index).size();
    }

    @Override
    public int indexHeight(IndexName index) {
        return getIndex(index).height();
    }

    @Override
    public int nbKeyCompRiderById(int riderId) {
        return ridersById.nbKeyComp(riderId);
    }

    @Override
    public int loadRidersFromCSV(String ridersFilePath) {
        return CsvLoader.load(this, ridersFilePath, CsvLoader.Kind.RIDERS);
    }

    @Override
    public int loadDriversFromCSV(String driversFilePath) {
        return CsvLoader.load(this, driversFilePath, CsvLoader.Kind.DRIVERS);
    }

    @Override
    public int loadRidesFromCSV(String ridesFilePath) {
        return CsvLoader.load(this, ridesFilePath, CsvLoader.Kind.RIDES);
    }
}
