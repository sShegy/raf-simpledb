package rs.raf.simpledb.projekat;

import rs.raf.simpledb.query.*;
import rs.raf.simpledb.query.aggregation.*;
import rs.raf.simpledb.query.operators.Scan;
import rs.raf.simpledb.tx.Transaction;
import java.util.*;

public class StudentQueries {

    public static void izvestajBrojIspitaPoStudentu(Transaction tx) {
        System.out.println("\n==================================================");
        System.out.println("IZVEŠTAJ 1: Broj položenih ispita po studentu");
        System.out.println("==================================================");

        Plan pStudent = new TablePlan("student", tx);
        Plan pPolaganje = new TablePlan("polaganje", tx);

        Plan pProduct = new CrossProductPlan(pStudent, pPolaganje);

        Expression lhs = new FieldNameExpression("sid");
        Expression rhs = new FieldNameExpression("polagstudid");
        Predicate joinPred = new Predicate(new Term(lhs, rhs));

        Plan pJoin = new SelectionPlan(pProduct, joinPred);

        Collection<String> groupFields = Arrays.asList("studname");

        AggregationFn countAggr = new CountFn("ocena");
        Collection<AggregationFn> aggFunctions = Arrays.asList(countAggr);

        Plan pGroupBy = new GroupByPlan(pJoin, groupFields, aggFunctions, tx);

        List<String> sortFields = Arrays.asList("countofocena");
        Plan finalPlan = new SortPlan(pGroupBy, sortFields, tx);

        Scan s = finalPlan.open();

        System.out.printf("%-25s | %s\n", "Student", "Broj Ispita");
        System.out.println("------------------------------------------");

        while (s.next()) {
            String ime = s.getString("studname");
            int broj = s.getInt("countofocena");
            System.out.printf("%-25s | %d\n", ime, broj);
        }
        s.close();
    }

    public static void izvestajMaxOcenaPoPredmetu(Transaction tx) {
        System.out.println("\n==================================================");
        System.out.println("IZVEŠTAJ 2: Maksimalna ocena po predmetu");
        System.out.println("==================================================");

        Plan pPredmet = new TablePlan("predmet", tx);
        Plan pIspit = new TablePlan("ispit", tx);
        Plan pPolaganje = new TablePlan("polaganje", tx);

        Plan p1 = new CrossProductPlan(pPredmet, pIspit);
        Plan p2 = new SelectionPlan(p1, new Predicate(new Term(
                new FieldNameExpression("pid"),
                new FieldNameExpression("predmetid"))));

        Plan p3 = new CrossProductPlan(p2, pPolaganje);
        Plan p4 = new SelectionPlan(p3, new Predicate(new Term(
                new FieldNameExpression("ispid"),
                new FieldNameExpression("ispitid"))));

        Collection<String> groupFields = Arrays.asList("prednaziv");

        AggregationFn maxAggr = new MaxFn("ocena");
        Plan pGroup = new GroupByPlan(p4, groupFields, Arrays.asList(maxAggr), tx);

        Plan finalPlan = new SortPlan(pGroup, Arrays.asList("prednaziv"), tx);

        Scan s = finalPlan.open();

        System.out.printf("%-40s | %s\n", "Predmet", "Max Ocena");
        System.out.println("----------------------------------------------------");
        while(s.next()) {
            String predmet = s.getString("prednaziv");
            int maxOcena = s.getInt("maxofocena");
            System.out.printf("%-40s | %d\n", predmet, maxOcena);
        }
        s.close();
    }

    public static void izvestajBrojStudenataPoSmeru(Transaction tx) {
        System.out.println("\n==================================================");
        System.out.println("IZVEŠTAJ 3: Broj studenata po smeru");
        System.out.println("==================================================");

        Plan pSmer = new TablePlan("smer", tx);
        Plan pStudent = new TablePlan("student", tx);

        Plan pProduct = new CrossProductPlan(pSmer, pStudent);

        Expression lhs = new FieldNameExpression("smid");
        Expression rhs = new FieldNameExpression("smerid");
        Predicate joinPred = new Predicate(new Term(lhs, rhs));

        Plan pJoin = new SelectionPlan(pProduct, joinPred);

        Collection<String> groupFields = Arrays.asList("smername");

        AggregationFn countAggr = new CountFn("sid");
        Collection<AggregationFn> aggFunctions = Arrays.asList(countAggr);

        Plan pGroupBy = new GroupByPlan(pJoin, groupFields, aggFunctions, tx);

        Plan finalPlan = new SortPlan(pGroupBy, Arrays.asList("countofsid"), tx);

        Scan s = finalPlan.open();
        System.out.printf("%-30s | %s\n", "Smer", "Broj Studenata");
        System.out.println("------------------------------------------------");
        while (s.next()) {
            String smer = s.getString("smername");
            int brStudenata = s.getInt("countofsid");
            System.out.printf("%-30s | %d\n", smer, brStudenata);
        }
        s.close();
    }

//    public static void izvestajStatistikaPredmeta(Transaction tx) {
//        System.out.println("\n==================================================");
//        System.out.println("IZVEŠTAJ 4: Statistika (Min i Prosek) po predmetu");
//        System.out.println("==================================================");
//
//        Plan pPredmet = new TablePlan("predmet", tx);
//        Plan pIspit = new TablePlan("ispit", tx);
//        Plan pPolaganje = new TablePlan("polaganje", tx);
//
//        Plan p1 = new CrossProductPlan(pPredmet, pIspit);
//        Plan p2 = new SelectionPlan(p1, new Predicate(new Term(
//                new FieldNameExpression("pid"),
//                new FieldNameExpression("predmetid"))));
//
//        Plan p3 = new CrossProductPlan(p2, pPolaganje);
//        Plan p4 = new SelectionPlan(p3, new Predicate(new Term(
//                new FieldNameExpression("ispid"),
//                new FieldNameExpression("ispitid"))));
//
//        Collection<String> groupFields = Arrays.asList("prednaziv");
//
//        AggregationFn minAggr = new MinFn("ocena");
//        AggregationFn avgAggr = new AvgFn("ocena");
//
//        Plan pGroup = new GroupByPlan(p4, groupFields, Arrays.asList(minAggr, avgAggr), tx);
//
//        Plan finalPlan = new SortPlan(pGroup, Arrays.asList("prednaziv"), tx);
//
//        Scan s = finalPlan.open();
//
//        System.out.printf("%-40s | %-10s | %s\n", "Predmet", "Min Ocena", "Prosek");
//        System.out.println("------------------------------------------------------------------");
//
//        while(s.next()) {
//            String predmet = s.getString("prednaziv");
//            int minOcena = s.getInt("minofocena");
//            int avgOcena = s.getInt("avgofocena");
//            System.out.printf("%-40s | %-10d | %d\n", predmet, minOcena, avgOcena);
//        }
//        s.close();
//    }
}