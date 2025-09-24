import java.util.*;

public class MainMenu {
    static List<Patient> patients = new ArrayList<>();
    static List<Doctor> doctors = new ArrayList<>();
    static List<Appointment> appointments = new ArrayList<>();
    static Map<String, Queue<Patient>> waitingLists = new HashMap<>();
    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        while (true) {
            System.out.println("\n--- Doctor Channelling System ---");
            System.out.println("1. Register Patient");
            System.out.println("2. Register Doctor");
            System.out.println("3. Make Appointment");
            System.out.println("4. Cancel Appointment");
            System.out.println("5. Display Appointments");
            System.out.println("6. Display Doctors");
            System.out.println("7. Display Patients");
            System.out.println("8. Display Waiting List");
            System.out.println("9. Search Doctor by Specialization");
            System.out.println("10. Exit");
            System.out.print("Enter your choice: ");
            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1 -> registerPatient();
                case 2 -> registerDoctor();
                case 3 -> makeAppointment();
                case 4 -> cancelAppointment();
                case 5 -> displayAppointments();
                case 6 -> displayDoctors();
                case 7 -> displayPatients();
                case 8 -> displayWaitingList();
                case 9 -> searchDoctorBySpecialization();
                case 10 -> System.exit(0);
                default -> System.out.println("Invalid choice!");
            }
        }
    }

    static void registerPatient() {
        System.out.print("Enter Name: ");
        String name = sc.nextLine().trim();
        System.out.print("Enter Mobile: ");
        String mobile = sc.nextLine().trim();
        System.out.print("Enter Email: ");
        String email = sc.nextLine().trim();
        System.out.print("Enter City: ");
        String city = sc.nextLine().trim();
        System.out.print("Enter Age: ");
        int age = sc.nextInt();
        sc.nextLine();
        System.out.print("Enter Medical History: ");
        String history = sc.nextLine().trim();

        if (name.isEmpty() || mobile.isEmpty() || email.isEmpty() || city.isEmpty() || history.isEmpty()) {
            System.out.println("All fields must be filled. Patient not registered.");
            return;
        }

        patients.add(new Patient(name, mobile, email, city, age, history));
        System.out.println("Patient registered successfully!");
    }

    static void registerDoctor() {
        System.out.print("Enter Doctor ID: ");
        String id = sc.nextLine().trim();
        System.out.print("Enter Name: ");
        String name = sc.nextLine().trim();
        System.out.print("Enter Specialization: ");
        String spec = sc.nextLine().trim();
        System.out.print("Enter number of available time slots: ");
        int count = sc.nextInt();
        sc.nextLine();
        List<String> slots = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            System.out.print("Enter time slot " + (i + 1) + ": ");
            String slot = sc.nextLine().trim();
            if (slot.isEmpty()) {
                System.out.println("Time slot cannot be empty.");
                i--;
                continue;
            }
            slots.add(slot);
        }
        System.out.print("Enter Consultation Fee: ");
        double fee = sc.nextDouble();
        sc.nextLine();

        if (id.isEmpty() || name.isEmpty() || spec.isEmpty() || slots.isEmpty()) {
            System.out.println("All fields must be filled. Doctor not registered.");
            return;
        }

        doctors.add(new Doctor(id, name, spec, slots, fee));
        System.out.println("Doctor registered successfully!");
    }

    static void makeAppointment() {
        System.out.print("Enter Patient Name: ");
        String patientName = sc.nextLine();
        Patient patient = patients.stream().filter(p -> p.name.equalsIgnoreCase(patientName)).findFirst().orElse(null);
        if (patient == null) {
            System.out.println("Patient not found.");
            return;
        }

        System.out.print("Enter Doctor Name: ");
        String doctorName = sc.nextLine();
        Doctor doctor = doctors.stream().filter(d -> d.name.equalsIgnoreCase(doctorName)).findFirst().orElse(null);
        if (doctor == null) {
            System.out.println("Doctor not found.");
            return;
        }

        if (!doctor.timeSlots.isEmpty()) {
            String slot = doctor.timeSlots.remove(0);
            appointments.add(new Appointment(doctor, patient, slot));
            System.out.println("Appointment booked with Dr. " + doctor.name + " at " + slot);
        } else {
            System.out.println("No slots available. Added to waiting list.");
            waitingLists.putIfAbsent(doctor.name, new LinkedList<>());
            waitingLists.get(doctor.name).add(patient);
        }
    }

    static void cancelAppointment() {
        System.out.print("Enter Patient Name: ");
        String patientName = sc.nextLine();
        Appointment toCancel = null;
        for (Appointment a : appointments) {
            if (a.patient.name.equalsIgnoreCase(patientName)) {
                toCancel = a;
                break;
            }
        }
        if (toCancel == null) {
            System.out.println("Appointment not found.");
            return;
        }
        appointments.remove(toCancel);
        toCancel.doctor.timeSlots.add(0, toCancel.timeslot);
        System.out.println("Appointment cancelled. Slot returned.");

        Queue<Patient> queue = waitingLists.get(toCancel.doctor.name);
        if (queue != null && !queue.isEmpty()) {
            Patient nextPatient = queue.poll();
            makeAppointmentAuto(nextPatient, toCancel.doctor);
        }
    }

    static void makeAppointmentAuto(Patient patient, Doctor doctor) {
        if (!doctor.timeSlots.isEmpty()) {
            String slot = doctor.timeSlots.remove(0);
            appointments.add(new Appointment(doctor, patient, slot));
            System.out.println("Notification: Appointment auto-scheduled for " + patient.name + " with Dr. " + doctor.name + " at " + slot);
        }
    }

    static void displayAppointments() {
        for (Appointment a : appointments) {
            System.out.println(a.patient.name + " with Dr. " + a.doctor.name + " at " + a.timeslot);
        }
    }

    static void displayDoctors() {
        for (Doctor d : doctors) {
            System.out.println("Dr. " + d.name + " - " + d.specialization + " | Fee: Rs. " + d.consultationFee);
        }
    }

    static void displayPatients() {
        for (Patient p : patients) {
            System.out.println(p.name + ", " + p.age + " yrs, " + p.city);
        }
    }

    static void displayWaitingList() {
        for (var entry : waitingLists.entrySet()) {
            System.out.println("Doctor: " + entry.getKey());
            for (Patient p : entry.getValue()) {
                System.out.println(" - " + p.name);
            }
        }
    }

    static void searchDoctorBySpecialization() {
        System.out.print("Enter specialization: ");
        String spec = sc.nextLine();
        for (Doctor d : doctors) {
            if (d.specialization.equalsIgnoreCase(spec)) {
                System.out.println("Dr. " + d.name + " | Fee: Rs. " + d.consultationFee);
            }
        }
    }
}
