package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.adt.IDictionary;
import interpreter.model.type.IType;

import java.util.Dictionary;
import java.util.Optional;

// All the statements of A2–A4 return Optional.empty() – they change the state they receive,
// but they don't create a thread

// Only ForkStmt returns a program state
public interface IStmt {
    Optional<PrgState> execute(PrgState state) throws MyException;
    // Dictionary<String, IType> typecheck(IDictionary<String, IType> typeEnv) throws MyException;

}