import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class Student {
    private String regNo;
    private String name;
    private String department;
    private String phoneNo;
    private String dob;

    public Student(String regNo, String name, String department, String phoneNo, String dob) {
        this.regNo = regNo.trim();
        this.name = name.trim();
        this.department = department.trim().toUpperCase();
        this.phoneNo = phoneNo.trim();
        this.dob = dob.trim();
    }

    public int getAge() {
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            return Period.between(LocalDate.parse(this.dob, formatter), LocalDate.now()).getYears();
        } catch (Exception e) { 
            return 0; 
        }
    }

    public static void validateDateOfBirth(String dobString) throws Exception {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        try {
            if (LocalDate.parse(dobString, formatter).isAfter(LocalDate.now())) {
                throw new Exception("Date of Birth cannot be in the future!");
            }
        } catch (DateTimeParseException e) {
            throw new Exception("Invalid format. Please use DD/MM/YYYY.");
        }
    }

    public String toFileFormat() {
        return String.join(",", regNo, name, department, phoneNo, dob);
    }

    public static Student fromFileFormat(String line) {
        String[] parts = line.split(",");
        if (parts.length == 5) {
            return new Student(parts[0], parts[1], parts[2], parts[3], parts[4]);
        }
        return null;
    }

    public String getRegNo() { return regNo; }
    public String getName() { return name; }
    public String getDept() { return department; }
    public String getPhone() { return phoneNo; }
    public String getDob() { return dob; }
}