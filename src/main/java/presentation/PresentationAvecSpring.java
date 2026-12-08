package presentation;

import metier.IMetier;
import org.springframework.context.support.ClassPathXmlApplicationContext;

/** Activité 1-3 : le conteneur Spring crée et relie les objets décrits dans config.xml. */
public class PresentationAvecSpring {
    public static void main(String[] args) {
        try (ClassPathXmlApplicationContext ctx = new ClassPathXmlApplicationContext("config.xml")) {
            IMetier metier = ctx.getBean("metier", IMetier.class);
            System.out.println("Résultat (Spring XML) = " + metier.calcul() + " °F");
        }
    }
}
