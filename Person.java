package model;

import exception.ValidationException;

/**
 * Abstract base class for every human being the mess knows about.
 * Demonstrates ENCAPSULATION (private fields + validated setters) and ABSTRACTION.
 */
public abstract class Person {
    private final String id;
    private String name;
    private String phone;

    protected Person(String id, String name, String phone) throws ValidationException {
        this.id = id;
        setName(name);
        setPhone(phone);
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getPhone() { return phone; }

    public void setName(String name) throws ValidationException {
        if (name == null || name.trim().length() < 2)
            throw new ValidationException("Name must contain at least 2 characters.");
        this.name = name.trim();
    }

    public void setPhone(String phone) throws ValidationException {
        String p = phone == null ? "" : phone.trim().replaceAll("[\\s-]", "");
        if (!p.matches("^(\\+?88)?01[3-9]\\d{8}$"))
            throw new ValidationException("Enter a valid Bangladeshi mobile number (e.g. 01712345678).");
        this.phone = p;
    }

    /** Every concrete person type describes its own role. */
    public abstract String getRole();

    @Override
    public String toString() { return name + " (" + id + ")"; }
}
