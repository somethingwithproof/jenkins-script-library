<!-- translations:start -->
**Languages:** [English](../../../README.md) · **Deutsch** · [Español](../es/README.md) · [Français](../fr/README.md) · [Português (BR)](../pt-BR/README.md) · [Русский](../ru/README.md) · [日本語](../ja/README.md) · [한국어](../ko/README.md) · [简体中文](../zh-CN/README.md) · [العربية](../ar/README.md) · [हिन्दी](../hi/README.md)

<details>
<summary>All 48 languages (Tier 1, Africa, Asia, Balkans)</summary>

- **Tier 1:** [English](../../../README.md) · **Deutsch** · [Español](../es/README.md) · [Français](../fr/README.md) · [Italiano](../it/README.md) · [Português (BR)](../pt-BR/README.md) · [Nederlands](../nl/README.md) · [Русский](../ru/README.md) · [Українська](../uk/README.md) · [日本語](../ja/README.md) · [한국어](../ko/README.md) · [简体中文](../zh-CN/README.md) · [繁體中文](../zh-TW/README.md) · [العربية](../ar/README.md) · [हिन्दी](../hi/README.md) · [Polski](../pl/README.md) · [Türkçe](../tr/README.md) · [Svenska](../sv/README.md) · [Tiếng Việt](../vi/README.md) · [Bahasa Indonesia](../id/README.md)
- **Africa:** [Afrikaans](../af-ZA/README.md) · [አማርኛ](../am-ET/README.md) · [العربية (مصر)](../ar-EG/README.md) · [العربية (المغرب)](../ar-MA/README.md) · [Français (Maroc)](../fr-MA/README.md) · [Français (Sénégal)](../fr-SN/README.md) · [Hausa](../ha-NG/README.md) · [Igbo](../ig-NG/README.md) · [Malagasy](../mg-MG/README.md) · [Kinyarwanda](../rw-RW/README.md) · [Soomaali](../so-SO/README.md) · [Kiswahili](../sw-KE/README.md) · [isiXhosa](../xh-ZA/README.md) · [Yorùbá](../yo-NG/README.md) · [isiZulu](../zu-ZA/README.md)
- **Asia:** [বাংলা](../bn/README.md) · [فارسی](../fa/README.md) · [עברית](../he/README.md) · [मराठी](../mr/README.md) · [தமிழ்](../ta/README.md) · [తెలుగు](../te/README.md) · [ไทย](../th/README.md) · [اردو](../ur/README.md) · [Bahasa Melayu](../ms/README.md) · [Filipino](../fil/README.md)
- **Balkans:** [Bosanski](../bs/README.md) · [Hrvatski](../hr/README.md) · [Српски](../sr/README.md)

</details>
<!-- translations:end -->

Die englische [README](../../../README.md) ist die maßgebliche Fassung.

# Jenkins Script Library

[![CI](https://github.com/somethingwithproof/jenkins-script-library/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/somethingwithproof/jenkins-script-library/actions/workflows/ci.yml)
[![Quality Gate](https://sonarcloud.io/api/project_badges/measure?project=somethingwithproof_jenkins-script-library&metric=alert_status)](https://sonarcloud.io/summary/new_code?id=somethingwithproof_jenkins-script-library)
[![Release](https://img.shields.io/github/v/release/somethingwithproof/jenkins-script-library)](https://github.com/somethingwithproof/jenkins-script-library/releases)
[![License](https://img.shields.io/badge/license-MIT-blue)](../../../LICENSE)
[![OpenSSF Scorecard](https://api.scorecard.dev/projects/github.com/somethingwithproof/jenkins-script-library/badge)](https://scorecard.dev/viewer/?uri=github.com/somethingwithproof/jenkins-script-library)

**Betreiben Sie Jenkins wie ein Produkt, nicht wie einen Haufen Script-Console-Schnipsel.** Prüfen Sie Ihren Controller, halten Sie fest, was Sie gebaut haben, sichern Sie seine zentrale Konfiguration und setzen Sie Spot-Kapazität ein, direkt aus einem `Jenkinsfile`.

`jenkins-script-library` gibt Jenkins-Administratoren und Platform Engineers 18 sofort aufrufbare Pipeline-Steps und mehr als 25 Konsolenskripte an die Hand, für AWS, Azure, Google Cloud, Kubernetes und Oracle Cloud. Zu kompilieren gibt es nichts: Verbinden Sie ein aktuelles Jenkins LTS mit diesem Repository und rufen Sie die Steps einfach auf.

## Bereit für 2027

Jenkins [beendet die Java-21-Unterstützung im September 2027](https://www.jenkins.io/doc/book/platform-information/support-policy-java/), und [nach dem 10. Februar 2027 erscheinen keine Helm-3-Releases mehr](https://helm.sh/blog/helm-v3-end-of-life). Kommen Sie beidem zuvor:

- **Finden Sie veraltetes Java, bevor es ein Upgrade zum Scheitern bringt.** `auditJavaRuntimes` prüft den Controller und jeden verbundenen Agent gegen die Jenkins-Support-Richtlinie.
- **Wissen Sie genau, was auf Ihrem Controller läuft.** `controllerSbom` schreibt ein CycloneDX-Inventar des Jenkins-Core und aller Plugins, samt der für diese Versionen veröffentlichten Sicherheitshinweise.
- **Zeigen Sie, woher Ihre Artefakte stammen.** `buildProvenance` berechnet auf dem Controller die Hashes der archivierten Artefakte und schreibt eine unsignierte SLSA-v1-Provenance, die Sie nur noch signieren müssen.
- **Wechseln Sie zu Helm 4.** `helmDeploy.setup()` installiert es auf dem Build-Agent, und während der Migration können Sie weiterhin eine 3.x-Version angeben.

## Schnellstart

1. Fügen Sie unter **Manage Jenkins > System > Global Trusted Pipeline Libraries** eine Bibliothek namens `jenkins-script-library` mit der Git-URL `https://github.com/somethingwithproof/jenkins-script-library.git` und der Standardversion `main` hinzu.
2. Starten Sie diese Pipeline. Sie liefert Ihnen einen ersten Gesundheitsbericht und ändert keine Controller-Einstellungen.

```groovy
@Library('jenkins-script-library') _

pipeline {
    agent any
    stages {
        stage('Controller health') {
            steps {
                script {
                    def java = auditJavaRuntimes(warnDays: 180)
                    java.runtimes.each { echo "${it.node}: Java ${it.version} is ${it.status}" }

                    def sbom = controllerSbom()
                    echo "${sbom.components} plugins, published advisories: ${sbom.vulnerabilities}"
                    if (!sbom.warningsAvailable) {
                        echo 'No update site data yet, so advisories may be missing'
                    }
                }
            }
        }
    }
}
```

Der Build archiviert das vollständige Inventar als `jenkins-controller.cdx.json`.

> [!IMPORTANT]
> Verwenden Sie vorerst `main` oder einen Commit-SHA. Der Tag `v1.0.0` enthält nur 7 der 18 Steps und keine der 2027-Funktionen.

## Was Sie damit tun können

- **Den Controller absichern**: Sicherheitsaudits, Prüfung auf Plugin-Abweichungen gegen ein Manifest und Schwachstellenscans auf Basis der Sicherheitshinweise von Jenkins selbst.
- **Mit Zuversicht wiederherstellen**: Backups von Kerneinstellungen, Zugangsdaten, Benutzern, Jobs, Nodes und Plugins, selektive Wiederherstellung mit Vorschau und Kopien jeder Datei, die eine Wiederherstellung ersetzt.
- **Cloud-Ausgaben senken**: Kostenschätzungen, Budgets und Kostenzuordnungen, dazu `provisionSpot` zum Anfordern unterbrechbarer Kapazität und `withSpotAgent`, um Builds nur auf nachweislich unterbrechbaren Agents auszuführen.
- **Den Job-Wildwuchs bändigen**: Jobs aus Vorlagen erstellen, sie kopieren, archivieren, prüfen und deaktivieren sowie zirkuläre Abhängigkeiten finden.
- **Pipelines beschleunigen**: Stage-Laufzeiten, Engpässe, Trends und Anomalien sowie Prometheus-Ausgabe für die erfassten Laufzeiten.
- **Mit Helm ausliefern**: Charts linten und deployen, mit validierten und Shell-escapten Argumenten.
- **Agents zurückholen**: Health-Checks in einem Durchlauf, die Offline-Agents wieder verbinden können, ganz ohne Hintergrund-Threads.

### Bekannte Einschränkungen

- **Zugangsdaten**: `rotateCredentials` kann nur Passwörter und geheimen Text rotieren. Erfasst werden nur System-Zugangsdaten in der globalen Domain; Zugangsdaten von Ordnern und andere Domains fehlen. Builds können Zugangsdaten nur auflisten, es sei denn, ein Administrator erlaubt mehr.
- **Kosten**: Die Zahlen sind grobe Schätzungen aus eingebauten Preisen für AWS, Azure, Google Cloud und Kubernetes. Der Optimizer plant Änderungen, wendet sie aber nicht an.
- **Backups**: Die Build-Historie und die globalen Einstellungen der meisten Plugins sind nicht enthalten. Mit einem Standard-Backup lassen sich Ihre Zugangsdaten entschlüsseln. Schützen Sie es daher wie ein Passwort. Eine Wiederherstellung schreibt sofort, sofern Sie keine Vorschau anfordern. Builds können weder sichern noch wiederherstellen, sofern ein Administrator dies nicht erlaubt.
- **Helm**: Übergeben Sie sensible Werte in einer Values-Datei. `setValues` erscheinen als Teil des Befehls im Build-Log. Ein Dry-Run gibt Secrets, die als Helm-Hooks definiert sind, vollständig im Build-Log aus.

## Auf einem echten Jenkins getestet

Jenkins führt Shared Libraries mit seinem eigenen Groovy 2.4 aus, daher kann Code, der in einem Build kompiliert, auf einem Controller trotzdem scheitern. Deshalb läuft jeder Pull Request auf `main` gegen einen laufenden Jenkins-Controller mit Java 25, dazu Unit-Tests mit Java 21 und 25.

## Dokumentation

Die ausführliche Dokumentation ist auf Englisch.

- [Alle Pipeline-Steps](../../../README.md#shared-library-pipeline-steps-vars)
- [Konsolenskripte](../../../docs/scripts.md)
- [Leitfaden zur Lieferkette](../../../docs/supply-chain.md)
- [Bauen und Testen](../../../docs/testing.md)
- [Upgrade-Anleitung](../../../docs/upgrading.md)
- [Änderungsprotokoll](../../../CHANGELOG.md)

## Mitwirken

Beiträge sind willkommen! Bitte beachten Sie unsere [Richtlinien zum Mitwirken](../../../CONTRIBUTING.md).

## Sicherheit

Bei Sicherheitsbedenken lesen Sie bitte unsere [Sicherheitsrichtlinie](../../../SECURITY.md).

## Lizenz

Dieses Projekt steht unter der MIT-Lizenz – weitere Details finden Sie in der Datei [LICENSE](../../../LICENSE).
