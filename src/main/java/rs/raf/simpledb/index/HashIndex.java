package rs.raf.simpledb.index;

import rs.raf.simpledb.query.Constant;
import rs.raf.simpledb.query.operators.TableScan;
import rs.raf.simpledb.record.RID;
import rs.raf.simpledb.record.Schema;
import rs.raf.simpledb.record.TableInfo;
import rs.raf.simpledb.tx.Transaction;


public class HashIndex implements Index {
	public static int NUM_BUCKETS = 100;

	private String idxname;
	private Schema sch;
	private Transaction tx;
	private Constant searchkey = null;
	private TableScan ts = null;

	public HashIndex(String idxname, Schema sch, Transaction tx) {
		this.idxname = idxname;
		this.sch = sch;
		this.tx = tx;
	}

	@Override
	public void beforeFirst(Constant searchkey) {
		close();
		this.searchkey = searchkey;

		// Računamo u koju "korpu" (bucket) ide ovaj ključ
		int bucket = searchkey.hashCode() % NUM_BUCKETS;

		// Ime tabele za taj bucket (npr. idx_smerId55)
		String tblname = idxname + bucket;
		TableInfo ti = new TableInfo(tblname, sch);

		// Otvaramo scan samo nad tom korpom
		ts = new TableScan(ti, tx);
	}

	@Override
	public boolean next() {
		while (ts.next()) {
			if (ts.getVal("dataval").equals(searchkey))
				return true;
		}
		return false;
	}

	@Override
	public RID getDataRid() {
		int blknum = ts.getInt("block");
		int id = ts.getInt("id");
		return new RID(blknum, id);
	}

	@Override
	public void insert(Constant dataval, RID datarid) {
		beforeFirst(dataval);
		ts.insert();
		ts.setInt("block", datarid.blockNumber());
		ts.setInt("id", datarid.id());
		ts.setVal("dataval", dataval);
	}

	@Override
	public void delete(Constant dataval, RID datarid) {
		beforeFirst(dataval);
		while(next()) {
			if (getDataRid().equals(datarid)) {
				ts.delete();
				return;
			}
		}
	}

	@Override
	public void close() {
		if (ts != null)
			ts.close();
	}


	public static int searchCost(int numblocks, int rpb) {
		return numblocks / HashIndex.NUM_BUCKETS;
	}
}