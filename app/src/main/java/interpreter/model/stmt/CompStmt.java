package interpreter.model.stmt;

import interpreter.model.PrgState;

import java.util.Optional;

// Rule S1 - Stmt1 ; Stmt2

//COMPOUND COMPOUND COMPOUND Statement
public record CompStmt(IStmt first, IStmt second) implements IStmt {
    @Override
    public Optional<PrgState> execute(PrgState state) {
        state.getExeStack().push(second);
        state.getExeStack().push(first);
        return Optional.empty();
    }
    @Override public String toString() { return first + "; " + second; }
}