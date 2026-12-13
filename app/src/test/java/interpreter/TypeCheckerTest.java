package interpreter;

import interpreter.exceptions.MyException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.adt.IDictionary;
import interpreter.model.adt.MyDictionary;
import interpreter.model.exp.*;
import interpreter.model.type.BoolType;
import interpreter.model.type.IType;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TypeCheckerTest {
    private static IDictionary<String, IType> emptyEnv() { return new MyDictionary<>(); }

    private static final IExp ONE = new ValueExp(new IntValue(1));
    private static final IExp TRUE = new ValueExp(new BoolValue(true));

    @Test
    void aValueHasTheTypeOfItsValue() throws MyException{
        assertEquals(new IntType(), ONE.typecheck(emptyEnv()));
        assertEquals(new BoolType(), TRUE.typecheck(emptyEnv()));
    }

    @Test
    void aVariableHasItsDeclaredType() throws MyException {
        var env = emptyEnv();
        env.put("v", new RefType(new IntType()));
        assertEquals(new RefType(new IntType()), new VarExp("v").typecheck(env));
    }

    @Test
    void anUndeclaredVariableIsRejected() {
        assertThrows(TypeCheckException.class, () -> new VarExp("x").typecheck(emptyEnv()));
    }

    @Test
    void arithmeticOfTwoIntegersIsAnInteger() throws MyException {
        assertEquals(new IntType(), new ArithExp(ArithOp.ADD, ONE, ONE).typecheck(emptyEnv()));
    }

    @Test
    void arithmeticWithABooleanOperandIsRejected() {
        IExp exp = new ArithExp(ArithOp.ADD, TRUE, ONE);
        assertThrows(TypeCheckException.class, () -> exp.typecheck(emptyEnv()));
    }

    @Test
    void logicOfTwoBooleansIsABoolean() throws MyException {
        assertEquals(new BoolType(), new LogicExp(LogicOp.AND, TRUE, TRUE).typecheck(emptyEnv()));
    }

    @Test
    void logicWithAnIntegerOperandIsRejected() {
        IExp exp = new LogicExp(LogicOp.OR, TRUE, ONE);
        assertThrows(TypeCheckException.class, () -> exp.typecheck(emptyEnv()));
    }

    @Test
    void aComparisonOfTwoIntegersIsABoolean() throws MyException {
        assertEquals(new BoolType(), new RelationalExp(RelOp.LT, ONE, ONE).typecheck(emptyEnv()));
    }

    @Test
    void aComparisonWithABooleanOperandIsRejected() {
        IExp exp = new RelationalExp(RelOp.LT, ONE, TRUE);
        assertThrows(TypeCheckException.class, () -> exp.typecheck(emptyEnv()));
    }

    @Test
    void readHeapGivesTheTypeInsideTheReference() throws MyException {
        var env = emptyEnv();
        env.put("a", new RefType(new RefType(new IntType())));
        assertEquals(new RefType(new IntType()), new ReadHeapExp(new VarExp("a")).typecheck(env));
    }

    @Test
    void readHeapOfANonReferenceIsRejected() {
        var env = emptyEnv();
        env.put("v", new IntType());
        IExp exp = new ReadHeapExp(new VarExp("v"));
        assertThrows(TypeCheckException.class, () -> exp.typecheck(env));
    }

}
