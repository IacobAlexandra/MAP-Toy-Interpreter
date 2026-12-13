package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.adt.MyDictionary;
import interpreter.model.exp.ValueExp;
import interpreter.model.type.BoolType;
import interpreter.model.type.IType;
import interpreter.model.type.IntType;
import interpreter.model.value.IntValue;
import interpreter.model.value.StringValue;
import org.junit.jupiter.api.Test;
import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.exp.ValueExp;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IntValue;
import interpreter.model.value.StringValue;
import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;

import static org.junit.jupiter.api.Assertions.*;

public class ReadFileStmtTest {
    @Test
    void executeReadsIntegerAndUpdatesVariable() throws MyException, IOException {
        StringValue fileName = new StringValue("test.in");
        ReadFileStmt stmt = new ReadFileStmt(new ValueExp(fileName), "v");
        PrgState state = PrgState.of(stmt);
        state.getSymTable().put("v", new IntValue(0));

        try (var reader = new BufferedReader(new StringReader(" 42 \n"))) {
            state.getFileTable().put(fileName, reader);

            assertTrue(stmt.execute(state).isEmpty());
            assertEquals(new IntValue(42), state.getSymTable().lookup("v"));
        }
    }

    @Test
    void executeConsecutiveReadsUseDifferentLines() throws MyException, IOException {
        StringValue fileName = new StringValue("test.in");
        ReadFileStmt stmt = new ReadFileStmt(new ValueExp(fileName), "v");
        PrgState state = PrgState.of(stmt);
        state.getSymTable().put("v", new IntValue(0));

        try (var reader = new BufferedReader(new StringReader("10\n20\n"))) {
            state.getFileTable().put(fileName, reader);

            stmt.execute(state);
            assertEquals(new IntValue(10), state.getSymTable().lookup("v"));

            stmt.execute(state);
            assertEquals(new IntValue(20), state.getSymTable().lookup("v"));
        }
    }

    @Test
    void executeEndOfFileSetsVariableToZero() throws MyException, IOException {
        StringValue fileName = new StringValue("test.in");
        ReadFileStmt stmt = new ReadFileStmt(new ValueExp(fileName), "v");
        PrgState state = PrgState.of(stmt);
        state.getSymTable().put("v", new IntValue(99));

        try (var reader = new BufferedReader(new StringReader(""))) {
            state.getFileTable().put(fileName, reader);

            stmt.execute(state);

            assertEquals(new IntValue(0), state.getSymTable().lookup("v"));
        }
    }

    @Test
    void executeUnopenedFileThrows() throws MyException {
        ReadFileStmt stmt = new ReadFileStmt(
                new ValueExp(new StringValue("test.in")), "v"
        );
        PrgState state = PrgState.of(stmt);
        state.getSymTable().put("v", new IntValue(0));

        assertThrows(StatementException.class, () -> stmt.execute(state));
    }

    @Test
    void executeNonStringExpressionThrows() throws MyException {
        ReadFileStmt stmt = new ReadFileStmt(
                new ValueExp(new IntValue(5)), "v"
        );
        PrgState state = PrgState.of(stmt);
        state.getSymTable().put("v", new IntValue(0));

        assertThrows(StatementException.class, () -> stmt.execute(state));
    }

    @Test
    void executeUndeclaredDestinationThrows() {
        ReadFileStmt stmt = new ReadFileStmt(
                new ValueExp(new StringValue("test.in")), "v"
        );
        PrgState state = PrgState.of(stmt);

        assertThrows(StatementException.class, () -> stmt.execute(state));
    }

    @Test
    void executeNonIntDestinationThrows() throws MyException {
        ReadFileStmt stmt = new ReadFileStmt(
                new ValueExp(new StringValue("test.in")), "v"
        );
        PrgState state = PrgState.of(stmt);
        state.getSymTable().put("v", new BoolValue(true));

        assertThrows(StatementException.class, () -> stmt.execute(state));
    }

    @Test
    void executeInvalidIntegerThrows() throws MyException, IOException {
        StringValue fileName = new StringValue("test.in");
        ReadFileStmt stmt = new ReadFileStmt(new ValueExp(fileName), "v");
        PrgState state = PrgState.of(stmt);
        state.getSymTable().put("v", new IntValue(99));

        try (var reader = new BufferedReader(new StringReader("hello\n"))) {
            state.getFileTable().put(fileName, reader);

            assertThrows(StatementException.class, () -> stmt.execute(state));

            // A failed conversion must not overwrite the destination variable.
            assertEquals(new IntValue(99), state.getSymTable().lookup("v"));
        }
    }

    @Test
    void executeReadFailureThrows() throws MyException, IOException {
        StringValue fileName = new StringValue("test.in");
        ReadFileStmt stmt = new ReadFileStmt(new ValueExp(fileName), "v");
        PrgState state = PrgState.of(stmt);
        state.getSymTable().put("v", new IntValue(0));

        var reader = new BufferedReader(new StringReader("42\n"));
        reader.close(); // Force an IOException when the statement tries to read.
        state.getFileTable().put(fileName, reader);

        assertThrows(StatementException.class, () -> stmt.execute(state));
    }
    @Test
    void typecheckStringAndIntDestinationAreAccepted() throws MyException {
        MyDictionary<String, IType> typeEnv = new MyDictionary<>();
        typeEnv.put("v", new IntType());
        ReadFileStmt stmt = new ReadFileStmt(
                new ValueExp(new StringValue("test.in")), "v"
        );

        assertSame(typeEnv, stmt.typecheck(typeEnv));
    }

    @Test
    void typecheckNonStringExpressionThrows() throws MyException {
        MyDictionary<String, IType> typeEnv = new MyDictionary<>();
        typeEnv.put("v", new IntType());
        ReadFileStmt stmt = new ReadFileStmt(new ValueExp(new IntValue(5)), "v");

        assertThrows(TypeCheckException.class, () -> stmt.typecheck(typeEnv));
    }

    @Test
    void typecheckUndeclaredDestinationThrows() {
        MyDictionary<String, IType> typeEnv = new MyDictionary<>();
        ReadFileStmt stmt = new ReadFileStmt(
                new ValueExp(new StringValue("test.in")), "v"
        );

        assertThrows(TypeCheckException.class, () -> stmt.typecheck(typeEnv));
    }

    @Test
    void typecheckNonIntDestinationThrows() throws MyException {
        MyDictionary<String, IType> typeEnv = new MyDictionary<>();
        typeEnv.put("v", new BoolType());
        ReadFileStmt stmt = new ReadFileStmt(
                new ValueExp(new StringValue("test.in")), "v"
        );

        assertThrows(TypeCheckException.class, () -> stmt.typecheck(typeEnv));
    }
}
