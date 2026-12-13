package interpreter.model.stmt;

import interpreter.exceptions.ADTException;
import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.PrgState;
import interpreter.model.adt.IDictionary;
import interpreter.model.exp.IExp;
import interpreter.model.type.IType;
import interpreter.model.type.StringType;
import interpreter.model.value.StringValue;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.Optional;

// S10
/*

SymTable:
varf --> "test.in"
varc --> 0

FileTable:
{"test.in" -> reader}
 */
public record CloseRFileStmt(IExp exp) implements IStmt{
    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {
        if (!(exp.eval(state.getSymTable(),state.getHeap()) instanceof StringValue fileName))
            throw new StatementException("closeRFile: " + exp + " is not a string");

        var fileTable = state.getFileTable();

        try{
            BufferedReader reader = state.getFileTable().lookup(fileName);
            reader.close();
            fileTable.remove(fileName);
        }
        catch (ADTException e) {
            throw new StatementException(e.getMessage());
        }
        catch (IOException e) {
            throw new StatementException("closeRFile: cannot close " + fileName  + ": " + e.getMessage());
        }

        return Optional.empty();
    }
    @Override
    public String toString(){
        return "closeRFile(" + exp + ")"; // closeRFile(varf)
    }

    @Override
    public IDictionary<String, IType> typecheck(IDictionary<String, IType> typeEnv) throws MyException {
        if (!exp.typecheck(typeEnv).equals(new StringType()))
            throw new TypeCheckException("closeRFile: " + exp + " is not a string");

        return typeEnv;
    }
}