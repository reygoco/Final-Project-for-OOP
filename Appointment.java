import java.time.LocalDate;

public class Appointment {
    private final int id;
    private final String residentName;
    private final String email;
    private final String service;
    private final LocalDate date;
    private final String purpose;
    private String status;

    public Appointment(int id, String residentName, String email, String service,
                       LocalDate date, String purpose) {
        this.id = id;
        this.residentName = residentName;
        this.email = email;
        this.service = service;
        this.date = date;
        this.purpose = purpose;
        this.status = "Pending";
    }

    public int getId() { return id; }
    public String getResidentName() { return residentName; }
    public String getEmail() { return email; }
    public String getService() { return service; }
    public LocalDate getDate() { return date; }
    public String getPurpose() { return purpose; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
