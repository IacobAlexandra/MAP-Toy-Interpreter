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
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

public class OpenRFileStmtTest {
    @TempDir
    Path dir;

    @Test
    void executeOpensFileAndAddsReader() throws MyException, IOException {
        Path file = dir.resolve("input.txt");
        Files.writeString(file, "42\n");

        StringValue fileName = new StringValue(file.toString());
        OpenRFileStmt stmt = new OpenRFileStmt(new ValueExp(fileName));
        PrgState state = PrgState.of(stmt);

        assertTrue(stmt.execute(state).isEmpty());
        assertTrue(state.getFileTable().isDefined(fileName));

        // Close the reader after the test to release the file.
        try (var reader = state.getFileTable().lookup(fileName)) {
            assertEquals("42", reader.readLine());
        }
    }

    @Test
    void executeAlreadyOpenFileThrows() throws MyException, IOException {
        Path file = dir.resolve("input.txt");
        Files.writeString(file, "42\n");

        StringValue fileName = new StringValue(file.toString());
        OpenRFileStmt stmt = new OpenRFileStmt(new ValueExp(fileName));
        PrgState state = PrgState.of(stmt);

        stmt.execute(state);

        try (var reader = state.getFileTable().lookup(fileName)) {
            assertThrows(StatementException.class, () -> stmt.execute(state));

            // The rejected second open must not replace or close the original reader.
            assertSame(reader, state.getFileTable().lookup(fileName));
            assertEquals("42", reader.readLine());
        }
    }

    @Test
    void executeNonStringExpressionThrows() {
        OpenRFileStmt stmt = new OpenRFileStmt(
                new ValueExp(new IntValue(5))
        );
        PrgState state = PrgState.of(stmt);

        assertThrows(StatementException.class, () -> stmt.execute(state));
        assertTrue(state.getFileTable().toMap().isEmpty());
    }

    @Test
    void executeMissingFileThrows() {
        Path missingFile = dir.resolve("missing.txt");
        OpenRFileStmt stmt = new OpenRFileStmt(
                new ValueExp(new StringValue(missingFile.toString()))
        );
        PrgState state = PrgState.of(stmt);

        assertThrows(StatementException.class, () -> stmt.execute(state));
        assertTrue(state.getFileTable().toMap().isEmpty());
    }

    @Test
    void typecheckStringExpressionIsAccepted() throws MyException {
        MyDictionary<String, IType> typeEnv = new MyDictionary<>();
        OpenRFileStmt stmt = new OpenRFileStmt(
                new ValueExp(new StringValue("test.in"))
        );

        assertSame(typeEnv, stmt.typecheck(typeEnv));
    }

    @Test
    void typecheckNonStringExpressionThrows() {
        MyDictionary<String, IType> typeEnv = new MyDictionary<>();
        OpenRFileStmt stmt = new OpenRFileStmt(new ValueExp(new IntValue(5)));

        assertThrows(TypeCheckException.class, () -> stmt.typecheck(typeEnv));
    }
}
