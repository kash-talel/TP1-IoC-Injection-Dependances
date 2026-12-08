package dao;

import org.springframework.stereotype.Repository;

/** Implémentation de la DAO : simule la lecture d'un capteur de température. */
@Repository("dao")
public class DaoIMP implements IDao {

    public DaoIMP() {
        System.out.println("[DaoIMP] instanciation");
    }

    @Override
    public double getData() {
        System.out.println("[DaoIMP] lecture du capteur");
        return 23.5;
    }
}
