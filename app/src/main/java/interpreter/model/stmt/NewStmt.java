package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.exp.IExp;
import interpreter.model.type.IType;
import interpreter.model.value.IValue;
import interpreter.model.value.RefValue;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.adt.IDictionary;
import interpreter.model.type.RefType;

import java.util.Optional;

public record NewStmt(String varName, IExp exp) implements IStmt {

    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {
        var symTable = state.getSymTable();
        var heap = state.getHeap();

        if (!symTable.isDefined(varName)) {
            throw new StatementException("Variable " + varName + " is not defined.");
        }

        IValue varVal = symTable.lookup(varName);
        if (!(varVal instanceof RefValue(int address, IType locationType))) {
            throw new StatementException("Variable " + varName + " is not of RefType.");
        }

        IValue evaluated = exp.eval(symTable, heap);
        if (!evaluated.getType().equals(locationType)) {
            throw new StatementException("Type mismatch: cannot allocate " + evaluated.getType() + " into Ref(" + locationType + ").");
        }

        int newAddress = heap.allocate(evaluated);
        symTable.update(varName, new RefValue(newAddress, locationType));
        return Optional.empty();
    }

    @Override
    public IDictionary<String, IType> typecheck(IDictionary<String, IType> typeEnv) throws MyException {
        if (!typeEnv.isDefined(varName)) throw new TypeCheckException("new: variable " + varName + " is not declared");
        IType typeVar = typeEnv.lookup(varName);
        IType typeExp = exp.typecheck(typeEnv);
        if (!typeVar.equals(new RefType(typeExp)))
            throw new TypeCheckException("new: the variable has type " + typeVar + ", the expression has type " + typeExp);
        return typeEnv;
    }

    @Override
    public String toString() {
        return "new(" + varName + ", " + exp + ")";
    }
}
