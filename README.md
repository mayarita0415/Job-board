# Découverte de services avec Eureka & Observabilité avec Spring Boot Actuator

**Architecture Web Distribuée — Année universitaire 2026–2027**

## Présentation

Ce projet met en œuvre la **découverte de services** avec **Spring Cloud Netflix Eureka** et l'**observabilité** avec **Spring Boot Actuator**. Des microservices développés en Java, Node.js et Python sont enregistrés dans un annuaire commun. Les endpoints de santé, d'information et de métriques permettent de vérifier leur fonctionnement.

## Équipe

- Ben Ghars Mayar
- Jaffel Rane
- Meddeb Souhir
- Tabassi Mayssa

## Architecture des microservices

| Composant | Technologie | Port | État dans la capture Eureka |
|---|---|---:|---|
| Eureka Server | Spring Boot / Netflix Eureka | 8761 | Accessible |
| CANDIDAT | Spring Boot / H2 | 8081 | UP (1) |
| JOB | Spring Boot / MySQL | 8082 | UP (1) |
| MEETING | Node.js / Express | 8083 | UP (1) |
| NOTIFICATION | Python / FastAPI | 8084 | UP (1) |
| CANDITATURE | Spring Boot / MySQL | 8085 | UP (1) |

> Les ports indiqués sont ceux de la configuration principale et de la capture. Le port de MEETING peut être changé via la variable d'environnement `PORT`. Dans la capture, le nom affiché est `CANDITATURE`.

---

## Partie 1 — Implémentation d'Eureka Server

### 1. Installation du client Eureka dans MEETING

La bibliothèque `eureka-js-client` permet au microservice Node.js de s'enregistrer auprès du serveur Eureka.

```bash
npm install eureka-js-client
```

![Installation du client Eureka](screenshots/installation-eureka-client.png)

### 2. Démarrage de MEETING et problème de connexion initial

Une instance MEETING a été lancée sur le port `8085` via `PORT`. La capture montre une erreur `ECONNREFUSED` vers le port `8761` : à ce moment-là, la connexion à Eureka n'était pas établie.

```powershell
$env:PORT=8085
node server.js
```

![Erreur de connexion à Eureka](screenshots/eureka-erreur-connexion.png)

### 3. Enregistrement réussi du microservice MEETING

Après démarrage du serveur Eureka, le terminal affiche l'enregistrement réussi de MEETING sur le port `8083`.

```bash
npm start
```

![Enregistrement réussi de MEETING](screenshots/meeting-enregistrement.png)

### 4. Dashboard Eureka — Services enregistrés

Le dashboard `http://localhost:8761` montre les services **CANDIDAT**, **JOB**, **MEETING** et **NOTIFICATION** simultanément avec l'état **UP**, ainsi que le service additionnel **CANDITATURE**.

![Dashboard Eureka et services enregistrés](screenshots/eureka-dashboard.png)

> **Point restant à documenter pour la partie 1 :** cette capture montre `UP (1)` pour MEETING et NOTIFICATION. Le rendu exige une capture montrant au moins deux instances du même service sur deux ports différents. Une autre capture devra être ajoutée lorsque les deux instances seront visibles simultanément.

---

## Partie 2 — Observabilité avec Spring Boot Actuator

### 1. État de santé de CANDIDAT (`/actuator/health`)

L'endpoint expose le statut global et les composants internes de CANDIDAT, notamment la base H2 et la connexion à Eureka.

**URL :** `http://localhost:8081/actuator/health`

![Health de CANDIDAT](screenshots/candidat-health.png)

### 2. Informations de CANDIDAT (`/actuator/info`)

La réponse présente le nom, la version, la description et l'équipe du microservice.

**URL :** `http://localhost:8081/actuator/info`

![Info de CANDIDAT](screenshots/candidat-info.png)

### 3. Métriques disponibles (`/actuator/metrics`)

La réponse répertorie les métriques disponibles (mémoire JVM, requêtes HTTP, connexions, etc.).

**URL :** `http://localhost:8081/actuator/metrics`

![Liste des métriques CANDIDAT](screenshots/candidat-metrics-list.png)

### 4. Mémoire JVM utilisée (`/actuator/metrics/jvm.memory.used`)

Cette métrique indique la quantité de mémoire JVM utilisée. La capture affiche **182 532 624 octets**.

**URL :** `http://localhost:8081/actuator/metrics/jvm.memory.used`

![Mémoire JVM utilisée](screenshots/candidat-memory-used.png)

### 5. Statistiques des requêtes HTTP (`/actuator/metrics/http.server.requests`)

La capture présente **COUNT = 11**, **TOTAL_TIME = 0.4456579 s** et **MAX = 0.1124899 s**. COUNT correspond au nombre de requêtes mesurées et MAX à la durée maximale relevée pour cette métrique.

**URL :** `http://localhost:8081/actuator/metrics/http.server.requests`

![Métriques des requêtes HTTP](screenshots/candidat-http-requests.png)

### 6. État de santé de JOB (`/actuator/health`)

La capture montre **JOB = UP**, avec la base **MySQL = UP** et la découverte Eureka en état **UP**. La réponse affichée par Eureka dans ce diagnostic indique également **NOTIFICATION : 2**, ce qui constitue un indice de deux instances à cet instant, sans remplacer la capture du dashboard demandée.

**URL :** `http://localhost:8082/actuator/health`

![Health de JOB](screenshots/job-health.png)

---

## Partie 3 — Endpoints Node.js et Python

### 1. Endpoint `/info` de MEETING

Le microservice MEETING expose ses informations de base au format JSON, notamment son nom et sa version.

**URL :** `http://localhost:8083/info`

![Endpoint info MEETING](screenshots/meeting-info.png)

### 2. Endpoint `/info` de NOTIFICATION

Le microservice NOTIFICATION expose également son nom et sa version au format JSON.

**URL :** `http://localhost:8084/info`

![Endpoint info NOTIFICATION](screenshots/notification-info.png)

Les endpoints `/health` sont prévus pour MEETING et NOTIFICATION afin de communiquer leur état de santé. Leurs réponses ne sont pas représentées dans les captures fournies.

---

## Vérification du rendu

| Exigence | Preuve disponible |
|---|---|
| Eureka Server opérationnel | Dashboard accessible sur le port 8761 |
| CANDIDAT, JOB, MEETING, NOTIFICATION simultanément visibles | Capture du dashboard |
| MEETING enregistré comme client Eureka | Terminal d'enregistrement et dashboard |
| NOTIFICATION enregistré comme client Eureka | Dashboard et endpoint `/info` |
| Endpoints Actuator exposés | Captures `/health`, `/info` et `/metrics` |
| Deux instances de MEETING ou NOTIFICATION visibles dans le dashboard | **Capture complémentaire à ajouter** |
| Projet et captures sur GitHub | À vérifier après le push |

## Exécuter les services

1. Démarrer MySQL (pour les services utilisant MySQL).
2. Démarrer **Eureka Server** sur le port `8761`.
3. Démarrer CANDIDAT (`8081`) et JOB (`8082`), puis les autres microservices.
4. Démarrer MEETING depuis le répertoire contenant son `package.json` :

```powershell
npm install
$env:PORT=8083
npm start
```

Pour lancer une **deuxième instance** dans un autre terminal, depuis le même répertoire :

```powershell
$env:PORT=8086
npm start
```

5. Actualiser le dashboard : `http://localhost:8761` et vérifier que les instances distinctes apparaissent. Ajouter alors une nouvelle capture `screenshots/eureka-deux-instances.png` au README.

---

**Équipe : Ben Ghars Mayar · Jaffel Rane · Meddeb Souhir · Tabassi Mayssa**
