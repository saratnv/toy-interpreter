package interpreter;
import interpreter.controller.Controller;
import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.adt.MyDictionary;
import interpreter.model.stmt.IStmt;
import interpreter.repository.Repository;
import interpreter.view.Examples;
import interpreter.view.ExitCommand;
import interpreter.view.RunExampleCommand;
import interpreter.view.TextMenu;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        TextMenu menu = new TextMenu();
        menu.addCommand(new ExitCommand("0", "exit"));

        List<IStmt> programs = List.of(Examples.EX1, Examples.EX2, Examples.EX3, Examples.EX4,
                Examples.ex5(), Examples.ex6(), Examples.ex7(), Examples.ex8(), Examples.ex9(),
                Examples.ex10(), Examples.ex11(), Examples.ex12(), Examples.ex13());
        for(int i=0; i < programs.size(); i++){
            IStmt program = programs.get(i);
            try{
                program.typecheck(new MyDictionary<>());
            } catch (MyException e){
                System.out.println("Example " + (i+1) + " rejected by the type checker: " + e.getMessage());
                continue;
            }

            var repo = new Repository(PrgState.of(program), "log" + (i+1) + ".txt");
            menu.addCommand(new RunExampleCommand(String.valueOf(i+1), program.toString(), new Controller(repo, true)));


        }

        menu.show();
    }
}
