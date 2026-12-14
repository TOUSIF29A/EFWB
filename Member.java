package model;

import java.time.LocalDate;
import exception.ValidationException;

/** A member of the bachelor mess. INHERITS from {@link Person}. */
public class Member extends Person implements Storable {
    private LocalDate joiningDate;

    public Member(String id, String name, String phone, LocalDate joiningDate) throws ValidationException {
        super(id, name, phone);
        setJoiningDate(joiningDate);
    }

    /** Overloaded constructor: joining date defaults to today. */
    public Member(String id, String name, String phone) throws ValidationException {
        this(id, name, phone, LocalDate.now());
    }

    public LocalDate getJoiningDate() { return joiningDate; }
    public void setJoiningDate(LocalDate d) { this.joiningDate = (d == null) ? LocalDate.now() : d; }

    @Override
    public String getRole() { return "Mess Member"; }

    /** Overrides Person.toString so combo boxes show just the name. */
    @Override
    public String toString() { return getName(); }

    @Override
    public String[] toFields() {
        return new String[] { getId(), getName(), getPhone(), joiningDate.toString() };
    }
}
