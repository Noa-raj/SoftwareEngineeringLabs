package common;

import java.io.Serializable;
import java.util.Objects;

/**
 * Personal details sent from the client to the server for the Lab 6 command.
 */
public final class PersonalInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String lastName;
    private final String idNumber;
    private final String address;

    public PersonalInfo(String lastName, String idNumber, String address) {
        this.lastName = requireValue(lastName, "Last name");
        this.idNumber = requireValue(idNumber, "ID number");
        this.address = requireValue(address, "Address");
    }

    public String getLastName() {
        return lastName;
    }

    public String getIdNumber() {
        return idNumber;
    }

    public String getAddress() {
        return address;
    }

    private static String requireValue(String value, String fieldName) {
        Objects.requireNonNull(value, fieldName + " is required");
        if (value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " is required");
        }
        return value;
    }
}
