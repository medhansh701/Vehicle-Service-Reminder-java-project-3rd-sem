package Project;

import java.io.Serializable;
import java.time.LocalDate;

public class ServiceTask implements Serializable {
    private static final long serialVersionUID = 1L;

    private String registrationNumber;
    private LocalDate dueDate;
    private int dueOdometer;
    private String status;

    public ServiceTask(String registrationNumber, LocalDate dueDate, int dueOdometer, String status) {
        this.registrationNumber = registrationNumber;
        this.dueDate = dueDate;
        this.dueOdometer = dueOdometer;
        this.status = status;
    }

    public String getRegistrationNumber() { return registrationNumber; }
    public LocalDate getDueDate() { return dueDate; }
    public int getDueOdometer() { return dueOdometer; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public boolean isOverdue(int currentOdometer) {
        return status.equalsIgnoreCase("Pending") &&
               (LocalDate.now().isAfter(dueDate) || currentOdometer >= dueOdometer);
    }

    @Override
    public String toString() {
        return registrationNumber + " | Due date: " + dueDate +
               " | Due at: " + dueOdometer + " km | Status: " + status;
    }
}
