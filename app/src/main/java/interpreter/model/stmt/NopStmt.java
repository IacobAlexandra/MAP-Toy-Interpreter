package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.adt.IDictionary;
import interpreter.model.type.IType;

import java.util.Optional;

// Rule S6 - nop
// No operation statement, my fav
public record NopStmt() implements IStmt {
    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {
        return Optional.empty();
    }
    @Override
    public IDictionary<String, IType> typecheck(IDictionary<String, IType> typeEnv) throws MyException {
        return typeEnv;
    }
}
