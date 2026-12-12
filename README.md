<H1 style="color: #2563EB;">Déploiement de l'application avec Docker</H1>

L'application MédiLabo est composée de cinq microservices et de deux bases de données. Docker Compose permet de construire et de démarrer l'ensemble de ces services dans un environnement commun.

<H2>Prérequis</H2>

Le démarrage de l'application nécessite Git et Docker avec Docker Compose. Il n'est pas nécessaire d'installer Java, Maven, MySQL ou MongoDB.

<H2>Configuration de l'environnement</H2>

Depuis la racine du projet, créer un fichier .env à partir du fichier .env.example fourni :

```bash
cp .env.example .env
```

Les identifiants et les mots de passe doivent ensuite être personnalisés dans le fichier .env.

Les mots de passe doivent de préférence être entourés d'apostrophes simples afin d'éviter l'interprétation de certains caractères par Docker Compose.

L'utilisateur MYSQL_USER doit être différent de root. Les microservices utilisent des comptes applicatifs dédiés aux bases de données.

La variable MONGO_APP_PASSWORD_URI doit contenir la version encodée du mot de passe MONGO_APP_PASSWORD pour son utilisation dans l'URI de connexion. Par exemple, le caractère @ doit être remplacé par %40. En l'absence de caractères nécessitant un encodage, les deux valeurs sont identiques.

<H2>Démarrage de l'application</H2>

Depuis la racine du projet, exécuter la commande suivante :

```bash
docker compose up --build -d
```

L'état des conteneurs peut être vérifié avec la commande :

```bash
docker compose ps -a
```

Les cinq microservices doivent être actifs et les deux bases de données doivent présenter le statut healthy.

L'application est accessible à l'adresse http://localhost:8082. Les identifiants de connexion correspondent aux variables FRONTEND_USERNAME et FRONTEND_PASSWORD définies dans le fichier .env.

<H2>Architecture et communication entre les services</H2>

Docker Compose crée un réseau commun permettant aux conteneurs de communiquer entre eux en utilisant leurs noms de services.

| Service | Port | Exposition |
|---|---:|---|
| patient-service | 8080 | Interne |
| gateway-service | 8081 | Interne |
| frontend-service | 8082 | Locale |
| note-service | 8083 | Interne |
| assessment-service | 8084 | Interne |
| MySQL | 3306 | Interne |
| MongoDB | 27017 | Interne |

Seul le port du frontend est publié sur l'interface locale de la machine hôte. Les autres microservices et les bases de données communiquent au sein du réseau Docker.

<H2>Construction des images Docker</H2>

Chaque microservice dispose de son propre Dockerfile reposant sur une construction multi-stage. Une première image contenant Maven et Java 21 permet de compiler le projet et d'exécuter les tests. Une seconde image contenant uniquement un environnement d'exécution Java 21 permet de lancer l'application.

Cette séparation évite d'intégrer les outils de compilation dans les images finales. Les fichiers .dockerignore permettent également d'exclure les éléments inutiles du contexte de construction.

Les tests d'intégration de note-service nécessitant une instance MongoDB sont identifiés par le tag mongodb et exclus de la construction Docker. Ils restent exécutables lors d'un lancement complet des tests Maven avec une instance MongoDB disponible et une base de test dédiée.

<H2>Initialisation et persistance des données</H2>

Lors du premier démarrage avec des volumes vides, les quatre patients et les neuf notes médicales de référence sont automatiquement initialisés.

Les données sont conservées dans les volumes Docker mysql-data et mongo-data. Elles restent disponibles après l'arrêt et le redémarrage de l'application.

Les modifications apportées aux données restent locales à chaque environnement Docker et ne sont pas versionnées sur Git.

<H2>Arrêt et réinitialisation de l'application</H2>

Pour arrêter l'application tout en conservant les données :

```bash
docker compose down
```

Pour réinitialiser les bases de données :

```bash
docker compose down -v
docker compose up -d
```
<H2>Sécurité de l'environnement Docker</H2>

L'authentification repose sur Spring Security. Le frontend utilise une authentification par formulaire avec gestion de session et protection CSRF. Les microservices métier utilisent une authentification HTTP Basic. Les mots de passe utilisés par Spring Security sont encodés avec BCrypt.

La Gateway assure le routage des requêtes vers les microservices métier, qui vérifient les identifiants reçus. La création automatique de l'utilisateur par défaut de Spring Boot est désactivée dans la Gateway.

Les cinq microservices sont exécutés avec un utilisateur non-root afin de limiter leurs privilèges. Les connexions aux bases de données utilisent des comptes applicatifs dédiés et les informations sensibles sont externalisées dans des variables d'environnement.

Cette configuration est destinée à un environnement local de démonstration. Les communications HTTP ne sont pas chiffrées et le stockage des identifiants dans un fichier .env ne constitue pas une solution de gestion des secrets adaptée à un environnement de production.

<H1 style="color: #2563EB;">Hypothèses métier et limites de l'évaluation des risques</H1>
L'évaluation du risque de diabète repose sur les règles métier et les termes déclencheurs fournis dans le cahier des charges.
<H2>Hypothèses d'implémentation</H2>
Certaines situations n'étant pas explicitement définies dans les besoins fonctionnels, les choix suivants ont été retenus :
<ul> 
  <li>Les patients âgés exactement de 30 ans sont évalués selon les règles applicables aux patients de 30 ans et plus.</li>
  <li>Chaque terme déclencheur est comptabilisé une seule fois dans l'ensemble des notes médicales d'un patient, indépendamment de son nombre d'occurrences.</li>
  <li>Un patient âgé de 30 ans ou plus présentant un seul déclencheur est associé au niveau de risque None. Cette hypothèse permet de respecter le résultat attendu du patient de référence TestNone, dont la note contient le terme « Poids ».</li>
  <li>Les situations non couvertes par les règles métier ne donnent pas lieu à une estimation arbitraire. Le microservice retourne une réponse HTTP 422 indiquant que l'évaluation n'est pas définie.</li>
  <li>La recherche des déclencheurs est insensible à la casse, mais reste sensible aux accents.</li>
  <li>Les termes « Fumeur » et « Fumeuse » sont recherchés et comptabilisés séparément.</li>
</ul>
<H2>Limites de l'algorithme</H2>
L'algorithme repose sur la recherche de chaînes de caractères dans les notes médicales. Il ne réalise aucune analyse sémantique du texte. Il ne prend donc pas en compte les négations, les synonymes, les fautes d'orthographe ou le contexte médical dans lequel un terme est employé. Par exemple, la mention « Cholestérol dans la norme » est comptabilisée comme un déclencheur malgré qu’elle soit favorable. 

