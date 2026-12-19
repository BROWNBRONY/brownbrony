#!/bin/bash

echo "================================"
echo "Hello from GitHub Actions!"
echo "================================"

echo "Current user:"
whoami

echo "Current directory:"
pwd

echo "Operating system:"
uname -a

echo "Script execution completed."
if [ 1 -eq 1 ]; then
    echo "Syntax test"
fi
