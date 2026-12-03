package Project;

import java.io.*;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class VehicleServiceReminderPro {
    private static final String VEHICLE_FILE = "vehicles.dat";
    private static final String RECORD_FILE = "service_records.dat";
    private static final String TASK_FILE = "service_tasks.dat";

    private HashMap<String, Vehicle> vehicles = new HashMap<>();
    private ArrayList<ServiceRecord> records = new ArrayList<>();
    private ArrayList<ServiceTask> tasks = new ArrayList<>();
    private Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        VehicleServiceReminderPro app = new VehicleServiceReminderPro();
        app.loadData();
        app.start();
    }

    private void start() {
        int choice;
        do {
            System.out.println("\\n===== VEHICLE SERVICE REMINDER PRO =====");
            System.out.println("1. Register vehicle");
            System.out.println("2. View all vehicles");
            System.out.println("3. Add completed service");
            System.out.println("4. Schedule a service");
            System.out.println("5. View service tasks");
            System.out.println("6. Vehicle maintenance cost report");
            System.out.println("7. View service history");
            System.out.println("8. View overdue services");
            System.out.println("0. Exit");
            System.out.print("Enter choice: ");
            choice = readInt();

            switch (choice) {
                case 1: registerVehicle(); break;
                case 2: viewVehicles(); break;
                case 3: addService(); break;
                case 4: scheduleService(); break;
                case 5: viewTasks(); break;
                case 6: costReport(); break;
                case 7: serviceHistory(); break;
                case 8: overdueReport(); break;
                case 0: saveData(); System.out.println("Data saved. Goodbye!"); break;
                default: System.out.println("Invalid choice.");
            }
        } while (choice != 0);
    }

    private void registerVehicle() {
        System.out.print("Registration number: ");
        String reg = sc.nextLine().trim().toUpperCase();
        if (vehicles.containsKey(reg)) {
            System.out.println("This vehicle is already registered.");
            return;
        }

        System.out.print("Owner name: ");
        String owner = sc.nextLine();
        System.out.print("Owner phone: ");
        String phone = sc.nextLine();
        System.out.print("Current odometer (km): ");
        int odo = readInt();
        System.out.print("Service interval (km): ");
        int intervalKm = readInt();
        System.out.print("Service interval (days): ");
        int intervalDays = readInt();

        if (odo < 0 || intervalKm <= 0 || intervalDays <= 0) {
            System.out.println("Enter valid positive values.");
            return;
        }

        Vehicle v = new Vehicle(reg, owner, phone, intervalKm, intervalDays, odo);
        vehicles.put(reg, v);

        // First reminder is calculated from today's date and current odometer.
        tasks.add(new ServiceTask(reg, LocalDate.now().plusDays(intervalDays),
                                  odo + intervalKm, "Pending"));
        saveData();
        System.out.println("Vehicle registered successfully.");
    }

    private void viewVehicles() {
        if (vehicles.isEmpty()) {
            System.out.println("No vehicles registered.");
            return;
        }
        vehicles.values().stream()
                .sorted(Comparator.comparing(Vehicle::getRegistrationNumber))
                .forEach(System.out::println);
    }

    private void addService() {
        System.out.print("Registration number: ");
        String reg = sc.nextLine().trim().toUpperCase();
        Vehicle v = vehicles.get(reg);
        if (v == null) {
            System.out.println("Vehicle not found.");
            return;
        }

        System.out.print("Service date (YYYY-MM-DD): ");
        LocalDate date;
        try {
            date = LocalDate.parse(sc.nextLine());
        } catch (Exception e) {
            System.out.println("Invalid date format.");
            return;
        }

        System.out.print("Odometer reading (km): ");
        int odo = readInt();
        System.out.print("Maintenance cost (Rs.): ");
        double cost = readDouble();
        System.out.print("Work performed: ");
        String description = sc.nextLine();

        if (odo < v.getCurrentOdometer() || cost < 0) {
            System.out.println("Odometer cannot be lower than the saved reading and cost cannot be negative.");
            return;
        }

        records.add(new ServiceRecord(reg, date, odo, cost, description));
        v.setCurrentOdometer(odo);

        // Mark the old pending/scheduled reminder as completed.
        for (ServiceTask task : tasks) {
            if (task.getRegistrationNumber().equals(reg) &&
                !task.getStatus().equalsIgnoreCase("Completed")) {
                task.setStatus("Completed");
            }
        }

        // Create the next reminder using the vehicle's service intervals.
        tasks.add(new ServiceTask(reg, date.plusDays(v.getServiceIntervalDays()),
                                  odo + v.getServiceIntervalKm(), "Pending"));
        saveData();
        System.out.println("Service saved and next reminder created.");
    }

    private void scheduleService() {
        System.out.print("Registration number: ");
        String reg = sc.nextLine().trim().toUpperCase();
        Vehicle v = vehicles.get(reg);
        if (v == null) {
            System.out.println("Vehicle not found.");
            return;
        }

        ServiceTask pending = tasks.stream()
                .filter(t -> t.getRegistrationNumber().equals(reg))
                .filter(t -> t.getStatus().equalsIgnoreCase("Pending"))
                .findFirst().orElse(null);

        if (pending == null) {
            System.out.println("No pending task found for this vehicle.");
            return;
        }
        pending.setStatus("Scheduled");
        saveData();
        System.out.println("Service marked as Scheduled.");
    }

    private void viewTasks() {
        if (tasks.isEmpty()) {
            System.out.println("No service tasks.");
            return;
        }
        tasks.forEach(System.out::println);
    }

    private void costReport() {
        System.out.print("Registration number: ");
        String reg = sc.nextLine().trim().toUpperCase();
        if (!vehicles.containsKey(reg)) {
            System.out.println("Vehicle not found.");
            return;
        }
        double total = records.stream()
                .filter(r -> r.getRegistrationNumber().equals(reg))
                .mapToDouble(ServiceRecord::getCost)
                .sum();
        System.out.println("Total maintenance cost for " + reg + ": Rs. " + total);
    }

    private void serviceHistory() {
        System.out.print("Registration number: ");
        String reg = sc.nextLine().trim().toUpperCase();
        if (!vehicles.containsKey(reg)) {
            System.out.println("Vehicle not found.");
            return;
        }

        List<ServiceRecord> history = records.stream()
                .filter(r -> r.getRegistrationNumber().equals(reg))
                .sorted(Comparator.comparing(ServiceRecord::getServiceDate))
                .collect(Collectors.toList());

        if (history.isEmpty()) {
            System.out.println("No service history found.");
        } else {
            history.forEach(System.out::println);
        }
    }

    private void overdueReport() {
        List<ServiceTask> overdue = tasks.stream()
                .filter(t -> {
                    Vehicle v = vehicles.get(t.getRegistrationNumber());
                    return v != null && t.isOverdue(v.getCurrentOdometer());
                })
                .collect(Collectors.toList());

        if (overdue.isEmpty()) {
            System.out.println("No overdue services.");
        } else {
            overdue.forEach(System.out::println);
        }
    }

    private int readInt() {
        while (true) {
            try {
                int value = Integer.parseInt(sc.nextLine());
                return value;
            } catch (NumberFormatException e) {
                System.out.print("Please enter a whole number: ");
            }
        }
    }

    private double readDouble() {
        while (true) {
            try {
                return Double.parseDouble(sc.nextLine());
            } catch (NumberFormatException e) {
                System.out.print("Please enter a valid amount: ");
            }
        }
    }

    private void loadData() {
        vehicles = loadObject(VEHICLE_FILE, new HashMap<String, Vehicle>());
        records = loadObject(RECORD_FILE, new ArrayList<ServiceRecord>());
        tasks = loadObject(TASK_FILE, new ArrayList<ServiceTask>());
    }

    @SuppressWarnings("unchecked")
    private <T> T loadObject(String fileName, T defaultValue) {
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(fileName))) {
            return (T) in.readObject();
        } catch (Exception e) {
            return defaultValue;
        }
    }

    private void saveData() {
        saveObject(VEHICLE_FILE, vehicles);
        saveObject(RECORD_FILE, records);
        saveObject(TASK_FILE, tasks);
    }

    private void saveObject(String fileName, Object data) {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(fileName))) {
            out.writeObject(data);
        } catch (IOException e) {
            System.out.println("Could not save " + fileName);
        }
    }
}

