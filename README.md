# TP Java - Gestion de projets

## Questions

### Q1. Pourquoi un record pour `Utilisateur` mais pas pour `Tache` ?

Un `record` convient ici a `Utilisateur` si il represente principalement une valeur simple et immutable : ses donnees sont donnees au record, qui genere automatiquement les accesseurs, `equals()`, `hashCode()` et `toString()`. Cela evite du code repetitif pour un objet principalement utilise comme description d'un utilisateur.

`Tache` reste une classe ordinaire car elle possede un etat qui peut evoluer : son statut peut etre change, sa priorite peut etre modifiee, elle peut etre assignee ou designee a un utilisateur, et ses etiquettes peuvent etre ajoutees ou retirees. Elle contient aussi plusieurs comportements, comme `changerStatut()`, `estEnRetard()` et `compareTo()`. Une classe est donc plus adaptee que le record.

Dans l'implementation actuelle, `Utilisateur` n'est pas encore un record avec des champs d'instance comme `Utilisateur(Long id, String nom, String email) : les champs `id`, `nom` et `email` sont statiques. Il vaudrait mieux supprimer `static` pour que chaque utilisateur ait ses propres valeurs.

### Q2. Que se passerait-il dans un `HashSet<Tache>` si `equals` utilisait aussi le statut, et qu'on changeait le statut d'une tache apres l'avoir ajoutee ?

Le contrat entre `equals()` et `hashCode()` obligerait le statut a intervenir dans les deux methodes. Si une tache est ajoutee au `HashSet` avec un statut initial, elle est placee dans le compartiment correspondant a son ancien `hashCode()`.

Si son statut change ensuite, son `hashCode()` change egalement, donc son nouveau statut correspondrait a un autre compartiment. Dans ce cas :

- `contains(tacheModifiee)` pourrait retourner `false`, meme si l'objet est encore dans le `HashSet` ;
- `remove(tacheModifiee)` pourrait ne pas trouver ni retirer l'objet ;
- une iteration avec `iterator()` pourrait quand meme permettre de retrouver l'objet ;
- ajouter une nouvelle tache equivalente au nouvel etat pourrait creer un doublon, car l'ancien objet n'est plus retrouve dans le bon compartiment.

Il faut donc preferer une identite stable pour `equals()` et `hashCode()`, ici l'identifiant `id`, qui ne change pas. Si `equals` dependait d'un champ mutable tel que le statut, il faudrait retirer l'objet du `HashSet` avant toute modification puis l'y rajouter apres.

### Q3. Pourquoi `getTaches()` ne renvoie-t-il pas directement la liste interne ?

La liste des taches de `Projet` fait partie de son etat interne. La renvoyer directement permettrait a l'appelant de modifier cette liste avec `add()`, `remove()` ou `clear()` sans passer par les methodes de controle du projet. Cela contournerait les validations, comme la gestion des doublons, et pourrait creer des modifications non prevues.

La methode doit donc renvoyer une vue en lecture seule ou une copie :

- une vue en lecture seule, par exemple `Collections.unmodifiableList(Taches)`, protege la liste interne tout en evitant d'en dupliquer les elements ;
- une copie, par exemple `List.copyOf(Taches)`, isole aussi la liste du projet.

Dans les deux cas, l'appelant ne peut pas modifier directement la collection. L'utilisation de `List.copyOf()` peut aussi rejetter les elements `null`.

La version actuelle de `getTaches()` utilise `List.of((Tache) Taches)`, ce qui est incorrect : elle tente de convertir la liste `Taches` en une seule `Tache`, ce qui produit une erreur de type, puis ne reproduit pas le contenu des taches. Une implementation correcte serait `Collections.unmodifiableList(Taches)`, ou `List.copyOf(Taches)`.

### Q4. Pourquoi la borne `T extends Identifiable<ID>` est-elle necessaire dans `InMemoryRepository` ?

`InMemoryRepository` doit recuperer l'identifiant de chaque entite avec `getId()` pour l'utiliser comme cle de la `Map<ID, T>`. La borne `T extends Identifiable<ID>` garantit a la compilation que toute valeur stockee est identifiable et que son identifiant est bien de type `ID`. Sans cette borne, le compilateur ne pourrait pas autoriser l'appel a `entity.getId()` ni garantir que le resultat peut servir de cle `ID`.

### Q5. Pourquoi `Predicate<? super T>` plutot que `Predicate<T>` ?

`Predicate<? super T>` accepte un predicat de `T` ou d'un type plus general que `T`. C'est utile car un predicat qui sait traiter un type parent peut aussi traiter les instances de `T`. Par exemple, avec `Utilisateur implements Identifiable<Long>`, on peut ecrire :

```java
Predicate<Identifiable<Long>> filtre = entite -> entite.getId() != null;
Repository<Utilisateur, Long> utilisateurs = new InMemoryRepository<>();
utilisateurs.findAll(filtre);
```

Avec `Predicate<T>`, cet appel ne compilerait pas : un `Predicate<Identifiable<Long>>` n'est pas un `Predicate<Utilisateur>`, car les types generiques Java sont invariants.
