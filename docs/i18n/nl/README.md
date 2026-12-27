<!-- translations:start -->
**Languages:** [English](../../../README.md) · **Nederlands** · [Deutsch](../de/README.md) · [Español](../es/README.md) · [Français](../fr/README.md) · [Português (BR)](../pt-BR/README.md) · [Русский](../ru/README.md) · [日本語](../ja/README.md) · [한국어](../ko/README.md) · [简体中文](../zh-CN/README.md) · [العربية](../ar/README.md) · [हिन्दी](../hi/README.md)

<details>
<summary>All 48 languages (Tier 1, Africa, Asia, Balkans)</summary>

- **Tier 1:** [English](../../../README.md) · [Deutsch](../de/README.md) · [Español](../es/README.md) · [Français](../fr/README.md) · [Italiano](../it/README.md) · [Português (BR)](../pt-BR/README.md) · **Nederlands** · [Русский](../ru/README.md) · [Українська](../uk/README.md) · [日本語](../ja/README.md) · [한국어](../ko/README.md) · [简体中文](../zh-CN/README.md) · [繁體中文](../zh-TW/README.md) · [العربية](../ar/README.md) · [हिन्दी](../hi/README.md) · [Polski](../pl/README.md) · [Türkçe](../tr/README.md) · [Svenska](../sv/README.md) · [Tiếng Việt](../vi/README.md) · [Bahasa Indonesia](../id/README.md)
- **Africa:** [Afrikaans](../af-ZA/README.md) · [አማርኛ](../am-ET/README.md) · [العربية (مصر)](../ar-EG/README.md) · [العربية (المغرب)](../ar-MA/README.md) · [Français (Maroc)](../fr-MA/README.md) · [Français (Sénégal)](../fr-SN/README.md) · [Hausa](../ha-NG/README.md) · [Igbo](../ig-NG/README.md) · [Malagasy](../mg-MG/README.md) · [Kinyarwanda](../rw-RW/README.md) · [Soomaali](../so-SO/README.md) · [Kiswahili](../sw-KE/README.md) · [isiXhosa](../xh-ZA/README.md) · [Yorùbá](../yo-NG/README.md) · [isiZulu](../zu-ZA/README.md)
- **Asia:** [বাংলা](../bn/README.md) · [فارسی](../fa/README.md) · [עברית](../he/README.md) · [मराठी](../mr/README.md) · [தமிழ்](../ta/README.md) · [తెలుగు](../te/README.md) · [ไทย](../th/README.md) · [اردو](../ur/README.md) · [Bahasa Melayu](../ms/README.md) · [Filipino](../fil/README.md)
- **Balkans:** [Bosanski](../bs/README.md) · [Hrvatski](../hr/README.md) · [Српски](../sr/README.md)

</details>
<!-- translations:end -->

De Engelse [README](../../../README.md) is de leidende versie.

# Jenkins Script Library

[![CI](https://github.com/somethingwithproof/jenkins-script-library/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/somethingwithproof/jenkins-script-library/actions/workflows/ci.yml)
[![Quality Gate](https://sonarcloud.io/api/project_badges/measure?project=somethingwithproof_jenkins-script-library&metric=alert_status)](https://sonarcloud.io/summary/new_code?id=somethingwithproof_jenkins-script-library)
[![Release](https://img.shields.io/github/v/release/somethingwithproof/jenkins-script-library)](https://github.com/somethingwithproof/jenkins-script-library/releases)
[![License](https://img.shields.io/badge/license-MIT-blue)](../../../LICENSE)
[![OpenSSF Scorecard](https://api.scorecard.dev/projects/github.com/somethingwithproof/jenkins-script-library/badge)](https://scorecard.dev/viewer/?uri=github.com/somethingwithproof/jenkins-script-library)

**Beheer Jenkins als een product, niet als een stapel Script Console-snippets.** Audit je controller, leg vast wat je hebt gebouwd, maak een back-up van de kernconfiguratie en zet spotcapaciteit aan het werk, rechtstreeks vanuit een `Jenkinsfile`.

`jenkins-script-library` geeft Jenkins-beheerders en platform engineers 18 kant-en-klare Pipeline-steps en meer dan 25 consolescripts, voor AWS, Azure, Google Cloud, Kubernetes en Oracle Cloud. Er valt niets te compileren: wijs een actuele Jenkins LTS naar deze repository en begin steps aan te roepen.

## Klaar voor 2027

Jenkins [stopt in september 2027 met de ondersteuning van Java 21](https://www.jenkins.io/doc/book/platform-information/support-policy-java/), en [Helm 3 krijgt na 10 februari 2027 geen releases meer](https://helm.sh/blog/helm-v3-end-of-life). Wees beide voor:

- **Spoor verouderde Java op voordat die een upgrade breekt.** `auditJavaRuntimes` toetst de controller en elke verbonden agent aan het ondersteuningsbeleid van Jenkins.
- **Weet precies wat je controller draait.** `controllerSbom` schrijft een CycloneDX-inventaris van Jenkins core en elke plugin, met de beveiligingsadviezen die voor die versies zijn gepubliceerd.
- **Laat zien waar je artefacten vandaan komen.** `buildProvenance` berekent op de controller hashes van gearchiveerde artefacten en schrijft niet-ondertekende SLSA v1-provenance, klaar om door jou te worden ondertekend.
- **Stap over op Helm 4.** `helmDeploy.setup()` installeert het op de build-agent, en tijdens de migratie kun je nog steeds een 3.x-versie opgeven.

## Snel aan de slag

1. Voeg onder **Manage Jenkins > System > Global Trusted Pipeline Libraries** een bibliotheek toe met de naam `jenkins-script-library`, de Git-URL `https://github.com/somethingwithproof/jenkins-script-library.git` en de standaardversie `main`.
2. Draai deze Pipeline. Je krijgt een eerste gezondheidsrapport en er worden geen controllerinstellingen gewijzigd.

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

De build archiveert de volledige inventaris als `jenkins-controller.cdx.json`.

> [!IMPORTANT]
> Gebruik voorlopig `main` of een commit-SHA. De tag `v1.0.0` bevat slechts 7 van de 18 steps en geen van de 2027-functies.

## Wat je ermee kunt

- **Vergrendel de controller**: beveiligingsaudits, controles op plugin-afwijkingen ten opzichte van een manifest en kwetsbaarheidsscans op basis van de eigen adviezen van Jenkins.
- **Herstel met vertrouwen**: back-ups van kerninstellingen, credentials, gebruikers, jobs, nodes en plugins, selectief herstel met een voorbeeldweergave en kopieën van elk bestand dat een herstelactie vervangt.
- **Snijd in de cloudkosten**: kostenramingen, budgetten en toewijzingen, plus `provisionSpot` om onderbreekbare capaciteit aan te vragen en `withSpotAgent` om builds alleen te draaien op agents die als onderbreekbaar zijn geverifieerd.
- **Tem de wildgroei aan jobs**: maak jobs aan op basis van sjablonen, kopieer, archiveer, audit en deactiveer ze, en vind circulaire afhankelijkheden.
- **Versnel pipelines**: stage-tijden, knelpunten, trends en afwijkingen, en Prometheus-uitvoer voor de tijden die je vastlegt.
- **Lever uit met Helm**: lint en deploy charts met gevalideerde, voor de shell geëscapete argumenten.
- **Haal agents terug**: gezondheidscontroles in één doorloop die offline agents opnieuw kunnen verbinden, zonder achtergrondthreads.

### Bekende beperkingen

- **Credentials**: `rotateCredentials` kan alleen wachtwoorden en geheime tekst roteren. Alleen systeemcredentials in het globale domein vallen eronder; credentials van mappen en andere domeinen ontbreken. Builds kunnen credentials alleen opvragen als lijst, tenzij een beheerder meer toestaat.
- **Kosten**: de cijfers zijn ruwe schattingen op basis van ingebouwde prijzen voor AWS, Azure, Google Cloud en Kubernetes. De optimizer plant wijzigingen, maar voert ze niet door.
- **Back-ups**: de buildgeschiedenis en de globale instellingen van de meeste plugins zijn niet inbegrepen. Met een standaardback-up zijn je credentials te ontsleutelen, dus bescherm de back-up als een wachtwoord. Een herstel schrijft direct, tenzij je om een voorbeeldweergave vraagt. Builds kunnen geen back-up of herstel uitvoeren, tenzij een beheerder dat toestaat.
- **Helm**: geef gevoelige waarden door in een values-bestand. `setValues` verschijnen als onderdeel van het commando in het buildlog. Een dry run toont Secrets die als Helm-hook zijn gedefinieerd volledig in het buildlog.

## Getest op een echte Jenkins

Jenkins voert shared libraries uit met zijn eigen Groovy 2.4, dus code die in een build compileert, kan op een controller alsnog falen. Daarom draait elke pull request naar `main` tegen een live Jenkins-controller op Java 25, met unittests op Java 21 en 25.

## Documentatie

De uitgebreide documentatie is in het Engels.

- [Alle Pipeline-steps](../../../README.md#shared-library-pipeline-steps-vars)
- [Consolescripts](../../../docs/scripts.md)
- [Gids voor de toeleveringsketen](../../../docs/supply-chain.md)
- [Bouwen en testen](../../../docs/testing.md)
- [Upgradegids](../../../docs/upgrading.md)
- [Wijzigingslog](../../../CHANGELOG.md)

## Bijdragen

Bijdragen zijn welkom! Volg onze [richtlijnen voor bijdragen](../../../CONTRIBUTING.md).

## Beveiliging

Raadpleeg bij beveiligingsproblemen ons [beveiligingsbeleid](../../../SECURITY.md).

## Licentie

Dit project is gelicentieerd onder de MIT-licentie - zie het bestand [LICENSE](../../../LICENSE) voor details.
