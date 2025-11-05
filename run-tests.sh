#!/bin/bash

# Script para executar os testes do projeto Test Doubles Demo

echo "=========================================="
echo "Test Doubles Demo - ICSE 2022"
echo "=========================================="
echo ""
echo "Executando testes unitários..."
echo ""

# Executar testes
./gradlew test --console=plain

echo ""
echo "=========================================="
echo "Testes concluídos!"
echo "=========================================="
echo ""
echo "Para ver o relatório completo, abra:"
echo "app/build/reports/tests/testDebugUnitTest/index.html"
echo ""
