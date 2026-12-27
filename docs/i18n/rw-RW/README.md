<!-- translations:start -->
**Languages:** [English](../../../README.md) · **Kinyarwanda** · [Deutsch](../de/README.md) · [Español](../es/README.md) · [Français](../fr/README.md) · [Português (BR)](../pt-BR/README.md) · [Русский](../ru/README.md) · [日本語](../ja/README.md) · [한국어](../ko/README.md) · [简体中文](../zh-CN/README.md) · [العربية](../ar/README.md) · [हिन्दी](../hi/README.md)

<details>
<summary>All 48 languages (Tier 1, Africa, Asia, Balkans)</summary>

- **Tier 1:** [English](../../../README.md) · [Deutsch](../de/README.md) · [Español](../es/README.md) · [Français](../fr/README.md) · [Italiano](../it/README.md) · [Português (BR)](../pt-BR/README.md) · [Nederlands](../nl/README.md) · [Русский](../ru/README.md) · [Українська](../uk/README.md) · [日本語](../ja/README.md) · [한국어](../ko/README.md) · [简体中文](../zh-CN/README.md) · [繁體中文](../zh-TW/README.md) · [العربية](../ar/README.md) · [हिन्दी](../hi/README.md) · [Polski](../pl/README.md) · [Türkçe](../tr/README.md) · [Svenska](../sv/README.md) · [Tiếng Việt](../vi/README.md) · [Bahasa Indonesia](../id/README.md)
- **Africa:** [Afrikaans](../af-ZA/README.md) · [አማርኛ](../am-ET/README.md) · [العربية (مصر)](../ar-EG/README.md) · [العربية (المغرب)](../ar-MA/README.md) · [Français (Maroc)](../fr-MA/README.md) · [Français (Sénégal)](../fr-SN/README.md) · [Hausa](../ha-NG/README.md) · [Igbo](../ig-NG/README.md) · [Malagasy](../mg-MG/README.md) · **Kinyarwanda** · [Soomaali](../so-SO/README.md) · [Kiswahili](../sw-KE/README.md) · [isiXhosa](../xh-ZA/README.md) · [Yorùbá](../yo-NG/README.md) · [isiZulu](../zu-ZA/README.md)
- **Asia:** [বাংলা](../bn/README.md) · [فارسی](../fa/README.md) · [עברית](../he/README.md) · [मराठी](../mr/README.md) · [தமிழ்](../ta/README.md) · [తెలుగు](../te/README.md) · [ไทย](../th/README.md) · [اردو](../ur/README.md) · [Bahasa Melayu](../ms/README.md) · [Filipino](../fil/README.md)
- **Balkans:** [Bosanski](../bs/README.md) · [Hrvatski](../hr/README.md) · [Српски](../sr/README.md)

</details>
<!-- translations:end -->

The English [README](../../../README.md) is the authoritative version.

# Jenkins Script Library

[![CI](https://github.com/somethingwithproof/jenkins-script-library/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/somethingwithproof/jenkins-script-library/actions/workflows/ci.yml)
[![Quality Gate](https://sonarcloud.io/api/project_badges/measure?project=somethingwithproof_jenkins-script-library&metric=alert_status)](https://sonarcloud.io/summary/new_code?id=somethingwithproof_jenkins-script-library)
[![Release](https://img.shields.io/github/v/release/somethingwithproof/jenkins-script-library)](https://github.com/somethingwithproof/jenkins-script-library/releases)
[![License](https://img.shields.io/badge/license-MIT-blue)](../../../LICENSE)
[![OpenSSF Scorecard](https://api.scorecard.dev/projects/github.com/somethingwithproof/jenkins-script-library/badge)](https://scorecard.dev/viewer/?uri=github.com/somethingwithproof/jenkins-script-library)

**Koresha Jenkins nk'igicuruzwa cyuzuye, aho kuba ikirundo cy'uduce twa Script Console.** Genzura controller yawe, andika ibyo wubatse, kora backup y'igenamiterere ryayo ry'ibanze, kandi ukoreshe ubushobozi bwa spot, byose uhereye muri `Jenkinsfile`.

`jenkins-script-library` iha abayobozi ba Jenkins n'abainjeniyeri ba platform intambwe 18 za Pipeline ziteguye guhamagarwa na script za console zirenga 25, za AWS, Azure, Google Cloud, Kubernetes na Oracle Cloud. Nta kintu cyo gukora compile: yobora Jenkins LTS igezweho kuri ubu bubiko maze utangire guhamagara intambwe.

## Yiteguye 2027

Jenkins [izahagarika gushyigikira Java 21 muri Nzeri 2027](https://www.jenkins.io/doc/book/platform-information/support-policy-java/), kandi [Helm 3 nta verisiyo nshya izabona nyuma ya 10 Gashyantare 2027](https://helm.sh/blog/helm-v3-end-of-life). Byitegure byombi hakiri kare:

- **Tahura Java ishaje mbere y'uko yica ivugurura.** `auditJavaRuntimes` igenzura controller na buri agent ihujwe nayo ikurikije politiki ya Jenkins yo gushyigikira.
- **Menya neza ibikorera kuri controller yawe.** `controllerSbom` yandika urutonde rwa CycloneDX rwa Jenkins core na buri plugin, hamwe n'amatangazo y'umutekano yatangajwe kuri izo verisiyo.
- **Erekana aho artifact zawe zavuye.** `buildProvenance` ibara hash za artifact zabitswe kuri controller ikandika SLSA v1 provenance idasinyweho, yiteguye ko uyisinya.
- **Imukira kuri Helm 4.** `helmDeploy.setup()` iyishyira kuri build agent, kandi ushobora gukomeza kuvuga verisiyo ya 3.x mu gihe ukimuka.

## Gutangira vuba

1. Muri **Manage Jenkins > System > Global Trusted Pipeline Libraries**, ongeraho isomero ryitwa `jenkins-script-library` rifite URL ya Git `https://github.com/somethingwithproof/jenkins-script-library.git` na verisiyo y'ibanze `main`.
2. Koresha iyi Pipeline. Iguha raporo ya mbere y'ubuzima kandi ntihindura igenamiterere na rimwe rya controller.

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

Build ibika urutonde rwuzuye nka `jenkins-controller.cdx.json`.

> [!IMPORTANT]
> Kuri ubu, koresha `main` cyangwa SHA ya commit. Tag ya `v1.0.0` ifite intambwe 7 gusa kuri 18 kandi nta na kimwe mu bintu byateguriwe 2027 ifite.

## Ibyo ushobora gukora

- **Rinda controller**: igenzura ry'umutekano, kugenzura niba plugin zitandukanye na manifest, no gushakisha intege nke z'umutekano hashingiwe ku matangazo y'umutekano ya Jenkins ubwayo.
- **Garura ufite icyizere**: backup z'igenamiterere ry'ibanze, credential, abakoresha, job, node na plugin, kugarura ibyatoranyijwe ubanje kubireba, na kopi za buri dosiye igarura risimbuye.
- **Gabanya ikiguzi cya cloud**: igereranya ry'ikiguzi, ingengo y'imari n'igabanya, hamwe na `provisionSpot` yo gusaba ubushobozi bushobora guhagarikwa na `withSpotAgent` yo gukoresha build gusa kuri agent byagenzuwe ko zishobora guhagarikwa.
- **Cunga ubwinshi bwa job**: kora job uhereye ku nyandikorugero, uzikoporore, uzibike mu bubiko, uzigenzure kandi uzihagarike, unashake dependency zizenguruka (circular).
- **Ihutisha pipeline**: igihe cya buri cyiciro, ahatinda, imigendekere n'ibidasanzwe, n'ibisohoka bya Prometheus ku bihe wanditse.
- **Ohereza ukoresheje Helm**: kora lint kandi wohereze chart ukoresheje argument zagenzuwe kandi zakorewe escape ya shell.
- **Garura agent**: igenzura ry'ubuzima rikorwa inshuro imwe rishobora kongera guhuza agent zitari ku murongo, nta thread zikorera inyuma.

### Imbibi zizwi

- **Credential**: `rotateCredentials` ishobora gusimbuza (rotate) gusa amagambo y'ibanga n'umwandiko w'ibanga. Harebwa gusa credential za sisitemu (system) ziri muri global domain; credential za folder n'izo mu zindi domain ntizirimo. Build zishobora gusa kugaragaza urutonde rwa credential, keretse umuyobozi yemeye ibirenzeho.
- **Ikiguzi**: imibare ni igereranya ritanonosoye rishingiye ku biciro byashyizwemo bya AWS, Azure, Google Cloud na Kubernetes. Optimizer itegura impinduka ariko ntizishyira mu bikorwa.
- **Backup**: amateka ya build n'igenamiterere rusange rya nyinshi muri plugin ntibirimo. Backup isanzwe ishobora gukoreshwa mu gufungura (decrypt) credential zawe, bityo yirinde nk'ijambo ry'ibanga. Restore ihita yandika keretse usabye preview. Build ntizishobora gukora backup cyangwa restore keretse umuyobozi abyemeye.
- **Helm**: shyira agaciro k'ibanga muri dosiye ya values. `setValues` zigaragara muri log ya build nk'igice cya command. Dry run yandika byuzuye muri log ya build Secret zasobanuwe nka Helm hook.

## Byageragejwe kuri Jenkins nyayo

Jenkins ikoresha amasomero asangiwe ikoresheje Groovy 2.4 yayo, bityo code ikora compile muri build ishobora kunanirwa kuri controller. Ni yo mpamvu buri pull request ijya kuri `main` igeragerezwa kuri controller ya Jenkins ikora kuri Java 25, hamwe na unit tests kuri Java 21 na 25.

## Inyandiko

Inyandiko zirambuye ziri mu Cyongereza.

- [Intambwe zose za Pipeline](../../../README.md#shared-library-pipeline-steps-vars)
- [Script za console](../../../docs/scripts.md)
- [Ubuyobozi kuri supply chain](../../../docs/supply-chain.md)
- [Kubaka no kugerageza](../../../docs/testing.md)
- [Ubuyobozi bwo kuvugurura](../../../docs/upgrading.md)
- [Urutonde rw'impinduka](../../../CHANGELOG.md)

## Gutanga umusanzu

Umusanzu wanyu urakaza neza! Nyamuneka kurikiza [Amabwiriza yo gutanga umusanzu](../../../CONTRIBUTING.md).

## Umutekano

Ku bibazo by'umutekano, nyamuneka suzuma [Politiki y'umutekano](../../../SECURITY.md).

## Uruhushya

Uyu mushinga ufite uruhushya rwa MIT - reba idosiye ya [LICENSE](../../../LICENSE) kugira ngo ubone ibisobanuro birambuye.
