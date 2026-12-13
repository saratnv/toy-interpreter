package interpreter.model.exp;

import interpreter.exceptions.MyException;
import interpreter.model.adt.IDictionary;
import interpreter.model.adt.IHeap;
import interpreter.model.value.IValue;
import interpreter.model.type.IType;

public record ValueExp(IValue e) implements IExp {
    @Override
    public IValue eval(IDictionary<String, IValue> symTable, IHeap heap) throws MyException {
        return e;
    }

    @Override
    public IType typecheck(IDictionary<String, IType> typeEnv){
        return e.getType();
    }

    @Override
    public String toString() { return e.toString(); }
}