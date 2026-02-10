##Convention de codage##

# Indentation

- Spring boot : 4 espaces

- Angular : 2 espaces

# Langue

Le français sera utilisé pour la nomenclature des fonctions et des variables, pour la documentation ainsi que pour

les commentaires.

# Style des noms de fonctions, classes, attributs, ...

- Sprint boot :

Classes : PascalCase

Fonctions : camelCase

variables : camelCase

- TypeScript :

Fichiers : kebab-case

Fonctions : camelCase

variables : camelCase

- HTML

Fichiers : kebab-case

# Uniformité

- Les parenthèses devront être précédés et succédé d'un espace pour faciliter la lisbilité du code.

- Les accolades devront rester sur la même ligne

_Exemple :_

```
if ( x = y ) {
    // code
}
```

- Une ligne ne devrait pas contenir plus de 80 caractères

# Développement et message de commits

- Les messages des commits doivent être signicatifs en indiquant clairement et brièvement le changement

- Les modifications doivent être poussées régulièrement sur le dépôt distant

- Chaque développeur doit se créer un branche et faire ses modifications sur cette branche

- Chaque développeur doit faire un merge request après qu'il ait poussé son code

# Test et Qualité

- Le développeur doit s'assurer que tous ses tests passent avant de migrer

- Le développeur doit s'assurer qu'il n'a pas d'erreurs sur sonarqube et que le style de son code est conforme à la convention de l'équipe, avant de faire un merge request
