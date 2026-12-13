package interpreter;
import interpreter.exceptions.MyException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.adt.IDictionary;
import interpreter.model.adt.MyDictionary;
import interpreter.model.exp.ValueExp;
import interpreter.model.stmt.*;
import interpreter.model.type.IType;
import interpreter.model.type.IntType;
import interpreter.model.value.BoolValue;
import interpreter.view.Examples;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;
class TypeCheckerTest {
    private static IDictionary<String, IType> emptyEnv() { return new MyDictionary<>(); }
    @Test
    void allExamplesAreWellTyped() throws MyException {
        var programs = List.of(
                Examples.EX1, Examples.EX2, Examples.EX3,
                Examples.EX4, Examples.EX5, Examples.EX6,
                Examples.EX7, Examples.EX8, Examples.EX9,
                Examples.EX10, Examples.EX11
        );
        for (IStmt program : programs)
            program.typecheck(emptyEnv()); // must not throw
    }
    // int v; v = true;
    @Test
    void assignmentOfTheWrongTypeIsRejected() {
        IStmt program = new CompStmt(new VarDeclStmt("v", new IntType()),
                new AssignStmt("v", new ValueExp(new BoolValue(true))));
        assertThrows(TypeCheckException.class, () -> program.typecheck(emptyEnv()));
    }

    // bool c; (if c then int x else int x; print(x))
    @Test
    void ex12VariableDeclaredInBranchIsUnknownAfterIf() {
        assertThrows(TypeCheckException.class,
                () -> Examples.EX12.typecheck(new MyDictionary<>()));
    }

    // int v; (if (v < 1) then print(v) else print(true + 1))
    @Test
    void ex13ErrorInUnexecutedBranchIsRejected() {
        assertThrows(TypeCheckException.class,
                () -> Examples.EX13.typecheck(new MyDictionary<>()));
    }
}