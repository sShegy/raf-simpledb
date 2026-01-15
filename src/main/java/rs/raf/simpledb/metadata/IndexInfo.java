package rs.raf.simpledb.metadata;

import static java.sql.Types.INTEGER;
import static rs.raf.simpledb.utils.Page.BLOCK_SIZE;
import rs.raf.simpledb.SimpleDBEngine;
import rs.raf.simpledb.index.Index;
import rs.raf.simpledb.index.HashIndex; // Dodat import
import rs.raf.simpledb.tx.Transaction;
import rs.raf.simpledb.record.*;

public class IndexInfo {
   private String idxname, fldname;
   private Transaction tx;
   private TableInfo ti;
   private StatInfo si;

   public IndexInfo(String idxname, String tblname, String fldname,
                    Transaction tx) {
      this.idxname = idxname;
      this.fldname = fldname;
      this.tx = tx;
      ti = SimpleDBEngine.catalogMgr().getTableInfo(tblname, tx);
      si = SimpleDBEngine.catalogMgr().getStatInfo(tblname, ti, tx);
   }

   public Index open() {
      Schema sch = schema();
      return new HashIndex(idxname, sch, tx);
   }

   public int blocksAccessed() {
      TableInfo idxti = new TableInfo("", schema());
      int rpb = BLOCK_SIZE / idxti.recordLength();
      int numblocks = si.recordsOutput() / rpb;
      return HashIndex.searchCost(numblocks, rpb);
   }

   public int recordsOutput() {
      return si.recordsOutput() / si.distinctValues(fldname);
   }

   public int distinctValues(String fname) {
      if (fldname.equals(fname))
         return 1;
      else
         return Math.min(si.distinctValues(fldname), recordsOutput());
   }

   private Schema schema() {
      Schema sch = new Schema();
      sch.addIntField("block");
      sch.addIntField("id");
      if (ti.schema().type(fldname) == INTEGER)
         sch.addIntField("dataval");
      else {
         int fldlen = ti.schema().length(fldname);
         sch.addStringField("dataval", fldlen);
      }
      return sch;
   }
}