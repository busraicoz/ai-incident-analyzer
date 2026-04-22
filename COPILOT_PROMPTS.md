# GitHub Copilot CLI - AI Incident Analysis
Analyze `logs.json` using GitHub Copilot CLI.
---

## Install GitHub CLI

### macOS
```bash
brew install gh
```

### Windows
```bash
winget install --id GitHub.cli
```

---

## Install Copilot CLI Extension

```bash
gh auth login
gh extension install github/gh-copilot
```

---
## Step 5: Spike Detection
Detect if there's an abnormal error spike (threshold: >5 errors).
```bash
gh copilot -p "Count ERROR level logs. Is there a spike (>5 errors)? Return JSON: {errorCount: X, spikeDetected: true/false}" < logs.json
```
---
## Step 6: Log Retrieval
Retrieve failure logs containing: timeout, retry, deadlock, connection.
```bash
gh copilot -p "Filter ERROR logs containing: timeout, retry, deadlock, connection. Return as JSON array." < logs.json
```
---
## Step 7: Incident Analyzer Connectivity
Verify Gemini can analyze logs and return structured response.
```bash
gh copilot -p "Analyze these logs. Identify: affected service, likely root cause, suggested remediation. Return JSON." < logs.json
```
---
## Step 8: Incident Analysis (RCA)
Full Root Cause Analysis with severity and confidence.
```bash
gh copilot -p "Act as Senior SRE. For each ERROR log identify: service, rootCause, remediation, severity (SEV1/SEV2/SEV3), confidence (0-1). Return JSON." < logs.json
```
