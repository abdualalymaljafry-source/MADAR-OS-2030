package com.madar.core;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

/** Local calculators, no network, rates, medical decisions or automatic record mutations. */
public final class SectionTools {
    private SectionTools() {}
    public enum Tool {
        BUDGET_REMAINING(Domain.Section.AMANAH,2),
        GOAL_PROGRESS(Domain.Section.NAHDA,2),
        RESTOCK(Domain.Section.IKTIFA,2),
        UNIT_PRICE(Domain.Section.IKTIFA,2),
        STUDY_SCORE(Domain.Section.MADRASA,2),
        READING_MINUTES(Domain.Section.AQL,2),
        INITIATIVE_PROGRESS(Domain.Section.WAQF,2),
        VOLUNTEER_HOURS(Domain.Section.SADAQA,2),
        BARCODE_VALID(Domain.Section.BASIRA,1);
        public final Domain.Section section;
        public final int inputs;
        Tool(Domain.Section section,int inputs){this.section=section;this.inputs=inputs;}
    }
    public static List<Tool> forSection(Domain.Section section){
        List<Tool> out=new ArrayList<>();
        for(Tool t:Tool.values())if(t.section==section)out.add(t);
        return Collections.unmodifiableList(out);
    }
    public static String calculate(Tool t,String first,String second){
        if(t==Tool.BARCODE_VALID)
            return Domain.validGtin(first.trim())?"VALID":"INVALID";
        BigDecimal a=Domain.amount(first.trim(),false),b=Domain.amount(second.trim(),false);
        BigDecimal result;
        switch(t){
            case BUDGET_REMAINING: result=a.subtract(b); break;
            case RESTOCK: result=b.subtract(a).max(BigDecimal.ZERO); break;
            case GOAL_PROGRESS: case STUDY_SCORE: case INITIATIVE_PROGRESS:
                if(a.compareTo(b)>0)throw new IllegalArgumentException("completed exceeds total");
                result=divide(a.multiply(BigDecimal.valueOf(100)),b);break;
            case UNIT_PRICE: result=divide(a,b);break;
            case READING_MINUTES: result=divide(a,b);break;
            case VOLUNTEER_HOURS:
                if(b.compareTo(BigDecimal.valueOf(60))>=0)throw new IllegalArgumentException("minutes must be below 60");
                result=a.add(divide(b,BigDecimal.valueOf(60)));break;
            default: throw new IllegalArgumentException("unknown tool");
        }
        return result.stripTrailingZeros().toPlainString();
    }
    private static BigDecimal divide(BigDecimal a,BigDecimal b){
        if(b.signum()==0)throw new IllegalArgumentException("zero divisor");
        return a.divide(b,2,RoundingMode.HALF_UP);
    }
    /** Repeatable arithmetic drills: no ambiguous or randomly invented answers. */
    public static final class Question {
        public final String prompt;
        public final int answer;
        Question(String prompt,int answer){this.prompt=prompt;this.answer=answer;}
    }
    public static List<Question> drill(int level){
        if(level<1||level>3)throw new IllegalArgumentException("level");
        List<Question> q=new ArrayList<>();
        for(int i=1;i<=12;i++){
            int a=i+level*3,b=(i*3)%9+level;
            q.add(new Question(a+" + "+b,a+b));
            q.add(new Question((a+b)+" − "+b,a));
            q.add(new Question(a+" × "+b,a*b));
            q.add(new Question((a*b)+" ÷ "+b,a));
        }
        return Collections.unmodifiableList(q);
    }
    public static boolean checkAnswer(Question question,String input){
        String value=Domain.digits(input.trim());
        if(!value.matches("[0-9]{1,6}"))return false;
        return Integer.parseInt(value)==question.answer;
    }
}
