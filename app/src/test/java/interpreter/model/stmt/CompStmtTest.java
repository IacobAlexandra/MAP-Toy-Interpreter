package interpreter.model.stmt;

import interpreter.exceptions.ADTException;
import interpreter.exceptions.MyException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.PrgState;
import interpreter.model.adt.MyDictionary;
import interpreter.model.exp.ValueExp;
import interpreter.model.exp.VarExp;
import interpreter.model.type.IType;
import interpreter.model.type.IntType;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class CompStmtTest {
    @Test
    void executeCompStmtPushesOnStack() throws ADTException {
        PrintStmt first = new PrintStmt(new ValueExp(new IntValue(5)));
        PrintStmt second = new PrintStmt(new ValueExp(new IntValue(2)));
        CompStmt stmt = new CompStmt(first, second);

        PrgState state = PrgState.of(stmt);

        assertTrue(stmt.execute(state).isEmpty());

        assertEquals(first,state.getExeStack().pop());
        assertEquals(second,state.getExeStack().pop());

    }

    @Test
    void typecheckSecondStatementUsesFirstDeclaration() throws MyException {
        MyDictionary<String, IType> typeEnv = new MyDictionary<>();
        CompStmt stmt = new CompStmt(
                new VarDeclStmt("v", new IntType()),
                new AssignStmt("v", new ValueExp(new IntValue(5)))
        );

        assertEquals(new IntType(), stmt.typecheck(typeEnv).lookup("v"));
    }

    @Test
    void typecheckInvalidFirstStatementThrows() {
        MyDictionary<String, IType> typeEnv = new MyDictionary<>();
        CompStmt stmt = new CompStmt(
                new PrintStmt(new VarExp("unknown")),
                new NopStmt()
        );

        assertThrows(TypeCheckException.class, () -> stmt.typecheck(typeEnv));
    }

    @Test
    void typecheckInvalidSecondStatementThrows() {
        MyDictionary<String, IType> typeEnv = new MyDictionary<>();
        CompStmt stmt = new CompStmt(
                new VarDeclStmt("v", new IntType()),
                new AssignStmt("v", new ValueExp(new BoolValue(true)))
        );

        assertThrows(TypeCheckException.class, () -> stmt.typecheck(typeEnv));
    }
}

