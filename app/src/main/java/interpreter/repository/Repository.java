package interpreter.repository;

import interpreter.exceptions.*;
import interpreter.model.PrgState;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

public class Repository implements IRepository {
    private List<PrgState> prgList = new ArrayList<>();
    private final String logFilePath;

    public Repository(PrgState mainPrg, String logFilePath) {
        prgList.add(mainPrg);
        this.logFilePath = logFilePath;
    }
    @Override
    public List<PrgState> getPrgList() {    // public is necesasry cus we implement a method from the interface
        return new ArrayList<>(prgList); // return a copy of the list
    }

    @Override
    public void setPrgList(List<PrgState> newPrgList){
        this.prgList = new ArrayList<>(newPrgList);
    }

    @Override
    public void logPrgStateExec(PrgState state) throws MyException {

        try (var logFile = new PrintWriter(new BufferedWriter(new FileWriter(logFilePath, true)))) { // append
            logFile.println(state.toLogString());
        }
        catch (IOException e) {
            throw new RepositoryException("cannot write the log file " + logFilePath + ": " + e.getMessage());
        }
    }

}
