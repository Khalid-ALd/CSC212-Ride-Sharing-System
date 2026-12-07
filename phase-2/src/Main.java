import java.io.EOFException;
import java.util.Scanner;

/** Command-line menu. Run with the three data files in the current directory. */
public class Main {
    private final IRideSharingSystem system = new RideSharingSystem();
    private final Scanner input = new Scanner(System.in);

    public static void main(String[] args) {
        new Main().run();
    }

    private void run() {
        showLoaded("Riders", system.loadRidersFromCSV("riders_100.csv"));
        showLoaded("Drivers", system.loadDriversFromCSV("drivers_30.csv"));
        showLoaded("Rides", system.loadRidesFromCSV("rides_40.csv"));
        while (true) {
            printMenu();
            try {
                int choice = number("Option");
                if (choice == 0) {
                    return;
                }
                handleOption(choice);
            } catch (EOFException endOfInput) {
                return;
            } catch (NumberFormatException e) {
                System.out.println("Enter a whole number for each ID or menu option.");
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid input: " + e.getMessage());
            }
        }
    }

    private static void showLoaded(String label, int count) {
        if (count < 0) {
            System.out.println(label + ": could not open CSV file.");
        } else {
            System.out.println(label + " loaded: " + count);
        }
    }

    private static void printMenu() {
        System.out.println();
        System.out.println(" 1. List all riders");
        System.out.println(" 2. Search rider by ID and show key comparisons");
        System.out.println(" 3. Search riders by home city");
        System.out.println(" 4. List rides alphabetically by pickup location");
        System.out.println(" 5. Show the schedule of a rider or driver");
        System.out.println(" 6. Show index sizes and heights");
        System.out.println(" 7. Add a rider");
        System.out.println(" 8. List rides in a pickup-time range");
        System.out.println(" 9. Find available drivers by vehicle type and time slot");
        System.out.println("10. Add a private or shared ride");
        System.out.println("11. Cancel a ride");
        System.out.println("12. Remove a rider");
        System.out.println(" 0. Exit");
    }

    private void handleOption(int choice) throws EOFException {
        switch (choice) {
            case 1:
                printList(system.getAllRiders());
                break;
            case 2:
                int riderId = number("Rider ID");
                IRider rider = system.searchRiderById(riderId);
                System.out.println(rider == null ? "Rider not found." : rider);
                System.out.println("Key comparisons: " + system.nbKeyCompRiderById(riderId));
                break;
            case 3:
                printList(system.searchRidersByHomeCity(read("Home city")));
                break;
            case 4:
                printList(system.getAllRidesAlphabetically());
                break;
            case 5:
                showSchedule();
                break;
            case 6:
                showIndexes();
                break;
            case 7:
                addRider();
                break;
            case 8:
                IDateTime from = date("From (inclusive)");
                IDateTime to = date("To (inclusive)");
                printList(system.searchRidesByPickupTimeRange(from, to));
                break;
            case 9:
                VehicleType type = vehicleType();
                printList(system.findAvailableDrivers(timeSlot(), type));
                break;
            case 10:
                addRide();
                break;
            case 11:
                System.out.println(system.cancelRide(number("Ride ID"))
                        ? "Ride cancelled." : "Ride not found.");
                break;
            case 12:
                System.out.println(system.removeRider(number("Rider ID"))
                        ? "Rider removed." : "Rider not found.");
                break;
            default:
                System.out.println("Choose an option from 0 to 12.");
        }
    }

    private String read(String prompt) throws EOFException {
        System.out.print(prompt + ": ");
        if (!input.hasNextLine()) {
            throw new EOFException();
        }
        return input.nextLine().trim();
    }

    private int number(String prompt) throws EOFException {
        return Integer.parseInt(read(prompt));
    }

    private IDateTime date(String prompt) throws EOFException {
        return DateTime.parse(read(prompt + " (MM/DD/YYYY HH:MM)"));
    }

    private ITimeSlot timeSlot() throws EOFException {
        return new TimeSlot(date("Pickup time"), date("Drop-off time"));
    }

    private VehicleType vehicleType() throws EOFException {
        String type = read("Vehicle type (SEDAN, LUXURY_SEDAN, SUV, VAN)");
        for (VehicleType value : VehicleType.values()) {
            if (value.name().equalsIgnoreCase(type)) {
                return value;
            }
        }
        throw new IllegalArgumentException("Unknown vehicle type");
    }

    private static <T> void printList(LinkedList<T> result) {
        if (result.empty()) {
            System.out.println("No results.");
            return;
        }
        result.findFirst();
        while (true) {
            System.out.println(result.retrieve());
            if (result.last()) {
                return;
            }
            result.findNext();
        }
    }

    private void showSchedule() throws EOFException {
        String role = read("Person (rider/driver)");
        IPerson person;
        if ("rider".equalsIgnoreCase(role)) {
            person = system.searchRiderById(number("Rider ID"));
        } else if ("driver".equalsIgnoreCase(role)) {
            person = system.searchDriverById(number("Driver ID"));
        } else {
            throw new IllegalArgumentException("Enter rider or driver");
        }
        if (person == null) {
            System.out.println("Person not found.");
        } else {
            printList(person.getSchedule().inOrder());
        }
    }

    private void showIndexes() {
        System.out.printf("%-25s %6s %8s %10s%n", "Index", "Size", "Height", "Min height");
        for (IndexName index : IndexName.values()) {
            int size = system.indexSize(index);
            // Height in nodes: a full tree of h levels holds 2^h - 1 keys.
            int minimumHeight = 0;
            for (int remaining = size; remaining > 0; remaining /= 2) {
                minimumHeight++;
            }
            System.out.printf("%-25s %6d %8d %10d%n", index, size, system.indexHeight(index), minimumHeight);
        }
    }

    private void addRider() throws EOFException {
        int id = number("Rider ID");
        String name = read("Full name");
        String email = read("Email");
        String phone = read("Phone number");
        String city = read("Home city");
        boolean added = system.addRider(new Rider(id, name, email, phone, city));
        System.out.println(added ? "Rider added." : "Rider could not be added.");
    }

    private void addRide() throws EOFException {
        String kind = read("Ride type (private/shared)");
        boolean shared = "shared".equalsIgnoreCase(kind);
        if (!shared && !"private".equalsIgnoreCase(kind)) {
            throw new IllegalArgumentException("Enter private or shared");
        }
        String pickup = read("Pickup location");
        String dropoff = read("Drop-off location");
        ITimeSlot slot = timeSlot();
        int driverId = number("Driver ID");
        int rideId;
        if (shared) {
            int[] riderIds = CsvLoader.parseRiderIds(read("Rider IDs separated by semicolons (e.g. 2;5)"));
            rideId = system.scheduleSharedRide(pickup, dropoff, slot, riderIds, driverId);
        } else {
            rideId = system.schedulePrivateRide(pickup, dropoff, slot, number("Rider ID"), driverId);
        }
        System.out.println(rideId == -1 ? "Ride could not be added." : "Ride added. ID: " + rideId);
    }
}
