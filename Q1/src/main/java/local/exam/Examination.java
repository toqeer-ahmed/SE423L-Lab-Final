package local.exam;

import java.time.Instant;
import java.util.Map;
import java.util.Objects;

public record Examination(String id, Instant deadline, Map<String, String> answerKey) {
    public Examination {
        Objects.requireNonNull(id);
        Objects.requireNonNull(deadline);
        answerKey = Map.copyOf(answerKey);
        if (id.isBlank() || answerKey.isEmpty()) {
            throw new IllegalArgumentException("Exam ID and answer key are required");
        }
    }
}
