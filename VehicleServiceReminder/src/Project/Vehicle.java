package Project;

	import java.io.Serializable;

	public class Vehicle implements Serializable {
	    private static final long serialVersionUID = 1L;

	    private String registrationNumber;
	    private String ownerName;
	    private String ownerPhone;
	    private int serviceIntervalKm;
	    private int serviceIntervalDays;
	    private int currentOdometer;

	    public Vehicle(String registrationNumber, String ownerName, String ownerPhone,
	                   int serviceIntervalKm, int serviceIntervalDays, int currentOdometer) {
	        this.registrationNumber = registrationNumber;
	        this.ownerName = ownerName;
	        this.ownerPhone = ownerPhone;
	        this.serviceIntervalKm = serviceIntervalKm;
	        this.serviceIntervalDays = serviceIntervalDays;
	        this.currentOdometer = currentOdometer;
	    }

	    public String getRegistrationNumber() { return registrationNumber; }
	    public String getOwnerName() { return ownerName; }
	    public String getOwnerPhone() { return ownerPhone; }
	    public int getServiceIntervalKm() { return serviceIntervalKm; }
	    public int getServiceIntervalDays() { return serviceIntervalDays; }
	    public int getCurrentOdometer() { return currentOdometer; }
	    public void setCurrentOdometer(int currentOdometer) { this.currentOdometer = currentOdometer; }

	    @Override
	    public String toString() {
	        return registrationNumber + " | Owner: " + ownerName +
	               " | Phone: " + ownerPhone + " | Odometer: " + currentOdometer + " km";
	    }
	}



