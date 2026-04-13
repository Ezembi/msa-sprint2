#!/bin/bash

echo "=== Проверка Fallback маршрута ==="
echo ""
echo "1. Текущие поды:"
kubectl get pods -l app=booking-service
echo ""

echo "2. Тест ДО остановки v1 (должен работать нормально):"
for i in $(seq 1 5); do
  RESPONSE=$(curl -s http://localhost:9090/ping)
  echo "   [$i] $RESPONSE"
done
echo ""

echo "3. Останавливаем v1 (scale=0)..."
kubectl scale deployment booking-service-v1 --replicas=0
echo "   Ждём завершения подов v1..."
kubectl wait --for=delete pod -l app=booking-service,version=v1 --timeout=60s 2>/dev/null
sleep 1

echo ""
echo "4. Тест ПОСЛЕ остановки v1 (трафик должен идти на v2):"
for i in $(seq 1 5); do
  RESPONSE=$(curl -s --max-time 5 http://localhost:9090/ping)
  echo "   [$i] $RESPONSE"
done
echo ""

echo "5. Восстанавливаем v1..."
kubectl scale deployment booking-service-v1 --replicas=1
echo "   v1 восстановлен."
