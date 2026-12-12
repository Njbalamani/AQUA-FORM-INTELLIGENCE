# Project Overview

## Vision
Aqua-Form-Intelligence is an AI-powered aquaculture and smart water-intelligence platform that unifies farm operations, IoT water monitoring, and advisory analytics.

## Problem
Aquaculture operators often manage water quality, feeding, health, and equipment across disconnected tools/manual logs, causing delayed risk detection and inefficient decisions.

## Objectives
- Centralize farm, pond/tank, species, and batch operations.
- Ingest and monitor water telemetry (MQTT/manual) with alerts.
- Provide AI decision-support for anomalies, forecasts, feeding, growth/harvest, equipment risk, and fish-image screening.
- Maintain auditability and secure role-based access.

## Scope (Implemented)
- Spring Boot REST API (JWT/RBAC, PostgreSQL/Flyway, MQTT ingest, audit).
- FastAPI AI engine (heuristic/statistical/image-screening endpoints with confidence/disclaimer).
- React + TypeScript dashboard (charts + 3D pond view).
- Docker Compose deployment, Mosquitto MQTT, Python simulator (`simulated=true`).

## Responsible Use
AI outputs are advisory only. Fish-image output is a visual risk screen, not a diagnosis. No regulatory/certification/lab-accuracy claims.
