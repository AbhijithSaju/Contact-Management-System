/**
 * File: Contact.java
 * This class represents the data model for a single contact.
 */
public class Contact {
    private String name;
    private String phone;
    private String email;
    private String address;
    private String group;

    public Contact(String name, String phone, String email, String address, String group) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be null or empty.");
        }
        if (phone == null || phone.trim().isEmpty()) {
            throw new IllegalArgumentException("Phone cannot be null or empty.");
        }
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.address = address;
        this.group = group;
    }

    // --- Getters ---
    public String getName() { return name; }
    public String getPhone() { return phone; }
    public String getEmail() { return email; }
    public String getAddress() { return address; }
    public String getGroup() { return group; } 

    // --- Setters ---
    public void setName(String name) {
        if (name != null && !name.trim().isEmpty()) {
            this.name = name;
        }
    }
    public void setPhone(String phone) {
        if (phone != null && !phone.trim().isEmpty()) {
            this.phone = phone;
        }
    }
    public void setEmail(String email) { this.email = email; }
    public void setAddress(String address) { this.address = address; }
    public void setGroup(String group) { this.group = group; } 

    /**
     * Provides a user-friendly string representation for display in the JList.
     */
    @Override
    public String toString() {
        // This format is shown in the list on the GUI
        return "Name: " + name + " | Phone: " + phone;
    }
}

