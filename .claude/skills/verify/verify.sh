#!/usr/bin/env bash
# Runs every check that must pass before a change is called "done".
# Usage: .claude/skills/verify/verify.sh [--skip-build] [--skip-docs] [base]
# base: the branch to compare with for the changed files (default: origin/develop).
set -u

SKIP_BUILD=0
SKIP_DOCS=0
BASE=origin/develop
for arg in "$@"; do
    case "$arg" in
        --skip-build) SKIP_BUILD=1 ;;
        --skip-docs) SKIP_DOCS=1 ;;
        *) BASE="$arg" ;;
    esac
done

ROOT=$(git rev-parse --show-toplevel)
cd "$ROOT" || exit 1
FAILED=()

step() { printf '\n==== %s ====\n' "$1"; }

# Files changed against the base, committed or not, that still exist.
changed_files() {
    { git diff --name-only "$BASE"...HEAD; git diff --name-only HEAD; git ls-files --others --exclude-standard; } \
        | sort -u | while read -r f; do [ -f "$f" ] && printf '%s\n' "$f"; done
}

step "Docker"
if docker info >/dev/null 2>&1; then
    DOCKER=1
    echo "Docker is running."
else
    DOCKER=0
    echo "Docker is NOT running: the backend contract tests are skipped, the example API tests fail, gitleaks cannot run."
    FAILED+=("docker")
fi

if [ "$SKIP_BUILD" -eq 0 ]; then
    step "Gradle: clean build --no-build-cache"
    if ./gradlew clean build --no-build-cache; then
        echo "Build passed."
    else
        FAILED+=("gradle build")
    fi
    step "Tests"
    find . -path '*/build/test-results/*' -name 'TEST-*.xml' -print0 \
        | xargs -0 grep -h -o '<testsuite [^>]*>' \
        | awk '
            { for (i = 1; i <= NF; i++) {
                if (match($i, /^tests="[0-9]+"/))    { t += substr($i, 8) + 0 }
                if (match($i, /^failures="[0-9]+"/)) { f += substr($i, 11) + 0 }
                if (match($i, /^errors="[0-9]+"/))   { e += substr($i, 9) + 0 }
                if (match($i, /^skipped="[0-9]+"/))  { s += substr($i, 10) + 0 }
            } }
            END { printf "%d tests, %d failures, %d errors, %d skipped\n", t, f, e, s }'
fi

if [ "$SKIP_DOCS" -eq 0 ]; then
    step "Docs: Antora build (no warning allowed)"
    if (cd docs && npm ci --no-audit --no-fund && npm run build); then
        echo "Docs built with no warning."
    else
        FAILED+=("docs build")
    fi
fi

step "Long dash (U+2014) in the changed files"
DASH=$(printf '\xe2\x80\x94')
HITS=$(changed_files | grep -v -E '(\.min\.js|\.woff2|\.png|\.jpg|\.svg|\.jar)$' \
    | while read -r f; do grep -n -F "$DASH" "$f" /dev/null; done)
if [ -n "$HITS" ]; then
    echo "$HITS"
    FAILED+=("long dash")
else
    echo "None."
fi

step "gitleaks on the changed files"
if [ "$DOCKER" -eq 1 ]; then
    TMP=$(mktemp -d)
    changed_files | while read -r f; do mkdir -p "$TMP/$(dirname "$f")"; cp "$f" "$TMP/$f"; done
    cp .gitleaks.toml "$TMP/.gitleaks.toml"
    TMP_WIN=$(cd "$TMP" && pwd -W 2>/dev/null || pwd)
    if MSYS_NO_PATHCONV=1 docker run --rm -v "$TMP_WIN:/scan" ghcr.io/gitleaks/gitleaks:v8.30.1 \
        dir /scan --config /scan/.gitleaks.toml --no-banner --redact; then
        echo "No leak."
    else
        FAILED+=("gitleaks")
    fi
    rm -rf "$TMP"
else
    echo "Skipped: Docker is not running."
fi

step "Summary"
if [ ${#FAILED[@]} -eq 0 ]; then
    echo "All checks passed."
else
    echo "Failed or not run: ${FAILED[*]}"
    exit 1
fi
