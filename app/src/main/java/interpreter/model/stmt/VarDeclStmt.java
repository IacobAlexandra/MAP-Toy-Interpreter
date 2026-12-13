package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.PrgState;
import interpreter.model.adt.IDictionary;
import interpreter.model.type.IType;
import interpreter.model.value.IValue;

import java.util.Optional;

// Rule S3 - Type Id
public record VarDeclStmt(String name, IType type) implements IStmt{
    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException{
        // We just declare, no assignment yet, no "actual" value
        // So we'll initialize it with de default value for its type.
        //like saying "int i; => i = 0;"

        var symTable =  state.getSymTable();

        // Check that the name isn't already in use
        if(symTable.isDefined(name)){
            throw new StatementException("Variable " + name + " already declared.");
        }

        symTable.put(name, type.defaultValue());
        return Optional.empty();
    }
    @Override
    public String toString() { return type + " " + name;}

    // the only statement that changes the environment  (typeEnv.put())
    @Override
    public IDictionary<String, IType> typecheck(IDictionary<String, IType> typeEnv) throws MyException {
        if (typeEnv.isDefined(name))
            throw new TypeCheckException("variable " + name + " is already declared");

        typeEnv.put(name, type);

        return typeEnv;
    }
}
