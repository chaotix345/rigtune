#!/usr/bin/env bash
# Runs a command up to 3 times, 30 s then 90 s apart (docs/v0.5/design/ws-ci.md). Only for steps that download; tests are
# never retried (a flake is re-run by hand, so an intermittent regression isn't hidden).
# With MAVEN_CENTRAL_FALLBACK=1, a try that Maven Central refused with 429 installs tools/ci/central-mirror.gradle in the
# Gradle user home's init.d and tries again at once: Central blocks a runner's egress IP for minutes (every 429 so far hit
# one leg while its siblings fetched the same file), so the rest of that job resolves through Google's mirror instead.
#   tools/ci/retry.sh ./gradlew --no-daemon prefetchDependencies
set -uo pipefail
if [ "$#" -eq 0 ]; then
	echo "usage: tools/ci/retry.sh <command> [args...]" >&2
	exit 2
fi
log=$(mktemp)
trap 'rm -f "$log"' EXIT
# TEMP proof: the mirror from the first try
if [ "${MAVEN_CENTRAL_FALLBACK:-}" = 1 ]; then mkdir -p "${GRADLE_USER_HOME:-$HOME/.gradle}/init.d"; cp "$(dirname "$0")/central-mirror.gradle" "${GRADLE_USER_HOME:-$HOME/.gradle}/init.d/"; fi
for wait in 30 90 0; do
	"$@" 2>&1 | tee "$log"
	status=${PIPESTATUS[0]}
	[ "$status" -eq 0 ] && exit 0
	if [ "$wait" -eq 0 ]; then
		exit "$status"
	fi
	init="${GRADLE_USER_HOME:-$HOME/.gradle}/init.d"
	if [ "${MAVEN_CENTRAL_FALLBACK:-}" = 1 ] && [ ! -e "$init/central-mirror.gradle" ] \
		&& grep -A1 "Could not GET 'https://repo.maven.apache.org/" "$log" | grep -q 'status code 429'; then
		mkdir -p "$init"
		cp "$(dirname "$0")/central-mirror.gradle" "$init/"
		echo "::warning::Maven Central answered 429; this job now resolves Central through Google's mirror (tools/ci/central-mirror.gradle)"
		continue
	fi
	echo "::warning::'$*' failed (exit $status); retrying in $wait s"
	sleep "$wait"
done
