package interpreter.controller;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.adt.*;
import interpreter.model.exp.ValueExp;
import interpreter.model.stmt.*;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.value.IntValue;
import interpreter.model.value.RefValue;
import interpreter.repository.Repository;
import interpreter.view.Examples;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ControllerTest {
    @TempDir
    Path dir;

    private PrgState run(IStmt program) throws MyException,InterruptedException {
        PrgState state = PrgState.of(program);
        var repo = new Repository(state, dir.resolve("log.txt").toString());
        new Controller(repo, false).allStep();
        return state;
    }

    @Test
    void example1PrintsTwo() throws MyException, InterruptedException{
        PrgState state = run(Examples.EX1);
        assertTrue(state.getExeStack().isEmpty());
        assertEquals(new IntValue(2), state.getOut().get(0));
    }

    @Test
    void example2PrintsEighteen() throws MyException, InterruptedException {
        PrgState state = run(Examples.EX2);
        assertTrue(state.getExeStack().isEmpty());
        assertEquals(new IntValue(18), state.getOut().get(0));
    }

    @Test
    void example3PrintsTwo() throws MyException, InterruptedException {
        PrgState state = run(Examples.EX3);
        assertTrue(state.getExeStack().isEmpty());
        assertEquals(new IntValue(2), state.getOut().get(0));
    }
    @Test
    void fileExampleReadsBothNumbersAndClosesTheFile() throws Exception, InterruptedException {
        Path in = dir.resolve("test.in");
        Files.writeString(in, "15\n50\n");
        PrgState s = run(Examples.fileExample(in.toString()));
        assertEquals(new IntValue(15), s.getOut().get(0));
        assertEquals(new IntValue(50), s.getOut().get(1));
        assertTrue(s.getFileTable().toMap().isEmpty());
    }
    @Test
    void fileExampleWithEmptyFilePrintsZeros() throws Exception, InterruptedException {
        Path input = dir.resolve("empty.in");
        Files.writeString(input, "");
        PrgState state = run(Examples.fileExample(input.toString()));
        assertEquals(2, state.getOut().size());
        assertEquals(new IntValue(0), state.getOut().get(0));
        assertEquals(new IntValue(0), state.getOut().get(1));
        assertTrue(state.getFileTable().toMap().isEmpty());
    }

    @Test
    void logFileContainsTheFourSectionsInOrder() throws Exception, InterruptedException {
        run(Examples.EX1);
        String log = Files.readString(dir.resolve("log.txt"));

        int a = log.indexOf("ExeStack:");
        int b = log.indexOf("SymTable:");
        int c = log.indexOf("Out:");
        int d = log.indexOf("FileTable:");
        assertTrue(0 <= a && a < b && b < c && c < d);
    }

    @Test
    void example5PrintsFive() throws MyException, InterruptedException {
        PrgState state = run(Examples.EX5);
        assertTrue(state.getExeStack().isEmpty());
        assertEquals(new IntValue(5), state.getOut().get(0));
    }

    @Test
    void example6PrintsReferences() throws MyException, InterruptedException {
        PrgState state = run(Examples.EX6);

        assertTrue(state.getExeStack().isEmpty());
        assertEquals(2, state.getOut().size());
        assertEquals(new RefValue(1, new IntType()), state.getOut().get(0));
        assertEquals(new RefValue(2, new RefType(new IntType())),
                state.getOut().get(1));
    }

    @Test
    void example7Prints20And25() throws MyException, InterruptedException {
        PrgState state = run(Examples.EX7);

        assertTrue(state.getExeStack().isEmpty());
        assertEquals(2, state.getOut().size());
        assertEquals(new IntValue(20), state.getOut().get(0));
        assertEquals(new IntValue(25), state.getOut().get(1));
    }

    @Test
    void example8Prints20And35() throws MyException, InterruptedException {
        PrgState state = run(Examples.EX8);

        assertTrue(state.getExeStack().isEmpty());
        assertEquals(2, state.getOut().size());
        assertEquals(new IntValue(20), state.getOut().get(0));
        assertEquals(new IntValue(35), state.getOut().get(1));
    }

    @Test
    void example9Prints20() throws MyException, InterruptedException {
        PrgState state = run(Examples.EX9);

        assertTrue(state.getExeStack().isEmpty());
        assertEquals(1, state.getOut().size());
        assertEquals(new IntValue(20), state.getOut().get(0));
    }

    @Test
    void example10Prints4To0() throws MyException, InterruptedException {
        PrgState state = run(Examples.EX10);

        assertTrue(state.getExeStack().isEmpty());
        assertEquals(5, state.getOut().size());

        for (int i = 0; i < 5; i++) {
            assertEquals(new IntValue(4 - i), state.getOut().get(i));
        }
    }

    @Test
    void removeCompletedPrgKeepsOnlyActiveStates() throws MyException{
        PrgState activeState = PrgState.of(new NopStmt());
        PrgState completedState = PrgState.of(new NopStmt());

        completedState.oneStep();

        Repository repo = new Repository(activeState, dir.resolve("log.txt").toString());
        Controller controller = new Controller(repo, false);

        List<PrgState> prgList = List.of(activeState, completedState);
        List<PrgState> resultPrgList = controller.removeCompletedPrg(prgList);

        assertEquals(List.of(activeState), resultPrgList);
    }

    @Test
    /*
        main thread:
                SymTable {v -> 10, a -> (1, int)};
       child thread:
                SymTable {v -> 32, a -> (1, int)};
                Heap {1 -> 30}; Out {10, 30,32, 30}
    */
    void example11ForkSharesHeapButKeepsVariablesIndependent() throws MyException, InterruptedException {
        PrgState parent = PrgState.of(Examples.EX11);

        Repository repo = new Repository(parent, dir.resolve("log.txt").toString());
        Controller controller = new Controller(repo, false);

        controller.allStep();

        // Compare sorted output because thread execution order may vary
        List<Integer> output = parent.getOut().toList().stream()
                .map(value -> ((IntValue) value).val())
                .sorted()
                .toList();

        assertEquals(List.of(10, 30, 30, 32), output);

        // The child's assignment does not change the parent's variable
        assertEquals(new IntValue(10), parent.getSymTable().lookup("v"));

        // The child's heap update is visible to the parent
        assertEquals(new IntValue(30), parent.getHeap().get(1));

        // All states retained by the repository have completed execution
        assertTrue(repo.getPrgList().stream()
                .allMatch(state -> !state.isNotCompleted()));
    }

    // NOTE: execute in the pipeline: allStep() → oneStepForAllPrg() → PrgState.oneStep() → stmt.execute(state)

    @Test
    void collectorAlsoKeepsLocationReferencedOnlyByChild() throws MyException, InterruptedException{

        IStmt childProgram = new CompStmt(
         //ROUND 1
          new VarDeclStmt("v", new RefType(new IntType())), // NOTE: `int* v = 5` == VarDeclStmt + NewStmt!!!
          new CompStmt(
                  //ROUND 2
                  new NewStmt("v", new ValueExp(new IntValue(5))),
                  // ROUND 3         // Why ROUND3: the collector is called between every 2 rounds. If we leave only R1 and R2, the GC wouldn't be
                  new NopStmt()      // called again, the test would be inconclusive
          )
        );

        PrgState parent = PrgState.of(new ForkStmt(childProgram)); // address 0: int *v

        Repository repo = new Repository(parent, dir.resolve("log.txt").toString());
        Controller controller = new Controller(repo, false);

        controller.allStep();

        assertEquals(new IntValue(5), parent.getHeap().get(1)); // get(1) bcs first allocation is at address 1 (address 0 is null)
    }

}