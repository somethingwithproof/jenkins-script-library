<!-- translations:start -->
**Languages:** [English](../../../README.md) · **Filipino** · [Deutsch](../de/README.md) · [Español](../es/README.md) · [Français](../fr/README.md) · [Português (BR)](../pt-BR/README.md) · [Русский](../ru/README.md) · [日本語](../ja/README.md) · [한국어](../ko/README.md) · [简体中文](../zh-CN/README.md) · [العربية](../ar/README.md) · [हिन्दी](../hi/README.md)

<details>
<summary>All 48 languages (Tier 1, Africa, Asia, Balkans)</summary>

- **Tier 1:** [English](../../../README.md) · [Deutsch](../de/README.md) · [Español](../es/README.md) · [Français](../fr/README.md) · [Italiano](../it/README.md) · [Português (BR)](../pt-BR/README.md) · [Nederlands](../nl/README.md) · [Русский](../ru/README.md) · [Українська](../uk/README.md) · [日本語](../ja/README.md) · [한국어](../ko/README.md) · [简体中文](../zh-CN/README.md) · [繁體中文](../zh-TW/README.md) · [العربية](../ar/README.md) · [हिन्दी](../hi/README.md) · [Polski](../pl/README.md) · [Türkçe](../tr/README.md) · [Svenska](../sv/README.md) · [Tiếng Việt](../vi/README.md) · [Bahasa Indonesia](../id/README.md)
- **Africa:** [Afrikaans](../af-ZA/README.md) · [አማርኛ](../am-ET/README.md) · [العربية (مصر)](../ar-EG/README.md) · [العربية (المغرب)](../ar-MA/README.md) · [Français (Maroc)](../fr-MA/README.md) · [Français (Sénégal)](../fr-SN/README.md) · [Hausa](../ha-NG/README.md) · [Igbo](../ig-NG/README.md) · [Malagasy](../mg-MG/README.md) · [Kinyarwanda](../rw-RW/README.md) · [Soomaali](../so-SO/README.md) · [Kiswahili](../sw-KE/README.md) · [isiXhosa](../xh-ZA/README.md) · [Yorùbá](../yo-NG/README.md) · [isiZulu](../zu-ZA/README.md)
- **Asia:** [বাংলা](../bn/README.md) · [فارسی](../fa/README.md) · [עברית](../he/README.md) · [मराठी](../mr/README.md) · [தமிழ்](../ta/README.md) · [తెలుగు](../te/README.md) · [ไทย](../th/README.md) · [اردو](../ur/README.md) · [Bahasa Melayu](../ms/README.md) · **Filipino**
- **Balkans:** [Bosanski](../bs/README.md) · [Hrvatski](../hr/README.md) · [Српски](../sr/README.md)

</details>
<!-- translations:end -->

Ang Ingles na [README](../../../README.md) ang opisyal na bersyon.

# Jenkins Script Library

[![CI](https://github.com/somethingwithproof/jenkins-script-library/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/somethingwithproof/jenkins-script-library/actions/workflows/ci.yml)
[![Quality Gate](https://sonarcloud.io/api/project_badges/measure?project=somethingwithproof_jenkins-script-library&metric=alert_status)](https://sonarcloud.io/summary/new_code?id=somethingwithproof_jenkins-script-library)
[![Release](https://img.shields.io/github/v/release/somethingwithproof/jenkins-script-library)](https://github.com/somethingwithproof/jenkins-script-library/releases)
[![License](https://img.shields.io/badge/license-MIT-blue)](../../../LICENSE)
[![OpenSSF Scorecard](https://api.scorecard.dev/projects/github.com/somethingwithproof/jenkins-script-library/badge)](https://scorecard.dev/viewer/?uri=github.com/somethingwithproof/jenkins-script-library)

**Patakbuhin ang Jenkins na parang isang produkto, hindi tambak ng mga snippet sa Script Console.** I-audit ang iyong controller, itala ang na-build mo, i-backup ang core configuration nito, at pagtrabahuhin ang spot capacity, diretso mula sa isang `Jenkinsfile`.

Binibigyan ng `jenkins-script-library` ang mga Jenkins administrator at platform engineer ng 18 Pipeline step na handa nang tawagin at mahigit 25 console script, na sumasaklaw sa AWS, Azure, Google Cloud, Kubernetes at Oracle Cloud. Walang kailangang i-compile: ituro ang isang kasalukuyang Jenkins LTS sa repository na ito at simulang tawagin ang mga step.

## Handa para sa 2027

[Tatapusin ng Jenkins ang suporta sa Java 21 sa Setyembre 2027](https://www.jenkins.io/doc/book/platform-information/support-policy-java/), at [wala nang release ang Helm 3 pagkalipas ng 10 Pebrero 2027](https://helm.sh/blog/helm-v3-end-of-life). Unahan ang dalawa:

- **Hanapin ang lumang Java bago nito sirain ang isang upgrade.** Sinusuri ng `auditJavaRuntimes` ang controller at bawat nakakonektang agent batay sa support policy ng Jenkins.
- **Alamin nang eksakto kung ano ang pinapatakbo ng iyong controller.** Nagsusulat ang `controllerSbom` ng CycloneDX inventory ng Jenkins core at bawat plugin, kasama ang mga security advisory na inilathala para sa mga bersiyong iyon.
- **Ipakita kung saan galing ang iyong mga artifact.** Hina-hash ng `buildProvenance` ang mga naka-archive na artifact sa controller at nagsusulat ng unsigned na SLSA v1 provenance, handa para pirmahan mo.
- **Lumipat sa Helm 4.** Ini-install ito ng `helmDeploy.setup()` sa build agent, at maaari ka pa ring magtukoy ng 3.x na bersiyon habang nagma-migrate.

## Mabilisang pagsisimula

1. Sa **Manage Jenkins > System > Global Trusted Pipeline Libraries**, magdagdag ng library na pinangalanang `jenkins-script-library` na may Git URL na `https://github.com/somethingwithproof/jenkins-script-library.git` at default na bersiyong `main`.
2. Patakbuhin ang Pipeline na ito. Bibigyan ka nito ng unang health report at wala itong binabagong setting ng controller.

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

Ina-archive ng build ang buong inventory bilang `jenkins-controller.cdx.json`.

> [!IMPORTANT]
> Sa ngayon, gamitin ang `main` o isang commit SHA. Ang tag na `v1.0.0` ay may 7 lang sa 18 step at wala ni isa sa mga feature ng 2027.

## Ano ang magagawa mo

- **Higpitan ang controller**: mga security audit, pagsusuri ng plugin drift laban sa isang manifest, at mga vulnerability scan batay sa sariling mga advisory ng Jenkins.
- **Mag-recover nang may kumpiyansa**: mga backup ng core settings, credential, user, job, node at plugin, piling pag-restore na may preview, at mga kopya ng bawat file na pinapalitan ng restore.
- **Bawasan ang gastos sa cloud**: mga pagtatantiya ng gastos, badyet at alokasyon, dagdag pa ang `provisionSpot` para humiling ng interruptible na capacity at `withSpotAgent` para magpatakbo ng mga build sa mga agent lang na napatunayang interruptible.
- **Paamuin ang nagkalat na mga job**: gumawa ng mga job mula sa mga template, kopyahin, i-archive, i-audit at i-disable ang mga ito, at hanapin ang mga circular dependency.
- **Pabilisin ang mga pipeline**: mga oras ng bawat stage, bottleneck, trend at anomalya, at Prometheus output para sa mga timing na itinatala mo.
- **Mag-ship gamit ang Helm**: i-lint at i-deploy ang mga chart na may mga argument na validated at shell-escaped.
- **Ibalik ang mga agent**: mga single-pass na health check na kayang muling ikonekta ang mga offline na agent, nang walang background thread.

### Mga alam na limitasyon

- **Mga credential**: Mga password at secret text lang ang kayang i-rotate ng `rotateCredentials`. Mga system credential lang sa global domain ang saklaw; hindi kasama ang mga credential ng folder at ang ibang domain. Ang magagawa lang ng mga build ay ilista ang mga credential, maliban kung magpahintulot ng higit pa ang isang administrator.
- **Mga gastos**: ang mga halaga ay magaspang na pagtatantiya mula sa mga built-in na presyo para sa AWS, Azure, Google Cloud at Kubernetes. Nagpaplano ng mga pagbabago ang optimizer pero hindi nito inilalapat ang mga ito.
- **Mga backup**: hindi kasama ang build history at ang mga global setting ng karamihan sa mga plugin. Kayang i-decrypt ng default na backup ang iyong mga credential, kaya protektahan ito na parang password. Agad na nagsusulat ang restore maliban kung humingi ka ng preview. Hindi makakapag-backup o makakapag-restore ang mga build maliban kung pahintulutan ito ng isang administrator.
- **Helm**: ipasa ang mga sensitibong value sa isang values file. Lumalabas ang `setValues` sa build log bilang bahagi ng command. Buong inilalabas ng dry run sa build log ang mga Secret na tinukoy bilang Helm hook.

## Sinubok sa totoong Jenkins

Pinapatakbo ng Jenkins ang mga shared library gamit ang sarili nitong Groovy 2.4, kaya ang code na nagko-compile sa isang build ay maaari pa ring pumalya sa controller. Dahil dito, bawat pull request sa `main` ay pinapatakbo laban sa isang live na Jenkins controller sa Java 25, na may mga unit test sa Java 21 at 25.

## Dokumentasyon

Nasa Ingles ang detalyadong dokumentasyon.

- [Lahat ng Pipeline step](../../../README.md#shared-library-pipeline-steps-vars)
- [Mga console script](../../../docs/scripts.md)
- [Gabay sa supply chain](../../../docs/supply-chain.md)
- [Build at pagsubok](../../../docs/testing.md)
- [Gabay sa pag-upgrade](../../../docs/upgrading.md)
- [Changelog](../../../CHANGELOG.md)

## Pag-aambag

Malugod na tinatanggap ang mga ambag! Mangyaring sundin ang aming [Mga Alituntunin sa Pag-aambag](../../../CONTRIBUTING.md).

## Seguridad

Para sa mga alalahanin sa seguridad, mangyaring suriin ang aming [Patakaran sa Seguridad](../../../SECURITY.md).

## Lisensya

Lisensyado ang proyektong ito sa ilalim ng MIT License - tingnan ang file na [LICENSE](../../../LICENSE) para sa mga detalye.
