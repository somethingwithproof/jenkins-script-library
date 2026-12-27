<!-- translations:start -->
**Languages:** [English](../../../README.md) · **Svenska** · [Deutsch](../de/README.md) · [Español](../es/README.md) · [Français](../fr/README.md) · [Português (BR)](../pt-BR/README.md) · [Русский](../ru/README.md) · [日本語](../ja/README.md) · [한국어](../ko/README.md) · [简体中文](../zh-CN/README.md) · [العربية](../ar/README.md) · [हिन्दी](../hi/README.md)

<details>
<summary>All 48 languages (Tier 1, Africa, Asia, Balkans)</summary>

- **Tier 1:** [English](../../../README.md) · [Deutsch](../de/README.md) · [Español](../es/README.md) · [Français](../fr/README.md) · [Italiano](../it/README.md) · [Português (BR)](../pt-BR/README.md) · [Nederlands](../nl/README.md) · [Русский](../ru/README.md) · [Українська](../uk/README.md) · [日本語](../ja/README.md) · [한국어](../ko/README.md) · [简体中文](../zh-CN/README.md) · [繁體中文](../zh-TW/README.md) · [العربية](../ar/README.md) · [हिन्दी](../hi/README.md) · [Polski](../pl/README.md) · [Türkçe](../tr/README.md) · **Svenska** · [Tiếng Việt](../vi/README.md) · [Bahasa Indonesia](../id/README.md)
- **Africa:** [Afrikaans](../af-ZA/README.md) · [አማርኛ](../am-ET/README.md) · [العربية (مصر)](../ar-EG/README.md) · [العربية (المغرب)](../ar-MA/README.md) · [Français (Maroc)](../fr-MA/README.md) · [Français (Sénégal)](../fr-SN/README.md) · [Hausa](../ha-NG/README.md) · [Igbo](../ig-NG/README.md) · [Malagasy](../mg-MG/README.md) · [Kinyarwanda](../rw-RW/README.md) · [Soomaali](../so-SO/README.md) · [Kiswahili](../sw-KE/README.md) · [isiXhosa](../xh-ZA/README.md) · [Yorùbá](../yo-NG/README.md) · [isiZulu](../zu-ZA/README.md)
- **Asia:** [বাংলা](../bn/README.md) · [فارسی](../fa/README.md) · [עברית](../he/README.md) · [मराठी](../mr/README.md) · [தமிழ்](../ta/README.md) · [తెలుగు](../te/README.md) · [ไทย](../th/README.md) · [اردو](../ur/README.md) · [Bahasa Melayu](../ms/README.md) · [Filipino](../fil/README.md)
- **Balkans:** [Bosanski](../bs/README.md) · [Hrvatski](../hr/README.md) · [Српски](../sr/README.md)

</details>
<!-- translations:end -->

Den engelska [README](../../../README.md) är den gällande versionen.

# Jenkins Script Library

[![CI](https://github.com/somethingwithproof/jenkins-script-library/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/somethingwithproof/jenkins-script-library/actions/workflows/ci.yml)
[![Quality Gate](https://sonarcloud.io/api/project_badges/measure?project=somethingwithproof_jenkins-script-library&metric=alert_status)](https://sonarcloud.io/summary/new_code?id=somethingwithproof_jenkins-script-library)
[![Release](https://img.shields.io/github/v/release/somethingwithproof/jenkins-script-library)](https://github.com/somethingwithproof/jenkins-script-library/releases)
[![License](https://img.shields.io/badge/license-MIT-blue)](../../../LICENSE)
[![OpenSSF Scorecard](https://api.scorecard.dev/projects/github.com/somethingwithproof/jenkins-script-library/badge)](https://scorecard.dev/viewer/?uri=github.com/somethingwithproof/jenkins-script-library)

**Kör Jenkins som en produkt, inte som en hög med kodsnuttar för Script Console.** Granska din controller, dokumentera vad du har byggt, säkerhetskopiera dess kärnkonfiguration och sätt spot-kapacitet i arbete, direkt från en `Jenkinsfile`.

`jenkins-script-library` ger Jenkins-administratörer och plattformsingenjörer 18 färdiga Pipeline-steg och fler än 25 konsolskript för AWS, Azure, Google Cloud, Kubernetes och Oracle Cloud. Det finns inget att kompilera: peka en aktuell Jenkins LTS mot det här repositoryt och börja anropa stegen.

## Redo för 2027

Jenkins [slutar stödja Java 21 i september 2027](https://www.jenkins.io/doc/book/platform-information/support-policy-java/), och [Helm 3 får inga fler releaser efter 10 februari 2027](https://helm.sh/blog/helm-v3-end-of-life). Ligg steget före båda:

- **Hitta föråldrad Java innan den knäcker en uppgradering.** `auditJavaRuntimes` kontrollerar controllern och varje ansluten agent mot Jenkins supportpolicy.
- **Vet exakt vad din controller kör.** `controllerSbom` skriver en CycloneDX-inventering av Jenkins core och alla plugins, med de säkerhetsmeddelanden som publicerats för de versionerna.
- **Visa var dina artefakter kommer ifrån.** `buildProvenance` hashar arkiverade artefakter på controllern och skriver osignerad SLSA v1-proveniens, redo för dig att signera.
- **Gå över till Helm 4.** `helmDeploy.setup()` installerar det på byggagenten, och du kan fortfarande ange en 3.x-version medan du migrerar.

## Snabbstart

1. Under **Manage Jenkins > System > Global Trusted Pipeline Libraries** lägger du till ett bibliotek med namnet `jenkins-script-library`, Git-URL:en `https://github.com/somethingwithproof/jenkins-script-library.git` och standardversionen `main`.
2. Kör den här Pipeline-koden. Den ger dig en första hälsorapport och ändrar inga inställningar på controllern.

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

Bygget arkiverar hela inventeringen som `jenkins-controller.cdx.json`.

> [!IMPORTANT]
> Använd `main` eller en commit-SHA tills vidare. Taggen `v1.0.0` har bara 7 av de 18 stegen och inga av 2027-funktionerna.

## Vad du kan göra

- **Lås ner controllern**: säkerhetsgranskningar, kontroll av plugin-avvikelser mot ett manifest och sårbarhetsskanningar baserade på Jenkins egna säkerhetsmeddelanden.
- **Återställ med trygghet**: säkerhetskopior av kärninställningar, inloggningsuppgifter, användare, jobb, noder och plugins, selektiva återställningar med förhandsgranskning och kopior av varje fil som en återställning ersätter.
- **Kapa molnkostnaderna**: kostnadsuppskattningar, budgetar och fördelningar, plus `provisionSpot` för att begära avbrytbar kapacitet och `withSpotAgent` för att köra byggen endast på agenter som verifierats som avbrytbara.
- **Tämj jobbdjungeln**: skapa jobb från mallar, kopiera, arkivera, granska och inaktivera dem, och hitta cirkulära beroenden.
- **Snabba upp pipelines**: stegtider, flaskhalsar, trender och avvikelser, samt Prometheus-utdata för de tider du registrerar.
- **Leverera med Helm**: linta och driftsätt charts med validerade, shell-escapade argument.
- **Få tillbaka agenterna**: hälsokontroller i ett enda pass som kan återansluta offline-agenter, utan bakgrundstrådar.

### Kända begränsningar

- **Inloggningsuppgifter**: `rotateCredentials` kan bara rotera lösenord och hemlig text. Endast systemets inloggningsuppgifter i den globala domänen omfattas; mappars inloggningsuppgifter och andra domäner utelämnas. Byggen kan bara lista inloggningsuppgifter om inte en administratör tillåter mer.
- **Kostnader**: siffrorna är grova uppskattningar från inbyggda priser för AWS, Azure, Google Cloud och Kubernetes. Optimeraren planerar ändringar men genomför dem inte.
- **Säkerhetskopior**: bygghistorik och globala inställningar för de flesta plugins ingår inte. Med en standardsäkerhetskopia går det att dekryptera dina inloggningsuppgifter, så skydda den som ett lösenord. En återställning skriver direkt om du inte ber om en förhandsgranskning. Byggen kan inte säkerhetskopiera eller återställa om inte en administratör tillåter det.
- **Helm**: skicka känsliga värden i en values-fil. `setValues` syns i byggloggen som en del av kommandot. En dry run skriver ut Secrets som definierats som Helm-hookar i sin helhet i byggloggen.

## Testat på en riktig Jenkins

Jenkins kör delade bibliotek med sin egen Groovy 2.4, så kod som kompilerar i ett bygge kan ändå fallera på en controller. Därför körs varje pull request mot `main` mot en aktiv Jenkins-controller på Java 25, med enhetstester på Java 21 och 25.

## Dokumentation

Den detaljerade dokumentationen är på engelska.

- [Alla Pipeline-steg](../../../README.md#shared-library-pipeline-steps-vars)
- [Konsolskript](../../../docs/scripts.md)
- [Guide till leveranskedjan](../../../docs/supply-chain.md)
- [Bygga och testa](../../../docs/testing.md)
- [Uppgraderingsguide](../../../docs/upgrading.md)
- [Ändringslogg](../../../CHANGELOG.md)

## Bidra

Bidrag är välkomna! Följ våra [riktlinjer för bidrag](../../../CONTRIBUTING.md).

## Säkerhet

Vid säkerhetsfrågor, se vår [säkerhetspolicy](../../../SECURITY.md).

## Licens

Detta projekt är licensierat under MIT-licensen – se filen [LICENSE](../../../LICENSE) för detaljer.
