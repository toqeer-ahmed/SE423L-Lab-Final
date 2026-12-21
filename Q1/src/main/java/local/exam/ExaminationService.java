package local.exam;

import java.util.Map;

public class ExaminationService {
    private final Map<String, Examination> exams;

    public ExaminationService(Map<String, Examination> exams) {
        this.exams = Map.copyOf(exams);
    }

    public Examination requireExam(String id) {
        Examination exam = exams.get(id);
        if (exam == null) {
            throw new IllegalArgumentException("Unknown exam: " + id);
        }
        return exam;
    }
}
