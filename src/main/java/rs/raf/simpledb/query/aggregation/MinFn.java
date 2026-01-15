package rs.raf.simpledb.query.aggregation;

import rs.raf.simpledb.query.Constant;
import rs.raf.simpledb.query.operators.Scan;

public class MinFn implements AggregationFn {
    private String fldname;
    private Constant val;

    public MinFn(String fldname) {
        this.fldname = fldname;
    }

    public void processFirst(Scan s) {
        val = s.getVal(fldname);
    }

    public void processNext(Scan s) {
        Constant newval = s.getVal(fldname);
        if (newval.compareTo(val) < 0)
            val = newval;
    }

    public String fieldName() {
        return "minof" + fldname;
    }

    public Constant value() {
        return val;
    }
}