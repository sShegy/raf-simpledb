package rs.raf.simpledb.query.aggregation;

import rs.raf.simpledb.query.Constant;
import rs.raf.simpledb.query.IntConstant;
import rs.raf.simpledb.query.operators.Scan;

public class SumFn implements AggregationFn {
    private String fldname;
    private int sum;

    public SumFn(String fldname) {
        this.fldname = fldname;
    }

    public void processFirst(Scan s) {
        sum = s.getInt(fldname);
    }

    public void processNext(Scan s) {
        sum += s.getInt(fldname);
    }

    public String fieldName() {
        return "sumof" + fldname;
    }

    public Constant value() {
        return new IntConstant(sum);
    }
}