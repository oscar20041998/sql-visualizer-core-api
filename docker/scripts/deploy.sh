#!/bin/bash
# Deploy script for Jenkins environments

set -e

ENV=${1:-dev}
ACTION=${2:-up}

if [ "$ENV" != "dev" ] && [ "$ENV" != "stg" ] && [ "$ENV" != "prd" ]; then
    echo "Usage: $0 {dev|stg|prd} {up|down|logs|ps|clean}"
    exit 1
fi

if [ "$ACTION" != "up" ] && [ "$ACTION" != "down" ] && [ "$ACTION" != "logs" ] && [ "$ACTION" != "ps" ] && [ "$ACTION" != "clean" ]; then
    echo "Usage: $0 {dev|stg|prd} {up|down|logs|ps|clean}"
    exit 1
fi

COMPOSE_FILE="docker-compose.${ENV}.yml"

if [ ! -f "$COMPOSE_FILE" ]; then
    echo "Error: $COMPOSE_FILE not found in current directory"
    exit 1
fi

case "$ACTION" in
    up)
        echo "Starting Jenkins $ENV environment..."
        docker-compose -f "$COMPOSE_FILE" up -d
        echo "✓ $ENV environment is running"
        echo "Access Jenkins at http://localhost:$([ "$ENV" = "dev" ] && echo 8080 || [ "$ENV" = "stg" ] && echo 8081 || echo 8082)"
        ;;
    down)
        echo "Stopping Jenkins $ENV environment..."
        docker-compose -f "$COMPOSE_FILE" down
        echo "✓ $ENV environment stopped"
        ;;
    logs)
        docker-compose -f "$COMPOSE_FILE" logs -f
        ;;
    ps)
        docker-compose -f "$COMPOSE_FILE" ps
        ;;
    clean)
        echo "WARNING: Removing $ENV environment and volumes..."
        read -p "Continue? (y/n) " -n 1 -r
        echo
        if [[ $REPLY =~ ^[Yy]$ ]]; then
            docker-compose -f "$COMPOSE_FILE" down -v
            echo "✓ $ENV environment cleaned"
        else
            echo "Cancelled"
        fi
        ;;
esac
