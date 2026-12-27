<!-- translations:start -->
**Languages:** [English](../../../README.md) · **Italiano** · [Deutsch](../de/README.md) · [Español](../es/README.md) · [Français](../fr/README.md) · [Português (BR)](../pt-BR/README.md) · [Русский](../ru/README.md) · [日本語](../ja/README.md) · [한국어](../ko/README.md) · [简体中文](../zh-CN/README.md) · [العربية](../ar/README.md) · [हिन्दी](../hi/README.md)

<details>
<summary>All 48 languages (Tier 1, Africa, Asia, Balkans)</summary>

- **Tier 1:** [English](../../../README.md) · [Deutsch](../de/README.md) · [Español](../es/README.md) · [Français](../fr/README.md) · **Italiano** · [Português (BR)](../pt-BR/README.md) · [Nederlands](../nl/README.md) · [Русский](../ru/README.md) · [Українська](../uk/README.md) · [日本語](../ja/README.md) · [한국어](../ko/README.md) · [简体中文](../zh-CN/README.md) · [繁體中文](../zh-TW/README.md) · [العربية](../ar/README.md) · [हिन्दी](../hi/README.md) · [Polski](../pl/README.md) · [Türkçe](../tr/README.md) · [Svenska](../sv/README.md) · [Tiếng Việt](../vi/README.md) · [Bahasa Indonesia](../id/README.md)
- **Africa:** [Afrikaans](../af-ZA/README.md) · [አማርኛ](../am-ET/README.md) · [العربية (مصر)](../ar-EG/README.md) · [العربية (المغرب)](../ar-MA/README.md) · [Français (Maroc)](../fr-MA/README.md) · [Français (Sénégal)](../fr-SN/README.md) · [Hausa](../ha-NG/README.md) · [Igbo](../ig-NG/README.md) · [Malagasy](../mg-MG/README.md) · [Kinyarwanda](../rw-RW/README.md) · [Soomaali](../so-SO/README.md) · [Kiswahili](../sw-KE/README.md) · [isiXhosa](../xh-ZA/README.md) · [Yorùbá](../yo-NG/README.md) · [isiZulu](../zu-ZA/README.md)
- **Asia:** [বাংলা](../bn/README.md) · [فارسی](../fa/README.md) · [עברית](../he/README.md) · [मराठी](../mr/README.md) · [தமிழ்](../ta/README.md) · [తెలుగు](../te/README.md) · [ไทย](../th/README.md) · [اردو](../ur/README.md) · [Bahasa Melayu](../ms/README.md) · [Filipino](../fil/README.md)
- **Balkans:** [Bosanski](../bs/README.md) · [Hrvatski](../hr/README.md) · [Српски](../sr/README.md)

</details>
<!-- translations:end -->

Il [README](../../../README.md) in inglese è la versione di riferimento.

# Jenkins Script Library

[![CI](https://github.com/somethingwithproof/jenkins-script-library/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/somethingwithproof/jenkins-script-library/actions/workflows/ci.yml)
[![Quality Gate](https://sonarcloud.io/api/project_badges/measure?project=somethingwithproof_jenkins-script-library&metric=alert_status)](https://sonarcloud.io/summary/new_code?id=somethingwithproof_jenkins-script-library)
[![Release](https://img.shields.io/github/v/release/somethingwithproof/jenkins-script-library)](https://github.com/somethingwithproof/jenkins-script-library/releases)
[![License](https://img.shields.io/badge/license-MIT-blue)](../../../LICENSE)
[![OpenSSF Scorecard](https://api.scorecard.dev/projects/github.com/somethingwithproof/jenkins-script-library/badge)](https://scorecard.dev/viewer/?uri=github.com/somethingwithproof/jenkins-script-library)

**Gestisci Jenkins come un prodotto, non come un mucchio di frammenti per la Script Console.** Controlla il tuo controller, tieni traccia di ciò che hai costruito, salva la sua configurazione principale e metti al lavoro la capacità spot, direttamente da un `Jenkinsfile`.

`jenkins-script-library` offre agli amministratori Jenkins e ai platform engineer 18 step Pipeline pronti da richiamare e più di 25 script da console, per AWS, Azure, Google Cloud, Kubernetes e Oracle Cloud. Non c'è nulla da compilare: punta un Jenkins LTS aggiornato a questo repository e inizia a richiamare gli step.

## Pronti per il 2027

Jenkins [termina il supporto a Java 21 a settembre 2027](https://www.jenkins.io/doc/book/platform-information/support-policy-java/), e [Helm 3 non riceverà più release dopo il 10 febbraio 2027](https://helm.sh/blog/helm-v3-end-of-life). Muoviti in anticipo su entrambi:

- **Scova le versioni di Java obsolete prima che blocchino un aggiornamento.** `auditJavaRuntimes` verifica il controller e ogni agent connesso rispetto alla policy di supporto di Jenkins.
- **Sappi esattamente cosa esegue il tuo controller.** `controllerSbom` produce un inventario CycloneDX del core di Jenkins e di ogni plugin, con gli avvisi di sicurezza pubblicati per quelle versioni.
- **Dimostra da dove arrivano i tuoi artefatti.** `buildProvenance` calcola sul controller gli hash degli artefatti archiviati e produce una provenance SLSA v1 non firmata, pronta per la tua firma.
- **Passa a Helm 4.** `helmDeploy.setup()` lo installa sull'agent di build, e durante la migrazione puoi ancora indicare una versione 3.x.

## Avvio rapido

1. In **Manage Jenkins > System > Global Trusted Pipeline Libraries**, aggiungi una libreria chiamata `jenkins-script-library` con l'URL Git `https://github.com/somethingwithproof/jenkins-script-library.git` e la versione predefinita `main`.
2. Esegui questa Pipeline. Ti restituisce un primo report sullo stato di salute e non modifica alcuna impostazione del controller.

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

La build archivia l'inventario completo come `jenkins-controller.cdx.json`.

> [!IMPORTANT]
> Per ora usa `main` o lo SHA di un commit. Il tag `v1.0.0` contiene solo 7 dei 18 step e nessuna delle funzionalità 2027.

## Cosa puoi fare

- **Blinda il controller**: audit di sicurezza, controlli sugli scostamenti dei plugin rispetto a un manifest e scansioni delle vulnerabilità basate sugli avvisi di Jenkins stesso.
- **Ripristina in tutta sicurezza**: backup di impostazioni principali, credenziali, utenti, job, nodi e plugin, ripristini selettivi con anteprima e copie di ogni file sostituito da un ripristino.
- **Taglia la spesa cloud**: stime dei costi, budget e allocazioni, oltre a `provisionSpot` per richiedere capacità interrompibile e `withSpotAgent` per eseguire le build solo su agent verificati come interrompibili.
- **Doma la proliferazione dei job**: crea job dai template, copiali, archiviali, controllali e disabilitali, e individua le dipendenze circolari.
- **Velocizza le pipeline**: tempi degli stage, colli di bottiglia, tendenze e anomalie, e output Prometheus per i tempi che registri.
- **Rilascia con Helm**: esegui il lint e il deploy dei chart con argomenti validati e sottoposti a escape per la shell.
- **Riporta in linea gli agent**: controlli di salute in un unico passaggio che possono riconnettere gli agent offline, senza thread in background.

### Limiti noti

- **Credenziali**: `rotateCredentials` può ruotare solo password e testo segreto. Sono incluse solo le credenziali di sistema nel dominio globale; le credenziali delle cartelle e gli altri domini sono esclusi. Le build possono solo elencare le credenziali, a meno che un amministratore non consenta di più.
- **Costi**: le cifre sono stime approssimative basate su prezzi integrati per AWS, Azure, Google Cloud e Kubernetes. L'ottimizzatore pianifica le modifiche ma non le applica.
- **Backup**: la cronologia delle build e le impostazioni globali della maggior parte dei plugin non sono incluse. Un backup predefinito permette di decifrare le tue credenziali, quindi proteggilo come una password. Un ripristino scrive subito, a meno che tu non chieda un'anteprima. Le build non possono eseguire backup né ripristini, a meno che un amministratore non lo consenta.
- **Helm**: passa i valori sensibili in un file di valori. I `setValues` compaiono nel log di build come parte del comando. Un dry run stampa per intero nel log di build i Secret definiti come hook di Helm.

## Testato su un Jenkins vero

Jenkins esegue le shared library con il proprio Groovy 2.4, quindi un codice che compila in una build può comunque fallire su un controller. Per questo ogni pull request verso `main` viene eseguita su un controller Jenkins reale con Java 25, con unit test su Java 21 e 25.

## Documentazione

La documentazione dettagliata è in inglese.

- [Tutti gli step Pipeline](../../../README.md#shared-library-pipeline-steps-vars)
- [Script da console](../../../docs/scripts.md)
- [Guida alla supply chain](../../../docs/supply-chain.md)
- [Build e test](../../../docs/testing.md)
- [Guida all'aggiornamento](../../../docs/upgrading.md)
- [Registro delle modifiche](../../../CHANGELOG.md)

## Contribuire

I contributi sono benvenuti! Segui le nostre [Linee guida per i contributi](../../../CONTRIBUTING.md).

## Sicurezza

Per questioni relative alla sicurezza, consulta la nostra [Policy di sicurezza](../../../SECURITY.md).

## Licenza

Questo progetto è distribuito con licenza MIT: consulta il file [LICENSE](../../../LICENSE) file per i dettagli.
