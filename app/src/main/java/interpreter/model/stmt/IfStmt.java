package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.exp.IExp;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IValue;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.adt.IDictionary;
import interpreter.model.type.BoolType;
import interpreter.model.type.IType;

import java.util.Optional;

public record IfStmt(IExp cond, IStmt thenStmt, IStmt elseStmt) implements IStmt {

    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {
        IValue val= cond.eval(state.getSymTable(), state.getHeap());

        if(!(val instanceof BoolValue(boolean b))){
            throw new StatementException("Condition expression is not a boolean");
        }

        if(b){
            state.getExeStack().push(thenStmt);
        } else {
            state.getExeStack().push(elseStmt);
        }

        return Optional.empty();
    }

    @Override
    public IDictionary<String, IType> typecheck(IDictionary<String, IType> typeEnv) throws MyException {
        if (!cond.typecheck(typeEnv).equals(new BoolType()))
            throw new TypeCheckException("the condition of " + this + " is not a boolean");
        thenStmt.typecheck(typeEnv.copy());
        elseStmt.typecheck(typeEnv.copy());
        return typeEnv;
    }

    @Override
    public String toString(){
        return "(if (" + cond + ") then (" + thenStmt + ") else (" + elseStmt + "))";
    }
}
