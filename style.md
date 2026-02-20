# Convention de codage

## Indentation

- Spring boot : 4 espaces

- Angular : 2 espaces

## Langue

Le français sera utilisé pour la nomenclature des fonctions, des variables, des branches, pour la documentation ainsi que les commentaires.

## Style des noms de fonctions, fichiers, classes, et variables

### Sprint boot :

- Classes : PascalCase

- Fonctions : camelCase

- Variables : camelCase

### TypeScript :

- Fichiers : kebab-case

- Fonctions : camelCase

- Variables : camelCase

### HTML

- Fichiers : kebab-case

## Uniformité

- Les parenthèses devront être précédées et succédées d'un espace pour faciliter la lisibilité du code

- Les accolades devront rester sur la même ligne

_Exemple :_

```
if ( x = y ) {
    // code
}
```

- Une ligne ne devrait pas contenir plus de 80 caractères

## Développement et messages de commits

- Les messages des commits doivent être significatifs en indiquant clairement et brièvement le changement

- Les modifications doivent être poussées régulièrement sur le dépôt distant

- Chaque développeur doit nommer ses branches conformément aux bonnes pratiques de git, soit :
  - le nom de la branche doit entièrement être en minuscule, avec un tiret entre chaque mot
  - le nom de la branche doit faire moins de 50 caractères
  - Le nom de la branche doit être précédé de son type, séparé par un `/`
    Les types que nous utiliserons probablements le plus sont :

  ```
    feature: Développement d'une nouvelle fonctionnalité
    bugfix: Correction d’un bug
    hotfix: Correction d’un bug critique
    chore: Tâches de configuration ou de nettoyage
  ```

  _Exemple :_ `feature/creer-un-compte`

- Chaque développeur doit faire un merge request après qu'il ait poussé son code

# Test et Qualité

- Le développeur doit s'assurer que tous ses tests passent avant de faire un merge request

- Le développeur doit s'assurer qu'il n'a pas d'erreurs sur sonarQube et que le style de son code est conforme à la convention de l'équipe, avant de faire un merge request
