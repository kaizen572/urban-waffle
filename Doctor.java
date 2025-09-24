import java.util.List;

public class Doctor {
    String doctorId;
    String name;
    String specialization;
    List<String> timeSlots;
    double consultationFee;

    public Doctor(String doctorId, String name, String specialization, List<String> timeSlots, double consultationFee) {
        this.doctorId = doctorId;
        this.name = name;
        this.specialization = specialization;
        this.timeSlots = timeSlots;
        this.consultationFee = consultationFee;
    }


}