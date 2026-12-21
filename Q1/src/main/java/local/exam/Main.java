package local.exam;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public class Main {
    public static void main(String[] args) {
        var students = new HashMap<String, Student>();
        for (int i = 1; i <= 6; i++) {
            students.put("S" + i, new Student("S" + i, "Student " + i));
        }
        var exam = new Examination("EX1", Instant.now().plusSeconds(3600),
                Map.of("1", "A", "2", "B", "3", "C"));
        var service = new SubmissionService(new StudentService(students),
                new ExaminationService(Map.of(exam.id(), exam)),
                new ResultService(new ScoreCalculator()), Clock.systemUTC(), 3);
        try (service) {
            var results = new ArrayList<CompletableFuture<Result>>();
            for (String id : students.keySet()) {
                results.add(service.submit(new Submission(id, exam.id(),
                        Map.of("1", "A", "2", "B", "3", "D"))));
            }
            try {
                service.submit(new Submission("S1", exam.id(), Map.of("1", "A")));
            } catch (IllegalStateException e) {
                System.out.println("Rejected: " + e.getMessage());
            }
            for (var future : results) {
                Result result = future.join();
                System.out.printf("%s | %s | %d/%d | %s%n", result.studentId(),
                        result.examId(), result.score(), result.total(), result.worker());
            }
        }
    }
}
