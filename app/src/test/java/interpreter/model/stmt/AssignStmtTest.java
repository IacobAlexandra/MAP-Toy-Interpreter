package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.PrgState;
import interpreter.model.adt.MyDictionary;
import interpreter.model.exp.ValueExp;
import interpreter.model.type.BoolType;
import interpreter.model.type.IType;
import interpreter.model.type.IntType;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class AssignStmtTest {
    @Test
    void executeAssignAssigns() throws MyException {
        VarDeclStmt declStmt = new VarDeclStmt("woop",new IntType());
        ValueExp exp = new ValueExp(new IntValue(5));
        AssignStmt assignStmt = new AssignStmt("woop",exp);

        PrgState state = PrgState.of(declStmt);

        assertTrue(declStmt.execute(state).isEmpty());
        assertTrue(assignStmt.execute(state).isEmpty());

        assertEquals(new IntValue(5),state.getSymTable().lookup("woop"));
    }

    @Test
    void undeclaredVariableAssignThrows(){
        ValueExp exp = new ValueExp(new IntValue(5));
        AssignStmt assignStmt = new AssignStmt("woop",exp);

        PrgState state = PrgState.of(assignStmt);

        assertThrows(StatementException.class, () -> assignStmt.execute(state));
    }

    @Test
    void typesNotMatchAssignThrows() throws MyException{
        VarDeclStmt declStmt = new VarDeclStmt("woop",new BoolType());
        ValueExp exp = new ValueExp(new IntValue(5));
        AssignStmt assignStmt = new AssignStmt("woop",exp);

        PrgState state = PrgState.of(assignStmt);

        declStmt.execute(state);
        assertThrows(StatementException.class, () -> assignStmt.execute(state));
    }

    @Test
    void typecheckMatchingTypesAreAccepted() throws MyException {
        MyDictionary<String, IType> typeEnv = new MyDictionary<>();
        typeEnv.put("v", new IntType());
        AssignStmt stmt = new AssignStmt("v", new ValueExp(new IntValue(5)));

        assertSame(typeEnv, stmt.typecheck(typeEnv));
        assertEquals(new IntType(), typeEnv.lookup("v"));
    }

    @Test
    void typecheckUndeclaredVariableThrows() {
        MyDictionary<String, IType> typeEnv = new MyDictionary<>();
        AssignStmt stmt = new AssignStmt("v", new ValueExp(new IntValue(5)));

        assertThrows(TypeCheckException.class, () -> stmt.typecheck(typeEnv));
    }

    @Test
    void typecheckWrongExpressionTypeThrows() throws MyException {
        MyDictionary<String, IType> typeEnv = new MyDictionary<>();
        typeEnv.put("v", new IntType());
        AssignStmt stmt = new AssignStmt("v", new ValueExp(new BoolValue(true)));

        assertThrows(TypeCheckException.class, () -> stmt.typecheck(typeEnv));
    }
}
