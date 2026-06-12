#!/bin/bash
# Tunnel script for exposing local backend to internet (ePayco webhooks)
# Requires: Node.js (for localtunnel)
#
# Usage:
#   ./scripts/tunnel.sh                    # random subdomain
#   ./scripts/tunnel.sh -s reservas        # custom subdomain
#   ./scripts/tunnel.sh -p 8080            # custom port

SUBDOMAIN=""
PORT=8080

while getopts "s:p:" opt; do
  case $opt in
    s) SUBDOMAIN=$OPTARG ;;
    p) PORT=$OPTARG ;;
    *) echo "Usage: $0 [-s subdomain] [-p port]"; exit 1 ;;
  esac
done

if ! command -v lt &> /dev/null; then
  echo "Installing localtunnel..."
  npm install -g localtunnel
fi

echo "========================================="
echo "  Start your backend first:"
echo "  cd backend && mvn spring-boot:run"
echo "========================================="
echo ""
echo "Starting tunnel on http://localhost:$PORT ..."
echo ""

SUB_ARG=""
if [ -n "$SUBDOMAIN" ]; then
  SUB_ARG="--subdomain $SUBDOMAIN"
  export APP_BASE_URL="https://$SUBDOMAIN.loca.lt"
fi

lt --port "$PORT" $SUB_ARG
