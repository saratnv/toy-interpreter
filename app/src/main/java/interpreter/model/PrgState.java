package interpreter.model;
import interpreter.model.adt.*;
import interpreter.model.stmt.IStmt;
import interpreter.model.value.IValue;
import interpreter.model.value.StringValue;
import java.io.BufferedReader;
import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import java.util.Optional;
import java.util.TreeMap;

public class PrgState {
    private IStack<IStmt> exeStack;
    private IDictionary<String, IValue> symTable;
    private IList<IValue> out;
    private IDictionary<StringValue, BufferedReader> fileTable;
    private final IStmt originalProgram;
    private final IHeap heap;
    private final int id;
    private static int nextId = 1;

    private static synchronized int newId(){ return nextId++; }

    public PrgState(IStack<IStmt> exeStack, IDictionary<String, IValue> symTable, IList<IValue> out,IDictionary<StringValue, BufferedReader> fileTable,IHeap heap, IStmt program){
        this.exeStack = exeStack;//instruction pointer queue, holds statements
        this.symTable = symTable;//variable memory, var names+their values
        this.out = out; //output stream
        this.fileTable = fileTable;
        this.originalProgram = program;
        this.heap = heap;
        this.id = newId();
        if (program != null) {
            this.exeStack.push(program);
        }
    }

    public static PrgState of(IStmt program) {
        return new PrgState(new MyStack<>(), new MyDictionary<>(), new MyList<>(),
                new MyDictionary<>(),new MyHeap(), program);
    }

    public IStack<IStmt> getExeStack(){ return exeStack; }
    public void setExeStack(IStack<IStmt> exeStack){this.exeStack = exeStack; }

    public IDictionary<String, IValue> getSymTable() { return symTable; }
    public void setSymTable(IDictionary<String, IValue> symTable) { this.symTable = symTable; }

    public IList<IValue> getOut() { return out; }
    public void setOut(IList<IValue> out) { this.out = out; }

    public IStmt getOriginalProgram() { return originalProgram; }

    public IDictionary<StringValue, BufferedReader> getFileTable() {
        return fileTable;
    }

    public IHeap getHeap() {
        return heap;
    }

    public void setFileTable(IDictionary<StringValue, BufferedReader> fileTable) {
        this.fileTable = fileTable;
    }

    public int getId() { return id; }

    public boolean isNotCompleted(){ return !exeStack.isEmpty(); }

    public Optional<PrgState> oneStep() throws MyException {
        if (exeStack.isEmpty())
            throw new StatementException("program state stack is empty");
        IStmt crtStmt = exeStack.pop();
        return crtStmt.execute(this);
    }

    @Override
    public String toString(){
        return "Id: " + id + "\n" +
                "ExeStack: " + exeStack.toString() + "\n" +
                "SymTable: " + symTable.toString() + "\n" +
                "Out: " + out.toString() + "\n" +
                "FileTable: " + fileTable.toString() + "\n" +
                "Heap: " + heap.toString() + "\n";
    }

    public String toLogString() {
        var sb = new StringBuilder();

        sb.append("Id: ").append(id).append("\n");

        sb.append("ExeStack:\n");
        exeStack.toList().forEach(s -> sb.append(s).append('\n'));

        sb.append("SymTable:\n");
        symTable.toMap().forEach((k, v) -> sb.append(k).append(" --> ").append(v).append('\n'));

        sb.append("Out:\n");
        out.toList().forEach(v -> sb.append(v).append('\n'));

        sb.append("FileTable:\n");
        fileTable.toMap().keySet().forEach(f -> sb.append(f.val()).append('\n'));

        sb.append("Heap:\n");
        new java.util.TreeMap<>(heap.getContent()).forEach((k, v) ->
                sb.append(k).append(" --> ").append(v).append('\n')
        );

        return sb.toString();
    }
}
