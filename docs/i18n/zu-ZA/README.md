<!-- translations:start -->
**Languages:** [English](../../../README.md) · **isiZulu** · [Deutsch](../de/README.md) · [Español](../es/README.md) · [Français](../fr/README.md) · [Português (BR)](../pt-BR/README.md) · [Русский](../ru/README.md) · [日本語](../ja/README.md) · [한국어](../ko/README.md) · [简体中文](../zh-CN/README.md) · [العربية](../ar/README.md) · [हिन्दी](../hi/README.md)

<details>
<summary>All 48 languages (Tier 1, Africa, Asia, Balkans)</summary>

- **Tier 1:** [English](../../../README.md) · [Deutsch](../de/README.md) · [Español](../es/README.md) · [Français](../fr/README.md) · [Italiano](../it/README.md) · [Português (BR)](../pt-BR/README.md) · [Nederlands](../nl/README.md) · [Русский](../ru/README.md) · [Українська](../uk/README.md) · [日本語](../ja/README.md) · [한국어](../ko/README.md) · [简体中文](../zh-CN/README.md) · [繁體中文](../zh-TW/README.md) · [العربية](../ar/README.md) · [हिन्दी](../hi/README.md) · [Polski](../pl/README.md) · [Türkçe](../tr/README.md) · [Svenska](../sv/README.md) · [Tiếng Việt](../vi/README.md) · [Bahasa Indonesia](../id/README.md)
- **Africa:** [Afrikaans](../af-ZA/README.md) · [አማርኛ](../am-ET/README.md) · [العربية (مصر)](../ar-EG/README.md) · [العربية (المغرب)](../ar-MA/README.md) · [Français (Maroc)](../fr-MA/README.md) · [Français (Sénégal)](../fr-SN/README.md) · [Hausa](../ha-NG/README.md) · [Igbo](../ig-NG/README.md) · [Malagasy](../mg-MG/README.md) · [Kinyarwanda](../rw-RW/README.md) · [Soomaali](../so-SO/README.md) · [Kiswahili](../sw-KE/README.md) · [isiXhosa](../xh-ZA/README.md) · [Yorùbá](../yo-NG/README.md) · **isiZulu**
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

**Sebenzisa i-Jenkins njengomkhiqizo, hhayi njengenqwaba yezingcezu ze-Script Console.** Hlola i-controller yakho, qopha lokho okwakhile, gcina i-backup yezilungiselelo zayo ezisemqoka, futhi usebenzise umthamo we-spot, konke ngqo kusuka ku-`Jenkinsfile`.

I-`jenkins-script-library` inikeza abaphathi be-Jenkins nonjiniyela be-platform izinyathelo ze-Pipeline eziyi-18 ezilungele ukubizwa kanye nama-script e-console angaphezu kuka-25, e-AWS, Azure, Google Cloud, Kubernetes ne-Oracle Cloud. Akukho okudingeka kukhompayilwe: khomba i-Jenkins LTS yamanje kule nqolobane bese uqala ukubiza izinyathelo.

## Ilungele u-2027

I-Jenkins [iyeka ukweseka i-Java 21 ngoSepthemba 2027](https://www.jenkins.io/doc/book/platform-information/support-policy-java/), futhi [i-Helm 3 ngeke ithole zinguqulo ezintsha ngemva komhla ka-10 Februwari 2027](https://helm.sh/blog/helm-v3-end-of-life). Zilungiselele kokubili kusenesikhathi:

- **Thola i-Java ephelelwe yisikhathi ngaphambi kokuthi yephule ukuthuthukiswa.** I-`auditJavaRuntimes` ihlola i-controller nayo yonke i-agent exhunyiwe ngokwenqubomgomo yokwesekwa ye-Jenkins.
- **Yazi kahle ukuthi yini esetshenziswa yi-controller yakho.** I-`controllerSbom` ibhala uhlu lwe-CycloneDX lwe-Jenkins core nawo wonke ama-plugin, kanye nezexwayiso zokuvikeleka ezishicilelwe zalezo zinguqulo.
- **Bonisa ukuthi ama-artifact akho avelaphi.** I-`buildProvenance` ibala ama-hash ama-artifact agcinwe ku-controller bese ibhala i-SLSA v1 provenance engasayiniwe, ekulungele ukuthi uyisayine.
- **Thuthela ku-Helm 4.** I-`helmDeploy.setup()` iyifaka ku-build agent, futhi usengakwazi ukusho inguqulo ye-3.x ngenkathi usathutha.

## Ukuqala ngokushesha

1. Ku-**Manage Jenkins > System > Global Trusted Pipeline Libraries**, engeza umtapo obizwa nge-`jenkins-script-library` one-URL ye-Git `https://github.com/somethingwithproof/jenkins-script-library.git` nenguqulo ezenzakalelayo `main`.
2. Qalisa le Pipeline. Ikunikeza umbiko wokuqala wempilo futhi ayishintshi zilungiselelo ze-controller.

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

I-build igcina uhlu oluphelele njenge-`jenkins-controller.cdx.json`.

> [!IMPORTANT]
> Okwamanje sebenzisa i-`main` noma i-SHA ye-commit. I-tag `v1.0.0` inezinyathelo eziyi-7 kuphela kweziyi-18 futhi ayinazo nhlobo izici zika-2027.

## Ongakwenza

- **Vikela i-controller**: ukuhlolwa kokuvikeleka, ukuhlola ukuthi ama-plugin aphambukile yini ku-manifest, nokuskena ubuthakathaka okusekelwe ezexwayisweni zokuvikeleka ze-Jenkins uqobo.
- **Buyisela ngokuzethemba**: ama-backup ezilungiselelo ezisemqoka, ama-credential, abasebenzisi, ama-job, ama-node nama-plugin, ukubuyisela okukhethiwe okunokubuka kuqala, namakhophi awo wonke amafayela athathelwa indawo ukubuyiselwa.
- **Nciphisa izindleko ze-cloud**: izilinganiso zezindleko, izabelomali nokwabiwa, kanye ne-`provisionSpot` yokucela umthamo okungenzeka uphazanyiswe ne-`withSpotAgent` yokuqalisa ama-build kuphela kuma-agent okuqinisekisiwe ukuthi kungenzeka aphazanyiswe.
- **Lawula ubuningi bama-job**: dala ama-job ngamathemphulethi, wakopishe, wafake kungobo yomlando, wahlole futhi uwakhubaze, futhi uthole ukuncika okuyindilinga.
- **Sheshisa ama-pipeline**: isikhathi sesigaba ngasinye, izindawo ezivimbayo, amathrendi nezinto ezingavamile, nokukhiphayo kwe-Prometheus kwezikhathi oziqophayo.
- **Thumela nge-Helm**: yenza i-lint bese uthumela ama-chart ngama-argument aqinisekisiwe futhi enziwe i-escape ye-shell.
- **Buyisa ama-agent**: ukuhlolwa kwempilo ngomzuliswano owodwa okungaphinda kuxhume ama-agent angaxhunyiwe, ngaphandle kwama-thread angemuva.

### Imikhawulo eyaziwayo

- **Ama-credential**: I-`rotateCredentials` ingashintsha (rotate) kuphela amaphasiwedi nombhalo oyimfihlo. Kufakwa kuphela ama-credential esistimu (system) aku-global domain; ama-credential amafolda namanye ama-domain awafakiwe. Ama-build angabhala kuphela uhlu lwama-credential, ngaphandle kokuthi umphathi avumele okwengeziwe.
- **Izindleko**: izibalo ziyizilinganiso ezimahhadla ezivela emananini akhelwe ngaphakathi e-AWS, Azure, Google Cloud ne-Kubernetes. I-optimizer ihlela izinguquko kodwa ayizisebenzisi.
- **Ama-backup**: umlando we-build nezilungiselelo ze-global zeningi lama-plugin akufakiwe. I-backup ezenzakalelayo ingasetshenziswa ukususa ukubethela (decrypt) kwama-credential akho, ngakho yivikele njengephasiwedi. I-restore ibhala ngokushesha ngaphandle kokuthi ucele i-preview. Ama-build awakwazi ukwenza i-backup noma i-restore ngaphandle kokuthi umphathi akuvumele.
- **Helm**: dlulisa amanani abucayi efayeleni le-values. I-`setValues` ivela ku-log ye-build njengengxenye yomyalo. I-dry run iphrinta ngokugcwele ku-log ye-build ama-Secret achazwe njenge-Helm hook.

## Kuhlolwe ku-Jenkins yangempela

I-Jenkins iqalisa ama-shared library nge-Groovy 2.4 yayo, ngakho ikhodi ekhompayilwayo ku-build isengahluleka ku-controller. Ngakho yonke i-pull request eya ku-`main` ihlolwa ku-controller ye-Jenkins esebenzayo ku-Java 25, kanye nama-unit test ku-Java 21 naku-25.

## Imibhalo

Imibhalo eningiliziwe ingesiNgisi.

- [Zonke izinyathelo ze-Pipeline](../../../README.md#shared-library-pipeline-steps-vars)
- [Ama-script e-console](../../../docs/scripts.md)
- [Umhlahlandlela weketango lokuhlinzeka](../../../docs/supply-chain.md)
- [Ukwakha nokuhlola](../../../docs/testing.md)
- [Umhlahlandlela wokuthuthukisa](../../../docs/upgrading.md)
- [Irekhodi lezinguquko](../../../CHANGELOG.md)

## Ukufaka Isandla

Iminikelo yamukelekile! Sicela ulandele [Imihlahlandlela Yethu Yokufaka Isandla](../../../CONTRIBUTING.md).

## Ukuvikeleka

Uma unokukhathazeka ngokuvikeleka, sicela ubuyekeze [Inqubomgomo Yethu Yokuvikeleka](../../../SECURITY.md).

## Ilayisense

Le phrojekthi inelayisense ngaphansi kwe-MIT License - bheka ifayela le-[LICENSE](../../../LICENSE) ukuthola imininingwane.
