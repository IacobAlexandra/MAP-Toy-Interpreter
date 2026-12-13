package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.adt.MyDictionary;
import interpreter.model.exp.ValueExp;
import interpreter.model.type.IType;
import interpreter.model.value.IntValue;
import interpreter.model.value.StringValue;
import org.junit.jupiter.api.Test;
import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.exp.ValueExp;
import interpreter.model.value.IntValue;
import interpreter.model.value.StringValue;
import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class CloseRFileStmtTest {

    @Test
    void executeClosesReaderAndRemovesFile() throws MyException, IOException {
        StringValue fileName = new StringValue("test.in");
        CloseRFileStmt stmt = new CloseRFileStmt(new ValueExp(fileName));
        PrgState state = PrgState.of(stmt);

        try (var reader = new BufferedReader(new StringReader("42\n"))) {
            state.getFileTable().put(fileName, reader);

            assertTrue(stmt.execute(state).isEmpty());

            assertFalse(state.getFileTable().isDefined(fileName));

            // Reading from a closed reader must fail.
            assertThrows(IOException.class, () -> reader.readLine());
        }
    }

    @Test
    void executeUnopenedFileThrows() {
        CloseRFileStmt stmt = new CloseRFileStmt(
                new ValueExp(new StringValue("test.in"))
        );
        PrgState state = PrgState.of(stmt);

        assertThrows(StatementException.class, () -> stmt.execute(state));
    }

    @Test
    void executeNonStringExpressionThrows() {
        CloseRFileStmt stmt = new CloseRFileStmt(
                new ValueExp(new IntValue(5))
        );
        PrgState state = PrgState.of(stmt);

        assertThrows(StatementException.class, () -> stmt.execute(state));
    }

    @Test
    void executeCloseFailureThrows() throws MyException, IOException {
        StringValue fileName = new StringValue("test.in");
        CloseRFileStmt stmt = new CloseRFileStmt(new ValueExp(fileName));
        PrgState state = PrgState.of(stmt);

        // Simulate an I/O failure during close.
        var reader = new BufferedReader(new StringReader("42\n")) {
            @Override
            public void close() throws IOException {
                super.close();
                throw new IOException("Simulated close failure");
            }
        };
        state.getFileTable().put(fileName, reader);

        assertThrows(StatementException.class, () -> stmt.execute(state));

        // The entry is not removed when closing fails.
        assertTrue(state.getFileTable().isDefined(fileName));
    }

    @Test
    void typecheckStringExpressionIsAccepted() throws MyException {
        MyDictionary<String, IType> typeEnv = new MyDictionary<>();
        CloseRFileStmt stmt = new CloseRFileStmt(
                new ValueExp(new StringValue("test.in"))
        );

        assertSame(typeEnv, stmt.typecheck(typeEnv));
    }

    @Test
    void typecheckNonStringExpressionThrows() {
        MyDictionary<String, IType> typeEnv = new MyDictionary<>();
        CloseRFileStmt stmt = new CloseRFileStmt(new ValueExp(new IntValue(5)));

        assertThrows(TypeCheckException.class, () -> stmt.typecheck(typeEnv));
    }
}
