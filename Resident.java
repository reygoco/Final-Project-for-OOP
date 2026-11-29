public class Resident extends User {
    private String address;
    private String contactNumber;

    public Resident(String id, String name, String email, String address, String contactNumber) {
        super(id, name, email);
        this.address = address;
        this.contactNumber = contactNumber;
    }

    public String getAddress() { return address; }
    public String getContactNumber() { return contactNumber; }
    @Override public String getRole() { return "Resident"; }
}
