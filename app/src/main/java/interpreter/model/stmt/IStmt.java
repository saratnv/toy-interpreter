package interpreter.model.stmt;
import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import java.util.Optional;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.adt.IDictionary;
import interpreter.model.adt.MyDictionary;
import interpreter.model.type.IType;

public interface IStmt {
    Optional<PrgState> execute(PrgState state) throws MyException;

    default IDictionary<String, IType> typecheck(IDictionary<String, IType> typeEnv) throws MyException{
        throw new TypeCheckException("typecheck is not implemented for " + this);
    }
}
