# uTaste – Rapport Final du Projet

**SEG2505 – Introduction au génie logiciel**
Université d’Ottawa – Automne 2025
Groupe 4 – Livrable 4

---

##  A propos du Groupe 4
- **Membres :**
  - Mathias Chabi – 300459116  
  - Imanie Karmen SEGDA - 300449847 
  - Rawda Massaoudou Tahirou - 300447519 
  
---

## Description du projet uTaste

Le projet uTaste, réalisé dans le cadre du cours **SEG2505 – Introduction au génie logiciel**, consistait à concevoir, modéliser et implémenter une application Android complète répondant aux besoins d’un restaurant gastronomique. L’objectif principal était de créer un système permettant aux différents utilisateurs — **Administrateur**, **Chef** et **Vendeur** — d’interagir avec une base de données locale (SQLite), de gérer des recettes, d’obtenir des informations nutritionnelles, et d’enregistrer des ventes.

Le projet s’est déroulé en quatre livrables successifs, chacun ajoutant de nouvelles fonctionnalités :  
- mise en place de la structure du projet, des utilisateurs et de l’authentification ;  
- gestion des recettes et des ingrédients par le rôle Chef ;  
- récupération et calcul des données nutritionnelles via l’API OpenFoodFacts ;  
- et finalement, la gestion des ventes et l’affichage de statistiques pour le rôle Vendeur.

Ce projet avait pour objectif pédagogique de développer des compétences en travail d’équipe, modélisation UML, gestion de versions GitHub, conception logicielle, développement mobile, tests unitaires, et documentation professionnelle.  

---

## Introduction
Ce rapport présente le travail que notre équipe a réalisé tout au long du développement de l’application *uTaste* dans le cadre du cours SEG2505. Sans revenir sur la description complète du projet — puisqu’une section du rapport y est déjà consacrée — cette introduction met surtout en avant notre façon d’aborder le projet : cette introduction met surtout en avant notre façon d’aborder le projet : comment nous nous sommes organisés, comment nous avons planifié les étapes, conçu les différentes parties et avancé progressivement d’un livrable à l’autre.

Dans les sections suivantes, nous reviendrons d’abord sur notre mode de fonctionnement et notre retour d’expérience en tant qu’équipe.Nous présenterons ensuite les contributions de chaque membre, accompagnées d’une estimation du temps passé sur chacun des livrables. Le rapport se terminera par une courte conclusion qui résume ce que nous avons appris et comment le projet a évolué au fil du semestre.

---

## Organisation de l'équipe

**1. repartition des Rôles**

Pour la soumission des livrables, il a été demandé livrer: le code source, des diagrames UML, une vidéo de démonstration et un fichier Read-me. De ce fait, dès la première réunion, nous avons nommé des responsables pour chacun des attendues des differents livrable. Le resultat a donnée ceci:


| Nom      | Rôle principal               | Contributions techniques | Contributions organisationnelles |
|----------|-------------------------------|---------------------------|----------------------------------|
| **Mathias** | Scrum Master / Responsable GitHub | - Paramétrage et gestion du dépôt GitHub.<br>- Création des tags, gestion des livraisons officielles.<br>- Contribution aux diagrammes UML, au README et au rapport final. | - Coordination générale.<br>- Garant de la structure du dépôt et du respect des bonnes pratiques Git.<br>- Suivi de l’avancement et validation des fonctionnalités avant livraison. |
| **Rawda** | Responsable technique        | - Implémentation des fonctionnalités complexes : API OpenFoodFacts, base SQLite (Room), QR code, calcul nutritionnel, gestion des recettes.<br>- Intégration de l’architecture du projet dans Android Studio.<br>- Résolution des bugs techniques majeurs. | - Support technique pour l'équipe.<br>- Conseils sur les choix technologiques et la structure du code.<br>- Aide à la planification des étapes techniques. |
| **Imanie** | Responsable documentation    | - Participation à la rédaction des documents et à la mise en forme des livrables.<br>- Aide à la préparation des tests et des scénarios pour les vidéos. | - Organisation des réunions.<br>- Gestion du calendrier et suivi des échéances.<br>- Préparation et montage des vidéos de démonstration pour chaque livrable. |

**NB :** Tous les membres ont contribué au développement global du projet et ont touchés à chaque composante des livrables mais chacun possédait des responsabilités premières pour assurer une répartition claire et efficace du travail, et pour obtenir des livrables finaux repondants aux exigences
---


**2. Table de matière des differentes réunions**

   **Ordre du jour de la première réunion**

   - C’était notre tout premier contact réel avec le projet, donc on a pris le temps de bien lire et comprendre ensemble ce qu’on devait faire.
   - On a discuté de nos impressions, nos forces et nos difficultés, pour savoir comment chacun se sentait par rapport au projet.
   - On a choisi le Scrum Master et défini les rôles principaux de chacun pour commencer sur de bonnes bases.
   - On a mis en place notre mode de fonctionnement pour les réunions et la suite du projet.
   - Cette première rencontre avait surtout pour but de nous aligner et de partir sur une vision commune, avant d’entrer vraiment dans le travail technique
   - on a pris des engagements l'un envers les autres pour la bonne marche de notre collaboration et l'avancée du projet
  
   **Les autres réunions se sont déroulés selon le chronogramme suivants:**

   - Discuter de l'avancement du projet : les aquis, les echecs
   - les améliorations suceptibles d'êtres apportées
   - travail sur le projet en présentiel et en groupe
   - repartitions des tâches à accomplir individuellements avant la prochaine réunion
   - choix de la date et de l'heure de la prochaine réunion
  
    NB: A chaque rencontres que l'on faisait pour commencer un nouveau livrable, on prenait le temps de relire ensemble les exigences pour s'assure de la bonne comprehension puis on se repartissait les tâches


---


**3. Mode de communication et fréquence des réunions**

   Nous tenions la majeure partie de nos réunions en **présentiel**, mais comme mode de communication, nous avions créer un groupe whatsapp sur lequel nous discutions de tout ce qui est en rapport avec le projet:
   - points oublié peut être pendant la réunion
   - Un résumé des reunions étatit posté sur le groupe après chaque réunion
   - differents blocaques au cours de la semaine
   - avancé du projet 
   Nous discutions également bienque rare par vidéo conference ou appel de gorupe, soit pour discuter d'un blocque avant la date de la réunion soit pour finaliser notre soumission sur brigghtaspce aux livrables

   En ce qui concerne la **fréquence des réunions**, nous nous vonyons tous les Lundis soir à partir du 21/09/25 à 17h30. Et nous programmions d'autres séances de travail pour les weekends.

---
**4. Outils utilisés**


   - Android Studio 
   - GitHub (branches, merges, pull requests) Room, Retrofit, API OpenFoodFacts 
   - Visual Studio Code
  
---


## Retour d'expérience

**1. Organisation de l'équipe**

Dès le début du projet, notre équipe a décidé de mettre en place une organisation claire afin de répartir efficacement les responsabilités et de garantir une progression régulière d’un livrable à l’autre. Lors de notre première réunion, nous avons pris le temps de lire ensemble les exigences du projet et d’évaluer les forces et préférences de chacun. Cela nous a permis de définir trois rôles principaux : Mathias a été désigné Scrum Master et responsable GitHub, Rawda a pris le rôle de responsable technique, et Imanie celui de responsable documentation et organisation. Cette répartition nous a aidés à structurer notre travail dès les premières semaines.

Nous nous réunissions principalement en présentiel chaque lundi soir, mais également presque tous les weekends afin d’avancer sur le développement, de corriger les bugs plus complexes et de préparer les livrables à venir. Ce rythme de travail régulier était essentiel pour maintenir notre cadence et éviter l’accumulation de retard. En parallèle, un groupe WhatsApp servait de moyen de communication continue : partage de résumés après chaque réunion, questions techniques, signalement de blocages, rappels des échéances et coordination générale. À chaque début de nouveau livrable, nous relisions collectivement les exigences pour nous assurer que tout le monde avait bien la même compréhension avant de diviser les tâches.

Lors des jours de soumission, nous nous réunissions systématiquement pour finaliser le livrable : chacun effectuait ses derniers commits sur GitHub, puis notre Scrum Master s’occupait des vérifications finales et de la création du tag officiel correspondant. Cette organisation nous a permis de livrer des versions propres, cohérentes et bien structurées, tout en réduisant les risques d’erreurs de dernière minute.

Bien que chaque membre possédait un rôle principal, nous avons adopté une approche collaborative sur l’ensemble des tâches : nous avons codé les fonctionnalités tour à tour, chacun prenant en charge une partie avant de passer le relais. De la même façon, la rédaction des README et la création des diagrammes UML ont été effectuées à tour de rôle, afin que chaque membre contribue à toutes les facettes du projet et que la charge de travail soit équitablement répartie. Cette méthode, combinant responsabilités individuelles et soutien collectif, a non seulement facilité l’avancement du projet, mais aussi renforcé la cohésion, la motivation et la qualité globale de notre travail en équipe.

Après l’implémentation des fonctionnalités principales, nous avions également pris l’habitude de tester l’application ensemble, en essayant non seulement les cas normaux, mais aussi des manipulations “de la mauvaise manière”. Ces tests volontairement irréguliers avaient pour but de vérifier la robustesse de l’application et d’identifier les comportements inattendus. Plusieurs bugs ont ainsi été découverts et corrigés avant les livraisons officielles, ce qui a amélioré la stabilité du projet.

Enfin, nous accordions beaucoup d’importance à l’apparence et à l’ergonomie de l’application. En équipe, nous avons travaillé pour rendre uTaste belle, élégante, intuitive et agréable à utiliser, avec une interface soignée et cohérente. Nous voulions que notre application reflète notre vision commune : un travail bien fait, professionnel et représentatif de nos efforts collectifs.


---

**2. Difficultés rencontrées**

Au cours du développement d’uTaste, notre équipe a rencontré **plusieurs difficultés**, surtout lors des premières semaines du projet. L’un des premiers **obstacles** a été la prise en main d’**Android Studio**. Étant un environnement de développement complexe et très différent des IDE que nous avions l’habitude d’utiliser, nous avons eu du mal à comprendre la structure d’un projet Android, la gestion des activités, des layouts, ainsi que l’utilisation de Gradle. Cette courbe d’apprentissage assez abrupte nous a ralentis dans le livrable 1, où certaines fonctionnalités demandées n’ont pas pu être entièrement finalisées dans les temps.

En parallèle, nous avons aussi eu du **mal à maîtriser GitHub**. Les notions de branches, merges, pull requests ou encore de résolution de conflits n’étaient pas encore naturelles pour nous. À plusieurs reprises, nos tentatives de synchronisation ont provoqué des erreurs, des pertes de fichiers ou des conflits difficiles à résoudre. Ces deux difficultés combinées (Android Studio + GitHub) ont clairement impacté la qualité et la complétude de notre livrable 1. Cependant, elles ont aussi été des points d’apprentissage essentiels : dès le livrable 2, puis surtout aux livrables 3 et 4, nous étions non seulement plus à l’aise, mais même en avance sur les fonctionnalités, car nous étions devenus beaucoup plus efficaces.

D’autres difficultés sont apparues en cours de développement : il arrivait qu’en essayant d’améliorer ou d’ajouter une fonctionnalité, **certaines fonctions** qui marchaient auparavant **cessent soudainement de fonctionner**. Une simple modification pouvait parfois provoquer plusieurs bugs ailleurs dans l’application, notamment à cause des dépendances entre activités, DAO, entités ou fragments. Nous avons donc appris à être plus prudents, à tester plus régulièrement, sauvegarder le code qui fonctionne avant de effectuer des modifications complexes et à travailler étape par étape. Cette discipline nous a permis d’éviter de “casser” le projet autant qu’avant.

Android Studio lui-même nous a posé des défis techniques : **erreurs “cannot find symbol”**, conflits de versions Room, problèmes de base de données SQLite, scanner QR parfois instable, ou API OpenFoodFacts renvoyant des données incomplètes. Mais en équipe, nous prenions le temps d’analyser les logs, de chercher des solutions, de tester sur plusieurs appareils et d’ajouter des vérifications pour éviter les crashs. Avec le temps, ces difficultés sont devenues beaucoup plus gérables.

Finalement, après **avoir surmonté tous ces obstacles**, nous avons remarqué une nette amélioration dans notre manière de travailler. Pour les livrables 3 et 4, nous avions **pris tellement d’avance** que nous avons réussi à **terminer** toutes les **fonctionnalités** bien **avant** la **date d’échéance**, ce qui démontre **notre progression**, notre meilleure organisation et notre montée en compétence tout au long du projet.

---
**3. Leçons apprises et améliorations pour un futur projet**

Tout au long du projet uTaste, notre équipe a **beaucoup appris**, tant sur le plan technique que sur le plan organisationnel. L’une des premières leçons concerne la préparation initiale : nous avons reçu les instructions détaillées du projet environ deux semaines avant de commencer réellement à travailler dessus, et nous avons probablement sous-estimé l’ampleur du travail à fournir. Avec le recul, nous pensons qu’un investissement plus important dans la prise en main d’Android Studio et de GitHub dès le départ nous aurait permis d’éviter certaines difficultés rencontrées au moment du premier livrable. La courbe d’apprentissage était plus élevée que prévu, surtout pour un projet complet incluant trois rôles, une base de données, une API externe et plusieurs livrables successifs.

Nous avons également appris l’**importance d’une planification** plus approfondie en début de projet. Même si nous avons réussi à nous organiser progressivement grâce à nos réunions hebdomadaires et à nos séances de travail les weekends, nous avons réalisé qu’un calendrier détaillé dès les premières semaines nous aurait permis de mieux répartir les tâches et d’éviter certaines phases de surcharge. À partir des livrables 2, 3 et 4, cette amélioration s’est clairement ressentie puisque nous avions réussi à prendre de l’avance sur les fonctionnalités, preuve que notre méthode de travail s’était structurée au fil du temps.

Sur le plan technique, nous avons compris qu’il était essentiel d’aborder chaque fonctionnalité avec rigueur. À plusieurs reprises, l’ajout ou l’amélioration d’une fonctionnalité provoquait des régressions ailleurs dans l’application, ce qui nous obligeait à revenir corriger des comportements qui fonctionnaient auparavant. Avec le temps, nous avons appris à mieux analyser les impacts possibles, à tester plus systématiquement et à progresser par petites étapes. À la fin du développement, lorsque toutes les fonctionnalités principales semblaient stables, nous avons décidé d’effectuer des tests plus poussés : en manipulant l’application “de la mauvaise manière”, en provoquant des erreurs, en explorant des scénarios inhabituels et en enchaînant des actions imprévues. Ce **test de robustesse**, parfois comparable à un **“test du singe”**, nous a permis de détecter plusieurs bugs que nous n’aurions pas remarqués autrement. En les corrigeant, nous avons renforcé la stabilité générale et la fiabilité de notre application.

En résumé, ce projet nous a permis d’**améliorer notre capacité d’organisation**, de renforcer notre communication, d’approfondir notre compréhension de la planification, et d’acquérir de solides compétences techniques. Nous avons également compris l’importance de tester une application de manière réaliste et même imprévisible pour garantir sa robustesse. Les apprentissages tirés de cette expérience seront précieux pour nos futurs projets académiques comme professionnels.

---

## Tableau de synthèse des contributions


| **Nom & Prénom**              | **Numéro étudiant** | **Contributions techniques**                                                                                                                                                                  | **Contributions organisationnelles**                                                                                                                      | **Rôle principal dans l’équipe**                 |
|-------------------------------|----------------------|------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|---------------------------------------------------|
| **Mathias Chabi**             | 300459116           | • Participation au développement du code, notamment dans la mise en place des premières fonctionnalités du projet.<br>• Réalisation d'une très grande partie des diagrammes UML (classes, séquences, activités). | • Scrum Master et responsable GitHub.<br>• Configuration initiale du dépôt, gestion des branches, merges et création des tags officiels.<br>• Coordination générale : organisation des réunions, suivi des échéances. | **Scrum Master / Responsable GitHub**            |
| **Rawda Massaoudou Tahirou**  | 300447519           | • Développement des fonctionnalités principales : scan QR, API OpenFoodFacts, calcul nutritionnel, Room/SQLite, bilans des recettes, interface Chef et Vendeur, gestion des ventes.<br>• Résolution des bugs majeurs et optimisation générale.<br>• Participation très active aux tests de robustesse. | • Support technique permanent.<br>• Conseils sur les choix technologiques, l’architecture logicielle et la structure du code.                                                                    | **Responsable technique**                         |
| **Imanie Karmen Segda**       | 300449847           | • Implémentation de la base des trois rôles (Administrator, Chef, Waiter).<br>• Amélioration de quelques fonctionnalités du rôle Administrateur.<br>• Participation très active aux tests de robustesse. | • Réalisation complète des vidéos de démonstration (préparation, tournage, montage).<br>• Organisation des réunions et gestion du calendrier.<br>• Participation active au README et à la documentation. | **Responsable documentation & organisation**      |

--- 

## Estimation du temps global passé sur chaque livrable

| **Livrable**   | **Temps total estimé (en heures)** | **Description courte des tâches réalisées** |
|----------------|-------------------------------------|----------------------------------------------|
| **Livrable 1** |         40h                         | Mise en place du projet, prise en main Android Studio & GitHub, création des rôles et première structure de l’application. |
| **Livrable 2** |        45h                           | Gestion des recettes et ingrédients, base de données Room, premières interfaces fonctionnelles. |
| **Livrable 3** |                        65h    | Intégration API OpenFoodFacts, calcul nutritionnel, tests, corrections, amélioration de la stabilité. |
| **Livrable 4** |               50h                | Gestion des ventes, statistiques, finalisation du projet, vidéos, rapport final, tests de robustesse. |
----

Le **total** de **temps de trvail** est estimé à **190h**

## Conclusion

Le projet uTaste a représenté pour notre équipe une expérience riche, exigeante et formatrice. En réalisant une application Android complète intégrant trois rôles, une base de données locale, une API externe, un système de gestion de recettes, de ventes et de valeurs nutritionnelles, nous avons pu mettre en pratique l’ensemble des notions vues dans le cours tout en développant de nouvelles compétences.

Au fil des livrables, nous avons non seulement amélioré notre maîtrise technique — notamment d’Android Studio, de GitHub, de Room et des API — mais aussi renforcé notre capacité à travailler en équipe, à planifier efficacement et à faire face aux difficultés rencontrées. Ce projet nous a aussi permis d’apprendre à structurer notre code, à tester méthodiquement nos fonctionnalités et à produire une application robuste, intuitive et agréable à utiliser.

Enfin, uTaste nous a donné l’occasion de développer notre sens de l’organisation et de la communication, tout en nous sensibilisant aux exigences d’un vrai projet logiciel. Nous terminons ce travail fiers du résultat obtenu et confiants dans les compétences que nous avons acquises pour nos futurs projets académiques et professionnels.
