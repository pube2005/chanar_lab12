
package mn.edu.must.sqat;

import org.junit.jupiter.api.Test;
import java.util.Arrays;
import static org.junit.jupiter.api.Assertions.*;
import static mn.edu.must.sqat.GumballMachine.State.*;

class ExplorerTest {

    private final String[] events = {
        "insertCoin", "ejectCoin", "turnCrank", "refill(2)"
    };

    private int total = 0;
    private int violations = 0;
    private String firstCounterexample = null;

    @Test
    void checkAllSequences() {

        for (int depth = 0; depth <= 5; depth++) {
            for (int initial : new int[]{0, 1, 3}) {
                explore(initial, new String[depth], 0);
            }
        }

        System.out.println("Total sequences: " + total);
        System.out.println("Violating sequences: " + violations);
        System.out.println("Shortest counterexample: "
                + firstCounterexample);

        assertEquals(4095, total);
        assertEquals(0, violations, firstCounterexample);
    }

    private void explore(int initial, String[] sequence, int index) {

        if (index < sequence.length) {
            for (String event : events) {
                sequence[index] = event;
                explore(initial, sequence, index + 1);
            }
            return;
        }

        GumballMachine m = new GumballMachine(initial);

        for (String event : sequence) {
            switch (event) {
                case "insertCoin" -> m.insertCoin();
                case "ejectCoin" -> m.ejectCoin();
                case "turnCrank" -> m.turnCrank();
                case "refill(2)" -> m.refill(2);
            }
        }

        total++;

        String broken = "";

        if (m.getGumballs() < 0)
            broken += "I1 ";

        if ((m.getState() == SOLD_OUT) != (m.getGumballs() == 0))
            broken += "I2 ";

        if (m.hasCoin() != (m.getState() == READY))
            broken += "I3 ";

        if (!broken.isEmpty()) {
            violations++;

            if (firstCounterexample == null) {
                firstCounterexample =
                    "Initial gumballs: " + initial
                    + ", Sequence: " + Arrays.toString(sequence)
                    + ", Violated: " + broken.trim();
            }
        }
    }
}
