<!-- translations:start -->
**Languages:** [English](../../../README.md) · **Soomaali** · [Deutsch](../de/README.md) · [Español](../es/README.md) · [Français](../fr/README.md) · [Português (BR)](../pt-BR/README.md) · [Русский](../ru/README.md) · [日本語](../ja/README.md) · [한국어](../ko/README.md) · [简体中文](../zh-CN/README.md) · [العربية](../ar/README.md) · [हिन्दी](../hi/README.md)

<details>
<summary>All 48 languages (Tier 1, Africa, Asia, Balkans)</summary>

- **Tier 1:** [English](../../../README.md) · [Deutsch](../de/README.md) · [Español](../es/README.md) · [Français](../fr/README.md) · [Italiano](../it/README.md) · [Português (BR)](../pt-BR/README.md) · [Nederlands](../nl/README.md) · [Русский](../ru/README.md) · [Українська](../uk/README.md) · [日本語](../ja/README.md) · [한국어](../ko/README.md) · [简体中文](../zh-CN/README.md) · [繁體中文](../zh-TW/README.md) · [العربية](../ar/README.md) · [हिन्दी](../hi/README.md) · [Polski](../pl/README.md) · [Türkçe](../tr/README.md) · [Svenska](../sv/README.md) · [Tiếng Việt](../vi/README.md) · [Bahasa Indonesia](../id/README.md)
- **Africa:** [Afrikaans](../af-ZA/README.md) · [አማርኛ](../am-ET/README.md) · [العربية (مصر)](../ar-EG/README.md) · [العربية (المغرب)](../ar-MA/README.md) · [Français (Maroc)](../fr-MA/README.md) · [Français (Sénégal)](../fr-SN/README.md) · [Hausa](../ha-NG/README.md) · [Igbo](../ig-NG/README.md) · [Malagasy](../mg-MG/README.md) · [Kinyarwanda](../rw-RW/README.md) · **Soomaali** · [Kiswahili](../sw-KE/README.md) · [isiXhosa](../xh-ZA/README.md) · [Yorùbá](../yo-NG/README.md) · [isiZulu](../zu-ZA/README.md)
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

**Jenkins u maamul sida badeecad, ha u maamulin sida tuulmo qoraallo yaryar oo Script Console ah.** Baadh controller-kaaga, diiwaangeli waxaad dhistay, backup ka samee habayntiisa asaasiga ah, oo ka faa'iidayso awoodda spot, dhammaantood si toos ah uga samee `Jenkinsfile`.

`jenkins-script-library` waxay maamulayaasha Jenkins iyo injineerada platform-ka siisaa 18 tallaabo Pipeline oo diyaar u ah in la waco iyo in ka badan 25 script oo console ah, oo daboolaya AWS, Azure, Google Cloud, Kubernetes iyo Oracle Cloud. Wax la compile gareeyo ma jiraan: Jenkins LTS-ka hadda jira u tilmaan kaydkan oo bilow wacidda tallaabooyinka.

## Diyaar u ah 2027

Jenkins [wuxuu joojinayaa taageerada Java 21 bisha Sebtembar 2027](https://www.jenkins.io/doc/book/platform-information/support-policy-java/), sidoo kale [Helm 3 ma heli doono siidayn cusub 10 Febraayo 2027 kadib](https://helm.sh/blog/helm-v3-end-of-life). Labadaba hore isugu diyaari:

- **Hel Java duugowday ka hor inta aanay jebin cusboonaysiin.** `auditJavaRuntimes` wuxuu controller-ka iyo agent kasta oo ku xiran ka hubiyaa siyaasadda taageerada Jenkins.
- **Si sax ah u ogow waxa controller-kaagu wado.** `controllerSbom` wuxuu qoraa liiska CycloneDX ee Jenkins core iyo plugin kasta, oo ay la socdaan ogeysiisyada amniga ee loo daabacay noocyadaas.
- **Muuji halka artifacts-kaagu ka yimaadeen.** `buildProvenance` wuxuu hash u xisaabiyaa artifacts-ka lagu kaydiyay controller-ka wuxuuna qoraa SLSA v1 provenance aan la saxiixin, oo diyaar kuu ah inaad saxiixdo.
- **U guur Helm 4.** `helmDeploy.setup()` wuxuu ku rakibaa build agent-ka, weli waxaadna magacaabi kartaa nooc 3.x ah inta aad u guurayso.

## Bilow degdeg ah

1. Gudaha **Manage Jenkins > System > Global Trusted Pipeline Libraries**, ku dar maktabad magaceedu yahay `jenkins-script-library` oo leh URL-ka Git `https://github.com/somethingwithproof/jenkins-script-library.git` iyo nooca caadiga ah `main`.
2. Socodsii Pipeline-kan. Wuxuu ku siinayaa warbixinta caafimaad ee ugu horreysa mana beddelo wax habayn ah oo controller-ka.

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

Build-ku wuxuu liiska oo dhan u kaydiyaa `jenkins-controller.cdx.json`.

> [!IMPORTANT]
> Hadda isticmaal `main` ama SHA-ga commit. Tag-ga `v1.0.0` wuxuu leeyahay kaliya 7 ka mid ah 18-ka tallaabo, mana laha mid ka mid ah sifooyinka 2027.

## Waxaad samayn karto

- **Adkee controller-ka**: baadhitaanno amni, hubinta in plugins-ku ka leexdeen manifest iyo in kale, iyo baadhitaanka nuglaanshaha ee ku salaysan ogeysiisyada amniga ee Jenkins laftiisa.
- **Kalsooni ku soo celi**: backup-ka habaynta asaasiga ah, credentials, isticmaalayaasha, jobs, nodes iyo plugins, soo celin la doortay oo leh horudhac, iyo nuqullo fayl kasta oo soo celintu beddesho.
- **Yaree kharashka cloud-ka**: qiyaasaha kharashka, miisaaniyado iyo qoondayn, iyo `provisionSpot` oo lagu codsado awood la hakin karo iyo `withSpotAgent` oo build-yada ku socodsiiya kaliya agents la xaqiijiyay in la hakin karo.
- **Xakamee jobs-ka faraha badan**: templates ka abuur jobs, kadibna koobi, kaydi, baadh oo dami jobs-kaas, oo hel ku-tiirsanaanta wareegta ah.
- **Dedeji pipelines**: waqtiga marxalad kasta, meelaha ciriiriga ah, isbeddellada iyo waxyaabaha aan caadiga ahayn, iyo soo-saarka Prometheus ee waqtiyada aad diiwaangeliso.
- **Deploy ku samee Helm**: charts lint ku samee oo deploy garee adigoo isticmaalaya arguments la hubiyay oo shell-ka loo escape gareeyay.
- **Soo celi agents-ka**: hubin caafimaad oo hal mar ah oo dib u xiri karta agents-ka go'ay, iyada oo aan lahayn threads gadaal ka shaqeeya.

### Xaddidaadaha la og yahay

- **Credentials**: `rotateCredentials` waxa uu beddeli karaa (rotate) oo keliya furayaasha sirta ah iyo qoraalka sirta ah. Waxaa la daboolaa oo keliya credentials-ka nidaamka (system) ee ku jira global domain; credentials-ka folder-ka iyo domain-yada kale kuma jiraan. Build-yadu waxay credentials-ka taxi karaan oo keliya, haddii aanu maamuluhu oggolaan wax ka badan.
- **Kharashaadka**: tirooyinku waa qiyaaso guud oo ka yimid qiimayaal ku dhex jira oo AWS, Azure, Google Cloud iyo Kubernetes. Optimizer-ku wuxuu qorsheeyaa isbeddello laakiin ma fuliyo.
- **Backup-yada**: taariikhda build-ka iyo habaynta guud ee inta badan plugins-ka kuma jiraan. Backup-ka caadiga ah waxaa lagu furi karaa sirta credentials-kaaga, marka u ilaali sida furaha sirta ah. Restore-ku isla markiiba wuu qoraa haddii aadan codsan preview. Build-yadu ma samayn karaan backup ama restore haddii aanu maamuluhu oggolaan.
- **Helm**: qiimayaasha xasaasiga ah ku gudbi fayl values ah. `setValues` waxay ka muuqdaan log-ga build-ka iyagoo qayb ka ah amarka. Dry run-ku wuxuu log-ga build-ka ku daabacaa si buuxda Secrets-ka loo qeexay Helm hooks ahaan.

## Lagu tijaabiyay Jenkins dhab ah

Jenkins wuxuu maktabadaha la wadaago ku socodsiiyaa Groovy 2.4 u gaar ah, marka code ku compile gareeya build weli wuu ku fashilmi karaa controller. Sidaa darteed pull request kasta oo ku socda `main` waxaa lagu tijaabiyaa controller Jenkins oo nool oo ku shaqeeya Java 25, iyada oo unit tests lagu sameeyo Java 21 iyo 25.

## Dukumentiyada

Dukumentiyada faahfaahsan waxay ku qoran yihiin Ingiriisi.

- [Dhammaan tallaabooyinka Pipeline](../../../README.md#shared-library-pipeline-steps-vars)
- [Scripts-ka console](../../../docs/scripts.md)
- [Hagaha silsiladda sahayda](../../../docs/supply-chain.md)
- [Dhisid iyo tijaabin](../../../docs/testing.md)
- [Hagaha cusboonaysiinta](../../../docs/upgrading.md)
- [Diiwaanka isbeddellada](../../../CHANGELOG.md)

## Ka Qaybqaadashada

Wax-ku-biirintu waa soo dhaweyn leedahay! Fadlan raac [Tilmaamaha Ka-qaybqaadashada](../../../CONTRIBUTING.md).

## Amniga

Wixii walaac amni ah, fadlan dib u eeg [Siyaasadda Amniga](../../../SECURITY.md).

## Shatiga

Mashruucani wuxuu hoos yimaadaa Shatiga MIT - eeg faylka [LICENSE](../../../LICENSE) si aad u hesho faahfaahin.
