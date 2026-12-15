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
import interpreter.model.type.StringType;
import interpreter.model.value.StringValue;
import interpreter.view.Examples;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TypeCheckerTest {
    private static IDictionary<String, IType> emptyEnv() {
        return new MyDictionary<>();
    }

    private static final IExp ONE = new ValueExp(new IntValue(1));
    private static final IExp TRUE = new ValueExp(new BoolValue(true));

    @Test
    void aValueHasTheTypeOfItsValue() throws MyException {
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
    void aDeclarationAddsTheVariable() throws MyException {
        var env = new VarDeclStmt("v", new IntType()).typecheck(emptyEnv());
        assertEquals(new IntType(), env.lookup("v"));
    }

    @Test
    void aSecondDeclarationIsRejected() {
        IStmt program = new CompStmt(new VarDeclStmt("v", new IntType()), new VarDeclStmt("v", new BoolType()));
        assertThrows(TypeCheckException.class, () -> program.typecheck(emptyEnv()));
    }

    @Test
    void anAssignmentOfTheRightTypeIsAccepted() throws MyException {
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

    // if, while, fork

    @Test
    void anIfWithABooleanConditionIsAccepted() throws MyException {
        IStmt program = new CompStmt(new VarDeclStmt("c", new BoolType()),
                new IfStmt(new VarExp("c"), new PrintStmt(new VarExp("c")), new NopStmt()));
        program.typecheck(emptyEnv());
    }

    @Test
    void anIfWithANonBooleanConditionIsRejected() {
        IStmt program = new CompStmt(new VarDeclStmt("v", new IntType()),
                new IfStmt(new VarExp("v"), new NopStmt(), new NopStmt()));
        assertThrows(TypeCheckException.class, () -> program.typecheck(emptyEnv()));
    }

    @Test
    void aVariableDeclaredInABranchIsUnknownAfterTheIf() {
        IStmt program = new CompStmt(new VarDeclStmt("c", new BoolType()),
                new CompStmt(new IfStmt(new VarExp("c"),
                        new VarDeclStmt("x", new IntType()),
                        new VarDeclStmt("x", new IntType())),
                        new PrintStmt(new VarExp("x"))));
        assertThrows(TypeCheckException.class, () -> program.typecheck(emptyEnv()));
    }

    @Test
    void anErrorInABranchThatIsNeverExecutedIsFound() {
        IStmt program = new CompStmt(new VarDeclStmt("v", new IntType()),
                new IfStmt(new RelationalExp(RelOp.LT, new VarExp("v"),
                        new ValueExp(new IntValue(1))),
                        new PrintStmt(new VarExp("v")),
                        new PrintStmt(new ArithExp(ArithOp.ADD,
                                new ValueExp(new BoolValue(true)),
                                new ValueExp(new IntValue(1))))));
        assertThrows(TypeCheckException.class, () -> program.typecheck(emptyEnv()));
    }

    @Test
    void aWhileWithABooleanConditionIsAccepted() throws MyException {
        IStmt program = new CompStmt(new VarDeclStmt("v", new IntType()),
                new WhileStmt(new RelationalExp(RelOp.GT, new VarExp("v"), ONE),
                        new AssignStmt("v", new ArithExp(ArithOp.SUB, new VarExp("v"), ONE))));
        program.typecheck(emptyEnv());
    }

    @Test
    void aWhileWithANonBooleanConditionIsRejected() {
        IStmt program = new CompStmt(new VarDeclStmt("v", new IntType()),
                new WhileStmt(new VarExp("v"), new PrintStmt(new VarExp("v"))));
        assertThrows(TypeCheckException.class, () -> program.typecheck(emptyEnv()));
    }

    @Test
    void aVariableDeclaredInAWhileBodyIsUnknownAfterIt() {
        IStmt program = new CompStmt(new VarDeclStmt("c", new BoolType()),
                new CompStmt(new WhileStmt(new VarExp("c"), new VarDeclStmt("x", new IntType())),
                        new PrintStmt(new VarExp("x"))));
        assertThrows(TypeCheckException.class, () -> program.typecheck(emptyEnv()));
    }

    @Test
    void aWellTypedForkIsAccepted() throws MyException {
        IStmt program = new CompStmt(new VarDeclStmt("v", new IntType()),
                new ForkStmt(new AssignStmt("v", ONE)));
        program.typecheck(emptyEnv());
    }

    @Test
    void anErrorInAForkedStatementIsFound() {
        IStmt program = new ForkStmt(new PrintStmt(new ArithExp(ArithOp.ADD, TRUE, ONE)));
        assertThrows(TypeCheckException.class, () -> program.typecheck(emptyEnv()));
    }

    @Test
    void aVariableDeclaredInForkIsUnknownAfterIt() {
        IStmt program = new CompStmt(new VarDeclStmt("v", new IntType()),
                new CompStmt(new ForkStmt(new VarDeclStmt("w", new IntType())),
                        new PrintStmt(new VarExp("w"))));
        assertThrows(TypeCheckException.class, () -> program.typecheck(emptyEnv()));
    }

    //heap and file statements
    @Test
    void aNewOfTheRightTypeIsAccepted() throws MyException {
        IStmt program = new CompStmt(new VarDeclStmt("a", new RefType(new IntType())), new NewStmt("a", ONE));
        program.typecheck(emptyEnv());
    }

    @Test
    void newWithTheWrongTypeIsRejected() {
        IStmt program = new CompStmt(new VarDeclStmt("a", new RefType(new IntType())), new NewStmt("a", TRUE));
        assertThrows(TypeCheckException.class, () -> program.typecheck(emptyEnv()));
    }

    @Test
    void aWriteHeapOfTheRightTypeIsAccepted() throws MyException {
        IStmt program = new CompStmt(new VarDeclStmt("a", new RefType(new IntType())), new WriteHeapStmt("a", ONE));
        program.typecheck(emptyEnv());
    }

    @Test
    void aWriteHeapOfTheWrongTypeIsRejected() throws MyException {
        IStmt program = new CompStmt(new VarDeclStmt("a", new RefType(new IntType())), new WriteHeapStmt("a", TRUE));
        assertThrows(TypeCheckException.class, () -> program.typecheck(emptyEnv()));
    }

    @Test
    void wellTypedFileStatementsAreAccepted() throws MyException {
        var env = emptyEnv();
        env.put("f", new StringType());
        env.put("c", new IntType());
        IStmt program = new CompStmt(new OpenRFileStmt(new VarExp("f")),
                new CompStmt(new ReadFileStmt(new VarExp("f"), "c"),
                        new CloseRFileStmt(new VarExp("f"))));
        program.typecheck(env);
    }

    @Test
    void openRFileOfANonStringIsRejected() {
        IStmt program = new OpenRFileStmt(ONE);
        assertThrows(TypeCheckException.class, () -> program.typecheck(emptyEnv()));
    }

    @Test
    void readFileIntoANonIntVariableIsRejected() {
        var env = emptyEnv();
        env.put("c", new BoolType());
        IStmt program = new ReadFileStmt(new ValueExp(new StringValue("test.in")), "c");
        assertThrows(TypeCheckException.class, () -> program.typecheck(env));
    }

    @Test
    void readFileFromANonStringIsRejected() {
        var env = emptyEnv();
        env.put("c", new IntType());
        IStmt program = new ReadFileStmt(ONE, "c");
        assertThrows(TypeCheckException.class, () -> program.typecheck(env));
    }

    @Test
    void closeRFileOfANonStringIsRejected() {
        IStmt program = new CloseRFileStmt(ONE);
        assertThrows(TypeCheckException.class, () -> program.typecheck(emptyEnv()));
    }

    //the examples
    @Test
    void allExamplesAreWellTyped() throws MyException {
        var programs = List.of(Examples.EX1, Examples.EX2, Examples.EX3, Examples.EX4,
                Examples.ex5(), Examples.ex6(), Examples.ex7(), Examples.ex8(), Examples.ex9(),
                Examples.ex10(), Examples.ex11());
        for (IStmt program : programs)
            program.typecheck(emptyEnv());
    }

    @Test
    void allIllTypedExamplesAreRejected() {
        for (IStmt program : List.of(Examples.ex12(),Examples.ex13() ))
            assertThrows(TypeCheckException.class, () -> program.typecheck(emptyEnv()));
    }
}
