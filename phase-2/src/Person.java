/** Each person owns a separate BST of their non-overlapping rides. */
public abstract class Person implements IPerson {
    private final int id;
    private final String name;
    private String phoneNumber;
    private final IBST<ITimeSlot, IRide> schedule = new BST<>();

    protected Person(int id, String name, String phoneNumber) {
        if (id < 0 || name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("A person needs a nonnegative ID and a name");
        }
        this.id = id;
        this.name = name.trim();
        setPhoneNumber(phoneNumber);
    }

    @Override
    public int getId() {
        return id;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getPhoneNumber() {
        return phoneNumber;
    }

    @Override
    public final void setPhoneNumber(String phoneNumber) {
        if (phoneNumber == null || !phoneNumber.matches("[0-9]{10}")) {
            throw new IllegalArgumentException("Phone number must contain exactly 10 digits");
        }
        this.phoneNumber = phoneNumber;
    }

    @Override
    public IBST<ITimeSlot, IRide> getSchedule() {
        return schedule;
    }
}
