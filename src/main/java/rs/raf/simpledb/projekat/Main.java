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

            // 1. Broj ispita po studentu
            StudentQueries.izvestajBrojIspitaPoStudentu(tx);

            // 2. Maksimalna ocena po predmetu
            StudentQueries.izvestajMaxOcenaPoPredmetu(tx);

            // 3. Broj studenata po smeru
            StudentQueries.izvestajBrojStudenataPoSmeru(tx);

            tx.commit();

        } catch (Exception e) {
            e.printStackTrace();
            tx.rollback();
        }
    }
}