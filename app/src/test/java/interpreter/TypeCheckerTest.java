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
import interpreter.model.stmt.*;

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

    @Test
    void aDeclarationAddsTheVariable() throws MyException{
        var env = new VarDeclStmt("v", new IntType()).typecheck(emptyEnv());
        assertEquals(new IntType(), env.lookup("v"));
    }

    @Test
    void aSecondDeclarationIsRejected(){
        IStmt program = new CompStmt(new VarDeclStmt("v", new IntType()), new VarDeclStmt("v", new BoolType()));
        assertThrows(TypeCheckException.class, () -> program.typecheck(emptyEnv()));
    }

    @Test
    void anAssignmentOfTheRightTypeIsAccepted() throws MyException{
        IStmt program = new CompStmt(new VarDeclStmt("v", new IntType()), new AssignStmt("v", ONE));
        var env = program.typecheck(emptyEnv());
        assertEquals(new IntType(), env.lookup("v"));
    }

    @Test
    void assignmentOfTheWrongTypeIsRejected() {
        IStmt program = new CompStmt(new VarDeclStmt("v", new IntType()),
                new AssignStmt("v", new ValueExp(new BoolValue(true))));
        assertThrows(TypeCheckException.class, () -> program.typecheck(emptyEnv()));
    }

    @Test
    void anAssignmentToAnUndeclaredVariableIsRejected() {
        IStmt program = new AssignStmt("x", ONE);
        assertThrows(TypeCheckException.class, () -> program.typecheck(emptyEnv()));
    }

    @Test
    void printAndNopKeepTheEnvironment() throws MyException {
        var env = emptyEnv();
        env.put("v", new IntType());
        IStmt program = new CompStmt(new PrintStmt(new VarExp("v")), new NopStmt());
        assertSame(env, program.typecheck(env));
    }


    @Test
    void printOfAnIllTypedExpressionIsRejected() {
        IStmt program = new PrintStmt(new ArithExp(ArithOp.ADD, TRUE, ONE));
        assertThrows(TypeCheckException.class, () -> program.typecheck(emptyEnv()));
    }

}
