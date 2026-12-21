package local.exam;

import java.util.Map;

public class ScoreCalculator {
    public int score(Map<String, String> correct, Map<String, String> answers) {
        int score = 0;
        for (var entry : correct.entrySet()) {
            String answer = answers.get(entry.getKey());
            if (answer != null && entry.getValue().equalsIgnoreCase(answer.trim())) {
                score++;
            }
        }
        return score;
    }
}
