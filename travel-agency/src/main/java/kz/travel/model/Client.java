package kz.travel.model;

public class Client extends Person {
    private final String email;

    public Client(int id, String fullName, String phone, String email) {
        super(id, fullName, phone);
        this.email = email;
    }

    public String getEmail() {
        return email;
    }

    @Override
    public String getDescription() {
        return getFullName() + " (" + getPhone() + ")";
    }
}
