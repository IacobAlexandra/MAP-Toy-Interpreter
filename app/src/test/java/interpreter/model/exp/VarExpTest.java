package interpreter.model.exp;
import interpreter.exceptions.ADTException;
import interpreter.exceptions.MyException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.adt.MyDictionary;
import interpreter.model.adt.MyHeap;
import interpreter.model.type.IType;
import interpreter.model.type.IntType;
import interpreter.model.value.IValue;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class VarExpTest {

    @Test
    void evalVarReturnsValue() throws MyException {
        MyDictionary<String, IValue> symtable = new MyDictionary<>();
        MyHeap heap  =new MyHeap();
        symtable.put("woop",new IntValue(5));
        VarExp exp = new VarExp("woop");
        assertEquals(new IntValue(5), exp.eval(symtable,heap));
    }

    @Test
    void undefinedVariableThrows() {
        MyDictionary<String, IValue> symtable = new MyDictionary<>();
        MyHeap heap = new MyHeap();
        VarExp exp = new VarExp("woop");
        assertThrows(ADTException.class, () -> exp.eval(symtable,heap));
    }

    @Test
    void typecheckReturnsVariablesType() throws MyException{
        MyDictionary<String, IType> typeEnv = new MyDictionary<>();

        VarExp var = new VarExp("woop");
        typeEnv.put("woop", new IntType()); // instead of doing VarDeclStmt

        assertEquals(new IntType(),var.typecheck(typeEnv));
    }

    @Test
    void typeCheckOnUndeclaredVariableThrows() throws MyException{
        MyDictionary<String, IType> typeEnv = new MyDictionary<>();

        VarExp exp = new VarExp("woop");
        // didn't do "VarDeclStmt"

        assertThrows(TypeCheckException.class, () -> exp.typecheck(typeEnv));
    }
}
