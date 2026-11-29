package interpreter.model;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.stmt.NopStmt;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class PrgStateTest {

    @Test
    void idsAreDistinct() {
        NopStmt stmt = new NopStmt();
        PrgState state1 = PrgState.of(stmt);
        PrgState state2 = PrgState.of(stmt);

        assertNotEquals(state1.getId(), state2.getId());
    }

    @Test
    void isNotCompletedReturnsTrueForNonEmptyStack() {
        NopStmt stmt = new NopStmt();
        PrgState state = PrgState.of(stmt);

        assertTrue(state.isNotCompleted());
    }

    @Test
    void isNotCompletedReturnsFalseForEmptyStack() throws MyException {
        NopStmt stmt = new NopStmt();
        PrgState state = PrgState.of(stmt);
        state.oneStep();

        assertFalse(state.isNotCompleted());
    }

    @Test
    void oneStepOnEmptyStackThrows() throws MyException{
        PrgState state = PrgState.of(new NopStmt());
        state.oneStep();

        assertThrows(StatementException.class, () -> state.oneStep());

    }

}
