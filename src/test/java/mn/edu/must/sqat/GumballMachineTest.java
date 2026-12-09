
package mn.edu.must.sqat;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static mn.edu.must.sqat.GumballMachine.State.*;

class GumballMachineTest {

    // Initial transitions

    @Test
    void initialIdle() {
        GumballMachine m = new GumballMachine(3);
        assertEquals(IDLE, m.getState());
        assertEquals(3, m.getGumballs());
        assertFalse(m.hasCoin());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void initialSoldOut() {
        GumballMachine m = new GumballMachine(0);
        assertEquals(SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertFalse(m.hasCoin());
        assertEquals(0, m.getDispensed());
    }

    // IDLE transitions

    @Test
    void idleInsertCoin() {
        GumballMachine m = new GumballMachine(3);
        assertTrue(m.insertCoin());
        assertEquals(READY, m.getState());
        assertEquals(3, m.getGumballs());
        assertTrue(m.hasCoin());
    }

    @Test
    void idleEjectCoin() {
        GumballMachine m = new GumballMachine(3);
        assertFalse(m.ejectCoin());
        assertEquals(IDLE, m.getState());
        assertEquals(3, m.getGumballs());
    }

    @Test
    void idleTurnCrank() {
        GumballMachine m = new GumballMachine(3);
        assertFalse(m.turnCrank());
        assertEquals(IDLE, m.getState());
        assertEquals(3, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void idleRefill() {
        GumballMachine m = new GumballMachine(3);
        assertTrue(m.refill(2));
        assertEquals(IDLE, m.getState());
        assertEquals(5, m.getGumballs());
    }

    // READY transitions

    @Test
    void readyInsertCoin() {
        GumballMachine m = new GumballMachine(3);
        m.insertCoin();

        assertFalse(m.insertCoin());
        assertEquals(READY, m.getState());
        assertEquals(3, m.getGumballs());
        assertTrue(m.hasCoin());
    }

    @Test
    void readyEjectCoin() {
        GumballMachine m = new GumballMachine(3);
        m.insertCoin();

        assertTrue(m.ejectCoin());
        assertEquals(IDLE, m.getState());
        assertEquals(3, m.getGumballs());
        assertFalse(m.hasCoin());
    }

    @Test
    void readyTurnCrankToIdle() {
        GumballMachine m = new GumballMachine(3);
        m.insertCoin();

        assertTrue(m.turnCrank());
        assertEquals(IDLE, m.getState());
        assertEquals(2, m.getGumballs());
        assertEquals(1, m.getDispensed());
    }

    @Test
    void readyTurnCrankToSoldOut() {
        GumballMachine m = new GumballMachine(1);
        m.insertCoin();

        assertTrue(m.turnCrank());
        assertEquals(SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertEquals(1, m.getDispensed());
    }

    @Test
    void readyRefill() {
        GumballMachine m = new GumballMachine(3);
        m.insertCoin();

        assertTrue(m.refill(2));
        assertEquals(READY, m.getState());
        assertEquals(5, m.getGumballs());
        assertTrue(m.hasCoin());
    }

    // SOLD_OUT transitions

    @Test
    void soldOutInsertCoin() {
        GumballMachine m = new GumballMachine(0);
        assertFalse(m.insertCoin());
        assertEquals(SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
    }

    @Test
    void soldOutEjectCoin() {
        GumballMachine m = new GumballMachine(0);
        assertFalse(m.ejectCoin());
        assertEquals(SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
    }

    @Test
    void soldOutTurnCrank() {
        GumballMachine m = new GumballMachine(0);
        assertFalse(m.turnCrank());
        assertEquals(SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void soldOutRefill() {
        GumballMachine m = new GumballMachine(0);
        assertTrue(m.refill(2));
        assertEquals(IDLE, m.getState());
        assertEquals(2, m.getGumballs());
    }

    // Invalid refill

    @Test
    void invalidRefill() {
        GumballMachine m = new GumballMachine(3);

        assertFalse(m.refill(0));
        assertFalse(m.refill(-1));
        assertEquals(IDLE, m.getState());
        assertEquals(3, m.getGumballs());
        assertEquals(0, m.getDispensed());
        assertFalse(m.hasCoin());
    }
    @Test
    void regressionLastGumballClearsCoin() {
        GumballMachine m = new GumballMachine(1);

        assertTrue(m.insertCoin());
        assertTrue(m.turnCrank());

        assertEquals(SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertEquals(1, m.getDispensed());

        assertFalse(m.hasCoin(),
                "Coin must be cleared after dispensing the last gumball");
    }
}
