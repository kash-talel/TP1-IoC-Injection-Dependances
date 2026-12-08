package metier;

/** Contrat de la couche métier. */
public interface IMetier {
    /** Convertit la mesure fournie par la DAO de °C en °F. */
    double calcul();
}
