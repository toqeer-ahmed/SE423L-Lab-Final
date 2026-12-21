package local.exam;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SubmissionServiceTest {
    private static final Instant NOW = Instant.parse("2026-01-01T10:00:00Z");
    private final StudentService students = new StudentService(Map.of(
            "S1", new Student("S1", "One"), "S2", new Student("S2", "Two")));
    private final Clock clock = Clock.fixed(NOW, ZoneOffset.UTC);

    private SubmissionService service(Instant deadline, AnswerEvaluator evaluator) {
        var exam = new Examination("E1", deadline, Map.of("1", "A", "2", "B"));
        return new SubmissionService(students, new ExaminationService(Map.of("E1", exam)),
                evaluator, clock, 2);
    }

    private Submission submission(String id) {
        return new Submission(id, "E1", Map.of("1", "A", "2", "X"));
    }

    @Test
    void processesValidSubmissions() {
        try (var service = service(NOW.plusSeconds(60), new ResultService(new ScoreCalculator()))) {
            var first = service.submit(submission("S1"));
            var second = service.submit(submission("S2"));
            assertEquals(1, first.join().score());
            assertEquals(2, second.join().total());
            assertTrue(first.join().worker().startsWith("pool-"));
        }
    }

    @Test
    void rejectsAtDeadlineAndAfter() {
        try (var service = service(NOW, new ResultService(new ScoreCalculator()))) {
            assertThrows(IllegalStateException.class, () -> service.submit(submission("S1")));
        }
        try (var service = service(NOW.minusSeconds(1), new ResultService(new ScoreCalculator()))) {
            assertThrows(IllegalStateException.class, () -> service.submit(submission("S1")));
        }
    }

    @Test
    void rejectsUnknownStudentAndExam() {
        try (var service = service(NOW.plusSeconds(60), new ResultService(new ScoreCalculator()))) {
            assertThrows(IllegalArgumentException.class, () -> service.submit(submission("missing")));
            assertThrows(IllegalArgumentException.class, () -> service.submit(
                    new Submission("S1", "missing", Map.of())));
        }
    }

    @Test
    void onlyOneConcurrentSubmissionIsAccepted() {
        var accepted = new AtomicInteger();
        var rejected = new AtomicInteger();
        var producers = Executors.newFixedThreadPool(8);
        try (var service = service(NOW.plusSeconds(60), new ResultService(new ScoreCalculator()))) {
            var attempts = new ArrayList<CompletableFuture<Void>>();
            for (int i = 0; i < 20; i++) {
                attempts.add(CompletableFuture.runAsync(() -> {
                    try {
                        service.submit(submission("S1")).join();
                        accepted.incrementAndGet();
                    } catch (IllegalStateException e) {
                        rejected.incrementAndGet();
                    }
                }, producers));
            }
            CompletableFuture.allOf(attempts.toArray(CompletableFuture[]::new)).join();
            assertEquals(1, accepted.get());
            assertEquals(19, rejected.get());
        } finally {
            producers.shutdown();
        }
    }

    @Test
    void propagatesEvaluationFailure() {
        try (var service = service(NOW.plusSeconds(60), (submission, exam) -> {
            throw new IllegalStateException("Evaluation failed");
        })) {
            var future = service.submit(submission("S1"));
            assertThrows(java.util.concurrent.CompletionException.class, future::join);
        }
    }
}
