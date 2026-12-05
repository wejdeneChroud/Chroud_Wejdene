# Atelier 4 – Automatisation du processus CD avec Jenkins

## 1. Présentation du projet

L'objectif de cet atelier est d'automatiser le processus de Continuous Delivery (CD) d'une application Spring Boot conteneurisée à l'aide de Jenkins et Docker.

Le pipeline permet de compiler et tester l'application, construire une image Docker, publier cette image sur un registre privé Docker Hub, puis déployer l'application avec une base de données MySQL.

## 2. Technologies utilisées

- **Jenkins** : automatisation du pipeline CI/CD.
- **Maven** : compilation et tests de l'application Spring Boot.
- **Docker** : conteneurisation et déploiement.
- **Docker Hub** : stockage de l'image Docker dans un registre privé.
- **MySQL 8.0** : système de gestion de base de données.
- **GitHub** : gestion du code source et déclenchement automatique du pipeline via un webhook.

## 3. Architecture du pipeline

Le pipeline Jenkins comprend les étapes suivantes :

1. **Checkout** : récupération du code source depuis GitHub.
2. **Build & Test Maven** : démarrage d'un conteneur MySQL temporaire, compilation du projet et exécution des tests avec Maven.
3. **Docker Build** : construction de l'image Docker `backend-app:latest` à partir du Dockerfile.
4. **Docker Push** : authentification auprès de Docker Hub à l'aide des identifiants stockés dans Jenkins Credentials, puis publication de l'image dans le registre privé `wejdenechroud/backend-app`.
5. **Deploy MySQL** : création et démarrage du conteneur MySQL avec un volume Docker persistant.
6. **Deploy Backend** : suppression de l'ancien conteneur backend, récupération de la dernière image depuis Docker Hub et lancement du nouveau conteneur.
7. **Verify Deployment** : vérification du démarrage de l'application, affichage des conteneurs actifs et consultation des logs.

## 4. Configuration Docker

### Dockerfile

Le Dockerfile utilise une image Java 17 pour exécuter l'application Spring Boot :

```dockerfile
FROM eclipse-temurin:17-jre

WORKDIR /app

COPY target/backend-1.0.0.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
```

### Configuration de la base de données

Les paramètres de connexion à MySQL sont définis à l'aide de variables d'environnement :

- `SPRING_DATASOURCE_URL`
- `SPRING_DATASOURCE_USERNAME`
- `SPRING_DATASOURCE_PASSWORD`

Le backend communique avec le conteneur MySQL via le réseau Docker `backend-network`, en utilisant le port interne `3306`.

Le backend est accessible depuis la machine hôte sur le port `8081`, tandis que Jenkins utilise déjà le port `8080`.

## 5. Sécurité et identifiants

Les identifiants Docker Hub sont enregistrés dans Jenkins Credentials sous l'identifiant `dockerhub-credentials`.

Le pipeline utilise `withCredentials` pour récupérer le nom d'utilisateur et le token d'accès de manière sécurisée pendant les étapes d'authentification et de publication.

Aucun token n'est directement écrit dans le Jenkinsfile.

## 6. Déploiement et persistance

Le conteneur MySQL est nommé `mysql`.

Les données de la base sont conservées dans le volume Docker `mysql_data`, ce qui permet de préserver les données lors du remplacement du conteneur.

Le conteneur backend est nommé `backend-app` et utilise l'image publiée sur Docker Hub.

## 7. Vérification du déploiement

La dernière étape du pipeline vérifie que l'application Spring Boot a bien démarré en recherchant le message :

`Started BackendApplication`

Elle affiche ensuite les conteneurs actifs et les logs du backend.

Le déploiement peut également être vérifié manuellement avec les commandes :

```bash
docker ps
docker logs backend-app
```

## 8. Déclenchement automatique

Un webhook GitHub permet de déclencher automatiquement le pipeline Jenkins à chaque push sur la branche `main`.

Un tunnel ngrok permet à GitHub d'accéder au serveur Jenkins exécuté localement.

## 9. Résultat

Le pipeline Jenkins exécute automatiquement les étapes de compilation, de test, de construction de l'image Docker, de publication sur Docker Hub et de déploiement de l'application avec MySQL.

Le déploiement est considéré comme réussi lorsque les conteneurs `mysql` et `backend-app` sont actifs et que les logs confirment le démarrage de l'application Spring Boot.
