# SpeakUP - AI Speech Analysis Microservice

Microservice REST développé avec **FastAPI** et **Pydantic** pour l'analyse de l'expression orale des apprenants dans le cadre du projet **SpeakUP**.

> **Note importante** : Dans cette version initiale (v1.0.0), le microservice fournit des endpoints opérationnels avec des métriques et des scores **simulés** à des fins de démonstration et d'intégration contractuelle. Aucun modèle lourd de Machine Learning n'est encore chargé.

---

## 1. Fonctionnalités

- **Enregistrement Eureka Client (Service Discovery)** : Enregistrement et désenregistrement automatiques auprès du serveur Netflix Eureka (`py-eureka-client` via `lifespan` FastAPI), support multi-instances par port configurable (`PORT`).
- **Vérification de santé (Health Check)** : Endpoints pour vérifier la disponibilité et le statut du microservice (`/health`, `/info`, `/api/speech/status`).
- **Support multilingue** : Consultation des langues gérées (français `fr` et anglais `en`).
- **Analyse orale simulée** : Évaluation du texte prononcé avec calcul de scores de prononciation, fluidité, intonation, score global et feedback pédagogique.
- **Documentation OpenAPI & Swagger UI interactive** : Validation Pydantic stricte, exemples de requêtes/réponses et test direct depuis le navigateur.

---

## 2. Structure du microservice

```text
AI Speech Analysis/
├── app/
│   ├── __init__.py
│   ├── main.py                  # Point d'entrée FastAPI & configuration OpenAPI
│   ├── routers/
│   │   ├── __init__.py
│   │   └── speech_router.py     # Déclaration des routes /api/speech/*
│   ├── schemas/
│   │   ├── __init__.py
│   │   └── speech_schema.py     # Modèles Pydantic de requêtes/réponses
│   └── services/
│       ├── __init__.py
│       └── speech_service.py    # Logique métier et simulation des scores
├── requirements.txt             # Dépendances Python minimales
└── README.md                    # Guide de démarrage et documentation
```

---

## 3. Endpoints de l'API

| Méthode | Endpoint | Description |
|---|---|---|
| `GET` | `/health` | Health Check standard utilisé par Eureka et orchestrateurs |
| `GET` | `/info` | Métadonnées et statut du service pour la page de statut Eureka |
| `GET` | `/api/speech/hello` | Message confirmant le bon fonctionnement du microservice |
| `GET` | `/api/speech/status` | Statut opérationnel (`UP`) et version du microservice |
| `GET` | `/api/speech/languages` | Liste des langues prises en charge (`fr`, `en`) |
| `POST` | `/api/speech/analyze` | Analyse orale simulée (scores de prononciation, fluidité, intonation, feedback) |

---

## 4. Installation, Configuration et Démarrage (PowerShell)

### Prérequis
- **Python 3.10+** (testé sous Python 3.13)
- PowerShell
- Serveur Eureka opérationnel sur `http://localhost:8761/eureka` (Spring Cloud Eureka Server)

### Étape 1 : Se positionner dans le dossier du microservice

```powershell
Set-Location -Path "Backend\AI Speech Analysis"
```

### Étape 2 : Activer l'environnement virtuel

```powershell
.\venv\Scripts\Activate.ps1
```

> *Si l'environnement virtuel n'existe pas encore ou si l'exécution de scripts est restreinte :*
> ```powershell
> python -m venv venv
> Set-ExecutionPolicy -Scope Process -ExecutionPolicy Bypass
> .\venv\Scripts\Activate.ps1
> ```

### Étape 3 : Installer les dépendances (dont `py-eureka-client`)

```powershell
pip install -r requirements.txt
```

### Étape 4 : Variables d'environnement supportées

| Variable | Valeur par défaut | Description |
|---|---|---|
| `PORT` | `8000` | Port d'écoute du microservice |
| `EUREKA_SERVER` | `http://localhost:8761/eureka` | URL du serveur d'enregistrement Eureka |
| `EUREKA_APP_NAME` | `AI-SPEECH-ANALYSIS` | Nom logique du microservice dans Eureka |
| `INSTANCE_HOST` | `localhost` | Hôte annoncé au registre Eureka |
| `INSTANCE_ID` | `<APP_NAME>:<HOST>:<PORT>` | Identifiant unique de l'instance |

### Étape 5 : Lancer le microservice

#### Instance 1 (port 8000 par défaut) :
```powershell
$env:PORT = "8000"
uvicorn app.main:app --host 127.0.0.1 --port 8000 --reload
# ou directement :
python -m app.main
```

#### Instance 2 (multi-instances sur un autre port, ex. 8001) :
Dans une deuxième fenêtre PowerShell :
```powershell
Set-Location -Path "Backend\AI Speech Analysis"
.\venv\Scripts\Activate.ps1
$env:PORT = "8001"
uvicorn app.main:app --host 127.0.0.1 --port 8001 --reload
# ou directement :
python -m app.main
```

---

## 5. Vérification de l'enregistrement dans Eureka

1. **Dashboard Web Eureka :**
   Ouvrez [http://localhost:8761](http://localhost:8761) dans votre navigateur.
   Sous la section **Instances currently registered with Eureka**, vous verrez :
   - **Application** : `AI-SPEECH-ANALYSIS`
   - **Status** : `UP (1) - AI-SPEECH-ANALYSIS:localhost:8000` (ou `UP (2)` si 2 instances sont lancées).

2. **Vérification via PowerShell (API REST Eureka) :**
   ```powershell
   Invoke-RestMethod -Uri "http://localhost:8761/eureka/apps/AI-SPEECH-ANALYSIS" -Headers @{ Accept = "application/json" }
   ```

3. **Arrêt propre :**
   Lorsque vous pressez `Ctrl + C` dans la console FastAPI, le lifespan intercepte l'événement d'arrêt et envoie automatiquement une requête de désenregistrement (`DELETE /eureka/apps/AI-SPEECH-ANALYSIS/<instance_id>`) au serveur Eureka. L'instance disparaît proprement du dashboard.

---

## 6. Accès à la documentation Swagger UI

Une fois le serveur démarré, accédez directement à la documentation interactive dans votre navigateur :

- **Swagger UI** : [http://127.0.0.1:8000/docs](http://127.0.0.1:8000/docs)
- **ReDoc** : [http://127.0.0.1:8000/redoc](http://127.0.0.1:8000/redoc)
- **Schéma OpenAPI JSON** : [http://127.0.0.1:8000/openapi.json](http://127.0.0.1:8000/openapi.json)

---

## 7. Exemples de Requêtes et Réponses

### 1. `GET /api/speech/hello`
**Requête (PowerShell) :**
```powershell
Invoke-RestMethod -Uri "http://127.0.0.1:8000/api/speech/hello" -Method GET
```
**Réponse JSON :**
```json
{
  "message": "Hello! The SpeakUP AI Speech Analysis microservice is operational."
}
```

---

### 2. `GET /api/speech/status`
**Requête (PowerShell) :**
```powershell
Invoke-RestMethod -Uri "http://127.0.0.1:8000/api/speech/status" -Method GET
```
**Réponse JSON :**
```json
{
  "service": "SpeakUP - AI Speech Analysis",
  "status": "UP",
  "version": "1.0.0"
}
```

---

### 3. `GET /api/speech/languages`
**Requête (PowerShell) :**
```powershell
Invoke-RestMethod -Uri "http://127.0.0.1:8000/api/speech/languages" -Method GET
```
**Réponse JSON :**
```json
{
  "languages": [
    {
      "code": "fr",
      "name": "French",
      "nativeName": "Français"
    },
    {
      "code": "en",
      "name": "English",
      "nativeName": "English"
    }
  ]
}
```

---

### 4. `POST /api/speech/analyze`

#### En Français (`language: "fr"`)
**Requête (PowerShell) :**
```powershell
$body = @{
    language = "fr"
    text = "Bonjour, je suis ravi de participer à cette séance d'entraînement oral."
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://127.0.0.1:8000/api/speech/analyze" -Method POST -Body $body -ContentType "application/json; charset=utf-8"
```

**Réponse JSON :**
```json
{
  "transcription": "Bonjour, je suis ravi de participer à cette séance d'entraînement oral.",
  "pronunciationScore": 88.5,
  "fluencyScore": 91.0,
  "intonationScore": 84.0,
  "overallScore": 87.8,
  "feedback": "Très bonne prononciation et rythme fluide. L'articulation des phonèmes est claire et l'intonation est naturelle.",
  "isSimulated": true
}
```

#### En Anglais (`language: "en"`)
**Requête (cURL) :**
```bash
curl -X POST "http://127.0.0.1:8000/api/speech/analyze" \
  -H "Content-Type: application/json" \
  -d '{"language": "en", "text": "Good morning, I am practicing my English speech skills today."}'
```

**Réponse JSON :**
```json
{
  "transcription": "Good morning, I am practicing my English speech skills today.",
  "pronunciationScore": 87.2,
  "fluencyScore": 89.5,
  "intonationScore": 86.0,
  "overallScore": 87.7,
  "feedback": "Great pronunciation and natural speech rhythm. Vowel sounds are crisp and sentence stress is well modulated.",
  "isSimulated": true
}
```
