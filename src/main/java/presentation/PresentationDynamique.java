package presentation;

import dao.IDao;
import metier.IMetier;

import java.io.InputStream;
import java.lang.reflect.Method;
import java.util.Scanner;

/** Activité 1-2 : instanciation dynamique à partir des noms lus dans config.txt. */
public class PresentationDynamique {
    public static void main(String[] args) throws Exception {
        InputStream in = PresentationDynamique.class.getClassLoader().getResourceAsStream("config.txt");
        if (in == null) {
            throw new IllegalStateException("config.txt introuvable dans le classpath");
        }
        try (Scanner scanner = new Scanner(in)) {
            String daoClassName = scanner.nextLine().trim();
            String metierClassName = scanner.nextLine().trim();

            Class<?> cDao = Class.forName(daoClassName);
            IDao dao = (IDao) cDao.getDeclaredConstructor().newInstance();

            Class<?> cMetier = Class.forName(metierClassName);
            IMetier metier = (IMetier) cMetier.getDeclaredConstructor().newInstance();

            // Injection : on appelle setDao(IDao) par réflexion
            Method setDao = cMetier.getMethod("setDao", IDao.class);
            setDao.invoke(metier, dao);

            System.out.println("Résultat (dynamique) = " + metier.calcul() + " °F");
        }
    }
}
