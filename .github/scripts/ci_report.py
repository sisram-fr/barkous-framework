#!/usr/bin/env python3
"""
Quality report of the CI. Each job writes one Markdown section in ci-report/<order>-<name>.md;
the "report" job joins them into the run summary and into one comment on the pull request,
updated on each run.

  ci_report.py spotless <exit code>                Format (Spotless)
  ci_report.py junit <folder or xml file>...       Tests
  ci_report.py jacoco <jacocoTestReport.xml>...    Coverage, all modules together
  ci_report.py diffcover <diff-cover.json> <min>   Coverage of the lines changed by the pull request
  ci_report.py semgrep <semgrep.json>              Static analysis
  ci_report.py sonarqube <state> [<report-task.txt> <url>]
                                                   SonarQube quality gate (develop only); with the
                                                   report of the analysis: failed conditions,
                                                   main measures and a link to the dashboard
  ci_report.py merge <folder> <title>              Full report and pull request comment

Standard library only. A missing or broken report gives an "unavailable" section, not a failure:
the result of the tool itself is what counts.
"""
import base64
import collections
import glob
import json
import os
import sys
import time
import urllib.parse
import urllib.request
import xml.etree.ElementTree as ET

COVERAGE_TARGET = 70  # % of lines: only changes the colour of the section


def pct(covered, total):
    return round(100 * covered / total, 1) if total else 0.0


def unavailable(title, error):
    return f"## ⚪ {title}\n> Report unavailable: {error}\n"


def table(header, rows):
    lines = ["| " + " | ".join(header) + " |", "|" + "---|" * len(header)]
    lines += ["| " + " | ".join(str(cell) for cell in row) + " |" for row in rows]
    return "\n".join(lines) + "\n"


def escape(text):
    return str(text).replace("|", "\\|")


def spotless(exit_code):
    if str(exit_code) == "0":
        return "## ✅ Format (Spotless): the code is formatted\n"
    return "## 🔴 Format (Spotless): run `./gradlew spotlessApply` and commit the result\n"


def junit(*paths):
    title = "Tests"
    files = []
    for path in paths:
        if os.path.isdir(path):
            files += glob.glob(os.path.join(path, "**", "*.xml"), recursive=True)
        else:
            files += glob.glob(path, recursive=True)
    if not files:
        return unavailable(title, "no JUnit file")
    total = failed = skipped = 0
    duration = 0.0
    failures = []
    for file in files:
        try:
            root = ET.parse(file).getroot()
        except ET.ParseError:
            continue
        for case in root.iter("testcase"):
            total += 1
            duration += float(case.get("time") or 0)
            problem = case.find("failure")
            if problem is None:
                problem = case.find("error")
            if case.find("skipped") is not None:
                skipped += 1
            elif problem is not None:
                failed += 1
                message = (problem.get("message") or problem.text or "").strip().splitlines()
                failures.append(
                    (case.get("classname") or "", case.get("name") or "", message[0][:150] if message else "")
                )
    passed = total - failed - skipped
    icon = "✅" if not failed else "🔴"
    out = f"## {icon} {title}: {passed} of {total} passed\n"
    out += table(["Passed", "Failed", "Skipped", "Time"], [(passed, failed, skipped, f"{duration:.0f} s")])
    if failures:
        out += "\n### 🔴 Failures\n" + table(
            ["Class", "Test", "Message"],
            [(f"`{escape(c)}`", escape(n), escape(m)) for c, n, m in failures[:30]],
        )
    return out


def jacoco(*paths):
    title = "Coverage"
    files = [f for path in paths for f in glob.glob(path, recursive=True)]
    if not files:
        return unavailable(title, "no JaCoCo report")
    labels = [("LINE", "Lines"), ("BRANCH", "Branches"), ("METHOD", "Methods"), ("INSTRUCTION", "Instructions")]
    totals = collections.defaultdict(lambda: [0, 0])
    modules = []
    for file in sorted(files):
        try:
            root = ET.parse(file).getroot()
        except Exception as error:  # noqa: BLE001
            return unavailable(title, error)
        counters = {c.get("type"): (int(c.get("covered")), int(c.get("missed"))) for c in root.findall("counter")}
        for key, _ in labels:
            covered, missed = counters.get(key, (0, 0))
            totals[key][0] += covered
            totals[key][1] += missed
        covered, missed = counters.get("LINE", (0, 0))
        modules.append((f"`{root.get('name')}`", f"{pct(covered, covered + missed)}%"))
    covered, missed = totals["LINE"]
    lines_pct = pct(covered, covered + missed)
    icon = "🟢" if lines_pct >= COVERAGE_TARGET else "🔴"
    out = f"## {icon} {title}: {lines_pct}% of the lines (target {COVERAGE_TARGET}%)\n"
    out += table(
        ["Measure", "Covered", "Total", "%"],
        [(label, totals[key][0], sum(totals[key]), f"**{pct(totals[key][0], sum(totals[key]))}%**")
         for key, label in labels],
    )
    out += "\n" + table(["Module", "Lines"], modules)
    return out


def diffcover(path, threshold):
    """JSON report of diff-cover: coverage of the lines changed by the pull request only."""
    title = "Coverage of the new code"
    try:
        report = json.load(open(path, encoding="utf-8"))
    except Exception as error:  # noqa: BLE001
        return unavailable(title, error)
    total = report["total_num_lines"]
    if not total:
        return f"## ✅ {title}: no measured line in the changes\n"
    covered = round(report["total_percent_covered"], 1)
    icon = "✅" if covered >= float(threshold) else "🔴"
    out = f"## {icon} {title}: {covered}% of {total} changed lines (minimum {threshold}%)\n"
    files = sorted(
        ((f, s) for f, s in report["src_stats"].items() if s["violation_lines"]),
        key=lambda item: len(item[1]["violation_lines"]),
        reverse=True,
    )
    if files:
        out += table(
            ["File", "Covered", "Lines without test"],
            [
                (
                    f"`{f}`",
                    f"{round(s['percent_covered'], 1)}%",
                    ", ".join(map(str, s["violation_lines"][:15])) + ("..." if len(s["violation_lines"]) > 15 else ""),
                )
                for f, s in files[:20]
            ],
        )
    return out


def semgrep(path):
    title = "Static analysis (Semgrep)"
    try:
        results = json.load(open(path, encoding="utf-8"))["results"]
    except Exception as error:  # noqa: BLE001
        return unavailable(title, error)
    order = ("ERROR", "WARNING", "INFO")
    severity = collections.Counter(r["extra"]["severity"] for r in results)
    icon = "✅" if not results else ("🔴" if severity.get("ERROR") else "🟡")
    out = f"## {icon} {title}: {len(results)} finding(s)\n"
    if results:
        out += table(["Severity", "Count"], [(s, severity.get(s, 0)) for s in order])
        top = sorted(results, key=lambda r: order.index(r["extra"]["severity"]) if r["extra"]["severity"] in order else 3)
        out += "\n" + table(
            ["Severity", "File", "Rule"],
            [
                (r["extra"]["severity"], f"`{r['path']}:{r['start']['line']}`", f"`{r['check_id'].split('.')[-1]}`")
                for r in top[:20]
            ],
        )
        out += "\nOnly new ERROR and WARNING findings block a pull request.\n"
    return out


SONAR_API = "http://127.0.0.1:9000/api"  # local end of the Cloudflare Access tunnel
SONAR_MEASURES = [
    ("Issues", "violations", ""),
    ("Security hotspots", "security_hotspots", ""),
    ("Coverage", "coverage", "%"),
    ("Duplications", "duplicated_lines_density", "%"),
    ("Lines of code", "ncloc", ""),
]


def sonarqube(state, task_file=None, dashboard=""):
    """state: the outcome of the analysis step (success, failure), unreachable or not-set-up.

    With the report-task.txt of the analysis, the section also reads the server (SONAR_TOKEN,
    through the tunnel): failed conditions of the quality gate, main measures, dashboard link.
    """
    title = "SonarQube (develop only)"
    states = {
        "success": "✅ {}: the quality gate passed",
        "failure": "🔴 {}: the quality gate failed, or the analysis broke (see the log of the job)",
        "unreachable": "⚪ {}: the server could not be reached, no analysis",
        "not-set-up": "⚪ {}: secrets or the SONAR_CI_HOSTNAME variable are missing, no analysis",
    }
    out = "## " + states.get(state, "⚪ {}: no result (" + escape(state) + ")").format(title) + "\n"
    if task_file:
        out += sonarqube_details(task_file, dashboard)
    return out


def sonarqube_details(task_file, dashboard):
    try:
        with open(task_file, encoding="utf-8") as file:
            task = dict(line.split("=", 1) for line in file.read().splitlines() if "=" in line)
        key = task["projectKey"]
    except (OSError, KeyError) as error:
        return f"> Details unavailable: no report of the analysis ({escape(error)})\n"
    token = base64.b64encode(f"{os.environ.get('SONAR_TOKEN', '')}:".encode()).decode()

    def call(path, **params):
        url = f"{SONAR_API}/{path}?{urllib.parse.urlencode(params)}"
        request = urllib.request.Request(url, headers={"Authorization": f"Basic {token}"})
        # The URL is always the local end of the tunnel to SonarQube
        with urllib.request.urlopen(request, timeout=30) as response:  # nosemgrep
            return json.loads(response.read())

    out = ""
    try:
        # The server processes the report after the scanner ends: wait at most 5 minutes
        if "ceTaskId" in task:
            for _ in range(60):
                if call("ce/task", id=task["ceTaskId"])["task"]["status"] in ("SUCCESS", "FAILED", "CANCELED"):
                    break
                time.sleep(5)
        # Community edition: one branch only, so no branch parameter
        status = call("qualitygates/project_status", projectKey=key)["projectStatus"]
        metrics = ",".join(metric for _, metric, _ in SONAR_MEASURES)
        found = call("measures/component", component=key, metricKeys=metrics)["component"]["measures"]
    except Exception as error:  # noqa: BLE001
        return f"> Details unavailable: {escape(error)}\n"

    values = {m["metric"]: m.get("value") for m in found}
    out += table(
        [label for label, _, _ in SONAR_MEASURES],
        [[f"{values[m]}{unit}" if values.get(m) else "-" for _, m, unit in SONAR_MEASURES]],
    )
    failed = [c for c in status.get("conditions", []) if c.get("status") == "ERROR"]
    if failed:
        out += "\n### 🔴 Failed conditions\n" + table(
            ["Measure", "Value", "Threshold"],
            [(f"`{c['metricKey']}`", c.get("actualValue", "-"), f"{c['comparator']} {c['errorThreshold']}") for c in failed],
        )
    if dashboard:
        link = f"{dashboard.rstrip('/')}/dashboard?{urllib.parse.urlencode({'id': key})}"
        out += f"\n[Open the SonarQube dashboard]({link})\n"
    return out


def merge(directory, title):
    sections = [open(f, encoding="utf-8").read() for f in sorted(glob.glob(os.path.join(directory, "*.md")))]
    server = os.environ.get("GITHUB_SERVER_URL", "")
    repository = os.environ.get("GITHUB_REPOSITORY", "")
    run_url = f"{server}/{repository}/actions/runs/{os.environ.get('GITHUB_RUN_ID', '')}"
    marker = f"<!-- barkous-ci-report:{title} -->"
    body = f"{marker}\n# 📋 {title}: quality report\n\n" + "\n".join(sections)
    body += f"\n---\n[Details of the run and reports]({run_url})\n"
    write_summary(body)
    comment_on_pr(body, marker)
    return ""


def comment_on_pr(body, marker):
    """Creates or updates the report comment of the pull request. Skipped outside a pull request."""
    event_path = os.environ.get("GITHUB_EVENT_PATH")
    token = os.environ.get("GITHUB_TOKEN")
    if not event_path or not token:
        return
    pull_request = json.load(open(event_path, encoding="utf-8")).get("pull_request")
    if not pull_request:
        return
    api = f"{os.environ.get('GITHUB_API_URL', 'https://api.github.com')}/repos/{os.environ['GITHUB_REPOSITORY']}"
    headers = {
        "Authorization": f"Bearer {token}",
        "Accept": "application/vnd.github+json",
        "X-GitHub-Api-Version": "2022-11-28",
    }

    def call(method, url, data=None):
        request = urllib.request.Request(
            url, method=method, headers=headers, data=json.dumps(data).encode() if data is not None else None
        )
        # The URL is always the GitHub API of this repository
        with urllib.request.urlopen(request) as response:  # nosemgrep
            return json.loads(response.read() or b"null")

    try:
        comments = call("GET", f"{api}/issues/{pull_request['number']}/comments?per_page=100")
        existing = next((c for c in comments if marker in (c.get("body") or "")), None)
        if existing:
            call("PATCH", f"{api}/issues/comments/{existing['id']}", {"body": body})
        else:
            call("POST", f"{api}/issues/{pull_request['number']}/comments", {"body": body})
    except Exception as error:  # noqa: BLE001 - a pull request from a fork has a read-only token
        print(f"Pull request comment not written: {error}")


def write_summary(text):
    summary = os.environ.get("GITHUB_STEP_SUMMARY")
    if summary:
        with open(summary, "a", encoding="utf-8") as file:
            file.write(text + "\n")


COMMANDS = {
    "spotless": spotless,
    "junit": junit,
    "jacoco": jacoco,
    "diffcover": diffcover,
    "semgrep": semgrep,
    "sonarqube": sonarqube,
    "merge": merge,
}

if __name__ == "__main__":
    sys.stdout.reconfigure(encoding="utf-8")
    if len(sys.argv) < 2 or sys.argv[1] not in COMMANDS:
        sys.exit(__doc__)
    section = COMMANDS[sys.argv[1]](*sys.argv[2:])
    if section:
        print(section)
