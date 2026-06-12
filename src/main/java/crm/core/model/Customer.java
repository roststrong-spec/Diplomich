package crm.core.model;

import java.time.LocalDate;

public class Customer {
    private String phone;
    private String firstName;
    private String lastName;
    private String middleName;
    private LocalDate birthDate;

    public Customer(String phone, String firstName, String lastName, String middleName, LocalDate birthDate) {
        this.phone = phone;
        this.firstName = firstName;
        this.lastName = lastName;
        this.middleName = middleName;
        this.birthDate = birthDate;
    }

    public String getPhone() { return phone; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getMiddleName() { return middleName; }
    public LocalDate getBirthDate() { return birthDate; }
}