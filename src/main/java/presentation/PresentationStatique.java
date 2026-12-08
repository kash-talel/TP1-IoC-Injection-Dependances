package presentation;

import dao.DaoIMP;
import metier.MetierIMP;

/** Activité 1-1 : injection de dépendances par instanciation statique. */
public class PresentationStatique {
    public static void main(String[] args) {
        DaoIMP dao = new DaoIMP();          // new : la classe concrète est écrite en dur
        MetierIMP metier = new MetierIMP();
        metier.setDao(dao);                 // injection par setter
        System.out.println("Résultat (statique) = " + metier.calcul() + " °F");
    }
}
