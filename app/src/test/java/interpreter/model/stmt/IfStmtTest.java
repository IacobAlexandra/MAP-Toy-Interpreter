package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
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

public class IfStmtTest {

    @Test
    void ifCondPushesWhatItShouldPush() throws MyException {
        ValueExp exp = new ValueExp(new BoolValue(true));
        ValueExp p1 = new ValueExp(new IntValue(5));
        ValueExp p2 = new ValueExp(new IntValue(1));

        PrintStmt pStmt1 = new PrintStmt(p1);
        PrintStmt pStmt2 = new PrintStmt(p2);

        IfStmt stmt = new IfStmt(exp,pStmt1,pStmt2);

        PrgState state = PrgState.of(stmt);
        assertTrue(stmt.execute(state).isEmpty());

        assertEquals(pStmt1, state.getExeStack().pop());
    }

    @Test
    void condNonBooleanThrows(){
        ValueExp exp = new ValueExp(new IntValue(0));
        ValueExp p1 = new ValueExp(new IntValue(5));
        ValueExp p2 = new ValueExp(new IntValue(1));

        PrintStmt pStmt1 = new PrintStmt(p1);
        PrintStmt pStmt2 = new PrintStmt(p2);

        IfStmt stmt = new IfStmt(exp,pStmt1,pStmt2);

        PrgState state = PrgState.of(stmt);
        assertThrows(StatementException.class, () -> stmt.execute(state));
    }
    @Test
    void typecheckBooleanConditionAndValidBranchesAreAccepted() throws MyException {
        MyDictionary<String, IType> typeEnv = new MyDictionary<>();
        IfStmt stmt = new IfStmt(
                new ValueExp(new BoolValue(true)),
                new PrintStmt(new ValueExp(new IntValue(5))),
                new NopStmt()
        );

        assertSame(typeEnv, stmt.typecheck(typeEnv));
    }

    @Test
    void typecheckNonBooleanConditionThrows() {
        MyDictionary<String, IType> typeEnv = new MyDictionary<>();
        IfStmt stmt = new IfStmt(
                new ValueExp(new IntValue(5)),
                new NopStmt(),
                new NopStmt()
        );

        assertThrows(TypeCheckException.class, () -> stmt.typecheck(typeEnv));
    }

    @Test
    void typecheckInvalidThenBranchThrows() {
        MyDictionary<String, IType> typeEnv = new MyDictionary<>();
        IfStmt stmt = new IfStmt(
                new ValueExp(new BoolValue(true)),
                new PrintStmt(new VarExp("unknown")),
                new NopStmt()
        );

        assertThrows(TypeCheckException.class, () -> stmt.typecheck(typeEnv));
    }

    @Test
    void typecheckInvalidElseBranchThrowsEvenWhenConditionIsTrue() {
        MyDictionary<String, IType> typeEnv = new MyDictionary<>();
        IfStmt stmt = new IfStmt(
                new ValueExp(new BoolValue(true)),
                new NopStmt(),
                new PrintStmt(new VarExp("unknown"))
        );

        assertThrows(TypeCheckException.class, () -> stmt.typecheck(typeEnv));
    }

    @Test
    void typecheckBranchesUseSeparateCopies() throws MyException {
        MyDictionary<String, IType> typeEnv = new MyDictionary<>();
        IfStmt stmt = new IfStmt(
                new ValueExp(new BoolValue(true)),
                new VarDeclStmt("x", new IntType()),
                new VarDeclStmt("x", new IntType())
        );

        // Both branches can declare x without affecting each other or the outer environment.
        assertSame(typeEnv, stmt.typecheck(typeEnv));
        assertFalse(typeEnv.isDefined("x"));
    }

    @Test
    void typecheckThenDeclarationIsUnknownInElse() {
        MyDictionary<String, IType> typeEnv = new MyDictionary<>();
        IfStmt stmt = new IfStmt(
                new ValueExp(new BoolValue(true)),
                new VarDeclStmt("x", new IntType()),
                new PrintStmt(new VarExp("x"))
        );

        assertThrows(TypeCheckException.class, () -> stmt.typecheck(typeEnv));
    }
}
