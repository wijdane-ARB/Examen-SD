package ma.enset.customer.query;

import jakarta.persistence.*;

@Entity
@Table(name="customers")
public class Customer {
    @Id public String id;
    public String name, address, email, phone;
    protected Customer() {}
    public Customer(String id, String name, String address, String email, String phone) {
        this.id=id; this.name=name; this.address=address; this.email=email; this.phone=phone;
    }
}
