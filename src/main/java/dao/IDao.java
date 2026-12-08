package dao;

/** Contrat de la couche d'accès aux données. */
public interface IDao {
    /** Retourne une mesure brute (ici une température en °C). */
    double getData();
}
