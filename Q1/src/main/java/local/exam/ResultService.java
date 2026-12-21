package local.exam;

public class ResultService implements AnswerEvaluator {
    private final ScoreCalculator calculator;

    public ResultService(ScoreCalculator calculator) {
        this.calculator = calculator;
    }

    @Override
    public Result evaluate(Submission submission, Examination exam) {
        int score = calculator.score(exam.answerKey(), submission.answers());
        return new Result(submission.studentId(), exam.id(), score, exam.answerKey().size(),
                Thread.currentThread().getName());
    }
}
