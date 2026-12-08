package metier;

import dao.IDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Implémentation métier. Elle ne dépend que de l'interface IDao :
 * l'implémentation concrète lui est injectée de l'extérieur (couplage faible).
 */
@Service("metier")
public class MetierIMP implements IMetier {

    /** Injection par attribut (activité 1-4). */
    @Autowired
    private IDao dao;

    public MetierIMP() {
        System.out.println("[MetierIMP] instanciation");
    }

    /** Injection par setter : utilisée en 1-1, 1-2 et 1-3 (property dans config.xml). */
    public void setDao(IDao dao) {
        this.dao = dao;
    }

    @Override
    public double calcul() {
        double celsius = dao.getData();
        return celsius * 9 / 5 + 32;
    }
}
