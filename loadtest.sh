#!/usr/bin/env bash
set -euo pipefail

BOOK_ID="${1:-1}"
REQUEST_COUNT="${2:-50}"

# Distribute load across 3 instances
TARGET_PORTS=(8081 8083 8084)

echo "== Load Test Started =="
echo "BookId=$BOOK_ID Requests=$REQUEST_COUNT"
echo "Ports=${TARGET_PORTS[*]}"
echo

temp_dir="$(mktemp -d)"
success_log="$temp_dir/success.txt"
conflict_log="$temp_dir/conflict.txt"
error_log="$temp_dir/other.txt"

touch "$success_log" "$conflict_log" "$error_log"

execute_request() {
  local index="$1"
  local port="${TARGET_PORTS[$((index % 3))]}"
  local target_url="http://localhost:${port}/api/books/${BOOK_ID}/borrow"

  # -s: silent, -o: body in file, -w: status code
  local response_body_file="$temp_dir/body_$index.json"
  local http_status
  http_status="$(curl -s -o "$response_body_file" -w "%{http_code}" -X POST "$target_url" || true)"

  if [[ "$http_status" == "200" ]]; then
    echo "$port $http_status $(cat "$response_body_file")" >> "$success_log"
  elif [[ "$http_status" == "409" ]]; then
    echo "$port $http_status $(cat "$response_body_file")" >> "$conflict_log"
  else
    echo "$port $http_status $(cat "$response_body_file" 2>/dev/null || echo '')" >> "$error_log"
  fi
}

pids=()
for i in $(seq 1 "$REQUEST_COUNT"); do
  execute_request "$i" &
  pids+=($!)
done

for pid in "${pids[@]}"; do
  wait "$pid"
done

echo "== Test Results =="
echo "Success (200):  $(wc -l < "$success_log")"
echo "Conflict (409): $(wc -l < "$conflict_log")"
echo "Other:          $(wc -l < "$error_log")"
echo
echo "Detail files: $temp_dir"
echo " - success.txt  : Successful requests"
echo " - conflict.txt : Stock depleted (expected)"
echo " - other.txt    : Errors to diagnose"