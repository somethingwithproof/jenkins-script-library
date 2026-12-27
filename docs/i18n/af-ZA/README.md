<!-- translations:start -->
**Languages:** [English](../../../README.md) · **Afrikaans** · [Deutsch](../de/README.md) · [Español](../es/README.md) · [Français](../fr/README.md) · [Português (BR)](../pt-BR/README.md) · [Русский](../ru/README.md) · [日本語](../ja/README.md) · [한국어](../ko/README.md) · [简体中文](../zh-CN/README.md) · [العربية](../ar/README.md) · [हिन्दी](../hi/README.md)

<details>
<summary>All 48 languages (Tier 1, Africa, Asia, Balkans)</summary>

- **Tier 1:** [English](../../../README.md) · [Deutsch](../de/README.md) · [Español](../es/README.md) · [Français](../fr/README.md) · [Italiano](../it/README.md) · [Português (BR)](../pt-BR/README.md) · [Nederlands](../nl/README.md) · [Русский](../ru/README.md) · [Українська](../uk/README.md) · [日本語](../ja/README.md) · [한국어](../ko/README.md) · [简体中文](../zh-CN/README.md) · [繁體中文](../zh-TW/README.md) · [العربية](../ar/README.md) · [हिन्दी](../hi/README.md) · [Polski](../pl/README.md) · [Türkçe](../tr/README.md) · [Svenska](../sv/README.md) · [Tiếng Việt](../vi/README.md) · [Bahasa Indonesia](../id/README.md)
- **Africa:** **Afrikaans** · [አማርኛ](../am-ET/README.md) · [العربية (مصر)](../ar-EG/README.md) · [العربية (المغرب)](../ar-MA/README.md) · [Français (Maroc)](../fr-MA/README.md) · [Français (Sénégal)](../fr-SN/README.md) · [Hausa](../ha-NG/README.md) · [Igbo](../ig-NG/README.md) · [Malagasy](../mg-MG/README.md) · [Kinyarwanda](../rw-RW/README.md) · [Soomaali](../so-SO/README.md) · [Kiswahili](../sw-KE/README.md) · [isiXhosa](../xh-ZA/README.md) · [Yorùbá](../yo-NG/README.md) · [isiZulu](../zu-ZA/README.md)
- **Asia:** [বাংলা](../bn/README.md) · [فارسی](../fa/README.md) · [עברית](../he/README.md) · [मराठी](../mr/README.md) · [தமிழ்](../ta/README.md) · [తెలుగు](../te/README.md) · [ไทย](../th/README.md) · [اردو](../ur/README.md) · [Bahasa Melayu](../ms/README.md) · [Filipino](../fil/README.md)
- **Balkans:** [Bosanski](../bs/README.md) · [Hrvatski](../hr/README.md) · [Српски](../sr/README.md)

</details>
<!-- translations:end -->

Die Engelse [README](../../../README.md) is die gesaghebbende weergawe.

# Jenkins Script Library

[![CI](https://github.com/somethingwithproof/jenkins-script-library/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/somethingwithproof/jenkins-script-library/actions/workflows/ci.yml)
[![Quality Gate](https://sonarcloud.io/api/project_badges/measure?project=somethingwithproof_jenkins-script-library&metric=alert_status)](https://sonarcloud.io/summary/new_code?id=somethingwithproof_jenkins-script-library)
[![Release](https://img.shields.io/github/v/release/somethingwithproof/jenkins-script-library)](https://github.com/somethingwithproof/jenkins-script-library/releases)
[![License](https://img.shields.io/badge/license-MIT-blue)](../../../LICENSE)
[![OpenSSF Scorecard](https://api.scorecard.dev/projects/github.com/somethingwithproof/jenkins-script-library/badge)](https://scorecard.dev/viewer/?uri=github.com/somethingwithproof/jenkins-script-library)

**Bedryf Jenkins soos 'n produk, nie soos 'n hoop Script Console-brokkies nie.** Oudit jou controller, teken aan wat jy gebou het, rugsteun sy kernkonfigurasie en gebruik spot-kapasiteit, alles direk vanuit 'n `Jenkinsfile`.

`jenkins-script-library` gee Jenkins-administrateurs en platformingenieurs 18 Pipeline-stappe wat gereed is om te roep en meer as 25 konsoleskripte, vir AWS, Azure, Google Cloud, Kubernetes en Oracle Cloud. Daar is niks om te kompileer nie: wys 'n huidige Jenkins LTS na hierdie bewaarplek en begin stappe roep.

## Gereed vir 2027

Jenkins [beëindig Java 21-ondersteuning in September 2027](https://www.jenkins.io/doc/book/platform-information/support-policy-java/), en [Helm 3 kry geen vrystellings na 10 Februarie 2027 nie](https://helm.sh/blog/helm-v3-end-of-life). Bly albei voor:

- **Vind verouderde Java voordat dit 'n opgradering breek.** `auditJavaRuntimes` kontroleer die controller en elke gekoppelde agent teen die Jenkins-ondersteuningsbeleid.
- **Weet presies wat jou controller laat loop.** `controllerSbom` skryf 'n CycloneDX-inventaris van Jenkins core en elke plugin, met die sekuriteitswaarskuwings (advisories) wat vir daardie weergawes gepubliseer is.
- **Wys waar jou artefakte vandaan kom.** `buildProvenance` bereken hashes van geargiveerde artefakte op die controller en skryf ongetekende SLSA v1-herkomsdata (provenance), gereed vir jou om te teken.
- **Skuif na Helm 4.** `helmDeploy.setup()` installeer dit op die bou-agent, en jy kan steeds 'n 3.x-weergawe noem terwyl jy migreer.

## Vinnige begin

1. In **Manage Jenkins > System > Global Trusted Pipeline Libraries**, voeg 'n biblioteek by met die naam `jenkins-script-library`, die Git-URL `https://github.com/somethingwithproof/jenkins-script-library.git` en die verstekweergawe `main`.
2. Laat loop hierdie Pipeline. Dit gee jou 'n eerste gesondheidsverslag en verander geen controller-instellings nie.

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

Die bou argiveer die volledige inventaris as `jenkins-controller.cdx.json`.

> [!IMPORTANT]
> Gebruik vir eers `main` of 'n commit-SHA. Die `v1.0.0`-etiket het slegs 7 van die 18 stappe en geen van die 2027-funksies nie.

## Wat jy kan doen

- **Beveilig die controller**: sekuriteitsoudits, kontroles vir plugin-afwykings teen 'n manifes, en kwesbaarheidsskanderings gebaseer op Jenkins se eie sekuriteitswaarskuwings.
- **Herstel met vertroue**: rugsteun van kerninstellings, credentials, gebruikers, take, nodes en plugins, selektiewe herstel met 'n voorskou, en kopieë van elke lêer wat 'n herstel vervang.
- **Sny wolkkoste**: kosteramings, begrotings en toekennings, plus `provisionSpot` om onderbreekbare kapasiteit aan te vra en `withSpotAgent` om bouwerk slegs te laat loop op agente wat as onderbreekbaar geverifieer is.
- **Tem die wildgroei van take**: skep take uit sjablone, kopieer, argiveer, oudit en deaktiveer hulle, en vind sirkelafhanklikhede.
- **Versnel pipelines**: tydsduur per stadium, knelpunte, tendense en anomalieë, en Prometheus-uitvoer vir die tye wat jy aanteken.
- **Ontplooi met Helm**: kontroleer (lint) en ontplooi charts met gevalideerde argumente wat vir die shell ge-escape is.
- **Bring agente terug**: gesondheidskontroles in 'n enkele deurloop wat vanlyn agente weer kan koppel, sonder agtergronddrade.

### Bekende beperkings

- **Credentials**: `rotateCredentials` kan slegs wagwoorde en geheime teks roteer. Slegs stelsel-credentials in die globale domein word gedek; vouer-credentials en ander domeine word uitgelaat. Bouprosesse kan credentials net lys, tensy 'n administrateur meer toelaat.
- **Koste**: die syfers is rowwe ramings uit ingeboude pryse vir AWS, Azure, Google Cloud en Kubernetes. Die optimeerder beplan veranderinge, maar pas hulle nie toe nie.
- **Rugsteun**: bougeskiedenis en die globale instellings van die meeste plugins is nie ingesluit nie. 'n Verstekrugsteun kan jou credentials dekripteer, so beskerm dit soos 'n wagwoord. 'n Herstel skryf dadelik, tensy jy 'n voorskou vra. Bouprosesse kan nie rugsteun of herstel nie, tensy 'n administrateur dit toelaat.
- **Helm**: gee sensitiewe waardes in 'n waardeslêer. `setValues` verskyn in die boulog as deel van die opdrag. 'n Dry run druk Secrets wat as Helm-hooks gedefinieer is, volledig in die boulog.

## Getoets op 'n regte Jenkins

Jenkins laat gedeelde biblioteke met sy eie Groovy 2.4 loop, so kode wat in 'n bou kompileer, kan steeds op 'n controller misluk. Elke pull request na `main` loop dus teen 'n lewendige Jenkins-controller op Java 25, met eenheidstoetse op Java 21 en 25.

## Dokumentasie

Die gedetailleerde dokumentasie is in Engels.

- [Alle Pipeline-stappe](../../../README.md#shared-library-pipeline-steps-vars)
- [Konsoleskripte](../../../docs/scripts.md)
- [Gids vir die voorsieningsketting](../../../docs/supply-chain.md)
- [Bou en toets](../../../docs/testing.md)
- [Opgraderingsgids](../../../docs/upgrading.md)
- [Veranderingslog](../../../CHANGELOG.md)

## Bydraes

Bydraes is welkom! Volg asseblief ons [Bydraeriglyne](../../../CONTRIBUTING.md).

## Sekuriteit

Vir sekuriteitskwessies, hersien asseblief ons [Sekuriteitsbeleid](../../../SECURITY.md).

## Lisensie

Hierdie projek word onder die MIT-lisensie gelisensieer - sien die [LICENSE](../../../LICENSE)-lêer vir besonderhede.
