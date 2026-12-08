package presentation;

import metier.IMetier;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

/** Activité 1-4 : Spring scanne les packages et injecte grâce aux annotations. */
public class PresentationAvecAnnotation {
    public static void main(String[] args) {
        try (AnnotationConfigApplicationContext ctx = new AnnotationConfigApplicationContext("dao", "metier")) {
            IMetier metier = ctx.getBean(IMetier.class);
            System.out.println("Résultat (annotations) = " + metier.calcul() + " °F");
        }
    }
}
