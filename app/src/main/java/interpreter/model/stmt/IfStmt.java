package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.PrgState;
import interpreter.model.adt.IDictionary;
import interpreter.model.exp.IExp;
import interpreter.model.type.BoolType;
import interpreter.model.type.IType;
import interpreter.model.value.BoolValue;

import java.util.Optional;


// S5 - if Exp then Stmt1 else Stmt2
public record IfStmt(IExp cond, IStmt thenS, IStmt elseS) implements IStmt {

    @Override public Optional<PrgState> execute(PrgState state) throws MyException {

        // NOTE: in C/C++, yes, if(3) is true, if(n), where n=3 is true
        //  BUT, in Java, if(3) doesn't compile. it MUST be a boolean
        // So, we MUST to verify that it's a bool, otherwise we throw an exception
        // NOTE: instanceof does 2 things here:
        //  1. Verifies that its a bool
        //  2. extracts the value in b

        if (!(cond.eval(state.getSymTable(), state.getHeap()) instanceof BoolValue(boolean b))){
            throw new StatementException("Condition is not a boolean.");
        }

        // NOTE: we don't execute now, we just add it on the stack
        if(b){
            state.getExeStack().push(thenS);
        }
        else{
            state.getExeStack().push(elseS);
        }
        return Optional.empty();
    }
    @Override
    public String toString() {return "(if " + cond + " then " + thenS + " else " + elseS + ")";}

    // Each branch is checked in a copy of the environment
    // so that the declaration from the branch dont reach the exterior typeEnv (VarDeclStmt.typecheck() adds in typeEnv. If we have "int x" inside the if branch, it shouldn't be seen in else's branch)
    @Override
    public IDictionary<String, IType> typecheck(IDictionary<String, IType> typeEnv) throws MyException {
        if (!cond.typecheck(typeEnv).equals(new BoolType()))
            throw new TypeCheckException("the condition of " + this + " is not a boolean");

        thenS.typecheck(typeEnv.copy()); // check in copy
        elseS.typecheck(typeEnv.copy());

        return typeEnv;
    }

}
