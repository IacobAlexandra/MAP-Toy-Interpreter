package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.adt.MyDictionary;
import interpreter.model.adt.MyList;
import interpreter.model.adt.MyStack;
import interpreter.model.exp.ValueExp;
import interpreter.model.value.IValue;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class PrintStmtTest{

    @Test
    void printsInOut() throws MyException {
        PrintStmt stmt = new PrintStmt(new ValueExp(new IntValue(5)));

        PrgState state = PrgState.of(stmt);

        assertTrue(stmt.execute(state).isEmpty());

        assertEquals(1, state.getOut().size());
    }

}
