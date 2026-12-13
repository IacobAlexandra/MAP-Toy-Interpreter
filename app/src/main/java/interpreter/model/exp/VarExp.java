package interpreter.model.exp;

import interpreter.exceptions.MyException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.adt.IDictionary;
import interpreter.model.adt.IHeap;
import interpreter.model.type.IType;
import interpreter.model.value.IValue;

// (looks the variable up)
public record VarExp(String id) implements IExp {
    @Override
    public IValue eval(IDictionary<String, IValue> symTable, IHeap heap) throws MyException {
        return symTable.lookup(id);
    }
    @Override
    public String toString(){ return id;}

    @Override
    public IType typecheck(IDictionary<String, IType> typeEnv) throws MyException {
        if (!typeEnv.isDefined(id))
            throw new TypeCheckException("variable " + id + " is not declared");
        return typeEnv.lookup(id);
    }
    /*
    ~ How the typeEnd Dictionary looks like ~

      {v=int, b=bool}
        -> (var-type) pairs
        -> It mimics "compile-time type check" (But in practice, for our implementation, it's in runtime, before PrgStates run)
     NOTE: SymTable is also a dictionary, but it keeps (var-value) pairs {v=10, b=true}
     */
}
