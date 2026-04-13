#!/bin/bash

echo "=== Проверка установки Istio ==="

echo ""
echo "1. Поды Istio в namespace istio-system:"
kubectl get pods -n istio-system

echo ""
echo "2. Istio-инъекция в default namespace:"
INJECTION=$(kubectl get namespace default -o jsonpath='{.metadata.labels.istio-injection}' 2>/dev/null)
if [ "$INJECTION" = "enabled" ]; then
  echo "   istio-injection=enabled (OK)"
else
  echo "   istio-injection НЕ включена! Выполните: kubectl label namespace default istio-injection=enabled"
fi

echo ""
echo "3. Поды booking-service (должны иметь 2/2 — с sidecar Envoy):"
kubectl get pods -l app=booking-service

echo ""
echo "4. Istio ресурсы:"
echo "   VirtualServices:"
kubectl get virtualservices
echo "   DestinationRules:"
kubectl get destinationrules
echo "   EnvoyFilters:"
kubectl get envoyfilters
