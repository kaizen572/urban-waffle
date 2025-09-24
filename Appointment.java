public class Appointment {
    public Doctor doctor;
    public Patient patient;
    public String timeslot;

    public Appointment(Doctor doctor, Patient patient, String timeslot) {
        this.doctor = doctor;
        this.patient = patient;
        this.timeslot = timeslot;
    }
}
