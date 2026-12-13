package interpreter.model.exp;

import interpreter.model.adt.MyDictionary;
import interpreter.model.adt.MyHeap;
import interpreter.model.type.*;
import interpreter.model.value.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ValueExpTest {

    @Test
    void evalValReturnsConstant(){
        MyDictionary<String, IValue> symtable = new MyDictionary<>();
        MyHeap heap = new MyHeap();
        ValueExp exp = new ValueExp(new IntValue(5));
        assertEquals(new IntValue(5), exp.eval(symtable,heap));
    }

    @Test
    void typeCheckReturnsType(){
        MyDictionary<String, IType> typeEnv = new MyDictionary<>();

        assertEquals(new IntType(),
                new ValueExp(new IntValue(5)).typecheck(typeEnv));

        assertEquals(new BoolType(),
                new ValueExp(new BoolValue(true)).typecheck(typeEnv));

        assertEquals(new StringType(),
                new ValueExp(new StringValue("hello")).typecheck(typeEnv));

        assertEquals(new RefType(new IntType()),
                new ValueExp(new RefValue(0, new IntType())).typecheck(typeEnv));

    }
}
