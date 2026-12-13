package interpreter.model.exp;

import interpreter.exceptions.MyException;
import interpreter.model.adt.IDictionary;
import interpreter.model.adt.IHeap;
import interpreter.model.value.IValue;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.type.IType;

public interface IExp {
    IValue eval(IDictionary<String, IValue> symTable, IHeap heap) throws MyException;

    default IType typecheck(IDictionary<String, IType> typeEnv) throws MyException{
        throw new TypeCheckException("typecheck is not implemented for " + this);
    }
}