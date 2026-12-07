package ma.enset.beneficiaryservice.queries.entities;

import jakarta.persistence.*;
import ma.enset.common.enums.PersonType;

@Entity
@Table(name = "beneficiaries")
public class Beneficiary {

    @Id
    private String id;

    private String firstName;
    private String lastName;
    private String rib;

    @Enumerated(EnumType.STRING)
    private PersonType type;

    public Beneficiary() {}

    public Beneficiary(String id, String firstName,
                       String lastName, String rib,
                       PersonType type) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.rib = rib;
        this.type = type;
    }

    public String getId() {
        return id;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getRib() {
        return rib;
    }

    public PersonType getType() {
        return type;
    }
}
