______
FAILLE

Il est possible de modifier la progression en pourcentage d'une tâche sans être le propriétaire de cette tâche.

_______
EXPLOIT

En utilisant Postman, il pourra être capable d'exploiter la faille en tenant compte que l'addresse du serveur déployé est 10.10.47.137:8080

1. Il faut commencer par créer un compte en utilisant la requête en POST (10.10.47.137:8080/api/id/signup) et il faudra entrer un username et un password qui peut être quelconque sous un format JSON (par exemple: test et test).

2. Maintenant, on sera capable d'utiliser une méthode qui permettra d'obtenir les détails d'une tâche spécifique. Avec la requête en GET (10.10.47.137:8080/api/detail/{id}), on obtiendra les détails de la tâche correspondant à l'id en paramètre.

3. En débutant par l'id 1, donc (10.10.47.137:8080/api/detail/1), on pourra regarder si le nom de cette tâche correspond à celui qu'on cherche à modifier.

4. Si la tâche est celle qu'on cherche, on peut passer à l'étape 7 sachant qu'elle est l'id de la tâche sinon on passe à la prochaine étape.

5. On refait la requête en incrémentant l'id de 1 pis on vérifie le nom de la tâche.

6. Si la tâche n'est pas encore celle qu'on veut, on répéte l'étape 5 sinon on passe à la prochaine étape sachant qu'elle est l'id de la tâche.

7. Avec l'id (10) trouvé précédemment et le value (13) qu'on veut , on peut aller modifier la progression d'une tâche avec la requête en GET (10.10.47.137:8080/api/progress/10/13).

8. Pour vérifier la réussite de l'exploit, on peut aller voir de nouveau les détails de la tâche avec la requête en GET avec l'id (10) trouvé (10.10.47.137:8080/api/detail/10).

9. Le pourcentageDone devrait contenir le value (13) qu'on a modifié et dans la liste d'events, on retrouvera la modification qu'on a fait à la tâche.


(Longueur liste)
_________
CORRECTIF

