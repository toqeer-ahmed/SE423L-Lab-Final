package local.exam;

import java.util.Map;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class ScoreCalculatorTest {
    @Test
    void countsCorrectAnswers() {
        var key = Map.of("1", "A", "2", "B");
        var answers = Map.of("1", "a", "2", "C");
        assertEquals(1, new ScoreCalculator().score(key, answers));
    }
}
