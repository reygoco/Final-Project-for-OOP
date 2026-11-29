public class SKStaff extends User {
    public SKStaff(String id, String name, String email) {
        super(id, name, email);
    }

    @Override public String getRole() { return "Staff"; }
}
