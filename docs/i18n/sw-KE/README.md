<!-- translations:start -->
**Languages:** [English](../../../README.md) · **Kiswahili** · [Deutsch](../de/README.md) · [Español](../es/README.md) · [Français](../fr/README.md) · [Português (BR)](../pt-BR/README.md) · [Русский](../ru/README.md) · [日本語](../ja/README.md) · [한국어](../ko/README.md) · [简体中文](../zh-CN/README.md) · [العربية](../ar/README.md) · [हिन्दी](../hi/README.md)

<details>
<summary>All 48 languages (Tier 1, Africa, Asia, Balkans)</summary>

- **Tier 1:** [English](../../../README.md) · [Deutsch](../de/README.md) · [Español](../es/README.md) · [Français](../fr/README.md) · [Italiano](../it/README.md) · [Português (BR)](../pt-BR/README.md) · [Nederlands](../nl/README.md) · [Русский](../ru/README.md) · [Українська](../uk/README.md) · [日本語](../ja/README.md) · [한국어](../ko/README.md) · [简体中文](../zh-CN/README.md) · [繁體中文](../zh-TW/README.md) · [العربية](../ar/README.md) · [हिन्दी](../hi/README.md) · [Polski](../pl/README.md) · [Türkçe](../tr/README.md) · [Svenska](../sv/README.md) · [Tiếng Việt](../vi/README.md) · [Bahasa Indonesia](../id/README.md)
- **Africa:** [Afrikaans](../af-ZA/README.md) · [አማርኛ](../am-ET/README.md) · [العربية (مصر)](../ar-EG/README.md) · [العربية (المغرب)](../ar-MA/README.md) · [Français (Maroc)](../fr-MA/README.md) · [Français (Sénégal)](../fr-SN/README.md) · [Hausa](../ha-NG/README.md) · [Igbo](../ig-NG/README.md) · [Malagasy](../mg-MG/README.md) · [Kinyarwanda](../rw-RW/README.md) · [Soomaali](../so-SO/README.md) · **Kiswahili** · [isiXhosa](../xh-ZA/README.md) · [Yorùbá](../yo-NG/README.md) · [isiZulu](../zu-ZA/README.md)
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

**Endesha Jenkins kama bidhaa, si kama rundo la vipande vya Script Console.** Kagua controller yako, rekodi ulichojenga, hifadhi nakala rudufu ya usanidi wake mkuu, na utumie uwezo wa spot, yote moja kwa moja kutoka `Jenkinsfile`.

`jenkins-script-library` inawapa wasimamizi wa Jenkins na wahandisi wa majukwaa hatua 18 za Pipeline zilizo tayari kuitwa na zaidi ya script 25 za console, kwa AWS, Azure, Google Cloud, Kubernetes na Oracle Cloud. Hakuna cha kukompaili: elekeza Jenkins LTS ya sasa kwenye hazina hii na uanze kuita hatua.

## Tayari kwa 2027

Jenkins [itakomesha usaidizi wa Java 21 mnamo Septemba 2027](https://www.jenkins.io/doc/book/platform-information/support-policy-java/), na [Helm 3 haitapata matoleo mapya baada ya 10 Februari 2027](https://helm.sh/blog/helm-v3-end-of-life). Jiandae mapema kwa yote mawili:

- **Tafuta Java iliyopitwa na wakati kabla haijavuruga uboreshaji.** `auditJavaRuntimes` hukagua controller na kila agent iliyounganishwa dhidi ya sera ya usaidizi ya Jenkins.
- **Jua hasa kile controller yako inaendesha.** `controllerSbom` huandika orodha ya CycloneDX ya Jenkins core na kila plugin, pamoja na matangazo ya usalama yaliyochapishwa kwa matoleo hayo.
- **Onyesha artifacts zako zilitoka wapi.** `buildProvenance` hukokotoa hash za artifacts zilizohifadhiwa kwenye controller na kuandika SLSA v1 provenance isiyotiwa sahihi, tayari kwa wewe kuitia sahihi.
- **Hamia Helm 4.** `helmDeploy.setup()` huisakinisha kwenye build agent, na bado unaweza kutaja toleo la 3.x wakati unahama.

## Anza haraka

1. Katika **Manage Jenkins > System > Global Trusted Pipeline Libraries**, ongeza maktaba inayoitwa `jenkins-script-library` yenye URL ya Git `https://github.com/somethingwithproof/jenkins-script-library.git` na toleo chaguomsingi `main`.
2. Endesha Pipeline hii. Inakupa ripoti ya kwanza ya afya na haibadilishi mipangilio yoyote ya controller.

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

Build huhifadhi orodha kamili kama `jenkins-controller.cdx.json`.

> [!IMPORTANT]
> Tumia `main` au SHA ya commit kwa sasa. Tag ya `v1.0.0` ina hatua 7 tu kati ya 18 na haina kipengele chochote cha 2027.

## Unachoweza kufanya

- **Linda controller**: ukaguzi wa usalama, ukaguzi wa tofauti za plugin dhidi ya manifest, na uchanganuzi wa udhaifu unaotegemea matangazo ya usalama ya Jenkins yenyewe.
- **Rejesha kwa uhakika**: nakala rudufu za mipangilio mikuu, credentials, watumiaji, jobs, nodes na plugins, urejeshaji wa vitu vilivyochaguliwa wenye onyesho la awali, na nakala za kila faili ambayo urejeshaji unaibadilisha.
- **Punguza gharama za cloud**: makadirio ya gharama, bajeti na migao, pamoja na `provisionSpot` ya kuomba uwezo unaoweza kukatizwa na `withSpotAgent` ya kuendesha build kwenye agents zilizothibitishwa kuwa zinaweza kukatizwa pekee.
- **Dhibiti wingi wa jobs**: unda jobs kutoka kwa violezo, zinakili, ziweke kwenye kumbukumbu, zikague na uzizime, na utafute utegemezi wa mzunguko.
- **Ongeza kasi ya pipeline**: muda wa kila hatua, vikwazo, mielekeo na mambo yasiyo ya kawaida, na matokeo ya Prometheus kwa muda unaorekodi.
- **Sambaza kwa Helm**: fanya lint na usambaze chati kwa arguments zilizothibitishwa na kufanyiwa escape kwa ajili ya shell.
- **Rudisha agents**: ukaguzi wa afya wa mzunguko mmoja unaoweza kuunganisha tena agents zilizo nje ya mtandao, bila threads za chinichini.

### Mapungufu yanayojulikana

- **Credentials**: `rotateCredentials` inaweza kubadilisha (rotate) nenosiri na maandishi ya siri pekee. Ni credentials za mfumo zilizo katika global domain pekee zinazoshughulikiwa; credentials za folda na domain nyingine hazijumuishwi. Build zinaweza tu kuorodhesha credentials, isipokuwa msimamizi aruhusu zaidi.
- **Gharama**: takwimu ni makadirio ya takriban tu kutoka bei zilizojengwa ndani za AWS, Azure, Google Cloud na Kubernetes. Optimizer hupanga mabadiliko lakini haiyatekelezi.
- **Nakala rudufu**: historia ya build na mipangilio ya jumla ya sehemu kubwa ya plugin haijumuishwi. Nakala rudufu ya kawaida inaweza kutumiwa kusimbua credentials zako, kwa hivyo ilinde kama nenosiri. Urejeshaji huandika mara moja isipokuwa uombe onyesho la awali. Build haziwezi kuhifadhi nakala rudufu wala kurejesha isipokuwa msimamizi aruhusu.
- **Helm**: pitisha thamani nyeti katika faili ya values. `setValues` huonekana kwenye log ya build kama sehemu ya amri. Dry run huchapisha kikamilifu kwenye log ya build Secrets zilizofafanuliwa kama Helm hooks.

## Imejaribiwa kwenye Jenkins halisi

Jenkins huendesha maktaba za pamoja kwa Groovy 2.4 yake yenyewe, kwa hivyo msimbo unaokompaili kwenye build bado unaweza kushindwa kwenye controller. Kwa hiyo kila pull request kwenda `main` hujaribiwa dhidi ya controller halisi ya Jenkins inayoendeshwa kwenye Java 25, pamoja na majaribio ya vitengo kwenye Java 21 na 25.

## Nyaraka

Nyaraka za kina ziko kwa Kiingereza.

- [Hatua zote za Pipeline](../../../README.md#shared-library-pipeline-steps-vars)
- [Script za console](../../../docs/scripts.md)
- [Mwongozo wa mnyororo wa ugavi](../../../docs/supply-chain.md)
- [Kujenga na kujaribu](../../../docs/testing.md)
- [Mwongozo wa kuboresha](../../../docs/upgrading.md)
- [Kumbukumbu ya mabadiliko](../../../CHANGELOG.md)

## Kuchangia

Michango inakaribishwa! Tafadhali fuata [Miongozo yetu ya Kuchangia](../../../CONTRIBUTING.md).

## Usalama

Kwa masuala ya usalama, tafadhali kagua [Sera yetu ya Usalama](../../../SECURITY.md).

## Leseni

Mradi huu una leseni chini ya Leseni ya MIT - tazama faili ya [LICENSE](../../../LICENSE) kwa maelezo zaidi.
