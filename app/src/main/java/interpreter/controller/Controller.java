package interpreter.controller;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.repository.IRepository;
import interpreter.model.value.IValue;
import interpreter.model.value.RefValue;
import java.util.*;
import java.util.stream.Collectors;

import java.sql.Statement;
import java.util.Stack;

public class Controller {
    private final IRepository repository;
    private final boolean displayFlag;

    public Controller(IRepository repo, boolean displayFlag) {
        this.repository = repo;
        this.displayFlag = displayFlag;
    }


    public void allStep() throws MyException {
        PrgState prg = repository.getCrtPrg();
        repository.logPrgStateExec();
        if (displayFlag) {
            System.out.println(prg);
        }

        while (prg.isNotCompleted()) {
            prg.oneStep();
            repository.logPrgStateExec(); // log before garbage collection
            prg.getHeap().setContent(
                    GarbageCollector.safeGarbageCollector(
                            GarbageCollector.getAddrFromSymTable(prg.getSymTable().toMap().values()),
                            prg.getHeap().getContent()
                    )
            );
            repository.logPrgStateExec(); // log after garbage collection
            if (displayFlag) {
                System.out.println(prg);
            }
        }
    }

    private void display(PrgState state){
        if(displayFlag){
            System.out.println(state.toString());
        }
    }


}
