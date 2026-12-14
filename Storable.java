package model;

/** Contract for objects that can be written to (and restored from) the local data files. */
public interface Storable {
    /** @return the object's persistent fields, in file order. */
    String[] toFields();
}
