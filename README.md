# SpeakUP — Plateforme Distribuée d'Entraînement et d'Évaluation Orale

Plateforme web distribuée basée sur une architecture **microservices** (Spring Boot `4.1.2`, Spring Cloud `2025.1.4`, Java `17`, FastAPI Python, Netflix Eureka, API Gateway, OpenFeign, RabbitMQ et MySQL).

---

## 1. Architecture et Microservices

| Service | Nom Eureka | Port | Base de données / Broker | Rôle |
|---|---|---:|---|---|
| **Eureka Server** | `EUREKASERVER` | `8761` | — | Annuaire et découverte de services |
| **API Gateway** | `GATEWAY` | `8888` | — | Point d'entrée unique + Swagger centralisé |
| **Learning Content** | `LEARNING-CONTENT` | `8083` | MySQL (`learning_content_db`) + RabbitMQ | Gestion MySQL et publication des cours, exercices et examens |
| **Oral Practice** | `ORAL-PRACTICE` | `8079` | MySQL (`Oral_Practice_db`) | Séances d'entraînement oral + appel synchrone AI Speech Analysis |
| **Exam Simulation** | `EXAM-SIMULATION` | `8081` | MySQL (`Exam_Simulation_db`) | Simulations d'examens et historique des passations |
| **Evaluation & Feedback** | `EVALUATION-FEEDBACK` | `8082` | MySQL (`evaluation_feedback_db`) | Évaluations détaillées et recommandations pédagogiques |
| **Progress & Dashboard** | `PROGRESS-DASHBOARD` | `8084` | MySQL (`progress_dashboard_db`) + OpenFeign | Agrégation synchrone des historiques + CRUD des objectifs (`LearnerGoal`) |
| **Notification** | `NOTIFICATION-SERVICE` | `8085` | RabbitMQ (`speakup.events`) | Consommateur asynchrone des événements métiers |
| **AI Speech Analysis** | `AI-SPEECH-ANALYSIS` | `8000` | RabbitMQ (`speakup.events`) | Analyse vocale FastAPI (prononciation, fluidité, intonation) |

---

## 2. Communications Inter-Microservices Implémentées

### A. Communication Asynchrone — RabbitMQ (`Learning Content` → `Notification`)
- **Exchange (Topic, durable)** : `speakup.events`
- **Queue (durable)** : `learning-content-queue` (binding : `learning.content.*.published`)
- **Routing Keys** :
  - `learning.content.course.published` (`POST /api/learning-content/courses/publish`)
  - `learning.content.exercise.published` (`POST /api/learning-content/exercises/publish`)
  - `learning.content.exam.published` (`POST /api/learning-content/exams/publish`)
- **Flux** : `LearningContentService` sauvegarde d'abord l'entité `LearningContentItem` dans MySQL (`learning_contents`), puis publie l'événement JSON `LearningContentEvent` via `RabbitTemplate`. `NotificationListener` consomme la queue et expose les notifications reçues sur `GET /api/notifications`.
- **CRUD complet sur `Learning Content`** : `GET /api/learning-content` (filtres `contentType`, `cecrLevel`), `GET /{id}`, `PUT /{id}`, `DELETE /{id}`.

### B. Communication Synchrone — OpenFeign + Eureka (`Progress & Dashboard` ↔ `Exam Simulation` & `Oral Practice`)
- **Clients OpenFeign** (sans URL/port en dur, résolution via Eureka + logs `logger-level=basic` activés) :
  - `ExamSimulationClient` (`@FeignClient(name = "exam-simulation")`)
  - `OralPracticeClient` (`@FeignClient(name = "oral-practice")`)
- **Endpoints d'historique & statistiques** :
  - `GET /api/exam-history`, `GET /api/exam-history/{learnerId}`, `GET /api/exam-history/{learnerId}/summary`
  - `GET /api/oral-history/{userId}`
- **CRUD `LearnerGoal` avec règles métier (`/api/goals`)** :
  - `GET /api/goals` (filtres optionnels `learnerId`, `status`)
  - `GET /api/goals/{id}` (objectif enrichi dynamiquement via OpenFeign avec les examens de `Exam Simulation`)
  - `POST /api/goals` (`201 Created`) — vérifie : niveau/score/date valides (**`400`**), apprenant connu dans `Exam Simulation` (**`404`**), unicité `(learnerId, targetLevel)` (**`409`**), objectif pas déjà atteint (**`409`**)
  - `PUT /api/goals/{id}` et `DELETE /api/goals/{id}`
- **Gestion centralisée des erreurs distantes (`GlobalExceptionHandler`)** :
  - `FeignException.NotFound` → **`404 Not Found`**
  - `DecodeException` → **`502 Bad Gateway`**
  - `RetryableException` / service arrêté / timeout (`3s` connect, `5s` read) → **`503 Service Unavailable`**

---

## 3. Démarrage Rapide

1. Démarrer **MySQL** (`localhost:3306`, user `root`, mot de passe vide) et **RabbitMQ** (`5672` + Management UI `15672`).
2. Démarrer **`EurekaServerApplication`** (`8761`) en premier.
3. Démarrer **`NotificationApplication`** (`8085`), **`ExamSimulationApplication`** (`8081`), **`OralPracticeApplication`** (`8079`), **`LearningContentApplication`** (`8083`), **`ProgressDashboardApplication`** (`8084`) et **`GatewayApplication`** (`8888`).
4. *(Optionnel Python)* Dans `Backend/AI Speech Analysis` : `uvicorn app.main:app --host 127.0.0.1 --port 8000 --reload`.

---

## 4. URLs de Démonstration et Tests

- **Eureka Dashboard** : `http://localhost:8761`
- **RabbitMQ Management** (`guest` / `guest`) : `http://localhost:15672`
- **Swagger `Learning Content`** : `http://localhost:8083/swagger-ui/index.html`
- **Swagger `Progress & Dashboard`** : `http://localhost:8084/swagger-ui/index.html`
- **Swagger `Exam Simulation`** : `http://localhost:8081/swagger-ui/index.html`
- **Notifications reçues** : `http://localhost:8085/api/notifications`
- **Swagger centralisé Gateway** : `http://localhost:8888/swagger-ui/index.html`

### Scénarios de test clés
1. **Asynchrone (RabbitMQ)** : arrêter `Notification`, appeler `POST :8083/api/learning-content/courses/publish` → vérifier `Ready = 1` dans RabbitMQ UI (`learning-content-queue`), redémarrer `Notification` → `Ready = 0` et notification visible sur `GET :8085/api/notifications`.
2. **Synchrone nominal (`200` / `201`)** : appeler `POST :8084/api/goals` pour `learner-01` niveau `C1` → **`201 Created`**, puis `GET :8084/api/goals/{id}` → objectif enrichi + ligne `---> GET http://exam-simulation/api/exams/history/learner-01` dans la console.
3. **Règles métier & pannes** :
   - Doublon `(learner-01, C1)` → **`409 Conflict`**
   - `learnerId` inconnu → **`404 Not Found`**
   - `deadline` passée → **`400 Bad Request`**
   - Arrêter `Exam Simulation` (`8081`) → **`503 Service Unavailable`**
