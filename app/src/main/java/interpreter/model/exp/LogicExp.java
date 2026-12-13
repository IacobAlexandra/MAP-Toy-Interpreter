package interpreter.model.exp;

import interpreter.exceptions.*;
import interpreter.model.adt.IDictionary;
import interpreter.model.adt.IHeap;
import interpreter.model.type.BoolType;
import interpreter.model.type.IType;
import interpreter.model.value.*;

import java.util.Dictionary;

//  (and, or – both operands must be booleans)
public record LogicExp(LogicOp op, IExp left, IExp right) implements IExp {

    // NOTE: instanceof does 2 things here:
    //  1. Verifies if left is a bool
    //  2. extract left's value in b1
    //(use left.eval(symTable) instanceof IntValue if u only want the verification)
    @Override
    public IValue eval(IDictionary<String, IValue> symTable, IHeap heap) throws MyException{

        if (!(left.eval(symTable,heap) instanceof BoolValue(boolean b1)))
            throw new ExpressionException("first operand is not a boolean");

        if (!(right.eval(symTable,heap) instanceof BoolValue(boolean b2)))
            throw new ExpressionException("second operand is not a boolean");

        return switch (op){
            case AND -> new BoolValue( b1 && b2 );
            case OR -> new BoolValue( b1 || b2 );
        };
    }
    @Override
    public String toString() { return "(" + left + " " + op + " " + right + ")"; }

    @Override
    public IType typecheck(IDictionary<String, IType> typeEnv) throws MyException{
        IType t1 = left.typecheck(typeEnv);
        IType t2 = right.typecheck(typeEnv);

        if (!t1.equals(new BoolType()))
            throw new TypeCheckException("first operand of " + this + " is not an boolean");
        if (!t2.equals(new BoolType()))
            throw new TypeCheckException("second operand of " + this + " is not an boolean");

        return new BoolType();
    }
}
