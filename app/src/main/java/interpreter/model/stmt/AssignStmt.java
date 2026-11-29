package interpreter.model.stmt;

import interpreter.exceptions.*;
import interpreter.model.PrgState;
import interpreter.model.exp.*;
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
        IValue val = exp.eval(symTable,heap);
        if (!val.getType().equals(symTable.lookup(id).getType()))
            throw new StatementException("declared type of variable " + id
                    + " and type of the assigned expression do not match");
        symTable.update(id, val);
        return Optional.empty();
    }
    @Override public String toString() { return id + " = " + exp; }
}
