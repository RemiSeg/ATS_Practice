#!/usr/bin/env bash
set -e

echo "Checking Ollama..."

if curl -s http://localhost:11434/api/tags > /dev/null; then
  echo "Ollama already running."
else
  echo "Starting Ollama..."
  nohup ollama serve > ollama.log 2>&1 &
  sleep 3
fi

if ! ollama list | grep -q "llama3.2"; then
  echo "Pulling llama3.2..."
  ollama pull llama3.2
fi