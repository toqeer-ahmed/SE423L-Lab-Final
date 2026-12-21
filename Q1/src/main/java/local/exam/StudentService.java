package local.exam;

import java.util.Map;

public class StudentService {
    private final Map<String, Student> students;

    public StudentService(Map<String, Student> students) {
        this.students = Map.copyOf(students);
    }

    public Student requireStudent(String id) {
        Student student = students.get(id);
        if (student == null) {
            throw new IllegalArgumentException("Unknown student: " + id);
        }
        return student;
    }
}
