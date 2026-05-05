<div align="center">

# 🤖 Cleanator

**Distributed Autonomous Cleaning Robot Control System**
**Java RMI · Apache ActiveMQ · Spring Boot · WebSocket · Maven**

[![Java](https://img.shields.io/badge/Java-17-orange.svg)](https://openjdk.org)
[![ActiveMQ](https://img.shields.io/badge/ActiveMQ-5.18-red.svg)](https://activemq.apache.org)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

</div>

---

## ✨ Highlights

- 🔗 **Java RMI** — real-time remote method invocation between controller and robot
- 📨 **Apache ActiveMQ** — asynchronous messaging for sensor data, status updates, and alerts
- 🤖 **Robot State Machine** — `IDLE → CLEANING → DOCKING → CHARGING → ERROR`
- 📡 **Sensor Simulation** — battery, dust, obstacle, temperature readings via background threads
- 🌐 **Spring Boot REST API** — mobile companion backend with WebSocket live updates
- 🧪 **JUnit 5 + Mockito** test suite

---

## 🏗️ Architecture

```
┌─────────────────────────────────────────────────┐
│              Mobile Companion App               │
│         (REST + WebSocket via Spring Boot)      │
└───────────────────┬─────────────────────────────┘
                    │ HTTP / WS
┌───────────────────▼─────────────────────────────┐
│           Cleanator Controller                  │
│     RobotClient (Java RMI) + StatusConsumer     │
└──────┬────────────────────────┬─────────────────┘
       │ RMI                    │ ActiveMQ
┌──────▼──────────┐    ┌────────▼────────────────┐
│  Robot Server   │    │   Message Broker         │
│  RobotService   │    │   Topics/Queues:         │
│  CleaningEngine │    │   robot.status           │
│  SensorSimulator│    │   robot.alerts           │
│  StatusProducer │    │   robot.commands         │
└─────────────────┘    └─────────────────────────┘
```

---

## 🚀 Quickstart

### Prerequisites
- Java 17+
- Maven 3.9+
- Docker (for ActiveMQ broker)

### Start ActiveMQ broker
```bash
docker run -d --name activemq -p 61616:61616 -p 8161:8161 apache/activemq-classic:5.18.3
```

### Build all modules
```bash
mvn clean install -DskipTests
```

### Launch robot server
```bash
mvn -pl cleanator-robot exec:java -Dexec.mainClass="com.cleanator.robot.RobotLauncher"
```

### Launch controller
```bash
mvn -pl cleanator-controller exec:java -Dexec.mainClass="com.cleanator.controller.ControllerLauncher"
```

### Launch REST API
```bash
mvn -pl cleanator-api spring-boot:run
```

### API Endpoints
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/robot/status` | Get current robot state |
| POST | `/api/robot/start` | Start cleaning task |
| POST | `/api/robot/stop` | Stop and dock robot |
| POST | `/api/robot/dock` | Send to charging dock |
| GET | `/api/robot/sensors` | Get latest sensor readings |
| WS | `/ws/robot` | Live status WebSocket |

---

## 🛠️ Tech Stack

`Java 17` · `Java RMI` · `Apache ActiveMQ 5.18` · `Spring Boot 3.2` · `WebSocket` · `JUnit 5` · `Mockito` · `Maven`
