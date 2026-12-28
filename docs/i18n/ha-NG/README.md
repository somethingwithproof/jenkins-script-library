<!-- translations:start -->
**Languages:** [English](../../../README.md) · **Hausa** · [Deutsch](../de/README.md) · [Español](../es/README.md) · [Français](../fr/README.md) · [Português (BR)](../pt-BR/README.md) · [Русский](../ru/README.md) · [日本語](../ja/README.md) · [한국어](../ko/README.md) · [简体中文](../zh-CN/README.md) · [العربية](../ar/README.md) · [हिन्दी](../hi/README.md)

<details>
<summary>All 48 languages (Tier 1, Africa, Asia, Balkans)</summary>

- **Tier 1:** [English](../../../README.md) · [Deutsch](../de/README.md) · [Español](../es/README.md) · [Français](../fr/README.md) · [Italiano](../it/README.md) · [Português (BR)](../pt-BR/README.md) · [Nederlands](../nl/README.md) · [Русский](../ru/README.md) · [Українська](../uk/README.md) · [日本語](../ja/README.md) · [한국어](../ko/README.md) · [简体中文](../zh-CN/README.md) · [繁體中文](../zh-TW/README.md) · [العربية](../ar/README.md) · [हिन्दी](../hi/README.md) · [Polski](../pl/README.md) · [Türkçe](../tr/README.md) · [Svenska](../sv/README.md) · [Tiếng Việt](../vi/README.md) · [Bahasa Indonesia](../id/README.md)
- **Africa:** [Afrikaans](../af-ZA/README.md) · [አማርኛ](../am-ET/README.md) · [العربية (مصر)](../ar-EG/README.md) · [العربية (المغرب)](../ar-MA/README.md) · [Français (Maroc)](../fr-MA/README.md) · [Français (Sénégal)](../fr-SN/README.md) · **Hausa** · [Igbo](../ig-NG/README.md) · [Malagasy](../mg-MG/README.md) · [Kinyarwanda](../rw-RW/README.md) · [Soomaali](../so-SO/README.md) · [Kiswahili](../sw-KE/README.md) · [isiXhosa](../xh-ZA/README.md) · [Yorùbá](../yo-NG/README.md) · [isiZulu](../zu-ZA/README.md)
- **Asia:** [বাংলা](../bn/README.md) · [فارسی](../fa/README.md) · [עברית](../he/README.md) · [मराठी](../mr/README.md) · [தமிழ்](../ta/README.md) · [తెలుగు](../te/README.md) · [ไทย](../th/README.md) · [اردو](../ur/README.md) · [Bahasa Melayu](../ms/README.md) · [Filipino](../fil/README.md)
- **Balkans:** [Bosanski](../bs/README.md) · [Hrvatski](../hr/README.md) · [Српски](../sr/README.md)

</details>
<!-- translations:end -->

The English [README](../../../README.md) is the authoritative version.

# Laburaren Rubutun Jenkins

[![CI](https://github.com/somethingwithproof/jenkins-script-library/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/somethingwithproof/jenkins-script-library/actions/workflows/ci.yml)
[![Quality Gate](https://sonarcloud.io/api/project_badges/measure?project=somethingwithproof_jenkins-script-library&metric=alert_status)](https://sonarcloud.io/summary/new_code?id=somethingwithproof_jenkins-script-library)
[![Release](https://img.shields.io/github/v/release/somethingwithproof/jenkins-script-library)](https://github.com/somethingwithproof/jenkins-script-library/releases)
[![License](https://img.shields.io/badge/license-MIT-blue)](../../../LICENSE)
[![OpenSSF Scorecard](https://api.scorecard.dev/projects/github.com/somethingwithproof/jenkins-script-library/badge)](https://scorecard.dev/viewer/?uri=github.com/somethingwithproof/jenkins-script-library)

**Tafiyar da Jenkins kamar cikakken samfuri, ba tarin guntayen rubutun Script Console ba.** Binciki controller ɗinka, rubuta abin da ka gina, yi backup na muhimman saitunansa, kuma yi amfani da ƙarfin spot, duka kai tsaye daga `Jenkinsfile`.

`jenkins-script-library` yana ba masu gudanar da Jenkins da injiniyoyin dandali matakan Pipeline 18 da aka shirya don kira da scripts na console fiye da 25, don AWS, Azure, Google Cloud, Kubernetes da Oracle Cloud. Babu abin da za a harhaɗa (compile): nuna wa Jenkins LTS na yanzu wannan ma'ajiya sannan ka fara kiran matakai.

## A shirye don 2027

Jenkins [zai daina goyon bayan Java 21 a Satumba 2027](https://www.jenkins.io/doc/book/platform-information/support-policy-java/), kuma [Helm 3 ba zai sake samun sabbin sigogi ba bayan 10 Fabrairu 2027](https://helm.sh/blog/helm-v3-end-of-life). Ka shirya wa duka biyun tun da wuri:

- **Nemo tsohuwar Java kafin ta lalata haɓakawa.** `auditJavaRuntimes` yana duba controller da kowane agent da aka haɗa bisa ga manufar goyon baya ta Jenkins.
- **San ainihin abin da controller ɗinka ke gudanarwa.** `controllerSbom` yana rubuta jerin CycloneDX na Jenkins core da kowane plugin, tare da sanarwar tsaro da aka wallafa game da waɗannan sigogi.
- **Nuna inda artifacts ɗinka suka fito.** `buildProvenance` yana ƙididdige hash na artifacts da aka adana a kan controller kuma yana rubuta SLSA v1 provenance da ba a sa wa hannu ba, a shirye don ka sa hannu.
- **Koma Helm 4.** `helmDeploy.setup()` yana girka shi a kan build agent, kuma har yanzu za ka iya ambaton sigar 3.x yayin da kake ƙaura.

## Fara da sauri

1. A cikin **Manage Jenkins > System > Global Trusted Pipeline Libraries**, ƙara laburare mai suna `jenkins-script-library` tare da URL na Git `https://github.com/somethingwithproof/jenkins-script-library.git` da sigar asali `main`.
2. Gudanar da wannan Pipeline. Zai ba ka rahoton lafiya na farko kuma ba ya canza wani saitin controller.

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

Build ɗin yana adana cikakken jerin a matsayin `jenkins-controller.cdx.json`.

> [!IMPORTANT]
> Yi amfani da `main` ko SHA na commit a yanzu. Tag ɗin `v1.0.0` yana da matakai 7 kacal daga cikin 18, kuma babu ko ɗaya daga cikin fasalolin 2027.

## Abin da za ka iya yi

- **Kare controller**: binciken tsaro, duba bambancin plugin idan aka kwatanta da manifest, da binciken raunin tsaro bisa sanarwar tsaro ta Jenkins kanta.
- **Dawo da bayanai da tabbaci**: backup na muhimman saituna, credentials, masu amfani, jobs, nodes da plugins, dawo da zaɓaɓɓu tare da samfoti, da kwafin kowane fayil da dawowar ta maye gurbinsa.
- **Rage kuɗin cloud**: ƙiyasin kuɗi, kasafi da rabo, da kuma `provisionSpot` don neman ƙarfin da ake iya katsewa, da `withSpotAgent` don gudanar da builds kawai a kan agents da aka tabbatar cewa ana iya katse su.
- **Shawo kan yawaitar jobs**: ƙirƙiri jobs daga samfura, kwafe su, adana su, bincike su kuma kashe su, sannan nemo dogaro mai zagayawa.
- **Hanzarta pipelines**: tsawon lokacin kowane mataki, wuraren cunkoso, trends da abubuwan da ba a saba gani ba, da fitarwar Prometheus don lokutan da ka rubuta.
- **Tura aiki da Helm**: yi lint kuma tura charts tare da arguments da aka tantance kuma aka yi musu escape don shell.
- **Dawo da agents**: binciken lafiya a zagaye ɗaya wanda zai iya sake haɗa agents da ba sa kan layi, ba tare da threads na bayan fage ba.

### Iyakokin da aka sani

- **Credentials**: `rotateCredentials` yana iya sauya (rotate) kalmomin sirri da rubutun sirri ne kawai. Credentials na tsarin (system) da ke cikin global domain kawai ake ɗauka; ba a haɗa credentials na folder da na sauran domain ba. Builds suna iya jera credentials ne kawai, sai dai idan administrator ya ba da ƙarin izini.
- **Kuɗi**: alkaluman ƙiyasi ne kawai daga farashin da aka gina a ciki don AWS, Azure, Google Cloud da Kubernetes. Optimizer yana tsara canje-canje amma ba ya aiwatar da su.
- **Backup**: ba a haɗa tarihin build da saitunan global na yawancin plugins ba. Ana iya amfani da backup na asali don buɗe ɓoyayyun credentials ɗinka, don haka ka kare shi kamar kalmar sirri. Restore yana rubutawa nan take sai dai idan ka nemi preview. Builds ba za su iya yin backup ko restore ba sai dai idan administrator ya ba da izini.
- **Helm**: ka sa ƙimomi masu sirri a cikin fayil na values. `setValues` suna bayyana a log na build a matsayin ɓangaren umarnin. Dry run yana buga Secrets da aka ayyana a matsayin Helm hooks gaba ɗaya a cikin log na build.

## An gwada a kan Jenkins na gaske

Jenkins yana gudanar da shared libraries da Groovy 2.4 nasa, don haka code da ya yi compile a build zai iya kasawa duk da haka a kan controller. Saboda haka kowane pull request zuwa `main` ana gwada shi a kan controller na Jenkins mai aiki a kan Java 25, tare da unit tests a kan Java 21 da 25.

## Takardun bayani

Cikakkun takardun bayani suna cikin Turanci.

- [Duk matakan Pipeline](../../../README.md#shared-library-pipeline-steps-vars)
- [Scripts na console](../../../docs/scripts.md)
- [Jagorar sarkar samarwa](../../../docs/supply-chain.md)
- [Ginawa da gwaji](../../../docs/testing.md)
- [Jagorar haɓakawa](../../../docs/upgrading.md)
- [Rajistar canje-canje](../../../CHANGELOG.md)

## Ba da Gudummawa

Ana maraba da gudummawa! Da fatan za a bi [Jagororin Ba da Gudummawa](../../../CONTRIBUTING.md) namu.

## Tsaro

Don damuwar tsaro, da fatan za a duba [Manufar Tsaro](../../../SECURITY.md) namu.

## Lasisi

Wannan aikin yana da lasisi ƙarƙashin Lasisin MIT - duba fayil ɗin [LICENSE](../../../LICENSE) don cikakken bayani.
