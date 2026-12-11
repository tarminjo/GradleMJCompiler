package rs.ac.bg.etf.pp1;

import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

import gen.rs.ac.bg.etf.pp1.ast.*;

import rs.etf.pp1.mj.runtime.Code;
import rs.etf.pp1.symboltable.Tab;
import rs.etf.pp1.symboltable.concepts.Obj;
import rs.etf.pp1.symboltable.concepts.Struct;

public class CodeGenerator extends VisitorAdaptor {

    private int mainPc = 0; // adresa pocetka main funkcije

    private Obj tmpArray;
    private Obj tmpIndex;
    private Obj tmpResult;
    private Obj tmpValue;
    private Obj mapObj;

    public int getMainPc() {
        return mainPc;
    }

    private void initializePredeclaredMethods() {
        // 'ord' and 'chr' are the same code.
        Obj ordMethod = Tab.find("ord");
        Obj chrMethod = Tab.find("chr");
        ordMethod.setAdr(Code.pc);
        chrMethod.setAdr(Code.pc);
        Code.put(Code.enter);
        Code.put(1);
        Code.put(1);
        Code.put(Code.load_n);
        Code.put(Code.exit);
        Code.put(Code.return_);
        Obj lenMethod = Tab.find("len");
        lenMethod.setAdr(Code.pc);
        Code.put(Code.enter);
        Code.put(1);
        Code.put(1);
        Code.put(Code.load_n);
        Code.put(Code.arraylength);
        Code.put(Code.exit);
        Code.put(Code.return_);
    }

    public CodeGenerator() {
        this.initializePredeclaredMethods();
    }

    /* METHOD DECALRATIONS */

    @Override
    public void visit(MethodRetAndName_Type methodRetAndName_Type) {
        // cuvamo adresu sa koje krece metoda
        methodRetAndName_Type.obj.setAdr(Code.pc);

        int locals = methodRetAndName_Type.obj.getLocalSymbols().size();

        Struct arrayStruct = new Struct(Struct.Array, Tab.noType);
        tmpArray = new Obj(Obj.Var, "$tmpArray", arrayStruct, locals, 1);
        tmpIndex = new Obj(Obj.Var, "$tmpIndex", Tab.intType, locals + 1, 1);
        tmpResult = new Obj(Obj.Var, "$tmpResult", arrayStruct, locals + 2, 1);
        tmpValue = new Obj(Obj.Var, "$tmpValue", Tab.noType, locals + 3, 1);

        Code.put(Code.enter);
        Code.put(methodRetAndName_Type.obj.getLevel()); // b1 - broj formalnih parametara
        Code.put(locals + 4); // b2 - velicina lokalnih prom. i fp parametara
    }

    @Override
    public void visit(MethodRetAndName_Void methodRetAndName_Void) {
        // cuvamo adresu sa koje krece metoda
        methodRetAndName_Void.obj.setAdr(Code.pc);
        if(methodRetAndName_Void.getI1().equalsIgnoreCase("main/resources/config"))
            this.mainPc = Code.pc;

        int locals = methodRetAndName_Void.obj.getLocalSymbols().size();

        Struct arrayStruct = new Struct(Struct.Array, Tab.noType);
        tmpArray = new Obj(Obj.Var, "$tmpArray", arrayStruct, locals, 1);
        tmpIndex = new Obj(Obj.Var, "$tmpIndex", Tab.intType, locals + 1, 1);
        tmpResult = new Obj(Obj.Var, "$tmpResult", arrayStruct, locals + 2, 1);
        tmpValue = new Obj(Obj.Var, "$tmpValue", Tab.noType, locals + 3, 1);

        Code.put(Code.enter);
        Code.put(methodRetAndName_Void.obj.getLevel()); // b1 - broj formalnih parametara
        Code.put(locals + 4); // b2 - velicina lokalnih prom. i fp parametara
    }

    @Override
    public void visit(MethodDecl methodDecl) {
        Code.put(Code.exit);
        Code.put(Code.return_);
    }

    /* STATEMENTS */

    // Designator statements
    @Override
    public void visit(DesignatorStatement_Assign designatorStatement_Assign) {
        Code.store(designatorStatement_Assign.getDesignator().obj);
    }

    @Override
    public void visit(DesignatorStatement_ActPars designatorStatement_ActPars) {
        // metoda koja se poziva sa leve strane -> iz designator statement-a
        int offset = designatorStatement_ActPars.getDesignator().obj.getAdr() - Code.pc;
        Code.put(Code.call);
        Code.put2(offset);

        // Ako se metoda pozove sa leve strane a nije void - moramo uraditi pop sa steka
        // To radimo da ne ostane djubre na steku - povratne vrednost metode
        if(designatorStatement_ActPars.getDesignator().obj.getType() != Tab.noType)
            Code.put(Code.pop);
    }

    @Override
    public void visit(Factor_Meth factor_Meth) {
        // metoda koja se poziva sa desne strane -> iz factor-a
        int offset = factor_Meth.getDesignator().obj.getAdr() - Code.pc;
        Code.put(Code.call);
        Code.put2(offset);
    }

    @Override
    public void visit(DesignatorStatement_Inc designatorStatement_Inc) {
        Code.loadConst(1);
        Code.put(Code.add);
        Code.store(designatorStatement_Inc.getDesignator().obj);
    }

    @Override
    public void visit(DesignatorStatement_Dec designatorStatement_Dec) {
        Code.loadConst(1);
        Code.put(Code.sub);
        Code.store(designatorStatement_Dec.getDesignator().obj);
    }

    // Treba spreciti stavljanje expr-a na stek prilikom prvog obilaska kod map-a
    private boolean skipMapExpr = false;

    @Override
    public void visit(Statement_Print statement_Print) {
        // ako je ovo print sa witdh arg, on je vec na steku
        // u suprotnom treba da ga stavimo na stek - 0
        if(statement_Print.getStatementPrintNumConst() instanceof Statement_PrintNumConst_Epsilon) {
            Code.loadConst(0);
        }

        // za karaktere se koristi specijalni bprint
        if(statement_Print.getExpr().struct.equals(Tab.charType)) {
            Code.put(Code.bprint);
        } else {
            Code.put(Code.print);
        }
    }

    @Override
    public void visit(Statement_PrintNumConst_Yes statement_PrintNumConst_Yes) {
        Code.loadConst(statement_PrintNumConst_Yes.getN1());
    }

    @Override
    public void visit(Statement_Return statement_Return) {
        Code.put(Code.exit);
        Code.put(Code.return_);
    }

    @Override
    public void visit(Statement_Read statement_Read) {
        if(statement_Read.getDesignator().obj.getType().equals(Tab.charType))
            Code.put(Code.bread);
        else
            Code.put(Code.read);

        Code.store(statement_Read.getDesignator().obj);
    }

    /* EXPR */

    @Override
    public void visit(NonTernaryExpr_Minus nonTernaryExpr_Minus) {
        Code.put(Code.neg);
    }

    @Override
    public void visit(ExprAddopTerms_More exprAddopTerms_More) {
        if (skipMapExpr)
            return;

        if(exprAddopTerms_More.getAddop() instanceof Addop_Plus)
            Code.put(Code.add);
        else if (exprAddopTerms_More.getAddop() instanceof Addop_Minus)
            Code.put(Code.sub);
    }

    /* FACTORS */

    @Override
    public void visit(FactorMore_Yes factorMore_Yes) {
        if (skipMapExpr)
            return;

        if(factorMore_Yes.getMulop() instanceof Mulop_Mult)
            Code.put(Code.mul);
        else if(factorMore_Yes.getMulop() instanceof Mulop_Div)
            Code.put(Code.div);
    }

    @Override
    public void visit(Factor_Var factor_Var) {
        if (skipMapExpr)
            return;

        Obj obj = factor_Var.getDesignator().obj;

        // ne treba da radim jos 1 load nad designatorName ako je u pitanju length
        // DODAO SAM DEO ZA MAP I FINDANY ZA AVGUST
        DesignatorSuffix designatorSuffix = (DesignatorSuffix) factor_Var.getDesignator().getDesignatorSuffix();
        if(designatorSuffix instanceof Designator_Epsilon) {
            return;
        }

        if(obj.getKind() != Obj.Type) {
            Code.load(obj);
        }
    }

    @Override
    public void visit(DesignatorName designatorName) {
        if(designatorName.obj.getKind() == Obj.Type) {
            return;
        }

        if(designatorName.getParent().getParent() instanceof Statement_Read) {
            Designator designator = (Designator) designatorName.getParent();
            DesignatorSuffix suffix = designator.getDesignatorSuffix();

            if(suffix instanceof Designator_Array) {
                Code.load(designatorName.obj);
            }

            return;
        }

        if(designatorName.getParent().getParent() instanceof DesignatorStatement_Assign) {
            DesignatorSuffix suffix = ((Designator)designatorName.getParent()).getDesignatorSuffix();
            if (suffix instanceof Designator_Array) {
                Code.load(designatorName.obj);
                return;
            }

            return;
        }

        if (skipMapExpr) {
            return;
        }

        Code.load(designatorName.obj);

        Designator designator = (Designator)designatorName.getParent();
        DesignatorSuffix suffix = designator.getDesignatorSuffix();
    }

    @Override
    public void visit(Factor_NumConst factor_NumConst) {
        if (skipMapExpr)
            return;

        Code.loadConst(factor_NumConst.getN1());
    }

    @Override
    public void visit(Factor_CharConst factor_CharConst) {
        if (skipMapExpr)
            return;

        Code.loadConst(factor_CharConst.getC1());
    }

    @Override
    public void visit(Factor_BoolConst factor_BoolConst) {
        if (skipMapExpr)
            return;

        Code.loadConst(factor_BoolConst.getB1());
    }

    @Override
    public void visit(Factor_New factor_New) {
        Code.put(Code.newarray);
        if(factor_New.getType().struct.equals(Tab.intType))
            Code.put(1);
        else
            Code.put(0);
    }

    /* CONDITION */
    private int returnRelOp(Relop relop) {
        if(relop instanceof Relop_Equal)
            return Code.eq;
        else if(relop instanceof Relop_Notequal)
            return Code.ne;
        else if(relop instanceof Relop_Greater)
            return Code.gt;
        else if(relop instanceof Relop_Greaterequal)
            return Code.ge;
        else if(relop instanceof Relop_Less)
            return Code.lt;
        else if(relop instanceof Relop_Lessequal)
            return Code.le;
        else
            return 0;
    }

    private Stack<Integer> skipCondFact = new Stack<>();
    private Stack<Integer> skipCondition = new Stack<>();
    private Stack<Integer> skipThen = new Stack<>();
    private Stack<Integer> skipElse = new Stack<>();

    @Override
    public void visit(CondFact_1 condFact_1) {
        Code.loadConst(0);
        Code.putFalseJump(Code.ne, 0); //netacna nit
        skipCondFact.push(Code.pc - 2);
        // tacna nit (netacna iskocila sa putFalseJump)
    }

    @Override
    public void visit(CondFact_2 condFact_2) {
        Code.putFalseJump(returnRelOp(condFact_2.getRelop()), 0); //netacna nit
        skipCondFact.push(Code.pc - 2);
        // tacna nit

    }

    @Override
    public void visit(CondTerm condTerm) {
        // tacna nit (netacna iskocila sa putFalseJump)
        // Svi AND unutar OR su bili tacni
        Code.putJump(0); // tacne idu na then granu
        skipCondition.push(Code.pc - 2);
        // ovde vracam netacne
        while(!skipCondFact.isEmpty()) {
            Code.fixup(skipCondFact.pop());
        }
        // netacni

    }

    @Override
    public void visit(Condition condition) {
        // netacni
        Code.putJump(0); // netacne na ELSE
        skipThen.push(Code.pc - 2);
        // THEN
        while(!skipCondition.isEmpty()) {
            Code.fixup(skipCondition.pop());
        }
        // tacne niti

    }

    @Override
    public void visit(Statement_IfElse_Epsilon statement_IfElse_Epsilon) {
        // tacne
        Code.fixup(skipThen.pop());
        // tacne + netacne

    }

    @Override
    public void visit(Else else_) {
        // tacne
        Code.putJump(0);
        skipElse.push(Code.pc - 2);
        Code.fixup(skipThen.pop());
        //netacne
    }

    @Override
    public void visit(Statement_IfElse_Yes statement_IfElse_Yes) {
        // netacne
        Code.fixup(skipElse.pop());
        // netacne + tacne
    }

    // BREAK i CONTINUE
    private Stack<List<Integer>> breakJump = new Stack<>();
    private Stack<List<Integer>> continueJump = new Stack<>();

    @Override
    public void visit(Statement_Break statement_Break) {
        Code.putJump(0);
        if(!breakJump.isEmpty())
            breakJump.peek().add(Code.pc - 2);
    }

    @Override
    public void visit(Statement_Continue statement_Continue) {
        Code.putJump(0);
        if (!continueJump.isEmpty())
            continueJump.peek().add(Code.pc - 2);
    }

    // FOR
    private Stack<Integer> forBegin = new Stack<>();
    private Stack<Integer> stepBegin = new Stack<>();
    private Stack<Integer> forBodyBegin = new Stack<>();
    // 1 -> condition postoji, 0 -> condition ne postoji
    private Stack<Integer> conditionExists = new Stack<>();

    @Override
    public void visit(ForNonTerm forNonTerm) {
        breakJump.push(new ArrayList<Integer>());
        continueJump.push(new ArrayList<Integer>());
    }

    @Override
    public void visit(ForDesignatorStatement_1_Yes forDesignatorStatement_1_Yes) {
        forBegin.push(Code.pc);
    }

    @Override
    public void visit(ForDesignatorStatement_1_Epsilon forDesignatorStatement_1_Epsilon) {
        forBegin.push(Code.pc);
    }

    @Override
    public void visit(ForCondition_Yes forCondition_Yes) {
        conditionExists.push(1);
        // tacni - skacu na statement
        Code.putJump(0);
        forBodyBegin.push(Code.pc - 2);
        // sada pocinje step deo
        stepBegin.push(Code.pc);
    }

    @Override
    public void visit(ForCondition_Epsilon forCondition_Epsilon) {
        conditionExists.push(0);
        // tacni - skacu na statement
        Code.putJump(0);
        forBodyBegin.push(Code.pc - 2);
        // sada pocinje step deo
        stepBegin.push(Code.pc);
    }

    @Override
    public void visit(ForDesignatorStatement_2_Yes forDesignatorStatement_2_Yes) {
        // prvo evakuisem ove koji skacu odavde - na novu iteraciju for-a
        Code.putJump(forBegin.pop());
        // zatim dovucem one koji izvrsavaju statement - for body
        Code.fixup(forBodyBegin.pop());
    }

    @Override
    public void visit(ForDesignatorStatement_2_Epsilon forDesignatorStatement_2_Epsilon) {
        // prvo evakuisem ove koji skacu odavde - na novu iteraciju for-a
        Code.putJump(forBegin.pop());
        // zatim dovucem one koji izvrsavaju statement - for body
        Code.fixup(forBodyBegin.pop());
    }

    @Override
    public void visit(Statement_For statement_For) {
        // tacne - skacu na izvrsavanje DesignatorStatement_2
        for(Integer addr: continueJump.pop())
            Code.fixup(addr);
        Code.putJump(stepBegin.pop());
        // Ako je condition prazan - ne postoji skipThen
        if(conditionExists.pop() == 1)
            Code.fixup(skipThen.pop());
        // netacne
        for(Integer addr: breakJump.pop())
            Code.fixup(addr);
        // netacne + iskocile sa break
    }
}
