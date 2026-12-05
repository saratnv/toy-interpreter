package interpreter;
import interpreter.controller.Controller;
import interpreter.model.PrgState;
import interpreter.model.stmt.IStmt;
import interpreter.repository.Repository;
import interpreter.view.Examples;
import interpreter.view.ExitCommand;
import interpreter.view.RunExampleCommand;
import interpreter.view.TextMenu;

public class Main {
    private static Controller makeController(IStmt program, String logFile){
        PrgState state = PrgState.of(program);
        Repository repo = new Repository(state, logFile);
        return new Controller(repo, true);
    }

    public static void main(String[] args) {
        TextMenu menu = new TextMenu();

        menu.addCommand(new ExitCommand("0", "exit"));

        menu.addCommand(new RunExampleCommand("1", Examples.EX1.toString(), makeController(Examples.EX1, "log1.txt")));
        menu.addCommand(new RunExampleCommand("2", Examples.EX2.toString(), makeController(Examples.EX2, "log2.txt")));
        menu.addCommand(new RunExampleCommand("3", Examples.EX3.toString(), makeController(Examples.EX3, "log3.txt")));

        menu.addCommand(new RunExampleCommand("4", Examples.EX4.toString(), makeController(Examples.EX4, "log4.txt")));
        menu.addCommand(new RunExampleCommand("5", Examples.ex5().toString(), makeController(Examples.ex5(), "log5.txt")));

        menu.addCommand(new RunExampleCommand("6", Examples.ex6().toString(), makeController(Examples.ex6(), "log6.txt")));
        menu.addCommand(new RunExampleCommand("7", Examples.ex7().toString(), makeController(Examples.ex7(), "log7.txt")));
        menu.addCommand(new RunExampleCommand("8", Examples.ex8().toString(), makeController(Examples.ex8(), "log8.txt")));
        menu.addCommand(new RunExampleCommand("9", Examples.ex9().toString(), makeController(Examples.ex9(), "log9.txt")));
        menu.addCommand(new RunExampleCommand("10", Examples.ex10().toString(), makeController(Examples.ex10(), "log10.txt")));
        menu.addCommand(new RunExampleCommand("11", Examples.ex11().toString(), makeController(Examples.ex11(), "log11.txt")));
        menu.show();
    }
}
