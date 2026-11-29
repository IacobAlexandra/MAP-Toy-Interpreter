package interpreter.controller;

import interpreter.exceptions.*;
import interpreter.model.PrgState;
import interpreter.model.adt.IHeap;
import interpreter.repository.IRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.*;
import java.util.stream.Collectors;

import static interpreter.controller.GarbageCollector.*;


/*
    ~Thread vs Executor~
        thread = executes the codes ( = worker)
        executor = organizes the execution of the tasks using threads ( = team manager)
 */

/*
    Scheduler = a component that decides which PrgStates execute and when they execute
        -> Our scheduler is comprised of: allStep() + oneStepForAll() + removeCompletedPrg(), which all use the executor

 */
public class Controller {
    private final IRepository repo;
    private final boolean displayFlag;
    private ExecutorService executor; // Executor = Java object, manages threads, receives tasks and runs them in parallel
                                      // ExecutorService = extends Executor with task results (Future), waiting for tasks and shutdown methods.

    public Controller(IRepository repo) {
        this(repo, true);
    }
    public Controller(IRepository repo, boolean displayFlag){
        this.repo = repo;
        this.displayFlag = displayFlag; // for displaying the execution trace
    }

    List<PrgState> removeCompletedPrg(List<PrgState> inPrgList) {
        return inPrgList.stream()
                .filter(PrgState::isNotCompleted)
                .collect(Collectors.toList()); // a mutable list
    }

    void oneStepForAllPrg(List<PrgState> prgList) throws MyException, InterruptedException {

        for (PrgState prg : prgList) repo.logPrgStateExec(prg); // log. before the step

        List<Callable<Optional<PrgState>>> callList = prgList.stream() // Callable = a task that returns a result (utils.concurrent)
                .map(p -> (Callable<Optional<PrgState>>) p::oneStep) //kinda  <PrgState, Callable<Optional<PrgState>>> (map state with its callable(task))
                .toList();

        List<PrgState> newPrgList = new ArrayList<>();

        /*
            ~ submit() vs invokeAll() ~
                submit(task) = submits one task -> returns a Future, without waiting for completion (start(), dar fara join()) (NOTE: add .get() to make it wait for completion)
                invokeAll(tasks) = submits multiple tasks -> waits for all to finish (ca join()-ul) => returns a List of Futures.
         */
        // Execute tasks
        // use a loop (for) to handle checked exception from future.get()
        for (Future<Optional<PrgState>> future : executor.invokeAll(callList)) { // for each prgState, submit all tasks(callables)

            try {
                future.get().ifPresent(newPrgList::add);  // .get() -> Get the Optional<PrgState> returned by oneStep()
                                                          // ::add -> if this step created a child state(fork), add it to the list
            }
            catch (ExecutionException e) {              // if a statement failed
                if (e.getCause() instanceof MyException me)
                    throw me;
                throw new MyException("unexpected error: " + e.getCause());
            }
        }
        prgList.addAll(newPrgList);

        for (PrgState prg : prgList) repo.logPrgStateExec(prg); // log. after the step

        repo.setPrgList(prgList);
    }

    private void display(PrgState prg){
        if (displayFlag) {
            System.out.println(prg);    //prg.toString()
        }
    }

    // GC.
    // collect root addresses from All SymTables -> safeGC on it all
    // Collector is called between 2 `rounds`
    private void collectGarbage(List<PrgState> prgList) {

        Set<Integer> roots = getAddrFromSymTable(prgList.stream()
                .flatMap(p -> p.getSymTable().toMap().values().stream())
                .toList()); // the values of ALL SymTables

        IHeap heap = prgList.getFirst().getHeap(); // heap is shared by all threads, any state works

        heap.setContent(safeGarbageCollector(roots, heap.getContent()));
    }

    // complete execution – executes until the ExeStack is empty;
    public void allStep() throws MyException, InterruptedException {
        executor = Executors.newFixedThreadPool(2);

        try {
            List<PrgState> prgList = removeCompletedPrg(repo.getPrgList());

            if (displayFlag) {
                System.out.printf(
                        "%n%-50s | %-22s | %-20s | %-12s | %-24s%n",
                        "ExeStack", "SymTable", "Out", "FileTable", "Heap");
            }

            // now we log twice, first before an execution `round`, second, after the `round` ends. for each state
            for (PrgState state : prgList) { // log, before execution
                display(state);
            }

            while (!prgList.isEmpty()) {
                collectGarbage(prgList); // Collect garbage using references from all active states

                oneStepForAllPrg(prgList); // Execute one step per active state

                for (PrgState state : repo.getPrgList()) { // log, after execution
                    display(state);
                }

                prgList = removeCompletedPrg(repo.getPrgList());  // Keep only active states for the next round
            }
        }
        finally {
            executor.shutdownNow();
        }
    }

}
