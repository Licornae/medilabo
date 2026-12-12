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

<H1 style="color: #2563EB;">Green Code et recommandations d'amélioration</H1>

<H2>Objectifs et enjeux du Green Code</H2>

Le Green Code est une démarche de sobriété numérique cherchant à réduire l'impact environnemental des logiciels. Son objectif est de limiter les ressources nécessaires à leur fonctionnement, notamment la consommation de mémoire, l'utilisation du processeur, le stockage et les échanges de données.

La réduction de l'empreinte environnementale du numérique constitue également un enjeu de politique publique en France. Dans le cadre de la loi REEN (Réduction de l'empreinte environnementale du numérique), l'Arcep et l'Arcom, en collaboration avec l'ADEME, ont élaboré une nouvelle version du Référentiel général d'écoconception de services numériques (RGESN), publiée en 2024. Celui-ci propose des bonnes pratiques visant à réduire les ressources informatiques et énergétiques utilisées ainsi qu'à limiter l'obsolescence des équipements.

<H2>Identification des consommations de ressources inutiles</H2>

L'identification des consommations de ressources inutiles peut être réalisée à l'aide de différents outils, selon la partie de l'application étudiée.

L'outil EcoIndex, permet d'évaluer la performance environnementale d'une page web à partir de trois critères : le poids des données transférées, le nombre d'éléments du DOM et le nombre de requêtes HTTP. Il pourrait être utilisé pour analyser les différentes pages du frontend de MédiLabo.

Concernant les microservices Java, les outils de profilage Java Flight Recorder (JFR) et JDK Mission Control (JMC) permettent d'analyser les allocations d'objets, l'utilisation de la mémoire, les méthodes les plus sollicitées et l'activité du Garbage Collector (mécanisme de la JVM chargé de libérer automatiquement la mémoire occupée par les objets qui ne sont plus accessibles par l'application).

Dans un environnement conteneurisé, la commande docker stats permet également d'observer la consommation de mémoire et de processeur de chaque conteneur.

<H2>Recommandations d'amélioration du projet</H2>

<H3>Optimisation de l'algorithme d'évaluation des risques</H3>

Dans la classe RiskAssessmentService, les termes déclencheurs sont convertis en minuscules lors de chaque évaluation. Ces termes étant pour l'instant constants, leur normalisation pourrait être réalisée une seule fois lors de l'initialisation de la classe.
Cette optimisation permettrait de limiter les traitements répétitifs et les allocations temporaires de chaînes de caractères, sans modifier les règles métier.

<H3>Pagination des données</H3>

La pagination consiste à diviser un ensemble de données en plusieurs pages afin de ne récupérer et afficher qu'un nombre limité de résultats à la fois.
Actuellement, la récupération de l'ensemble des patients peut entraîner une consommation croissante de mémoire lorsque le volume de données augmente. La mise en place d'une pagination au niveau de la base de données, du microservice patient-service et du frontend permettrait de limiter le nombre de patients chargés simultanément, de réduire le volume de données échangées entre les microservices et d'alléger l'affichage côté utilisateur.

<H3>Optimisation des requêtes MongoDB</H3>

Un index est une structure de données permettant à une base de données de retrouver plus efficacement les informations recherchées sans avoir à parcourir l'ensemble des documents.
Dans MédiLabo, les notes médicales sont recherchées à partir de l'identifiant du patient (patientId). Actuellement, aucun index n'est déclaré sur ce champ dans la classe Note. La création d'un index sur le champ patientId permettrait à MongoDB de retrouver plus efficacement les notes associées à un patient, sans avoir à parcourir l'ensemble de la collection. Cette optimisation permettrait de réduire les traitements nécessaires à l'exécution des requêtes lorsque le volume de données augmente. Les index occupent toutefois un espace de stockage supplémentaire.

<H3>Optimisation des ressources Docker</H3>

L'architecture repose sur cinq microservices Java exécutés dans des conteneurs distincts. Chaque microservice dispose de sa propre JVM et mobilise des ressources pour son fonctionnement. L'analyse de la consommation réelle des conteneurs permettrait d'ajuster les ressources allouées à chaque service en fonction de ses besoins, sans compromettre la disponibilité de l'application.
Les environnements de développement et de test pourraient également être arrêtés lorsqu'ils ne sont pas utilisés.

<H3>Maintien d'une interface utilisateur légère</H3>

Le frontend doit rester centré sur les fonctionnalités nécessaires à la gestion des patients, à la consultation des notes médicales et à l'affichage des risques.
Il est recommandé de limiter les ressources graphiques, les dépendances inutiles et les traitements exécutés côté navigateur afin de préserver la compatibilité avec des équipements moins puissants.

<H2>Bonnes pratiques déjà présentes dans le projet</H2>

Le projet respecte le périmètre fonctionnel défini dans le cahier des charges, pour éviter l'ajout de fonctionnalités non demandées.

Les Dockerfiles utilisent une construction multi-stage permettant de séparer les outils de compilation de l'environnement d'exécution. Les fichiers .dockerignore limitent les éléments transmis lors de la construction des images.

L'algorithme d'évaluation des risques interrompt la recherche d'un terme déclencheur dès sa première occurrence, pour ne pas poursuivre inutilement cette recherche dans les autres notes.

<H2>Sources et références</H2>

<H3>Green Code et écoconception numérique</H3>

<ul>
  <li>OpenClassrooms — <a href="https://openclassrooms.com/fr/courses/6227476-appliquez-les-principes-du-green-it-dans-votre-entreprise/6699634-reduisez-l-empreinte-ecologique-de-votre-site-web">Appliquez les principes du Green IT dans votre entreprise — Réduisez l'empreinte écologique de votre site web</a>.</li>
  <li>Institut du Numérique Responsable, Olivier Le Goaër (2020) — <a href="https://institutnr.org/green-code-ecrivez-du-code-vert">Green code : écrivez du code vert !</a>.</li>
  <li>Arcep, Arcom et ADEME (2024) — <a href="https://ecoresponsable.numerique.gouv.fr/publications/referentiel-general-ecoconception/">Référentiel général d'écoconception de services numériques (RGESN)</a>.</li>
</ul>

<H3>Analyse et mesure de la consommation des ressources</H3>

<ul>
  <li>EcoIndex — <a href="https://www.ecoindex.fr/comment-ca-marche/">Comment ça marche ?</a></li>
  <li>Oracle — <a href="https://docs.oracle.com/en/java/javase/21/troubleshoot/troubleshoot-performance-issues-using-jfr.html">Troubleshoot Performance Issues Using Flight Recorder (Java 21)</a>.</li>
  <li>Oracle — <a href="https://docs.oracle.com/en/java/javase/21/troubleshoot/diagnostic-tools.html">Diagnostic Tools (Java 21)</a>.</li>
  <li>Oracle — <a href="https://docs.oracle.com/en/java/java-components/jdk-mission-control/">JDK Mission Control</a>.</li>
  <li>IBM — <a href="https://www.ibm.com/fr-fr/think/topics/garbage-collection-java">Qu'est-ce que le Garbage Collection en Java ?</a></li>
  <li>Docker — <a href="https://docs.docker.com/reference/cli/docker/container/stats/">Docker container stats</a>.</li>
</ul>

<H3>Optimisation du code Java</H3>

<ul>
  <li>Rocheteau J., Gaillard V. et Belhaj L. (2014) — <a href="https://doi.org/10.5220/0004808302350246">How Green Are Java Best Coding Practices?</a>, SMARTGREENS 2014, pages 235-246.</li>
</ul>

<H3>Pagination des données</H3>

<ul>
  <li>Microsoft Learn — <a href="https://learn.microsoft.com/fr-fr/ef/core/querying/pagination">Pagination des données</a>.</li>
  <li>Spring Data JPA — <a href="https://docs.spring.io/spring-data/jpa/reference/repositories/query-methods-details.html">Defining Query Methods — Paging, Iterating Large Results, Sorting &amp; Limiting</a>.</li>
  <li>Baeldung — <a href="https://www.baeldung.com/spring-data-jpa-pagination-sorting">Pagination and Sorting using Spring Data JPA</a>.</li>
</ul>

<H3>Optimisation des requêtes MongoDB</H3>

<ul>
  <li>MongoDB — <a href="https://www.mongodb.com/docs/manual/indexes/">Indexes</a>.</li>
</ul>

<H3>Optimisation et bonnes pratiques Docker</H3>

<ul>
  <li>Docker — <a href="https://docs.docker.com/engine/containers/resource_constraints/">Resource constraints</a>.</li>
  <li>Docker — <a href="https://docs.docker.com/build/building/best-practices/">Building best practices</a>.</li>
</ul>
