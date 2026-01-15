package rs.raf.simpledb.projekat;

import rs.raf.simpledb.InitKolokvijumDB;
import rs.raf.simpledb.SimpleDBEngine;
import rs.raf.simpledb.tx.Transaction;

public class Main {

    public static void main(String[] args) {
        String dbName = "studenti_projekat_db";

        boolean isNew = SimpleDBEngine.init(dbName);

        if (isNew) {
            System.out.println("Kreiram novu bazu podataka i uvozim CSV podatke...");
            InitKolokvijumDB.createDBTables();
            InitKolokvijumDB.genericInsertDBData();
        } else {
            System.out.println("Baza već postoji. Učitavam postojeće podatke.");
        }

        Transaction tx = new Transaction();

        try {
            StudentQueries.izvestajBrojIspitaPoStudentu(tx);

            StudentQueries.izvestajMaxOcenaPoPredmetu(tx);

            StudentQueries.izvestajBrojStudenataPoSmeru(tx);

           // StudentQueries.izvestajStatistikaPredmeta(tx);

            tx.commit();

        } catch (Exception e) {
            e.printStackTrace();
            tx.rollback();
        }
    }
}