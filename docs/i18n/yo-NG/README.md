<!-- translations:start -->
**Languages:** [English](../../../README.md) · **Yorùbá** · [Deutsch](../de/README.md) · [Español](../es/README.md) · [Français](../fr/README.md) · [Português (BR)](../pt-BR/README.md) · [Русский](../ru/README.md) · [日本語](../ja/README.md) · [한국어](../ko/README.md) · [简体中文](../zh-CN/README.md) · [العربية](../ar/README.md) · [हिन्दी](../hi/README.md)

<details>
<summary>All 48 languages (Tier 1, Africa, Asia, Balkans)</summary>

- **Tier 1:** [English](../../../README.md) · [Deutsch](../de/README.md) · [Español](../es/README.md) · [Français](../fr/README.md) · [Italiano](../it/README.md) · [Português (BR)](../pt-BR/README.md) · [Nederlands](../nl/README.md) · [Русский](../ru/README.md) · [Українська](../uk/README.md) · [日本語](../ja/README.md) · [한국어](../ko/README.md) · [简体中文](../zh-CN/README.md) · [繁體中文](../zh-TW/README.md) · [العربية](../ar/README.md) · [हिन्दी](../hi/README.md) · [Polski](../pl/README.md) · [Türkçe](../tr/README.md) · [Svenska](../sv/README.md) · [Tiếng Việt](../vi/README.md) · [Bahasa Indonesia](../id/README.md)
- **Africa:** [Afrikaans](../af-ZA/README.md) · [አማርኛ](../am-ET/README.md) · [العربية (مصر)](../ar-EG/README.md) · [العربية (المغرب)](../ar-MA/README.md) · [Français (Maroc)](../fr-MA/README.md) · [Français (Sénégal)](../fr-SN/README.md) · [Hausa](../ha-NG/README.md) · [Igbo](../ig-NG/README.md) · [Malagasy](../mg-MG/README.md) · [Kinyarwanda](../rw-RW/README.md) · [Soomaali](../so-SO/README.md) · [Kiswahili](../sw-KE/README.md) · [isiXhosa](../xh-ZA/README.md) · **Yorùbá** · [isiZulu](../zu-ZA/README.md)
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

**Ṣàkóso Jenkins bí ọjà kan, kì í ṣe bí òkìtì àwọn ègé Script Console.** Ṣàyẹ̀wò controller rẹ, ṣàkọsílẹ̀ ohun tí o kọ́, ṣe backup ìṣètò pàtàkì rẹ̀, kí o sì lo agbára spot, gbogbo rẹ̀ tààrà láti inú `Jenkinsfile`.

`jenkins-script-library` ń fún àwọn alábòójútó Jenkins àti àwọn onímọ̀-ẹ̀rọ platform ní ìgbésẹ̀ Pipeline 18 tí ó ṣetán láti pè àti script console tí ó ju 25 lọ, fún AWS, Azure, Google Cloud, Kubernetes àti Oracle Cloud. Kò sí ohun tí o nílò láti compile: tọ́ka Jenkins LTS ti lọ́wọ́lọ́wọ́ sí ibi ìpamọ́ koodu yìí kí o sì bẹ̀rẹ̀ sí pe àwọn ìgbésẹ̀.

## Ó ṣetán fún 2027

Jenkins [yóò dáwọ́ àtìlẹ́yìn Java 21 dúró ní Oṣù Kẹsàn-án 2027](https://www.jenkins.io/doc/book/platform-information/support-policy-java/), àti pé [Helm 3 kò ní gba ẹ̀dà tuntun lẹ́yìn 10 Oṣù Kejì 2027](https://helm.sh/blog/helm-v3-end-of-life). Múra sílẹ̀ fún méjèèjì ṣáájú:

- **Wá Java tí ó ti pẹ́ kí ó tó ba ìgbéga jẹ́.** `auditJavaRuntimes` ń ṣàyẹ̀wò controller àti gbogbo agent tí ó so mọ́ ọn ní ìbámu pẹ̀lú ìlànà àtìlẹ́yìn Jenkins.
- **Mọ ohun tí ó ń ṣiṣẹ́ lórí controller rẹ gan-an.** `controllerSbom` ń kọ àkójọ CycloneDX ti Jenkins core àti gbogbo plugin, pẹ̀lú àwọn ìkìlọ̀ ààbò tí a tẹ̀jáde fún àwọn ẹ̀dà wọ̀nyẹn.
- **Fi ibi tí àwọn artifact rẹ ti wá hàn.** `buildProvenance` ń ṣírò hash àwọn artifact tí a fipamọ́ lórí controller, ó sì ń kọ SLSA v1 provenance tí a kò fọwọ́ sí, tí ó ṣetán fún ọ láti fọwọ́ sí.
- **Kó lọ sí Helm 4.** `helmDeploy.setup()` ń fi í sórí build agent, o sì tún lè dárúkọ ẹ̀dà 3.x nígbà tí o bá ń kó lọ.

## Ìbẹ̀rẹ̀ kíákíá

1. Nínú **Manage Jenkins > System > Global Trusted Pipeline Libraries**, fi ibi-ìkówèésí koodu kan tí a pè ní `jenkins-script-library` kún un, pẹ̀lú URL Git `https://github.com/somethingwithproof/jenkins-script-library.git` àti ẹ̀dà àìyípadà `main`.
2. Mú Pipeline yìí ṣiṣẹ́. Ó fún ọ ní ìròyìn ìlera àkọ́kọ́, kò sì yí ètò controller kankan padà.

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

Build náà ń fi àkójọ kíkún pamọ́ gẹ́gẹ́ bí `jenkins-controller.cdx.json`.

> [!IMPORTANT]
> Lo `main` tàbí commit SHA fún ìsinsìnyí. Tag `v1.0.0` ní ìgbésẹ̀ 7 péré nínú 18, kò sì ní ìkankan nínú àwọn ẹ̀yà-iṣẹ́ 2027.

## Ohun tí o lè ṣe

- **Dáàbò bo controller**: àwọn àyẹ̀wò ààbò, ṣíṣàyẹ̀wò bóyá àwọn plugin yàtọ̀ sí manifest, àti wíwá àìlera ààbò tí ó dá lórí àwọn ìkìlọ̀ ààbò ti Jenkins fúnra rẹ̀.
- **Dá padà pẹ̀lú ìgboyà**: backup àwọn ètò pàtàkì, credential, àwọn olùmúlò, job, node àti plugin, ìdápadà àwọn ohun tí a yàn pẹ̀lú àkọ́wò, àti ẹ̀dà gbogbo fáìlì tí ìdápadà bá rọ́pò.
- **Dín ìnáwó cloud kù**: àfojúdíwọ̀n iye owó, ètò ìṣúná àti ìpín, pẹ̀lú `provisionSpot` láti béèrè agbára tí a lè dá dúró àti `withSpotAgent` láti mú build ṣiṣẹ́ lórí àwọn agent tí a ti fìdí rẹ̀ múlẹ̀ pé a lè dá wọn dúró nìkan.
- **Ṣàkóso ọ̀pọ̀ job**: ṣẹ̀dá job láti inú àwọn template, ṣe ẹ̀dà wọn, fi wọ́n pamọ́, ṣàyẹ̀wò wọn kí o sì ṣe disable wọn, kí o sì wá àwọn ìgbẹ́kẹ̀lé tí ó ń yípo.
- **Mú pipeline yára**: àkókò ìpele kọ̀ọ̀kan, àwọn ibi ìdíwọ́, ìtẹ̀sí àti àwọn ohun tí kò wọ́pọ̀, àti àbájáde Prometheus fún àwọn àkókò tí o ṣàkọsílẹ̀.
- **Gbé iṣẹ́ jáde pẹ̀lú Helm**: ṣe lint kí o sì gbé àwọn chart jáde pẹ̀lú àwọn argument tí a ti ṣàyẹ̀wò tí a sì ṣe escape fún shell.
- **Dá àwọn agent padà**: àyẹ̀wò ìlera lẹ́ẹ̀kan ṣoṣo tí ó lè tún so àwọn agent tí kò sí lórí ayélujára pọ̀, láìsí thread abẹ́lẹ̀ kankan.

### Àwọn ààlà tí a mọ̀

- **Credential**: Ọ̀rọ̀ aṣínà àti ọ̀rọ̀ àṣírí (secret text) nìkan ni `rotateCredentials` lè pàrọ̀ (rotate). Àwọn credential ti ẹ̀rọ (system) tí ó wà nínú global domain nìkan ni ó kàn; a kò fi àwọn credential ti folder àti ti àwọn domain mìíràn kún un. Àwọn build lè to àwọn credential nìkan, àyàfi tí alábòójútó bá gbà láàyè jù bẹ́ẹ̀ lọ.
- **Ìnáwó**: àwọn iye náà jẹ́ àfojúdíwọ̀n lásán láti inú àwọn owó tí a kọ́ sínú rẹ̀ fún AWS, Azure, Google Cloud àti Kubernetes. Optimizer ń ṣètò àwọn àyípadà ṣùgbọ́n kì í fi wọ́n sílò.
- **Backup**: ìtàn build àti ètò gbogbogbò ti ọ̀pọ̀ jùlọ nínú àwọn plugin kò sí nínú rẹ̀. A lè fi backup àkọ́kọ́ṣe tú ìpàrokò (decrypt) àwọn credential rẹ, nítorí náà dáàbò bò ó bí ọ̀rọ̀ aṣínà. Restore máa ń kọ lẹ́sẹ̀kẹsẹ̀ àyàfi tí o bá béèrè fún preview. Àwọn build kò lè ṣe backup tàbí restore àyàfi tí alábòójútó bá gbà á láàyè.
- **Helm**: fi àwọn iye aláṣìírí sínú fáìlì values. `setValues` máa ń hàn nínú log build gẹ́gẹ́ bí apá kan àṣẹ náà. Dry run máa ń tẹ àwọn Secret tí a ṣàlàyé gẹ́gẹ́ bí Helm hook jáde ní kíkún sínú log build.

## A ti dán an wò lórí Jenkins gidi

Jenkins ń fi Groovy 2.4 tirẹ̀ mú àwọn shared library ṣiṣẹ́, nítorí náà koodu tí ó compile nínú build ṣì lè kùnà lórí controller. Nítorí náà, gbogbo pull request sí `main` ni a ń dán wò lórí controller Jenkins gidi tí ó ń ṣiṣẹ́ lórí Java 25, pẹ̀lú unit test lórí Java 21 àti 25.

## Àwọn ìwé àlàyé

Àwọn ìwé àlàyé kíkún wà ní èdè Gẹ̀ẹ́sì.

- [Gbogbo ìgbésẹ̀ Pipeline](../../../README.md#shared-library-pipeline-steps-vars)
- [Àwọn script console](../../../docs/scripts.md)
- [Ìtọ́sọ́nà ẹ̀wọ̀n ìpèsè](../../../docs/supply-chain.md)
- [Kíkọ́ àti ìdánwò](../../../docs/testing.md)
- [Ìtọ́sọ́nà ìgbéga](../../../docs/upgrading.md)
- [Àkọsílẹ̀ àyípadà](../../../CHANGELOG.md)

## Ìkópa

Àwọn ìkópa ṣe ìtẹ́wọ́gbà! Jọ̀wọ́ tẹ̀lé [Àwọn Ìtọ́sọ́nà Ìkópa](../../../CONTRIBUTING.md) wa.

## Ààbò

Fún àwọn àníyàn ààbò, jọ̀wọ́ ṣàyẹ̀wò [Ìlànà Ààbò](../../../SECURITY.md) wa.

## Ìwé-àṣẹ

A fún iṣẹ́ àkànṣe yìí ní ìwé-àṣẹ lábẹ́ Ìwé-àṣẹ MIT - wo fáìlì [LICENSE](../../../LICENSE) fún àwọn àlàyé.
