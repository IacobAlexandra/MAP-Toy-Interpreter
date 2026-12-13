package interpreter.model.stmt;

import interpreter.exceptions.*;
import interpreter.model.PrgState;
import interpreter.model.adt.IDictionary;
import interpreter.model.exp.*;
import interpreter.model.type.IType;
import interpreter.model.value.*;

import java.util.Optional;

// Rule S2 - Id = Exp
public record AssignStmt(String id, IExp exp) implements IStmt { // S2
    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {
        var symTable = state.getSymTable();
        var heap = state.getHeap();
        if (!symTable.isDefined(id))
            throw new StatementException("variable " + id + " was not declared");
        IValue val = exp.eval(symTable, heap);
        if (!val.getType().equals(symTable.lookup(id).getType()))
            throw new StatementException("declared type of variable " + id
                    + " and type of the assigned expression do not match");
        symTable.update(id, val);
        return Optional.empty();
    }

    @Override
    public String toString() {
        return id + " = " + exp;
    }

    @Override
    public IDictionary<String, IType> typecheck(IDictionary<String, IType> typeEnv) throws MyException {
        if (!typeEnv.isDefined(id))
            throw new TypeCheckException("variable " + id + " is not declared");

        // Check typeVar (v's type) == ValuExp (OR Whateva) (new AssignStmt("v", new ValueExp(new IntValue(3))) )
        IType typeVar = typeEnv.lookup(id);
        IType typeExp = exp.typecheck(typeEnv);

        if (!typeVar.equals(typeExp))
            throw new TypeCheckException("assignment " + this + ": the variable has type "
                    + typeVar + ", the expression has type " + typeExp);

        return typeEnv;
    }
}
