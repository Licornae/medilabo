<H1>Hypothèses métier et limites de l'évaluation des risques</H1>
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
