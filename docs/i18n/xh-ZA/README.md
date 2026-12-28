<!-- translations:start -->
**Languages:** [English](../../../README.md) · **isiXhosa** · [Deutsch](../de/README.md) · [Español](../es/README.md) · [Français](../fr/README.md) · [Português (BR)](../pt-BR/README.md) · [Русский](../ru/README.md) · [日本語](../ja/README.md) · [한국어](../ko/README.md) · [简体中文](../zh-CN/README.md) · [العربية](../ar/README.md) · [हिन्दी](../hi/README.md)

<details>
<summary>All 48 languages (Tier 1, Africa, Asia, Balkans)</summary>

- **Tier 1:** [English](../../../README.md) · [Deutsch](../de/README.md) · [Español](../es/README.md) · [Français](../fr/README.md) · [Italiano](../it/README.md) · [Português (BR)](../pt-BR/README.md) · [Nederlands](../nl/README.md) · [Русский](../ru/README.md) · [Українська](../uk/README.md) · [日本語](../ja/README.md) · [한국어](../ko/README.md) · [简体中文](../zh-CN/README.md) · [繁體中文](../zh-TW/README.md) · [العربية](../ar/README.md) · [हिन्दी](../hi/README.md) · [Polski](../pl/README.md) · [Türkçe](../tr/README.md) · [Svenska](../sv/README.md) · [Tiếng Việt](../vi/README.md) · [Bahasa Indonesia](../id/README.md)
- **Africa:** [Afrikaans](../af-ZA/README.md) · [አማርኛ](../am-ET/README.md) · [العربية (مصر)](../ar-EG/README.md) · [العربية (المغرب)](../ar-MA/README.md) · [Français (Maroc)](../fr-MA/README.md) · [Français (Sénégal)](../fr-SN/README.md) · [Hausa](../ha-NG/README.md) · [Igbo](../ig-NG/README.md) · [Malagasy](../mg-MG/README.md) · [Kinyarwanda](../rw-RW/README.md) · [Soomaali](../so-SO/README.md) · [Kiswahili](../sw-KE/README.md) · **isiXhosa** · [Yorùbá](../yo-NG/README.md) · [isiZulu](../zu-ZA/README.md)
- **Asia:** [বাংলা](../bn/README.md) · [فارسی](../fa/README.md) · [עברית](../he/README.md) · [मराठी](../mr/README.md) · [தமிழ்](../ta/README.md) · [తెలుగు](../te/README.md) · [ไทย](../th/README.md) · [اردو](../ur/README.md) · [Bahasa Melayu](../ms/README.md) · [Filipino](../fil/README.md)
- **Balkans:** [Bosanski](../bs/README.md) · [Hrvatski](../hr/README.md) · [Српски](../sr/README.md)

</details>
<!-- translations:end -->

The English [README](../../../README.md) is the authoritative version.

# Ithala leZikripthi ze-Jenkins

[![CI](https://github.com/somethingwithproof/jenkins-script-library/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/somethingwithproof/jenkins-script-library/actions/workflows/ci.yml)
[![Quality Gate](https://sonarcloud.io/api/project_badges/measure?project=somethingwithproof_jenkins-script-library&metric=alert_status)](https://sonarcloud.io/summary/new_code?id=somethingwithproof_jenkins-script-library)
[![Release](https://img.shields.io/github/v/release/somethingwithproof/jenkins-script-library)](https://github.com/somethingwithproof/jenkins-script-library/releases)
[![License](https://img.shields.io/badge/license-MIT-blue)](../../../LICENSE)
[![OpenSSF Scorecard](https://api.scorecard.dev/projects/github.com/somethingwithproof/jenkins-script-library/badge)](https://scorecard.dev/viewer/?uri=github.com/somethingwithproof/jenkins-script-library)

**Qhuba i-Jenkins njengemveliso, hayi njengemfumba yamaqhekeza e-Script Console.** Hlola i-controller yakho, bhala oko ukwakhileyo, gcina i-backup yoqwalaselo lwayo olungundoqo, kwaye usebenzise umthamo we-spot, konke ngqo kwi-`Jenkinsfile`.

I-`jenkins-script-library` inika abalawuli be-Jenkins neenjineli ze-platform amanyathelo e-Pipeline ayi-18 akulungeleyo ukubizwa kunye nezikripthi ze-console ezingaphezu kwama-25, ze-AWS, Azure, Google Cloud, Kubernetes ne-Oracle Cloud. Akukho nto yokuyikhompayila: khomba i-Jenkins LTS yangoku kolu vimba uze uqalise ukubiza amanyathelo.

## Ilungele u-2027

I-Jenkins [iyayeka ukuxhasa i-Java 21 ngoSeptemba 2027](https://www.jenkins.io/doc/book/platform-information/support-policy-java/), kwaye [i-Helm 3 ayisayi kufumana zikhutshelo zintsha emva kwe-10 Februwari 2027](https://helm.sh/blog/helm-v3-end-of-life). Zilungiselele zombini kusengaphambili:

- **Fumana i-Java ephelelwe lixesha phambi kokuba yaphule uhlaziyo.** I-`auditJavaRuntimes` ihlola i-controller nayo yonke i-agent eqhagamsheliweyo ngokomgaqo-nkqubo wenkxaso we-Jenkins.
- **Yazi kanye into eqhutywa yi-controller yakho.** I-`controllerSbom` ibhala uluhlu lwe-CycloneDX lwe-Jenkins core nazo zonke ii-plugin, kunye nezilumkiso zokhuseleko ezipapashiweyo zezo nguqulelo.
- **Bonisa apho zivela khona ii-artifact zakho.** I-`buildProvenance` ibala ii-hash zee-artifact ezigciniweyo kwi-controller ize ibhale i-SLSA v1 provenance engasayinwanga, ekulungele ukuba uyisayine.
- **Fudukela kwi-Helm 4.** I-`helmDeploy.setup()` iyifaka kwi-build agent, kwaye usengakhankanya inguqulelo ye-3.x ngoxa usafuduka.

## Ukuqalisa ngokukhawuleza

1. Kwi-**Manage Jenkins > System > Global Trusted Pipeline Libraries**, yongeza ithala elibizwa `jenkins-script-library` eline-URL ye-Git `https://github.com/somethingwithproof/jenkins-script-library.git` nenguqulelo ye-default `main`.
2. Qhuba le Pipeline. Ikunika ingxelo yokuqala yempilo kwaye ayitshintshi naziphi na iisethingi ze-controller.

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

I-build igcina uluhlu olupheleleyo njenge-`jenkins-controller.cdx.json`.

> [!IMPORTANT]
> Okwangoku sebenzisa i-`main` okanye i-SHA ye-commit. I-tag `v1.0.0` inamanyathelo asi-7 kuphela kwali-18 kwaye ayinazo kwaphela iimpawu zika-2027.

## Onokukwenza

- **Qinisa i-controller**: uphicotho lokhuseleko, ukuhlola ukuba ii-plugin ziphambukile na kwi-manifest, nokuskena ubuthathaka okusekelwe kwizilumkiso zokhuseleko ze-Jenkins ngokwayo.
- **Buyisela ngokuzithemba**: ii-backup zeesethingi ezingundoqo, ii-credential, abasebenzisi, ii-job, ii-node nee-plugin, ukubuyisela okukhethiweyo okunomboniso wangaphambili, neekopi zayo yonke ifayile ethatyathelwa indawo lubuyiselo.
- **Nciphisa iindleko ze-cloud**: uqikelelo lweendleko, uhlahlo-lwabiwo mali nolwabelo, kunye ne-`provisionSpot` yokucela umthamo onokuphazanyiswa ne-`withSpotAgent` yokuqhuba ii-build kuphela kwii-agent eziqinisekisiweyo ukuba zinokuphazanyiswa.
- **Lawula ubuninzi bee-job**: yenza ii-job ngeetemplate, zikope, zigcine kuvimba, ziphicothe uze uzenze zingasebenzi, kwaye ufumane ukuxhomekeka okujikelezayo.
- **Khawulezisa ii-pipeline**: ixesha lenqanaba ngalinye, iindawo ezicinezelayo, ii-trend nezinto ezingaqhelekanga, nemveliso ye-Prometheus yamaxesha owabhalayo.
- **Sasaza nge-Helm**: yenza i-lint uze usasaze ii-chart ngee-argument eziqinisekisiweyo nezenzelwe i-escape ye-shell.
- **Buyisa ii-agent**: ukuhlolwa kwempilo ngomjikelo omnye okunokuphinda kuqhagamshele ii-agent ezingekho kwi-intanethi, ngaphandle kwee-thread zangasemva.

### Imida eyaziwayo

- **Ii-credential**: I-`rotateCredentials` inokutshintsha (rotate) kuphela amagama okugqithisa nombhalo oyimfihlo. Kubandakanywa kuphela ii-credential zenkqubo (system) ezikwi-global domain; ii-credential zeefolda nezezinye ii-domain azibandakanywa. Ii-build zinokudwelisa kuphela ii-credential, ngaphandle kokuba umlawuli avumele okungakumbi.
- **Iindleko**: amanani luqikelelo nje olusuka kumaxabiso akhelwe ngaphakathi e-AWS, Azure, Google Cloud ne-Kubernetes. I-optimizer iceba utshintsho kodwa ayilusebenzisi.
- **Ii-backup**: imbali ye-build neesethingi ze-global zoninzi lwee-plugin aziqukwanga. I-backup emiselweyo ingasetyenziswa ukususa uguqulelo oluntsonkothileyo (decrypt) lwee-credential zakho, ngoko yikhusele njengegama lokugqithisa. I-restore ibhala ngoko nangoko ngaphandle kokuba ucele i-preview. Ii-build azikwazi ukwenza i-backup okanye i-restore ngaphandle kokuba umlawuli ayivumele loo nto.
- **Helm**: dlulisa ii-value eziyimfihlo kwifayile ye-values. I-`setValues` ivela kwi-log ye-build njengenxalenye yomyalelo. I-dry run iprinta ngokupheleleyo kwi-log ye-build ii-Secret ezichazwe njenge-Helm hook.

## Ivavanywe kwi-Jenkins yokwenyani

I-Jenkins iqhuba amathala ekwabelwana ngawo nge-Groovy 2.4 yayo, ngoko ikhowudi ekhompayilayo kwi-build isenokusilela kwi-controller. Ngoko ke yonke i-pull request eya ku-`main` ivavanywa kwi-controller ye-Jenkins esebenzayo ku-Java 25, kunye nee-unit test ku-Java 21 naku-Java 25.

## Amaxwebhu

Amaxwebhu aneenkcukacha ngesiNgesi.

- [Onke amanyathelo e-Pipeline](../../../README.md#shared-library-pipeline-steps-vars)
- [Izikripthi ze-console](../../../docs/scripts.md)
- [Isikhokelo sekhonkco lonikezelo](../../../docs/supply-chain.md)
- [Ukwakha nokuvavanya](../../../docs/testing.md)
- [Isikhokelo sokuhlaziya](../../../docs/upgrading.md)
- [Irekhodi lotshintsho](../../../CHANGELOG.md)

## Ukufaka isandla

Igalelo lamkelekile! Nceda ulandele [Izikhokelo zethu zokufaka isandla](../../../CONTRIBUTING.md).

## Ukhuseleko

Ngeenkxalabo zokhuseleko, nceda uphonononge [Umgaqo-nkqubo wethu wokhuseleko](../../../SECURITY.md).

## Ilayisenisi

Le projekthi inelayisenisi phantsi kweLayisenisi ye-MIT - jonga ifayile ye-[LICENSE](../../../LICENSE) ngeenkcukacha.
