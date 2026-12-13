package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.PrgState;
import interpreter.model.adt.MyDictionary;
import interpreter.model.exp.ValueExp;
import interpreter.model.exp.VarExp;
import interpreter.model.type.IType;
import interpreter.model.type.IntType;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ForkStmtTest {
    @Test
    void forkCreatesAChildWithACopyOfTheSymTableAndTheSharedStructures() throws MyException {
        //parent thread
        PrgState parent = PrgState.of(new NopStmt());

        new VarDeclStmt("v", new IntType()).execute(parent); // int v;
        var body = new AssignStmt("v", new ValueExp(new IntValue(32))); // v = 32 => assignStmt's execute is in the Child Thread!!!

        PrgState child = new ForkStmt(body).execute(parent).orElseThrow();  // fork

        assertNotEquals(parent.getId(), child.getId());
        assertSame(parent.getHeap(), child.getHeap()); // shared
        assertSame(parent.getOut(), child.getOut()); // shared
        assertSame(parent.getFileTable(), child.getFileTable());
        assertNotSame(parent.getSymTable(), child.getSymTable()); // a copy

        child.oneStep(); // v = 32 in the child

        assertEquals(new IntValue(32), child.getSymTable().lookup("v"));        // !!
        assertEquals(new IntValue(0), parent.getSymTable().lookup("v"));        // !!
    }

    @Test
    void typecheckValidChildIsAccepted() throws MyException {
        MyDictionary<String, IType> typeEnv = new MyDictionary<>();
        typeEnv.put("v", new IntType());
        ForkStmt stmt = new ForkStmt(
                new AssignStmt("v", new ValueExp(new IntValue(5)))
        );

        assertSame(typeEnv, stmt.typecheck(typeEnv));
    }

    @Test
    void typecheckInvalidChildThrows() {
        MyDictionary<String, IType> typeEnv = new MyDictionary<>();
        ForkStmt stmt = new ForkStmt(
                new PrintStmt(new VarExp("unknown"))
        );

        assertThrows(TypeCheckException.class, () -> stmt.typecheck(typeEnv));
    }

    @Test
    void typecheckChildDeclarationDoesNotChangeParentEnvironment() throws MyException {
        MyDictionary<String, IType> typeEnv = new MyDictionary<>();
        ForkStmt stmt = new ForkStmt(new VarDeclStmt("x", new IntType()));

        assertSame(typeEnv, stmt.typecheck(typeEnv));
        assertFalse(typeEnv.isDefined("x"));
    }
}
