package rs.raf.simpledb.query.aggregation;

import rs.raf.simpledb.query.Constant;
import rs.raf.simpledb.query.IntConstant;
import rs.raf.simpledb.query.operators.Scan;

public class AvgFn implements AggregationFn {
    private String fldname;
    private int sum;
    private int count;

    public AvgFn(String fldname) {
        this.fldname = fldname;
    }

    public void processFirst(Scan s) {
        sum = s.getInt(fldname);
        count = 1;
    }

    public void processNext(Scan s) {
        sum += s.getInt(fldname);
        count++;
    }

    public String fieldName() {
        return "avgof" + fldname;
    }

    public Constant value() {
        return new IntConstant(sum / count);
    }
}