# Ketero

Clinic appointment scheduling system with an AI assistant. "Ketero" (ቀጠሮ) means appointment.

Patients book appointments with doctors, doctors confirm and complete them, and an admin
manages doctors and schedules. An AI assistant answers questions using the patient's own
appointment data.

## Services so far

| Service | Port | Purpose |
|---|---|---|
| config-server | 8888 | Serves configuration from the GitHub config repository |
| discovery-server | 8761 | Eureka registry where services find each other |

## Run locally

Requires JDK 21 or newer.

```bash
cp .env.example .env      # then fill in the values
set -a; source .env; set +a

./mvnw -pl config-server spring-boot:run       # terminal 1, wait until it has started
./mvnw -pl discovery-server spring-boot:run    # terminal 2 (load .env here too)
```

Open http://localhost:8761 for the Eureka dashboard.

## Test

```bash
./mvnw verify
```
