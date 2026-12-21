package local.exam;

import java.time.Clock;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.locks.ReentrantLock;

public class SubmissionService implements AutoCloseable {
    private record Job(Submission submission, Examination exam, CompletableFuture<Result> result) {}
    private record SubmissionKey(String studentId, String examId) {}
    private static final Job STOP = new Job(null, null, null);

    private final StudentService students;
    private final ExaminationService exams;
    private final AnswerEvaluator evaluator;
    private final Clock clock;
    private final BlockingQueue<Job> queue = new LinkedBlockingQueue<>();
    private final Set<SubmissionKey> accepted = new HashSet<>();
    private final ReentrantLock lock = new ReentrantLock();
    private final ExecutorService workers;
    private final Thread consumer;
    private boolean closed;

    public SubmissionService(StudentService students, ExaminationService exams,
                             AnswerEvaluator evaluator, Clock clock, int threadCount) {
        this.students = students;
        this.exams = exams;
        this.evaluator = evaluator;
        this.clock = clock;
        this.workers = Executors.newFixedThreadPool(threadCount);
        this.consumer = new Thread(this::consume, "submission-consumer");
        consumer.start();
    }

    public CompletableFuture<Result> submit(Submission submission) {
        students.requireStudent(submission.studentId());
        Examination exam = exams.requireExam(submission.examId());
        lock.lock();
        try {
            if (closed) {
                throw new IllegalStateException("Submission service is closed");
            }
            if (!clock.instant().isBefore(exam.deadline())) {
                throw new IllegalStateException("Examination deadline has passed");
            }
            var key = new SubmissionKey(submission.studentId(), submission.examId());
            if (!accepted.add(key)) {
                throw new IllegalStateException("Duplicate submission");
            }
            var result = new CompletableFuture<Result>();
            queue.add(new Job(submission, exam, result));
            return result;
        } finally {
            lock.unlock();
        }
    }

    private void consume() {
        while (true) {
            Job job;
            try {
                job = queue.take();
            } catch (InterruptedException e) {
                continue;
            }
            if (job == STOP) {
                return;
            }
            try {
                CompletableFuture.supplyAsync(
                        () -> evaluator.evaluate(job.submission(), job.exam()), workers)
                        .whenComplete((result, error) -> {
                            if (error == null) {
                                job.result().complete(result);
                            } else {
                                job.result().completeExceptionally(error);
                            }
                        });
            } catch (RuntimeException e) {
                job.result().completeExceptionally(e);
            }
        }
    }

    @Override
    public void close() {
        lock.lock();
        try {
            if (!closed) {
                closed = true;
                queue.add(STOP);
            }
        } finally {
            lock.unlock();
        }
        boolean interrupted = false;
        while (consumer.isAlive()) {
            try {
                consumer.join();
            } catch (InterruptedException e) {
                interrupted = true;
            }
        }
        workers.shutdown();
        while (!workers.isTerminated()) {
            try {
                workers.awaitTermination(1, java.util.concurrent.TimeUnit.SECONDS);
            } catch (InterruptedException e) {
                interrupted = true;
            }
        }
        if (interrupted) {
            Thread.currentThread().interrupt();
        }
    }
}
