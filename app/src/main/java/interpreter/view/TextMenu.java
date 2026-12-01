package interpreter.view;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Scanner;

public class TextMenu {
    private final Map<String, Command> commands = new LinkedHashMap<>();

    public void addCommand(Command c){
        commands.put(c.getKey(), c);
    }

    public void printMenu(){
        for(Command c: commands.values()){
            System.out.printf("%4s : %s%n", c.getKey(), c.getDescription());
        }
    }

    public void show(){
        Scanner scanner = new Scanner(System.in);
        while(true){
            printMenu();
            System.out.print("Input the option: ");
            String key = scanner.nextLine().strip();
            Command c =  commands.get(key);

            if(c == null){
                System.out.println("Invalid option");
                continue;
            }

            c.execute();
        }
    }
}
