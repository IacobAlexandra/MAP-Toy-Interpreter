package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;

import java.util.Optional;

// All the statements of A2–A4 return Optional.empty() – they change the state they receive,
// but create no thread

// Only ForkStmt returns a program state
public interface IStmt {
    Optional<PrgState> execute(PrgState state) throws MyException;
}