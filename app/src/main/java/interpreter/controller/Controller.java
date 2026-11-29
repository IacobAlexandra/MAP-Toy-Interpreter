package interpreter.controller;

import interpreter.exceptions.*;
import interpreter.model.PrgState;
import interpreter.repository.IRepository;

import static interpreter.controller.GarbageCollector.*;

public class Controller {
    private final IRepository repo;
    private final boolean displayFlag;

    // Constructor overloading, defaults displayFlag to true when omitted
    public Controller(IRepository repo) {
        this(repo, true);
    }

    public Controller(IRepository repo, boolean displayFlag){
        this.repo = repo;
        this.displayFlag = displayFlag; // for displaying the execution trace
    }

    private void display(PrgState prg){
        if (displayFlag) {
            System.out.println(prg);    //prg.toString()
        }
    }
    // complete execution – executes until the ExeStack is empty;
    public void allStep() throws MyException {
        PrgState state = repo.getPrgList().getFirst(); // temporary workaround, till we implement the Scheduler
        repo.logPrgStateExec(state);

        if (displayFlag)
            System.out.printf(
                    "%n%-50s | %-22s | %-20s | %-12s | %-24s%n",
                    "ExeStack", "SymTable", "Out", "FileTable", "Heap");

        display(state);

        while (!state.getExeStack().isEmpty()) { // do oneStep() till ExeStack is empty
            state.oneStep();
            repo.logPrgStateExec(state);
            state.getHeap().setContent(safeGarbageCollector(
                    getAddrFromSymTable(state.getSymTable().toMap().values()),
                    state.getHeap().getContent()));
            repo.logPrgStateExec(state);
            display(state);
        }
    }

}
