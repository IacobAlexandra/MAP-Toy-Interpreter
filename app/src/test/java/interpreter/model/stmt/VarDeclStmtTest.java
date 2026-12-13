package interpreter.model.stmt;

import interpreter.exceptions.ADTException;
import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.PrgState;
import interpreter.model.adt.MyDictionary;
import interpreter.model.adt.MyList;
import interpreter.model.adt.MyStack;
import interpreter.model.type.IType;
import interpreter.model.type.IntType;
import interpreter.model.value.IValue;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class VarDeclStmtTest {
    @Test
    void executeVarDeclDeclares() throws MyException {
        VarDeclStmt stmt = new VarDeclStmt("woop", new IntType());

        PrgState state = PrgState.of(stmt);
        assertTrue(stmt.execute(state).isEmpty());

        assertEquals(new IntValue(0), state.getSymTable().lookup("woop"));
    }

    @Test
    void alreadyDeclaredVariableThrows () throws MyException{
        VarDeclStmt stmt1 = new VarDeclStmt("woop",new IntType());
        VarDeclStmt stmt2 = new VarDeclStmt("woop",new IntType());

        PrgState state = PrgState.of(stmt1);

        stmt1.execute(state);

        assertThrows(StatementException.class, () -> stmt2.execute(state));
    }

    @Test
    void typecheckAddsVariableAndType() throws MyException {
        MyDictionary<String, IType> typeEnv = new MyDictionary<>();
        VarDeclStmt stmt = new VarDeclStmt("v", new IntType());

        assertSame(typeEnv, stmt.typecheck(typeEnv));
        assertEquals(new IntType(), typeEnv.lookup("v"));
    }

    @Test
    void typecheckDuplicateDeclarationThrows() throws MyException {
        MyDictionary<String, IType> typeEnv = new MyDictionary<>();
        typeEnv.put("v", new IntType());
        VarDeclStmt stmt = new VarDeclStmt("v", new IntType());

        assertThrows(TypeCheckException.class, () -> stmt.typecheck(typeEnv));
    }
}
