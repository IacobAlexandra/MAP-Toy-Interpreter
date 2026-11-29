package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;

import java.util.Optional;

// Rule S6 - nop
// No operation statement, my fav
public record NopStmt() implements IStmt {
    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {
        return Optional.empty();
    }
}
