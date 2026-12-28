<!-- translations:start -->
**Languages:** [English](../../../README.md) · **Malagasy** · [Deutsch](../de/README.md) · [Español](../es/README.md) · [Français](../fr/README.md) · [Português (BR)](../pt-BR/README.md) · [Русский](../ru/README.md) · [日本語](../ja/README.md) · [한국어](../ko/README.md) · [简体中文](../zh-CN/README.md) · [العربية](../ar/README.md) · [हिन्दी](../hi/README.md)

<details>
<summary>All 48 languages (Tier 1, Africa, Asia, Balkans)</summary>

- **Tier 1:** [English](../../../README.md) · [Deutsch](../de/README.md) · [Español](../es/README.md) · [Français](../fr/README.md) · [Italiano](../it/README.md) · [Português (BR)](../pt-BR/README.md) · [Nederlands](../nl/README.md) · [Русский](../ru/README.md) · [Українська](../uk/README.md) · [日本語](../ja/README.md) · [한국어](../ko/README.md) · [简体中文](../zh-CN/README.md) · [繁體中文](../zh-TW/README.md) · [العربية](../ar/README.md) · [हिन्दी](../hi/README.md) · [Polski](../pl/README.md) · [Türkçe](../tr/README.md) · [Svenska](../sv/README.md) · [Tiếng Việt](../vi/README.md) · [Bahasa Indonesia](../id/README.md)
- **Africa:** [Afrikaans](../af-ZA/README.md) · [አማርኛ](../am-ET/README.md) · [العربية (مصر)](../ar-EG/README.md) · [العربية (المغرب)](../ar-MA/README.md) · [Français (Maroc)](../fr-MA/README.md) · [Français (Sénégal)](../fr-SN/README.md) · [Hausa](../ha-NG/README.md) · [Igbo](../ig-NG/README.md) · **Malagasy** · [Kinyarwanda](../rw-RW/README.md) · [Soomaali](../so-SO/README.md) · [Kiswahili](../sw-KE/README.md) · [isiXhosa](../xh-ZA/README.md) · [Yorùbá](../yo-NG/README.md) · [isiZulu](../zu-ZA/README.md)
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

**Tantano toy ny vokatra ny Jenkins, fa tsy toy ny antontam-poroporon-tsoratra Script Console.** Amarino (audit) ny controller-nao, raketo izay namboarinao, ataovy backup ny fandrindrana fototra ao aminy, ary ampiasao ny fahafaha-miasa spot, mivantana avy amin'ny `Jenkinsfile`.

Ny `jenkins-script-library` dia manome ny mpitantana Jenkins sy ny injeniera sehatra dingana Pipeline 18 vonona hantsoina sy script console maherin'ny 25, ho an'ny AWS, Azure, Google Cloud, Kubernetes ary Oracle Cloud. Tsy misy tokony ho compilena: atoroy ity tahiry ity ny Jenkins LTS ankehitriny dia atombohy ny miantso dingana.

## Vonona ho an'ny 2027

Ny Jenkins [dia hampitsahatra ny fanohanana Java 21 amin'ny Septambra 2027](https://www.jenkins.io/doc/book/platform-information/support-policy-java/), ary [ny Helm 3 dia tsy hahazo kinova vaovao intsony aorian'ny 10 Febroary 2027](https://helm.sh/blog/helm-v3-end-of-life). Miomàna mialoha amin'izy roa:

- **Tadiavo ny Java lany andro alohan'ny hanimbany fanavaozana.** `auditJavaRuntimes` dia manamarina ny controller sy ny agent mifandray tsirairay araka ny politikan'ny fanohanana an'ny Jenkins.
- **Fantaro tsara izay ampandehanin'ny controller-nao.** `controllerSbom` dia manoratra lisitra CycloneDX an'ny Jenkins core sy ny plugin rehetra, miaraka amin'ny fampilazana momba ny fiarovana navoaka ho an'ireo kinova ireo.
- **Asehoy hoe avy aiza ny artifact-nao.** `buildProvenance` dia mikajy ny hash an'ny artifact voatahiry ao amin'ny controller ary manoratra SLSA v1 provenance tsy misy sonia, vonona hosoniavinao.
- **Mifindrà amin'ny Helm 4.** `helmDeploy.setup()` dia mametraka azy ao amin'ny build agent, ary mbola afaka manondro kinova 3.x ianao mandritra ny famindrana.

## Fanombohana haingana

1. Ao amin'ny **Manage Jenkins > System > Global Trusted Pipeline Libraries**, manampia tranomboky antsoina hoe `jenkins-script-library` miaraka amin'ny URL Git `https://github.com/somethingwithproof/jenkins-script-library.git` sy ny kinova default `main`.
2. Alefaso ity Pipeline ity. Manome anao tatitra voalohany momba ny fahasalamana izy ary tsy manova fandrindrana controller na iray aza.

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

Tahirizin'ny build ho `jenkins-controller.cdx.json` ny lisitra feno.

> [!IMPORTANT]
> Ampiasao aloha ny `main` na SHA an'ny commit. Ny tag `v1.0.0` dia manana dingana 7 amin'ireo 18 ihany ary tsy manana na iray aza amin'ireo endri-javatra 2027.

## Izay azonao atao

- **Arovy mafy ny controller**: fanamarinana fiarovana, fanaraha-maso ny fiovan'ny plugin raha oharina amin'ny manifest, ary fitadiavana lesoka fiarovana mifototra amin'ny fampilazana momba ny fiarovana avoakan'ny Jenkins.
- **Mamerena amim-pahatokiana**: backup an'ny fandrindrana fototra, credential, mpampiasa, job, node ary plugin, famerenana voafantina miaraka amin'ny topi-maso mialoha, ary dika mitovy amin'ny rakitra rehetra soloin'ny famerenana.
- **Ahenao ny vidin'ny cloud**: tombam-bidy, teti-bola ary fizarana, miampy `provisionSpot` hangatahana fahafaha-miasa azo tapahina, ary `withSpotAgent` hampandehanana build amin'ny agent voamarina fa azo tapahina ihany.
- **Fehezo ny fihamaroan'ny job**: mamoròna job avy amin'ny modely, adikao, tehirizo, amarino ary atsaharo izy ireo, ary tadiavo ny fiankinana mihodina (circular dependencies).
- **Hafainganio ny pipeline**: faharetan'ny dingana, toerana misy fitohanana, fironana sy tranga hafahafa, ary vokatra Prometheus ho an'ny fotoana voarakitrao.
- **Mametraha amin'ny Helm**: manaova lint ary apetraho ny chart miaraka amin'ny argument voamarina sy voa-escape ho an'ny shell.
- **Avereno ny agent**: fitiliana fahasalamana indray mandeha izay afaka mampifandray indray ny agent tapaka, tsy misy thread miasa ao ambadika.

### Fetra fantatra

- **Credential**: Ny teny miafina sy ny secret text ihany no azon'ny `rotateCredentials` soloina (rotate). Ny credential an'ny rafitra (system) ao amin'ny global domain ihany no voakasika; tsy tafiditra ny credential an'ny folder sy ny domain hafa. Ny mitanisa credential ihany no azon'ny build atao, raha tsy manome alalana bebe kokoa ny mpitantana.
- **Vidiny**: tombana ankapobeny avy amin'ny vidiny tafiditra ao anatiny ho an'ny AWS, Azure, Google Cloud ary Kubernetes ireo isa. Ny optimizer dia mandrafitra fanovana fa tsy mampihatra azy.
- **Backup**: tsy tafiditra ny tantaran'ny build sy ny fandrindrana ankapoben'ny ankamaroan'ny plugin. Azo ampiasaina hamahana ny fanafenana ny credential-nao ny backup mahazatra, koa arovy toy ny tenimiafina izy. Manoratra avy hatrany ny restore raha tsy mangataka preview ianao. Tsy afaka manao backup na restore ny build raha tsy avelan'ny mpitantana.
- **Helm**: ampidiro ao anaty rakitra values ny sanda saro-pady. Hita ao amin'ny log an'ny build ny `setValues` satria anisan'ny baiko. Ny dry run dia manonta manontolo ao amin'ny log an'ny build ny Secret voafaritra ho Helm hook.

## Voasedra tamin'ny Jenkins tena izy

Ny Jenkins dia mampandeha ny tranomboky zaraina amin'ny Groovy 2.4 azy manokana, koa mety mbola tsy handeha amin'ny controller ny code izay voa-compile tsara amin'ny build. Noho izany, ny pull request rehetra mankany amin'ny `main` dia andramana amin'ny controller Jenkins velona amin'ny Java 25, miaraka amin'ny unit tests amin'ny Java 21 sy 25.

## Antontan-taratasy

Amin'ny teny anglisy ny antontan-taratasy amin'ny antsipiriany.

- [Ny dingana Pipeline rehetra](../../../README.md#shared-library-pipeline-steps-vars)
- [Script console](../../../docs/scripts.md)
- [Torolalana momba ny rojo famatsiana](../../../docs/supply-chain.md)
- [Fanamboarana sy fitsapana](../../../docs/testing.md)
- [Torolalana fanavaozana](../../../docs/upgrading.md)
- [Tantaran'ny fanovana](../../../CHANGELOG.md)

## Fandraisana anjara

Tongasoa ny fandraisana anjara! Araho azafady ny [Torolalana momba ny fandraisana anjara](../../../CONTRIBUTING.md).

## Fiarovana

Ho an'ny ahiahy momba ny fiarovana, jereo azafady ny [Politika momba ny fiarovana](../../../SECURITY.md).

## Fahazoan-dalana

Nahazo alalana eo ambanin'ny Fahazoan-dalana MIT ity tetikasa ity - jereo ny rakitra [LICENSE](../../../LICENSE) raha mila antsipiriany.
