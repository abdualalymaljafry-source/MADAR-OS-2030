package com.madar.core;

import static com.madar.core.SectionTools.Tool.*;

public final class SectionToolsSmoke {
    static int count;
    static void eq(Object a,Object b){count++;if(!a.equals(b))throw new AssertionError(a+" != "+b);}
    static void invalid(Runnable action){count++;try{action.run();}catch(IllegalArgumentException expected){return;}throw new AssertionError("bad input accepted");}
    public static void main(String[] args){
        eq(SectionTools.calculate(BUDGET_REMAINING,"١٠٠","٣٣٫٥"),"66.5");
        eq(SectionTools.calculate(BUDGET_REMAINING,"10","20"),"-10");
        eq(SectionTools.calculate(RESTOCK,"12","20"),"8");
        eq(SectionTools.calculate(RESTOCK,"20","12"),"0");
        eq(SectionTools.calculate(UNIT_PRICE,"100","3"),"33.33");
        eq(SectionTools.calculate(GOAL_PROGRESS,"3","4"),"75");
        eq(SectionTools.calculate(STUDY_SCORE,"7","10"),"70");
        eq(SectionTools.calculate(INITIATIVE_PROGRESS,"50","200"),"25");
        eq(SectionTools.calculate(READING_MINUTES,"300","150"),"2");
        eq(SectionTools.calculate(VOLUNTEER_HOURS,"2","30"),"2.5");
        eq(SectionTools.calculate(BARCODE_VALID,"4006381333931",""),"VALID");
        eq(SectionTools.calculate(BARCODE_VALID,"4006381333932",""),"INVALID");
        invalid(()->SectionTools.calculate(UNIT_PRICE,"20","0"));
        invalid(()->SectionTools.calculate(GOAL_PROGRESS,"5","4"));
        invalid(()->SectionTools.calculate(VOLUNTEER_HOURS,"2","60"));
        invalid(()->SectionTools.calculate(BUDGET_REMAINING,"-5","0"));
        invalid(()->SectionTools.drill(0));
        for(int level=1;level<=3;level++){
            var q=SectionTools.drill(level);
            eq(q.size(),48);
            for(var item:q){eq(SectionTools.checkAnswer(item,Integer.toString(item.answer)),true);eq(SectionTools.checkAnswer(item,Integer.toString(item.answer+1)),false);}
        }
        eq(SectionTools.checkAnswer(SectionTools.drill(1).get(0),"٨"),true);
        System.out.println("PASS "+count+" SectionTools checks");
    }
}
