public class Rider extends Person implements IRider {

    private final String email;
    private final String homeCity;

    public Rider(int id, String name, String email,
                 String phoneNumber, String homeCity) {
        super(id, name, phoneNumber);
        if (email == null || email.trim().isEmpty() || homeCity == null || homeCity.trim().isEmpty()) {
            throw new IllegalArgumentException("A rider needs an email address and a home city");
        }
        this.email = email.trim();
        this.homeCity = homeCity.trim();
    }

    @Override
    public String getEmail() {
        return email;
    }

    @Override
    public String getHomeCity() {
        return homeCity;
    }

    @Override
    public int compareTo(IRider other) {
        if (other == null) {
            throw new NullPointerException("Rider cannot be null");
        }

        return Integer.compare(getId(), other.getId());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (!(o instanceof Rider)) {
            return false;
        }

        Rider other = (Rider) o;
        return getId() == other.getId();
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(getId());
    }

    @Override
    public String toString() {
        return "Rider{ID=" + getId()
                + ", Name='" + getName()
                + "', Email='" + email
                + "', Phone='" + getPhoneNumber()
                + "', Home City='" + homeCity + "'}";
    }
}
