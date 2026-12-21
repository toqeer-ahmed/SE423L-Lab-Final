package local.exam;

import java.util.Map;
import java.util.Objects;

public record Submission(String studentId, String examId, Map<String, String> answers) {
    public Submission {
        Objects.requireNonNull(studentId);
        Objects.requireNonNull(examId);
        answers = Map.copyOf(answers);
    }
}
