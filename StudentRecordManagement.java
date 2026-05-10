import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class StudentRecordManagement {
    private final String FILE_NAME = "students.txt";

    public StudentRecordManagement() {
        try {
            File file = new File(FILE_NAME);
            if (!file.exists()) file.createNewFile();
        } catch (IOException e) { 
            System.out.println("Error initializing database."); 
        }
    }

    public String insertRecord(Student student) {
        // Prevent duplicate Registration Numbers
        try (BufferedReader br = new BufferedReader(new FileReader(FILE_NAME))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.startsWith(student.getRegNo() + ",")) {
                    return "ERROR: Registration Number '" + student.getRegNo() + "' already exists!";
                }
            }
        } catch (IOException e) { return "ERROR: " + e.getMessage(); }

        try (PrintWriter out = new PrintWriter(new BufferedWriter(new FileWriter(FILE_NAME, true)))) {
            out.println(student.toFileFormat());
            return "SUCCESS: Record inserted successfully.";
        } catch (IOException e) { return "ERROR: " + e.getMessage(); }
    }

    public List<Student> getAllRecords() {
        List<Student> students = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(FILE_NAME))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    Student s = Student.fromFileFormat(line);
                    if (s != null) students.add(s);
                }
            }
        } catch (IOException e) { e.printStackTrace(); }
        return students;
    }

    public List<Student> searchRecord(String regNo) {
        List<Student> students = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(FILE_NAME))) {
            String line;
            while ((line = br.readLine()) != null) {
                Student s = Student.fromFileFormat(line);
                if (s != null && s.getRegNo().equalsIgnoreCase(regNo.trim())) {
                    students.add(s);
                    break;
                }
            }
        } catch (IOException e) { e.printStackTrace(); }
        return students;
    }

    public String deleteRecord(String regNo) {
        List<String> records = new ArrayList<>();
        boolean found = false;
        try (BufferedReader br = new BufferedReader(new FileReader(FILE_NAME))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.startsWith(regNo + ",")) {
                    found = true;
                } else {
                    records.add(line);
                }
            }
        } catch (IOException e) { return "ERROR: " + e.getMessage(); }

        if (found) {
            writeListToFile(records);
            return "SUCCESS: Record deleted successfully.";
        }
        return "ERROR: Registration Number not found.";
    }

    private void writeListToFile(List<String> records) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(FILE_NAME, false))) {
            for (String record : records) pw.println(record);
        } catch (IOException e) {}
    }
}