.PHONY: help install start-app start-server stop-server run run-retrofit-room run-retrofit-sqldelight run-ktor-room run-ktor-sqldelight test lint cleanup

help:
	@echo "Targets:"
	@printf "  %-30s %s\n" \
		"install" "adb reverse + build and install debug APK" \
		"start-app" "Launch app on connected device" \
		"start-server" "Restart Go API server and forward port to connected devices" \
		"stop-server" "Stop Go API server" \
		"run" "Full flow: stop -> start-server (bg) -> install -> start-app" \
		"run-retrofit-room" "Run with Retrofit + Room (default)" \
		"run-retrofit-sqldelight" "Run with Retrofit + SQLDelight" \
		"run-ktor-room" "Run with Ktor + Room" \
		"run-ktor-sqldelight" "Run with Ktor + SQLDelight" \
		"test" "Run Android unit tests + Go server tests" \
		"lint" "Run Android lint checks" \
		"cleanup" "Delete all build artifacts"

install:
	@adb reverse tcp:8443 tcp:8443 > /dev/null 2>&1 || true
	@echo "Building and installing APK..."
	@./gradlew installDebug -q -PAPI_BASE_URL=https://localhost:8443/

start-app:
	@adb -s $$(adb devices | awk 'NR>1 && $$1!="" {print $$1; exit}') shell am start -n com.nisrulz.example.spacexapi/.presentation.features.MainActivity > /dev/null 2>&1

start-server: stop-server
	@devices=$$(adb devices | awk 'NR > 1 && $$2 == "device" { print $$1 }'); \
	if [ -n "$$devices" ]; then \
		for device in $$devices; do \
			echo "Forwarding API port to $$device..."; \
			adb -s "$$device" reverse tcp:8443 tcp:8443 || exit $$?; \
		done; \
	else \
		echo "No Android emulator or physical device connected; skipping adb reverse."; \
	fi
	@echo "Starting Go API server on :8443..."
	@cd api-server && go run . 2>/dev/null

stop-server:
	@server_pids=$$(lsof -tiTCP:8443 -sTCP:LISTEN); \
	if [ -n "$$server_pids" ]; then \
		echo "Stopping existing Go API server on :8443..."; \
		kill $$server_pids 2>/dev/null || true; \
		for attempt in 1 2 3 4 5; do \
			if ! lsof -tiTCP:8443 -sTCP:LISTEN >/dev/null 2>&1; then exit 0; fi; \
			sleep 1; \
		done; \
		server_pids=$$(lsof -tiTCP:8443 -sTCP:LISTEN); \
		if [ -n "$$server_pids" ]; then kill -9 $$server_pids 2>/dev/null || true; fi; \
		if lsof -tiTCP:8443 -sTCP:LISTEN >/dev/null 2>&1; then \
			echo "Could not stop server listening on :8443" >&2; \
			exit 1; \
		fi; \
	fi

run:
	@scripts/run.sh

run-retrofit-room:
	@scripts/run.sh -PNETWORK_IMPL=retrofit -PSTORAGE_IMPL=room

run-retrofit-sqldelight:
	@scripts/run.sh -PNETWORK_IMPL=retrofit -PSTORAGE_IMPL=sqldelight

run-ktor-room:
	@scripts/run.sh -PNETWORK_IMPL=ktor -PSTORAGE_IMPL=room

run-ktor-sqldelight:
	@scripts/run.sh -PNETWORK_IMPL=ktor -PSTORAGE_IMPL=sqldelight

test:
	@echo "Running Android unit tests..."
	@./gradlew testDebugUnitTest -q
	@echo "Running Go server tests..."
	@cd api-server && go test -count=1 ./...
	@if adb devices | grep -q "device$$"; then \
		echo "Running Maestro UI tests..."; \
		scripts/run_maestro.sh; \
	else \
		echo "Skipping Maestro tests (no device connected)"; \
	fi

lint:
	@echo "Running Android lint..."
	@./gradlew lint -q

cleanup:
	@echo "Cleaning Android build artifacts..."
	@./gradlew clean -q
	@echo "Cleaning Go server binary..."
	@cd api-server && go clean
