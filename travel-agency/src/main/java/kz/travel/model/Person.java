package kz.travel.model;

// Абстрактный класс: общие данные клиента и менеджера
public abstract class Person {
    private final int id;
    private final String fullName;
    private final String phone;

    public Person(int id, String fullName, String phone) {
        this.id = id;
        this.fullName = fullName;
        this.phone = phone;
    }

    public int getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public String getPhone() {
        return phone;
    }

    // Каждый наследник сам решает, как себя описать
    public abstract String getDescription();

    // toString нужен, чтобы человек красиво показывался в выпадающем списке
    @Override
    public String toString() {
        return getDescription();
    }
}
