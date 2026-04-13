#!/bin/bash

echo "=== Проверка Feature Flag (X-Feature-Enabled) ==="
echo ""

echo "1. Запросы БЕЗ заголовка:"
for i in $(seq 1 5); do
  RESPONSE=$(curl -s http://localhost:9090/ping)
  echo "   [$i] $RESPONSE"
done
echo ""

echo "2. Запросы С заголовком X-Feature-Enabled: true (всё на v2):"
for i in $(seq 1 5); do
  RESPONSE=$(curl -s -H "x-feature-enabled: true" http://localhost:9090/ping)
  echo "   [$i] $RESPONSE"
done
echo ""

echo "3. Проверка эндпоинта /feature (доступен только на v2):"
RESPONSE=$(curl -s -H "x-feature-enabled: true" http://localhost:9090/feature)
echo "   $RESPONSE"
