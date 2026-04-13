#!/bin/bash

echo "=== Проверка Canary Release (90% v1, 10% v2) ==="
echo "Отправляем 100 запросов на /ping..."
echo ""

V1=0
V2=0

for i in $(seq 1 100); do
  RESPONSE=$(curl -s http://localhost:9090/ping)
  echo "  [$i] $RESPONSE"
  if echo "$RESPONSE" | grep -q "v1"; then
    V1=$((V1 + 1))
  elif echo "$RESPONSE" | grep -q "v2"; then
    V2=$((V2 + 1))
  fi
done

echo ""
echo "=== Результат ==="
echo "v1: $V1 запросов (ожидается ~90%)"
echo "v2: $V2 запросов (ожидается ~10%)"
echo "Всего: $((V1 + V2))"
