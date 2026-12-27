<!-- translations:start -->
**Languages:** [English](../../../README.md) · **Igbo** · [Deutsch](../de/README.md) · [Español](../es/README.md) · [Français](../fr/README.md) · [Português (BR)](../pt-BR/README.md) · [Русский](../ru/README.md) · [日本語](../ja/README.md) · [한국어](../ko/README.md) · [简体中文](../zh-CN/README.md) · [العربية](../ar/README.md) · [हिन्दी](../hi/README.md)

<details>
<summary>All 48 languages (Tier 1, Africa, Asia, Balkans)</summary>

- **Tier 1:** [English](../../../README.md) · [Deutsch](../de/README.md) · [Español](../es/README.md) · [Français](../fr/README.md) · [Italiano](../it/README.md) · [Português (BR)](../pt-BR/README.md) · [Nederlands](../nl/README.md) · [Русский](../ru/README.md) · [Українська](../uk/README.md) · [日本語](../ja/README.md) · [한국어](../ko/README.md) · [简体中文](../zh-CN/README.md) · [繁體中文](../zh-TW/README.md) · [العربية](../ar/README.md) · [हिन्दी](../hi/README.md) · [Polski](../pl/README.md) · [Türkçe](../tr/README.md) · [Svenska](../sv/README.md) · [Tiếng Việt](../vi/README.md) · [Bahasa Indonesia](../id/README.md)
- **Africa:** [Afrikaans](../af-ZA/README.md) · [አማርኛ](../am-ET/README.md) · [العربية (مصر)](../ar-EG/README.md) · [العربية (المغرب)](../ar-MA/README.md) · [Français (Maroc)](../fr-MA/README.md) · [Français (Sénégal)](../fr-SN/README.md) · [Hausa](../ha-NG/README.md) · **Igbo** · [Malagasy](../mg-MG/README.md) · [Kinyarwanda](../rw-RW/README.md) · [Soomaali](../so-SO/README.md) · [Kiswahili](../sw-KE/README.md) · [isiXhosa](../xh-ZA/README.md) · [Yorùbá](../yo-NG/README.md) · [isiZulu](../zu-ZA/README.md)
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

**Jiri Jenkins dị ka ngwaahịa, ọ bụghị dị ka ikpo obere koodu Script Console.** Nyochaa controller gị, dekọọ ihe ị wuru, mee backup nke isi nhazi ya, ma jiri ikike spot rụọ ọrụ, ha niile ozugbo site na `Jenkinsfile`.

`jenkins-script-library` na-enye ndị nchịkwa Jenkins na ndị injinia platform nzọụkwụ Pipeline 18 dị njikere ịkpọ na skriptị console karịrị 25, maka AWS, Azure, Google Cloud, Kubernetes na Oracle Cloud. Ọ nweghị ihe ị ga-achịkọta (compile): tụọ Jenkins LTS dị ugbu a aka na ebe nchekwa koodu a wee malite ịkpọ nzọụkwụ.

## Njikere maka 2027

Jenkins [ga-akwụsị nkwado Java 21 na Septemba 2027](https://www.jenkins.io/doc/book/platform-information/support-policy-java/), ma [Helm 3 agaghị enweta ụdị ọhụrụ mgbe 10 Febrụwarị 2027 gachara](https://helm.sh/blog/helm-v3-end-of-life). Kwadebe maka ha abụọ tupu oge eruo:

- **Chọta Java ochie tupu ya emebie nkwalite.** `auditJavaRuntimes` na-enyocha controller na agent ọ bụla ejikọrọ dị ka amụma nkwado Jenkins si dị.
- **Mara kpọmkwem ihe na-arụ ọrụ na controller gị.** `controllerSbom` na-ede ndepụta CycloneDX nke Jenkins core na plugin ọ bụla, ya na ọkwa nchekwa e bipụtara maka ụdị ndị ahụ.
- **Gosi ebe artifact gị si bịa.** `buildProvenance` na-agbakọ hash nke artifact ndị echekwara na controller ma dee SLSA v1 provenance nke a bịanyebeghị aka, dị njikere ka ị bịanye aka na ya.
- **Kwaga na Helm 4.** `helmDeploy.setup()` na-etinye ya na build agent, ị ka nwekwara ike ịkpọ ụdị 3.x aha ka ị na-akwaga.

## Mbido ngwa ngwa

1. Na **Manage Jenkins > System > Global Trusted Pipeline Libraries**, tinye ọba akwụkwọ koodu aha ya bụ `jenkins-script-library` nwere URL Git `https://github.com/somethingwithproof/jenkins-script-library.git` na ụdị ndabara `main`.
2. Malite Pipeline a. Ọ na-enye gị akụkọ ahụike nke mbụ ma ọ naghị agbanwe ntọala controller ọ bụla.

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

Build ahụ na-echekwa ndepụta zuru ezu dị ka `jenkins-controller.cdx.json`.

> [!IMPORTANT]
> Jiri `main` ma ọ bụ commit SHA ugbu a. Tag `v1.0.0` nwere naanị nzọụkwụ 7 n'ime 18, o nweghịkwa atụmatụ ọ bụla nke 2027.

## Ihe ị nwere ike ime

- **Chebe controller**: nyocha nchekwa, nlele iji hụ ma plugin ndị dị iche na manifest, na nyocha adịghị ike nchekwa dabere na ọkwa nchekwa nke Jenkins n'onwe ya.
- **Weghachi na obi ike**: backup nke isi ntọala, credential, ndị ọrụ, job, node na plugin, mweghachi ihe ndị ahọpụtara nwere nhụchalụ, na nnomi faịlụ ọ bụla mweghachi dochiri.
- **Belata ego cloud**: atụmatụ ọnụ ego, mmefu ego na nkesa, tinyere `provisionSpot` iji rịọ ikike a pụrụ ịkwụsịtụ, na `withSpotAgent` iji mee build naanị na agent ndị enyochara na a pụrụ ịkwụsịtụ ha.
- **Chịkwaa ịba ụba nke job**: jiri template mepụta job, detuo ha, debe ha n'ebe nchekwa, nyochaa ha ma gbanyụọ ha, ma chọta ndabere na-agba gburugburu.
- **Mee pipeline ka ọ dị ngwa**: oge nke stage ọ bụla, ebe mkpọchi, trend na ihe ndị na-adịghị ahụkebe, na mmepụta Prometheus maka oge ndị ị dekọrọ.
- **Jiri Helm bufee**: mee lint ma bufee chart site na argument ndị enyochara ma mee escape maka shell.
- **Weghachite agent**: nlele ahụike n'otu ngafe nke nwere ike ijikọghachi agent ndị na-anọghị n'ịntanetị, na-enweghị thread ọ bụla na-arụ n'azụ.

### Oke ndị a maara

- **Credential**: `rotateCredentials` nwere ike ịgbanwe (rotate) naanị paswọọdụ na ederede nzuzo. Naanị credential sistemụ (system) dị na global domain ka ọ na-emetụta; e tinyeghị credential nke folder na nke domain ndị ọzọ. Build nwere ike naanị ịdepụta credential, belụsọ ma onye nchịkwa kwere ka ha mee karịa.
- **Ọnụ ego**: ọnụọgụ ndị a bụ naanị estimate a na-ejighị n'aka, nke sitere na ọnụahịa etinyere n'ime ya maka AWS, Azure, Google Cloud na Kubernetes. Optimizer na-eme atụmatụ mgbanwe mana ọ naghị etinye ha n'ọrụ.
- **Backup**: akụkọ build na ntọala global nke ihe ka ọtụtụ na plugin esoghị. Enwere ike iji backup ndabara mepee (decrypt) credential gị, ya mere chekwaa ya dị ka paswọọdụ. Restore na-ede ozugbo belụsọ ma ị rịọrọ preview. Build enweghị ike ime backup ma ọ bụ restore belụsọ ma onye nchịkwa kwere ya.
- **Helm**: tinye ụkpụrụ nzuzo n'ime faịlụ values. `setValues` na-apụta na log build dị ka akụkụ nke command ahụ. Dry run na-ebipụta Secret ndị akọwara dị ka Helm hook n'uju na log build.

## Anwalere ya na ezigbo Jenkins

Jenkins na-eji Groovy 2.4 nke ya amalite shared library, ya mere koodu na-compile nke ọma na build ka nwere ike ịda na controller. N'ihi ya, a na-anwale pull request ọ bụla na-aga na `main` na controller Jenkins dị ndụ na Java 25, ya na unit test na Java 21 na 25.

## Akwụkwọ nkọwa

Akwụkwọ nkọwa zuru ezu dị n'asụsụ Bekee.

- [Nzọụkwụ Pipeline niile](../../../README.md#shared-library-pipeline-steps-vars)
- [Skriptị console](../../../docs/scripts.md)
- [Ntuziaka usoro nnyefe ngwanrọ](../../../docs/supply-chain.md)
- [Wuo ma nwalee](../../../docs/testing.md)
- [Ntuziaka nkwalite](../../../docs/upgrading.md)
- [Ndekọ mgbanwe](../../../CHANGELOG.md)

## Itinye Aka

A na-anabata ntinye aka! Biko soro [Ntụziaka Itinye Aka](../../../CONTRIBUTING.md) anyị.

## Nchekwa

Maka nsogbu nchekwa, biko lelee [Atụmatụ Nchekwa](../../../SECURITY.md) anyị.

## Ikikere

A nyere ọrụ a ikikere n'okpuru Ikikere MIT - hụ faịlụ [LICENSE](../../../LICENSE) maka nkọwa.
