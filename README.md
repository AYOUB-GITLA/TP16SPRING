# TP16 - Supervision et Monitoring Spring Boot
## (Actuator + Prometheus + Grafana)

## Structure du projet

```
tp16-monitoring/
├── pom.xml
├── README.md
├── prometheus.yml              ← configuration Prometheus (Étape 5)
├── alert-rules.yml             ← règles d'alerte Prometheus (Étape 7)
├── docker-compose.yml          ← stack complète App + Prometheus + Grafana (Étape 8)
├── logs/                       ← fichiers de logs générés au démarrage
└── src/main/
    ├── java/ma/ens/tp16monitoring/
    │   ├── Tp8MonitoringApplication.java
    │   ├── controller/
    │   │   └── DemoController.java
    │   ├── service/
    │   │   └── DemoService.java
    │   └── config/
    │       └── LoggingConfig.java
    └── resources/
        └── application.properties
```

---

## PRÉREQUIS

### 1. Java 17+ et Maven
Vérifier dans un terminal :
```bash
java -version
mvn -version
```

### 2. Prometheus (pour l'Étape 5)
Prometheus est un outil externe à installer séparément.
- Télécharger : https://prometheus.io/download/
- Choisir la version Windows : `prometheus-x.x.x.windows-amd64.zip`
- Décompresser dans un dossier (ex. `C:\prometheus\`)
- Copier le fichier `prometheus.yml` fourni dans ce projet dans ce dossier
- Pour lancer : ouvrir un terminal dans `C:\prometheus\` et exécuter :
  ```bash
  prometheus.exe --config.file=prometheus.yml
  ```
- Accessible sur : http://localhost:9090

![img.png](img.png)

![img_1.png](img_1.png)
### 3. Grafana (pour l'Étape 6)
- Télécharger : https://grafana.com/grafana/download?platform=windows
- Installer l'exécuteur `.msi`
- Grafana se lance comme un service Windows automatiquement
- Ou lancer manuellement depuis `C:\Program Files\GrafanaLabs\grafana\bin\` :
  ```bash
  grafana-server.exe
  ```
- Accessible sur : http://localhost:3000 (admin / admin)

![img_2.png](img_2.png)

### 4. Docker Desktop (pour l'Étape 8 uniquement — optionnel)

L'Étape 8 remplace les installations séparées de Prometheus et Grafana
par une seule commande Docker.

---

## Étape 2 — Démarrer l'application et vérifier Actuator

```bash
mvn spring-boot:run
```

Endpoints disponibles :

| Endpoint | URL |
|---|---|
| Health Check | http://localhost:8082/actuator/health |
| Infos générales | http://localhost:8082/actuator/info |
| Métriques JVM | http://localhost:8082/actuator/metrics |
| Endpoint Prometheus | http://localhost:8082/actuator/prometheus |
| Endpoint de test | http://localhost:8082/process |

---

## Étape 3 — Observer les logs en direct

Les logs sont enregistrés dans `logs/application.log`.

Sous Git Bash ou WSL2 :
```bash
tail -f logs/application.log
```

---

## Étape 4 — Générer et vérifier les métriques Prometheus

1. Appeler plusieurs fois : http://localhost:8082/process
![img_3.png](img_3.png)
2. Vérifier les métriques : http://localhost:8082/actuator/prometheus
![img_4.png](img_4.png)
3. Dans la page `custom_requests_count_total` — il s'incrémente à chaque appel.

---

## Étape 5 — Connecter Prometheus à l'application

1. Lancer l'application Spring Boot (`mvn spring-boot:run`)
2. Lancer Prometheus avec le `prometheus.yml` fourni dans ce projet
3. Aller sur http://localhost:9090



![img_5.png](img_5.png)

## Étape 6 — Configurer Grafana

1. Lancer Grafana et aller sur http://localhost:3000 (admin / admin)

![img_7.png](img_7.png)

2. Ajouter Prometheus comme source de données :
   - Menu gauche → **Configuration → Data Sources → Add data source**

![img_8.png](img_8.png)

  - Choisir **Prometheus**
  - URL : `http://localhost:9090`

![img_12.png](img_12.png)

  - Cliquer **Save & Test** → doit afficher "Data source is working"

![img_10.png](img_10.png)

3. Importer un dashboard prêt à l'emploi :
   - Menu gauche → **Dashboards → Import**
   - Entrer l'ID : **19004** (Spring Boot Statistics)
   - Sélectionner la source Prometheus
   - Cliquer **Import**

<img width="1905" height="947" alt="image" src="https://github.com/user-attachments/assets/b9882be1-17ed-4ab0-b3ee-87b563ba6607" />

![img_13.png](img_13.png)
---

## Étape 7 — Alertes Prometheus

Le fichier `alert-rules.yml` contient la règle d'alerte du TP.
Pour l'activer, ajouter cette ligne dans `prometheus.yml` :

```yaml
rule_files:
  - "alert-rules.yml"
```

---

## Étape 8 — Stack complète avec Docker (optionnel)

> Remplace les installations séparées de Prometheus et Grafana.

### 1. Construire l'image Docker de l'application
Créer un fichier `Dockerfile` à la racine du projet :
```dockerfile
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY target/tp16-monitoring-1.0.0.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]
```

### 2. Compiler et construire l'image
```bash
mvn clean package -DskipTests
docker build -t spring-monitoring:1.0 .
```

### 3. Lancer toute la stack
```bash
docker-compose up -d
```

### 4. Services disponibles
| Service | URL |
|---|---|
| Application | http://localhost:8082 |
| Prometheus | http://localhost:9090 |
| Grafana | http://localhost:3000 |

### 5. Arrêter
```bash
docker-compose down
```

---

## Fichiers ajoutés par rapport au TP (non fournis dans le document)

- **`Tp8MonitoringApplication.java`** — classe principale Spring Boot, indispensable.
- **`LoggingConfig.java`** — mentionnée dans la structure mais sans code dans le TP.
- **`DemoService.java`** — le TP donnait deux versions différentes (Étapes 1 et 4). La version finale fusionne les deux : `Thread.sleep` + `Metrics.counter`.
- **`prometheus.yml`**, **`alert-rules.yml`**, **`docker-compose.yml`** — fournis à la racine du projet.
- **`logs/.gitkeep`** — maintient le dossier `logs/` dans le ZIP pour que Spring Boot puisse y écrire dès le démarrage.
