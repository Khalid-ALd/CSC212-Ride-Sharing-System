import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

/** Reads the three headerless CSC212 file layouts in their original order. */
final class CsvLoader {
    enum Kind { RIDERS, DRIVERS, RIDES }

    private CsvLoader() {
    }

    static int load(IRideSharingSystem system, String path, Kind kind) {
        if (path == null) {
            return -1;
        }
        BufferedReader input;
        try {
            input = new BufferedReader(new FileReader(path));
        } catch (IOException e) {
            return -1;
        }

        int count = 0;
        try (BufferedReader reader = input) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] fields = line.split(",", -1);
                for (int i = 0; i < fields.length; i++) {
                    fields[i] = fields[i].trim();
                }
                try {
                    if (addRow(system, kind, fields)) {
                        count++;
                    }
                } catch (IllegalArgumentException invalidRow) {
                    // An invalid field skips this record. Continue with the next line.
                }
            }
        } catch (IOException readError) {
            // The file opened successfully. Records already loaded remain in the system.
        }
        return count;
    }

    private static boolean addRow(IRideSharingSystem system, Kind kind, String[] f) {
        switch (kind) {
            case RIDERS:
                return f.length == 5 && system.addRider(new Rider(
                        Integer.parseInt(f[0]), f[1], f[2], f[3], f[4]));
            case DRIVERS:
                return f.length == 5 && system.addDriver(new Driver(
                        Integer.parseInt(f[0]), f[1], f[2], f[3], VehicleType.valueOf(f[4])));
            case RIDES:
                return addRideRow(system, f);
            default:
                throw new IllegalArgumentException("Unknown CSV layout");
        }
    }

    private static boolean addRideRow(IRideSharingSystem system, String[] f) {
        if (f.length != 7) {
            return false;
        }
        ITimeSlot slot = new TimeSlot(DateTime.parse(f[2]), DateTime.parse(f[3]));
        int driverId = Integer.parseInt(f[5]);
        if ("PRIVATE".equals(f[0])) {
            return system.schedulePrivateRide(f[1], f[4], slot, Integer.parseInt(f[6]), driverId) != -1;
        }
        if ("SHARED".equals(f[0])) {
            return system.scheduleSharedRide(f[1], f[4], slot, parseRiderIds(f[6]), driverId) != -1;
        }
        return false;
    }

    static int[] parseRiderIds(String text) {
        String[] fields = text.split(";", -1);
        int[] ids = new int[fields.length];
        for (int i = 0; i < fields.length; i++) {
            ids[i] = Integer.parseInt(fields[i].trim());
        }
        return ids;
    }
}
