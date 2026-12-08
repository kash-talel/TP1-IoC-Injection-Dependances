# TP1 : Inversion de Contrôle et Injection de Dépendances

**Matière :** Architecture MicroServices, MPSRCC1, FSS, 2026-2027
**Étudiant :** Mahdi Ghozzi

## Environnement

- JDK 17 (Eclipse Temurin 17.0.21)
- Maven 3.9.16
- Spring Framework 6.1.14 (`spring-core`, `spring-context`, `spring-beans`)

## Structure du projet

```
TP1/
├── pom.xml
└── src/main/
    ├── java/
    │   ├── dao/            IDao, DaoIMP
    │   ├── metier/         IMetier, MetierIMP
    │   └── presentation/   PresentationStatique, PresentationDynamique,
    │                       PresentationAvecSpring, PresentationAvecAnnotation
    └── resources/
        ├── config.txt      (activité 1-2)
        └── config.xml      (activité 1-3)
captures/               captures d'exécution de chaque activité
```

### Cas d'étude choisi

- `DaoIMP.getData()` simule la lecture d'un capteur de température et retourne `23.5` (°C).
- `MetierIMP.calcul()` récupère cette mesure via l'interface `IDao` et la convertit en °F : `23.5 × 9/5 + 32 = 74.3`.

Chaque classe affiche un message dans son constructeur. On voit ainsi **qui** crée les objets et **dans quel ordre**.

`MetierIMP` ne dépend que de l'interface `IDao`, jamais de `DaoIMP` :

```java
public class MetierIMP implements IMetier {
    @Autowired
    private IDao dao;                       // dépendance vers l'abstraction
    public void setDao(IDao dao) { this.dao = dao; }   // point d'injection
    public double calcul() { return dao.getData() * 9 / 5 + 32; }
}
```

## Exécution

```bash
mvn compile
mvn dependency:build-classpath -Dmdep.outputFile=cp.txt
java -cp "target/classes;$(cat cp.txt)" presentation.PresentationStatique   # idem pour les 3 autres
```

(Dans IntelliJ, il suffit de lancer la méthode `main` de chaque classe.)

Sortie obtenue (fichier [`execution.txt`](execution.txt)) :

```
### PresentationStatique
[DaoIMP] instanciation
[MetierIMP] instanciation
[DaoIMP] lecture du capteur
Résultat (statique) = 74.3 °F
### PresentationDynamique
[DaoIMP] instanciation
[MetierIMP] instanciation
[DaoIMP] lecture du capteur
Résultat (dynamique) = 74.3 °F
### PresentationAvecSpring
[DaoIMP] instanciation
[MetierIMP] instanciation
[DaoIMP] lecture du capteur
Résultat (Spring XML) = 74.3 °F
### PresentationAvecAnnotation
[DaoIMP] instanciation
[MetierIMP] instanciation
[DaoIMP] lecture du capteur
Résultat (annotations) = 74.3 °F
```

Les quatre versions donnent le même résultat. Seule change la façon dont les objets sont **créés** et **reliés**.

---

## Activité 1-1 : instanciation statique

```java
DaoIMP dao = new DaoIMP();
MetierIMP metier = new MetierIMP();
metier.setDao(dao);
```

![Exécution PresentationStatique](captures/01-activite-presentationstatique.png)

**Q9. Comment cela illustre le couplage faible ?**
`MetierIMP` ne connaît que l'interface `IDao`. On peut lui donner n'importe quelle implémentation (une DAO base de données, une DAO web service, une DAO de test qui renvoie une valeur fixe) **sans modifier une seule ligne** de `MetierIMP`. Le couplage entre les couches métier et DAO est donc faible : il passe par un contrat (l'interface), pas par une classe concrète.

**Q10. Le principe IoC est-il respecté ?**
Non, pas complètement. C'est le code applicatif (`PresentationStatique`) qui garde le contrôle : il choisit les classes concrètes avec `new`, les crée et appelle `setDao`. Pour changer d'implémentation, il faut modifier ce code et le recompiler. Le couplage fort a seulement été déplacé de la couche métier vers la couche présentation.

**Q11. Que modifier pour que la présentation ne contrôle plus la création des objets ?**
Il faut sortir les noms des classes du code, par exemple dans un fichier de configuration. Il faut aussi confier la création et l'assemblage à un composant extérieur : une « fabrique » ou un conteneur. C'est ce que font les activités suivantes : d'abord à la main avec la réflexion (1-2), puis avec le conteneur Spring (1-3, 1-4).

## Activité 1-2 : instanciation dynamique

`config.txt` :
```
dao.DaoIMP
metier.MetierIMP
```

`PresentationDynamique` lit ces deux lignes, charge les classes par `Class.forName(...)`, les instancie par `getDeclaredConstructor().newInstance()`, puis appelle `setDao` par réflexion (`getMethod("setDao", IDao.class).invoke(...)`). Le code ne manipule que les types `IDao` et `IMetier`.

![Exécution PresentationDynamique](captures/02-activite-presentationdynamique.png)

**Q7. En quoi est-ce de l'injection par instanciation dynamique ?**
Les classes concrètes ne sont connues qu'**à l'exécution**, à partir de leur nom lu dans un fichier. Le code de présentation ne contient plus aucun `new DaoIMP()` ni import de `DaoIMP`. La dépendance est ensuite injectée dans le métier par un appel réflexif au setter.

**Q8. Pourquoi est-ce plus proche de l'IoC que 1-1 ?**
Le choix de l'implémentation n'est plus fait par le code, mais par la configuration. Pour remplacer `DaoIMP` par une autre DAO, on modifie `config.txt` **sans recompiler**. Le contrôle commence donc à sortir du code applicatif.

**Q9. Avantages et limites**

| Avantages | Limites |
|---|---|
| Changement d'implémentation sans recompilation | Erreurs détectées seulement à l'exécution (`ClassNotFoundException`, cast invalide) |
| Présentation totalement indépendante des classes concrètes | Code de réflexion verbeux et fragile (nom de setter écrit en dur) |
| Principe ouvert/fermé respecté | Il faut tout coder soi-même : ordre de création, injection, cycle de vie, singleton… |
| | Le format `config.txt` (une classe par ligne) ne passe pas à l'échelle |

## Activité 1-3 : Spring avec configuration XML

Dépendances ajoutées dans le `pom.xml` : `spring-core`, `spring-context`, `spring-beans`.

`config.xml` déclare deux beans et la dépendance entre eux :
```xml
<bean id="dao" class="dao.DaoIMP"/>
<bean id="metier" class="metier.MetierIMP">
    <property name="dao" ref="dao"/>
</bean>
```

`PresentationAvecSpring` charge le contexte avec `new ClassPathXmlApplicationContext("config.xml")`, puis demande seulement `ctx.getBean("metier", IMetier.class)`.

![Exécution PresentationAvecSpring](captures/03-activite-presentationavecspring.png)

**Q6. Comparaison avec l'activité 1-2**
Le principe est identique : des noms de classes dans un fichier externe, créés par réflexion. Mais en 1-2 nous avons écrit toute la mécanique nous-mêmes. Ici, Spring la fournit : il crée les beans, résout les références (`ref="dao"`), appelle les setters et gère la portée (singleton par défaut) et le cycle de vie (fermeture du contexte). Le XML décrit aussi explicitement **les liens** entre objets, alors que `config.txt` ne listait que des classes.

**Q7. Création manuelle / par réflexion / par le conteneur Spring**

| | Qui crée l'objet ? | Quand le type est-il connu ? | Qui fait l'injection ? |
|---|---|---|---|
| Manuelle (`new`) | le code applicatif | à la compilation | le développeur (`setDao`) |
| Réflexion (`Class.forName`) | le code applicatif, à partir d'un nom | à l'exécution | le développeur, par réflexion |
| Conteneur Spring | le conteneur IoC | à l'exécution (XML ou scan) | le conteneur, automatiquement |

## Activité 1-4 : annotations

- `DaoIMP` est annotée `@Repository("dao")` (composant de la couche d'accès aux données).
- `MetierIMP` est annotée `@Service("metier")` (composant de la couche métier).
- L'attribut `dao` de `MetierIMP` est annoté `@Autowired`.

`PresentationAvecAnnotation` crée un `AnnotationConfigApplicationContext("dao", "metier")` qui **scanne** ces deux packages.

![Exécution PresentationAvecAnnotation](captures/04-activite-presentationavecannotation.png)

**Q5. Comment Spring gère l'injection avec les annotations ?**
1. Au démarrage, Spring parcourt les packages indiqués et repère les classes annotées `@Component` ou ses spécialisations (`@Repository`, `@Service`, `@Controller`).
2. Il crée un bean (singleton) pour chacune.
3. Pour chaque attribut, constructeur ou setter annoté `@Autowired`, il cherche dans le contexte **le** bean compatible avec le type demandé (`IDao` → `DaoIMP`) et l'injecte par réflexion.
4. S'il n'en trouve aucun, ou plusieurs, il lève une exception dès le démarrage. Il faut alors utiliser `@Qualifier` ou `@Primary`.

**Q6. Pourquoi est-ce plus maintenable que le XML ? En quoi est-ce une application complète de l'IoC ?**
- La configuration est **à côté du code** qu'elle décrit. Il n'y a plus de fichier XML séparé à tenir à jour, ni de noms de classes en chaînes de caractères. Un renommage dans l'IDE met tout à jour, et une faute de frappe est détectée à la compilation.
- Ajouter un nouveau composant revient à poser une annotation, sans toucher à aucun fichier central.
- L'IoC est complète : aucune classe applicative ne crée ses dépendances ni ne choisit leur implémentation. La présentation se contente de demander un `IMetier`. Spring décide de tout : création, assemblage, portée et cycle de vie. Le contrôle est entièrement inversé, du code vers le framework.

> Remarque : en Spring moderne, on préfère l'**injection par constructeur** (attribut `final`), qui rend la dépendance obligatoire et facilite les tests. L'injection par attribut est utilisée ici parce que l'énoncé demande `@Autowired`. Le setter est conservé pour les activités 1-1 à 1-3.
