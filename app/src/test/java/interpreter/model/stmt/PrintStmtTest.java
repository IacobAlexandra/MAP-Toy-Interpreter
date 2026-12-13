package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.PrgState;
import interpreter.model.adt.MyDictionary;
import interpreter.model.adt.MyList;
import interpreter.model.adt.MyStack;
import interpreter.model.exp.ArithExp;
import interpreter.model.exp.ArithOp;
import interpreter.model.exp.ValueExp;
import interpreter.model.type.IType;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IValue;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class PrintStmtTest{

    @Test
    void printsInOut() throws MyException {
        PrintStmt stmt = new PrintStmt(new ValueExp(new IntValue(5)));

        PrgState state = PrgState.of(stmt);

        assertTrue(stmt.execute(state).isEmpty());

        assertEquals(1, state.getOut().size());
    }

    @Test
    void typecheckValidExpressionIsAccepted() throws MyException {
        MyDictionary<String, IType> typeEnv = new MyDictionary<>();
        PrintStmt stmt = new PrintStmt(new ValueExp(new IntValue(5)));

        assertSame(typeEnv, stmt.typecheck(typeEnv));
    }

    @Test
    void typecheckInvalidExpressionThrows() {
        MyDictionary<String, IType> typeEnv = new MyDictionary<>();
        ArithExp exp = new ArithExp(
                ArithOp.ADD,
                new ValueExp(new BoolValue(true)),
                new ValueExp(new IntValue(5))
        );
        PrintStmt stmt = new PrintStmt(exp);

        assertThrows(TypeCheckException.class, () -> stmt.typecheck(typeEnv));
    }
}
