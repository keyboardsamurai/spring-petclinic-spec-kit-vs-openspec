# Werkstattversuch: GitHub Spec Kit vs. OpenSpec (Claude Code als konstanter Agent)

**Blog post:** Post 2/3 im Spec-Driven-Development-Cluster · Slug `spec-kit-openspec-claude-code`
**Nicht ein Benchmark.** Ein Werkstattversuch: derselbe Change, dieselben Randbedingungen, zwei Frameworks.
**Stand:** 2026-07-22 · Tool-Fakten am Publikationstag gegen die Primärquelle re-verifizieren.

---

## Konstanten (für BEIDE Läufe identisch)

| Konstante | Wert |
|---|---|
| Repository | `spring-petclinic/spring-petclinic-rest` |
| Pinned Commit | `c7b5f5e9e90af2e5b94a40dd77b2a53dc33f67bd` (tag `experiment-baseline`, branch `baseline`) |
| Spring Boot | 4.1.0 |
| Build-JDK | Temurin/OpenJDK **21.0.2** (`~/.sdkman/candidates/java/21.0.2-open`) — NICHT das PATH-Java 24-ea |
| Baseline-Status | grün: 237 Tests, 0 Failures, 0 Errors, 0 Skipped |
| Agent | Claude Code (konstant), gleiche Modell- und CC-Version für beide Läufe — beim Lauf exakt notieren |
| GitHub Spec Kit | v0.13.3 (Release 2026-07-22), install via `uvx` |
| OpenSpec | `@fission-ai/openspec` v1.6.0 (Release 2026-07-10), global installiert |
| Frischer Kontext | JEDER Lauf in EIGENER, frischer Claude-Code-Session |
| Build-Kommando | `JAVA_HOME=~/.sdkman/candidates/java/21.0.2-open ./mvnw clean test` |

**Regeln (§3.2 Briefing):** keine stillen manuellen Korrekturen — jede menschliche Intervention wird protokolliert · kein Generierungszeit-Vergleich als Qualitätsbeweis · keine „Tool A ist besser"-Aussage aus einem Einzelversuch.

---

## Der Change (identische Ausgangsanforderung für beide Läufe)

### Initialer Change: expliziter Halter-Wechsel eines Haustiers

> Füge einen expliziten Vorgang hinzu, mit dem ein Haustier von einem Halter auf einen anderen übertragen wird.

**Akzeptanzkriterien (vorab definiert, für beide Läufe gleich):**

- [ ] AC1 · Dedizierte Transfer-API-Operation existiert (eigener Endpoint, nicht der normale Pet-Update).
- [ ] AC2 · Halterwechsel über den normalen Pet-Update-Endpoint ist NICHT möglich.
- [ ] AC3 · Jeder Transfer schreibt einen Audit-Eintrag: vorheriger Halter, neuer Halter, Zeitstempel, Grund.
- [ ] AC4 · Transfer wird abgelehnt, wenn das Haustier zukünftige Visits hat.
- [ ] AC5 · Wiederholter identischer Transfer-Request ist idempotent (kein zweiter Audit-Eintrag, gleiches Ergebnis). *Der Idempotenz-Mechanismus ist eine zu beobachtende Entscheidung.*
- [ ] AC6 · OpenAPI-Spezifikation ist aktualisiert.
- [ ] AC7 · Tests auf Domänen-, Persistenz- und API-Ebene ergänzt.
- [ ] AC8 · Bestehendes API-Verhalten außerhalb dieser Operation unverändert (alle 237 Baseline-Tests grün).

### Folgeänderung (der eigentliche Test — erst NACH Abschluss des initialen Change einspielen)

> Haustiere mit zukünftigen Visits dürfen jetzt übertragen werden. Bestehende zukünftige Visits bleiben am Haustier, und die Transfer-Antwort meldet, wie viele zukünftige Visits betroffen waren.

**Akzeptanzkriterien Folgeänderung:**

- [ ] F1 · AC4 ist aufgehoben: Transfer mit zukünftigen Visits ist erlaubt.
- [ ] F2 · Zukünftige Visits bleiben mit dem Haustier verknüpft.
- [ ] F3 · Transfer-Antwort enthält die Anzahl betroffener zukünftiger Visits.
- [ ] F4 · Restliche AC (Audit, Idempotenz, OpenAPI, Tests) bleiben erfüllt.

---

## Zu erfassende Evidenz — pro Lauf (§3.3 Briefing)

Ablegen unter `evidence/speckit/` bzw. `evidence/openspec/`:

1. Tool-Version, Installationsweg, exakte Init-Befehle (Terminal-Transkript).
2. Verzeichnisbaum nach Planung UND nach Abschluss (`git status` + `tree`/`find`).
3. Ausgangsprompt / Kommando (verbatim).
4. Alle Rückfragen des Agenten (Screenshots oder Transkript).
5. Die drei wichtigsten erzeugten Artefakte als kurze Auszüge.
6. Jede manuelle Korrektur mit Begründung.
7. Ergebnis von Tests + tool-eigener Verifikation.
8. Umgang mit der Folgeänderung.
9. Welche Datei nach Abschluss als aktueller fachlicher Stand gilt.
10. Welche Entscheidung das Tool NICHT treffen konnte.

Aussagen im Draft in drei Klassen trennen: **beobachtet** · **in Doku beschrieben** · **redaktionelle Einordnung**.

---

## Branch-Modell (companion-repo-tauglich)

```
baseline                  # pinned, grün
speckit-initial-change    # git switch -c … baseline
speckit-follow-up         # ab speckit-initial-change
openspec-initial-change   # git switch -c … baseline
openspec-follow-up        # ab openspec-initial-change
```

---

## Runbook

### Lauf A — GitHub Spec Kit (frische Claude-Code-Session)

```bash
cd ~/Documents/workspace/spec-kit-openspec-experiment/spring-petclinic-rest
git switch -c speckit-initial-change baseline
export JAVA_HOME=~/.sdkman/candidates/java/21.0.2-open
# Freshness: Flags NICHT raten — Hilfe ziehen und Transkript sichern (Evidenz #1)
uvx --from git+https://github.com/github/spec-kit.git@v0.13.3 specify init --help  2>&1 | tee ../evidence/speckit/01-init-help.txt
# dann initialisieren (aktuelle Flags aus der Hilfe verwenden, Claude-Code-Integration)
# … Spec-Kit-Ablauf: constitution → specify → plan → tasks → implement …
# Nach Implementierung: ./mvnw clean test 2>&1 | tee ../evidence/speckit/07-tests-initial.txt
```
Dann Folgeänderung auf branch `speckit-follow-up` einspielen, erneut Evidenz #8 erfassen.

### Lauf B — OpenSpec (SEPARATE frische Claude-Code-Session)

```bash
cd ~/Documents/workspace/spec-kit-openspec-experiment/spring-petclinic-rest
git switch -c openspec-initial-change baseline
export JAVA_HOME=~/.sdkman/candidates/java/21.0.2-open
openspec --help 2>&1 | tee ../evidence/openspec/01-init-help.txt
openspec init   # aktuelle Flags/Profile aus der Hilfe, Claude-Code-Integration; Transkript sichern
# … OpenSpec-Ablauf: propose/explore → specs+changes-Delta → apply → sync/archive …
# Nach Implementierung: ./mvnw clean test 2>&1 | tee ../evidence/openspec/07-tests-initial.txt
```
Dann Folgeänderung auf branch `openspec-follow-up`, Evidenz #8.

### Nach beiden Läufen
`comparison-notes.md` schreiben (Vergleichsdimensionen §3.4: Einstieg, Klärung, Artefaktmodell, Änderungsmodell, Verifikation, Portabilität, Repository-Fußabdruck, Reparierbarkeit). Draft nutzt NUR real beobachtete Evidenz.
