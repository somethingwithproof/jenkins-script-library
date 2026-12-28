<!-- translations:start -->
**Languages:** [English](../../../README.md) · **తెలుగు** · [Deutsch](../de/README.md) · [Español](../es/README.md) · [Français](../fr/README.md) · [Português (BR)](../pt-BR/README.md) · [Русский](../ru/README.md) · [日本語](../ja/README.md) · [한국어](../ko/README.md) · [简体中文](../zh-CN/README.md) · [العربية](../ar/README.md) · [हिन्दी](../hi/README.md)

<details>
<summary>All 48 languages (Tier 1, Africa, Asia, Balkans)</summary>

- **Tier 1:** [English](../../../README.md) · [Deutsch](../de/README.md) · [Español](../es/README.md) · [Français](../fr/README.md) · [Italiano](../it/README.md) · [Português (BR)](../pt-BR/README.md) · [Nederlands](../nl/README.md) · [Русский](../ru/README.md) · [Українська](../uk/README.md) · [日本語](../ja/README.md) · [한국어](../ko/README.md) · [简体中文](../zh-CN/README.md) · [繁體中文](../zh-TW/README.md) · [العربية](../ar/README.md) · [हिन्दी](../hi/README.md) · [Polski](../pl/README.md) · [Türkçe](../tr/README.md) · [Svenska](../sv/README.md) · [Tiếng Việt](../vi/README.md) · [Bahasa Indonesia](../id/README.md)
- **Africa:** [Afrikaans](../af-ZA/README.md) · [አማርኛ](../am-ET/README.md) · [العربية (مصر)](../ar-EG/README.md) · [العربية (المغرب)](../ar-MA/README.md) · [Français (Maroc)](../fr-MA/README.md) · [Français (Sénégal)](../fr-SN/README.md) · [Hausa](../ha-NG/README.md) · [Igbo](../ig-NG/README.md) · [Malagasy](../mg-MG/README.md) · [Kinyarwanda](../rw-RW/README.md) · [Soomaali](../so-SO/README.md) · [Kiswahili](../sw-KE/README.md) · [isiXhosa](../xh-ZA/README.md) · [Yorùbá](../yo-NG/README.md) · [isiZulu](../zu-ZA/README.md)
- **Asia:** [বাংলা](../bn/README.md) · [فارسی](../fa/README.md) · [עברית](../he/README.md) · [मराठी](../mr/README.md) · [தமிழ்](../ta/README.md) · **తెలుగు** · [ไทย](../th/README.md) · [اردو](../ur/README.md) · [Bahasa Melayu](../ms/README.md) · [Filipino](../fil/README.md)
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

**Jenkins‌ను Script Console స్నిప్పెట్ల కుప్పలా కాకుండా ఒక ప్రొడక్ట్‌లా నడపండి.** మీ controller‌ను ఆడిట్ చేయండి, మీరు build చేసినదాన్ని రికార్డ్ చేయండి, దాని ప్రధాన కాన్ఫిగరేషన్‌ను బ్యాకప్ చేయండి, Spot సామర్థ్యాన్ని పనిలో పెట్టండి, అన్నీ నేరుగా ఒక `Jenkinsfile` నుండే.

`jenkins-script-library` Jenkins అడ్మినిస్ట్రేటర్లకు, ప్లాట్‌ఫారమ్ ఇంజనీర్లకు పిలవడానికి సిద్ధంగా ఉన్న 18 Pipeline స్టెప్‌లను, 25కు పైగా console స్క్రిప్ట్‌లను అందిస్తుంది. ఇవి AWS, Azure, Google Cloud, Kubernetes మరియు Oracle Cloud‌లను కవర్ చేస్తాయి. compile చేయాల్సిందేమీ లేదు: ప్రస్తుత Jenkins LTS‌ను ఈ రిపాజిటరీకి అనుసంధానించి స్టెప్‌లను పిలవడం మొదలుపెట్టండి.

## 2027కు సిద్ధం

Jenkins [సెప్టెంబర్ 2027లో Java 21 మద్దతును ముగిస్తుంది](https://www.jenkins.io/doc/book/platform-information/support-policy-java/), అలాగే [10 ఫిబ్రవరి 2027 తర్వాత Helm 3కు ఎలాంటి రిలీజ్‌లు రావు](https://helm.sh/blog/helm-v3-end-of-life). రెండింటికీ ముందుగానే సిద్ధమవ్వండి:

- **పాత Java ఒక అప్‌గ్రేడ్‌ను విరగ్గొట్టకముందే దాన్ని కనుగొనండి.** `auditJavaRuntimes` controller‌ను, కనెక్ట్ అయిన ప్రతి agent‌ను Jenkins సపోర్ట్ పాలసీతో సరిచూస్తుంది.
- **మీ controller ఏమి నడుపుతోందో ఖచ్చితంగా తెలుసుకోండి.** `controllerSbom` Jenkins core మరియు ప్రతి plugin యొక్క CycloneDX జాబితాను, ఆ వెర్షన్లకు ప్రచురించిన సెక్యూరిటీ అడ్వైజరీలతో సహా రాస్తుంది.
- **మీ artifacts ఎక్కడి నుండి వచ్చాయో చూపించండి.** `buildProvenance` ఆర్కైవ్ చేసిన artifacts‌ను controller‌పై hash చేసి, సంతకం లేని SLSA v1 provenance‌ను రాస్తుంది; అది మీరు సంతకం చేయడానికి సిద్ధంగా ఉంటుంది.
- **Helm 4కు మారండి.** `helmDeploy.setup()` దాన్ని build agent‌పై ఇన్‌స్టాల్ చేస్తుంది; మైగ్రేషన్ సమయంలో మీరు ఇప్పటికీ 3.x వెర్షన్‌ను పేర్కొనవచ్చు.

## త్వరిత ప్రారంభం

1. **Manage Jenkins > System > Global Trusted Pipeline Libraries** లో, `jenkins-script-library` అనే పేరుతో, Git URL `https://github.com/somethingwithproof/jenkins-script-library.git` మరియు డిఫాల్ట్ వెర్షన్ `main` గల లైబ్రరీని జోడించండి.
2. ఈ Pipeline‌ను రన్ చేయండి. ఇది మీకు మొదటి హెల్త్ రిపోర్ట్‌ను ఇస్తుంది, controller సెట్టింగ్‌లేవీ మార్చదు.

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

build పూర్తి జాబితాను `jenkins-controller.cdx.json`గా ఆర్కైవ్ చేస్తుంది.

> [!IMPORTANT]
> ప్రస్తుతానికి `main` లేదా ఒక commit SHA ఉపయోగించండి. `v1.0.0` tag‌లో 18 స్టెప్‌లలో 7 మాత్రమే ఉన్నాయి, 2027 ఫీచర్లు ఏవీ లేవు.

## మీరు ఏమి చేయవచ్చు

- **controller‌ను కట్టుదిట్టం చేయండి**: భద్రతా ఆడిట్‌లు, manifest‌తో పోల్చి plugin తేడాల తనిఖీలు, Jenkins స్వంత సెక్యూరిటీ అడ్వైజరీల ఆధారంగా బలహీనతల స్కాన్‌లు.
- **ధీమాగా పునరుద్ధరించండి**: ప్రధాన సెట్టింగ్‌లు, credentials, యూజర్లు, జాబ్‌లు, nodes, plugins బ్యాకప్‌లు, ప్రివ్యూతో ఎంపిక చేసిన పునరుద్ధరణ, పునరుద్ధరణ భర్తీ చేసే ప్రతి ఫైల్ కాపీలు.
- **క్లౌడ్ ఖర్చును తగ్గించండి**: ఖర్చు అంచనాలు, బడ్జెట్లు, కేటాయింపులు, అదనంగా అంతరాయం కలగగల సామర్థ్యాన్ని కోరడానికి `provisionSpot`, అంతరాయం కలగగలవని ధృవీకరించిన agents‌పైనే builds నడపడానికి `withSpotAgent`.
- **జాబ్‌ల విస్తరణను అదుపు చేయండి**: టెంప్లేట్ల నుండి జాబ్‌లను సృష్టించండి, వాటిని కాపీ చేయండి, ఆర్కైవ్ చేయండి, ఆడిట్ చేయండి, డిజేబుల్ చేయండి, వృత్తాకార డిపెండెన్సీలను కనుగొనండి.
- **pipelines‌ను వేగవంతం చేయండి**: stage సమయాలు, అడ్డంకులు, ధోరణులు, అసాధారణతలు, మీరు రికార్డ్ చేసే సమయాల కోసం Prometheus అవుట్‌పుట్.
- **Helm‌తో విడుదల చేయండి**: ధృవీకరించిన, shell-escape చేసిన arguments‌తో charts‌ను lint చేసి deploy చేయండి.
- **agents‌ను తిరిగి తీసుకురండి**: ఆఫ్‌లైన్ agents‌ను మళ్ళీ కనెక్ట్ చేయగల ఒకే-పాస్ హెల్త్ చెక్‌లు, బ్యాక్‌గ్రౌండ్ threads ఏవీ లేకుండా.

### తెలిసిన పరిమితులు

- **Credentials**: `rotateCredentials` పాస్‌వర్డ్‌లు, రహస్య టెక్స్ట్‌లను మాత్రమే రొటేట్ చేయగలదు. global domain లోని system credentials మాత్రమే దీని పరిధిలోకి వస్తాయి; folder credentials, ఇతర domain లు చేర్చబడవు. అడ్మినిస్ట్రేటర్ అంతకంటే ఎక్కువ అనుమతిస్తే తప్ప, builds credentials‌ను జాబితా చేయడం మాత్రమే చేయగలవు.
- **ఖర్చులు**: ఈ అంకెలు AWS, Azure, Google Cloud మరియు Kubernetes కోసం అంతర్నిర్మిత ధరల నుండి వచ్చిన స్థూల అంచనాలు. optimizer మార్పులను ప్లాన్ చేస్తుంది కానీ వాటిని అమలు చేయదు.
- **బ్యాకప్‌లు**: build చరిత్ర, చాలా plugins యొక్క గ్లోబల్ సెట్టింగ్‌లు వీటిలో ఉండవు. డిఫాల్ట్ బ్యాకప్‌తో మీ credentials‌ను డీక్రిప్ట్ చేయవచ్చు, కాబట్టి దాన్ని పాస్‌వర్డ్‌లా కాపాడండి. మీరు ప్రివ్యూ అడగకపోతే రీస్టోర్ వెంటనే రాస్తుంది. అడ్మినిస్ట్రేటర్ అనుమతిస్తే తప్ప, builds బ్యాకప్ లేదా రీస్టోర్ చేయలేవు.
- **Helm**: సున్నితమైన విలువలను values ఫైల్‌లో పంపండి. `setValues` కమాండ్‌లో భాగంగా build log‌లో కనిపిస్తాయి. Helm hooks‌గా నిర్వచించిన Secrets‌ను dry run build log‌లో పూర్తిగా ముద్రిస్తుంది.

## నిజమైన Jenkins‌పై పరీక్షించబడింది

Jenkins షేర్డ్ లైబ్రరీలను తన స్వంత Groovy 2.4తో నడుపుతుంది, కాబట్టి build‌లో compile అయ్యే code కూడా controller‌పై విఫలం కావచ్చు. అందుకే `main`కు వచ్చే ప్రతి pull request Java 25పై నడుస్తున్న లైవ్ Jenkins controller‌లో పరీక్షించబడుతుంది, unit tests Java 21 మరియు 25పై నడుస్తాయి.

## డాక్యుమెంటేషన్

వివరమైన డాక్యుమెంటేషన్ ఆంగ్లంలో ఉంది.

- [అన్ని Pipeline స్టెప్‌లు](../../../README.md#shared-library-pipeline-steps-vars)
- [Console స్క్రిప్ట్‌లు](../../../docs/scripts.md)
- [సప్లై చైన్ గైడ్](../../../docs/supply-chain.md)
- [Build మరియు టెస్ట్](../../../docs/testing.md)
- [అప్‌గ్రేడ్ గైడ్](../../../docs/upgrading.md)
- [మార్పుల చిట్టా](../../../CHANGELOG.md)

## సహకారం

సహకారాలు స్వాగతించబడతాయి! దయచేసి మా [సహకార మార్గదర్శకాలు](../../../CONTRIBUTING.md)ను అనుసరించండి.

## భద్రత

భద్రతా సమస్యల కోసం, దయచేసి మా [భద్రతా విధానం](../../../SECURITY.md)ను సమీక్షించండి.

## లైసెన్స్

ఈ ప్రాజెక్ట్ MIT లైసెన్స్ క్రింద లైసెన్స్ పొందింది - వివరాల కోసం [LICENSE](../../../LICENSE) ఫైల్ చూడండి.
