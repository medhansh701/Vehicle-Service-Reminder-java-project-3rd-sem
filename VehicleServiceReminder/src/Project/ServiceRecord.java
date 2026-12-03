package Project;

import java.io.Serializable;
import java.time.LocalDate;

public class ServiceRecord implements Serializable {
    private static final long serialVersionUID = 1L;

    private String registrationNumber;
    private LocalDate serviceDate;
    private int odometer;
    private double cost;
    private String description;

    public ServiceRecord(String registrationNumber, LocalDate serviceDate, int odometer,
                         double cost, String description) {
        this.registrationNumber = registrationNumber;
        this.serviceDate = serviceDate;
        this.odometer = odometer;
        this.cost = cost;
        this.description = description;
    }

    public String getRegistrationNumber() { return registrationNumber; }
    public LocalDate getServiceDate() { return serviceDate; }
    public int getOdometer() { return odometer; }
    public double getCost() { return cost; }
    public String getDescription() { return description; }

    @Override
    public String toString() {
        return serviceDate + " | " + registrationNumber + " | " + odometer +
               " km | Rs. " + cost + " | " + description;
    }
}

