package kz.travel.model;

public class Manager extends Person {
    private final String position;

    public Manager(int id, String fullName, String phone, String position) {
        super(id, fullName, phone);
        this.position = position;
    }

    public String getPosition() {
        return position;
    }

    @Override
    public String getDescription() {
        return getFullName() + " - " + position;
    }
}
