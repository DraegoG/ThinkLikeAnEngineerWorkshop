#!/usr/bin/env bash
set -euo pipefail

git init
 git add README.md
 git commit -m "checkpoint 00: problem story and workshop framing"
 git tag checkpoint/00-problem-story

git add backend/src/main/java/com/workshop/appointment/domain backend/src/main/java/com/workshop/appointment/repo backend/pom.xml backend/src/main/resources/application.yml
 git commit -m "checkpoint 01: backend domain model and repositories"
 git tag checkpoint/01-backend-domain

git add backend/src/main/java/com/workshop/appointment/api backend/src/main/java/com/workshop/appointment/service backend/src/main/java/com/workshop/appointment/config
 git commit -m "checkpoint 02: REST API and seeded data"
 git tag checkpoint/02-rest-api

git add backend/openapi
 git commit -m "checkpoint 03: OpenAPI contract and error design"
 git tag checkpoint/03-openapi-and-errors

git add frontend
 git commit -m "checkpoint 04: React patient and doctor experience"
 git tag checkpoint/04-react-ui

git add docker-compose.yml backend/Dockerfile frontend/Dockerfile scripts
 git commit -m "checkpoint 05: Docker ready monolith"
 git tag checkpoint/05-docker-ready
