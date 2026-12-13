package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.adt.MyDictionary;
import interpreter.model.type.IType;
import interpreter.model.type.IntType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class NopStmtTest {
    @Test
    void executeNopIsChill() throws MyException {
        NopStmt stmt = new NopStmt();

        PrgState state = PrgState.of(stmt);
        assertTrue(stmt.execute(state).isEmpty());
    }

    @Test
    void typecheckReturnsUnchangedEnvironment() throws MyException {
        MyDictionary<String, IType> typeEnv = new MyDictionary<>();
        typeEnv.put("v", new IntType());
        var before = typeEnv.toMap();
        NopStmt stmt = new NopStmt();

        assertSame(typeEnv, stmt.typecheck(typeEnv));
        assertEquals(before, typeEnv.toMap());
    }
}
