public class SKOfficial extends User {
    private String position;

    public SKOfficial(String id, String name, String email, String position) {
        super(id, name, email);
        this.position = position;
    }

    public String getPosition() { return position; }
    @Override public String getRole() { return "SK Official"; }
}
