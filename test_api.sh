#!/bin/bash

# Test script for AI Recommendation API
# Run this after starting the Spring Boot application

API_URL="http://localhost:8080"
ENDPOINT="/api/foods/recommend/budget"

echo "==================================="
echo "🤖 Testing AI Recommendation API"
echo "==================================="
echo ""

# Test 1: Small budget
echo "📋 Test 1: Small budget (50,000 VND)"
echo "Request: budget=50000, numberOfPeople=1"
echo ""

curl -X POST "${API_URL}${ENDPOINT}" \
  -H "Content-Type: application/json" \
  -d '{
    "budget": 50000,
    "numberOfPeople": 1,
    "preferences": "balance"
  }' \
  -w "\nHTTP Status: %{http_code}\n" \
  | jq '.'

echo ""
echo "---"
echo ""

# Test 2: Medium budget
echo "📋 Test 2: Medium budget (150,000 VND)"
echo "Request: budget=150000, numberOfPeople=2"
echo ""

curl -X POST "${API_URL}${ENDPOINT}" \
  -H "Content-Type: application/json" \
  -d '{
    "budget": 150000,
    "numberOfPeople": 2,
    "preferences": "balance"
  }' \
  -w "\nHTTP Status: %{http_code}\n" \
  | jq '.'

echo ""
echo "---"
echo ""

# Test 3: Large budget
echo "📋 Test 3: Large budget (500,000 VND)"
echo "Request: budget=500000, numberOfPeople": 4"
echo ""

curl -X POST "${API_URL}${ENDPOINT}" \
  -H "Content-Type: application/json" \
  -d '{
    "budget": 500000,
    "numberOfPeople": 4,
    "preferences": "balance"
  }' \
  -w "\nHTTP Status: %{http_code}\n" \
  | jq '.'

echo ""
echo "---"
echo ""

# Test 4: Invalid budget (should fail)
echo "📋 Test 4: Invalid budget (0 - should fail)"
echo "Request: budget=0"
echo ""

curl -X POST "${API_URL}${ENDPOINT}" \
  -H "Content-Type: application/json" \
  -d '{
    "budget": 0,
    "numberOfPeople": 1,
    "preferences": "balance"
  }' \
  -w "\nHTTP Status: %{http_code}\n" \
  | jq '.'

echo ""
echo "==================================="
echo "✅ Tests completed!"
echo "==================================="
