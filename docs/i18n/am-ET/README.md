<!-- translations:start -->
**Languages:** [English](../../../README.md) · **አማርኛ** · [Deutsch](../de/README.md) · [Español](../es/README.md) · [Français](../fr/README.md) · [Português (BR)](../pt-BR/README.md) · [Русский](../ru/README.md) · [日本語](../ja/README.md) · [한국어](../ko/README.md) · [简体中文](../zh-CN/README.md) · [العربية](../ar/README.md) · [हिन्दी](../hi/README.md)

<details>
<summary>All 48 languages (Tier 1, Africa, Asia, Balkans)</summary>

- **Tier 1:** [English](../../../README.md) · [Deutsch](../de/README.md) · [Español](../es/README.md) · [Français](../fr/README.md) · [Italiano](../it/README.md) · [Português (BR)](../pt-BR/README.md) · [Nederlands](../nl/README.md) · [Русский](../ru/README.md) · [Українська](../uk/README.md) · [日本語](../ja/README.md) · [한국어](../ko/README.md) · [简体中文](../zh-CN/README.md) · [繁體中文](../zh-TW/README.md) · [العربية](../ar/README.md) · [हिन्दी](../hi/README.md) · [Polski](../pl/README.md) · [Türkçe](../tr/README.md) · [Svenska](../sv/README.md) · [Tiếng Việt](../vi/README.md) · [Bahasa Indonesia](../id/README.md)
- **Africa:** [Afrikaans](../af-ZA/README.md) · **አማርኛ** · [العربية (مصر)](../ar-EG/README.md) · [العربية (المغرب)](../ar-MA/README.md) · [Français (Maroc)](../fr-MA/README.md) · [Français (Sénégal)](../fr-SN/README.md) · [Hausa](../ha-NG/README.md) · [Igbo](../ig-NG/README.md) · [Malagasy](../mg-MG/README.md) · [Kinyarwanda](../rw-RW/README.md) · [Soomaali](../so-SO/README.md) · [Kiswahili](../sw-KE/README.md) · [isiXhosa](../xh-ZA/README.md) · [Yorùbá](../yo-NG/README.md) · [isiZulu](../zu-ZA/README.md)
- **Asia:** [বাংলা](../bn/README.md) · [فارسی](../fa/README.md) · [עברית](../he/README.md) · [मराठी](../mr/README.md) · [தமிழ்](../ta/README.md) · [తెలుగు](../te/README.md) · [ไทย](../th/README.md) · [اردو](../ur/README.md) · [Bahasa Melayu](../ms/README.md) · [Filipino](../fil/README.md)
- **Balkans:** [Bosanski](../bs/README.md) · [Hrvatski](../hr/README.md) · [Српски](../sr/README.md)

</details>
<!-- translations:end -->

The English [README](../../../README.md) is the authoritative version.

# የJenkins ስክሪፕት ቤተ-መጻሕፍት

[![CI](https://github.com/somethingwithproof/jenkins-script-library/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/somethingwithproof/jenkins-script-library/actions/workflows/ci.yml)
[![Quality Gate](https://sonarcloud.io/api/project_badges/measure?project=somethingwithproof_jenkins-script-library&metric=alert_status)](https://sonarcloud.io/summary/new_code?id=somethingwithproof_jenkins-script-library)
[![Release](https://img.shields.io/github/v/release/somethingwithproof/jenkins-script-library)](https://github.com/somethingwithproof/jenkins-script-library/releases)
[![License](https://img.shields.io/badge/license-MIT-blue)](../../../LICENSE)
[![OpenSSF Scorecard](https://api.scorecard.dev/projects/github.com/somethingwithproof/jenkins-script-library/badge)](https://scorecard.dev/viewer/?uri=github.com/somethingwithproof/jenkins-script-library)

**Jenkinsን እንደ Script Console ቁርጥራጮች ክምር ሳይሆን እንደ ምርት ያሂዱ።** controllerዎን ኦዲት ያድርጉ፣ የገነቡትን ይመዝግቡ፣ ዋና ውቅሩን backup ያድርጉ እና spot አቅምን ይጠቀሙ፤ ሁሉንም በቀጥታ ከ`Jenkinsfile`።

`jenkins-script-library` ለJenkins አስተዳዳሪዎች እና ለፕላትፎርም መሐንዲሶች ለመጥራት የተዘጋጁ 18 የPipeline ደረጃዎችን እና ከ25 በላይ የኮንሶል ስክሪፕቶችን ይሰጣል፤ AWS፣ Azure፣ Google Cloud፣ Kubernetes እና Oracle Cloudን ይሸፍናል። ኮምፓይል የሚደረግ ምንም ነገር የለም፦ የአሁኑን Jenkins LTS ወደዚህ ማከማቻ ያመልክቱ እና ደረጃዎችን መጥራት ይጀምሩ።

## ለ2027 ዝግጁ

Jenkins [የJava 21 ድጋፍን በሴፕቴምበር 2027 ያቆማል](https://www.jenkins.io/doc/book/platform-information/support-policy-java/)፣ እንዲሁም [Helm 3 ከ10 ፌብሩዋሪ 2027 በኋላ አዲስ ልቀቶች አያገኝም](https://helm.sh/blog/helm-v3-end-of-life)። ለሁለቱም አስቀድመው ይዘጋጁ፦

- **ጊዜው ያለፈበት Java ማሻሻያን ከማበላሸቱ በፊት ያግኙት።** `auditJavaRuntimes` controllerን እና እያንዳንዱን የተገናኘ agent ከJenkins የድጋፍ ፖሊሲ አንጻር ይፈትሻል።
- **controllerዎ ምን እንደሚያሄድ በትክክል ይወቁ።** `controllerSbom` የJenkins coreንና የእያንዳንዱን plugin የCycloneDX ዝርዝር ይጽፋል፤ ለእነዚያ ስሪቶች ከታተሙ የደህንነት ማሳሰቢያዎች ጋር።
- **artifactዎችዎ ከየት እንደመጡ ያሳዩ።** `buildProvenance` በcontroller ላይ የተቀመጡ artifactዎችን hash ያሰላል እና ያልተፈረመ SLSA v1 provenance ይጽፋል፤ እርስዎ እንዲፈርሙበት ዝግጁ ነው።
- **ወደ Helm 4 ይሸጋገሩ።** `helmDeploy.setup()` በbuild agent ላይ ይጭነዋል፤ በሽግግር ላይ ሳሉም የ3.x ስሪት መጥቀስ ይችላሉ።

## ፈጣን ጅምር

1. በ**Manage Jenkins > System > Global Trusted Pipeline Libraries** ውስጥ `jenkins-script-library` የሚባል ቤተ-መጻሕፍት ይጨምሩ፤ የGit URL `https://github.com/somethingwithproof/jenkins-script-library.git` እና ነባሪ ስሪት `main` ይሁን።
2. ይህን Pipeline ያሂዱ። የመጀመሪያ የጤና ሪፖርት ይሰጥዎታል፤ ምንም የcontroller ቅንብሮችን አይቀይርም።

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

buildው ሙሉውን ዝርዝር `jenkins-controller.cdx.json` በሚል ስም ያስቀምጣል።

> [!IMPORTANT]
> ለአሁኑ `main` ወይም የcommit SHA ይጠቀሙ። የ`v1.0.0` tag ከ18ቱ ደረጃዎች 7ቱን ብቻ የያዘ ሲሆን ከ2027 ባህሪያት ምንም የለውም።

## ማድረግ የሚችሉት

- **controllerን ይጠብቁ**፦ የደህንነት ኦዲቶች፣ pluginዎች ከmanifest የተለዩ መሆን አለመሆናቸውን የሚያዩ ፍተሻዎች እና በJenkins የራሱ የደህንነት ማሳሰቢያዎች ላይ የተመሠረቱ የተጋላጭነት ቅኝቶች።
- **በእርግጠኝነት ይመልሱ**፦ የዋና ቅንብሮች፣ credentialዎች፣ ተጠቃሚዎች፣ jobዎች፣ nodeዎች እና pluginዎች backup፣ በቅድመ-እይታ የተመረጡ ነገሮችን መመለስ እና መመለሱ የሚተካቸው ፋይሎች ሁሉ ቅጂዎች።
- **የደመና ወጪን ይቀንሱ**፦ የወጪ ግምቶች፣ በጀቶች እና ድልድሎች፤ በተጨማሪም ሊቋረጥ የሚችል አቅም ለመጠየቅ `provisionSpot`፣ buildዎችን ሊቋረጡ እንደሚችሉ በተረጋገጡ agentዎች ላይ ብቻ ለማሄድ `withSpotAgent`።
- **የjobዎችን መብዛት ይቆጣጠሩ**፦ jobዎችን ከአብነቶች ይፍጠሩ፣ ይቅዱ፣ ማህደር ያድርጉ፣ ኦዲት ያድርጉ እና ያሰናክሉ እንዲሁም ክብ ጥገኝነቶችን ያግኙ።
- **pipelineዎችን ያፋጥኑ**፦ የstage ጊዜዎች፣ ማነቆዎች፣ አዝማሚያዎች እና ያልተለመዱ ሁኔታዎች እንዲሁም ለሚመዘግቧቸው ጊዜዎች የPrometheus ውጤት።
- **በHelm ያሰማሩ**፦ የተረጋገጡ እና ለshell የተጠበቁ (escaped) ግቤቶችን በመጠቀም chartዎችን lint ያድርጉ እና ያሰማሩ።
- **agentዎችን ይመልሱ**፦ ከመስመር ውጭ የሆኑ agentዎችን እንደገና ማገናኘት የሚችሉ በአንድ ዙር የሚከናወኑ የጤና ፍተሻዎች፤ ከበስተጀርባ threadዎች የሉም።

### የታወቁ ገደቦች

- **Credentialዎች**፦ `rotateCredentials` መቀያየር የሚችለው የይለፍ ቃላትን እና ምስጢራዊ ጽሑፍን ብቻ ነው። የሚሸፈኑት በglobal domain ውስጥ ያሉ የሲስተም credentialዎች ብቻ ናቸው፤ የfolder credentialዎች እና ሌሎች domainዎች አይካተቱም። አስተዳዳሪ ተጨማሪ ካልፈቀደ በስተቀር buildዎች credentialዎችን መዘርዘር ብቻ ይችላሉ።
- **ወጪዎች**፦ አሃዞቹ ለAWS፣ Azure፣ Google Cloud እና Kubernetes አብረው ከተካተቱ ዋጋዎች የተወሰዱ ግምታዊ ስሌቶች ናቸው። optimizerው ለውጦችን ያቅዳል ግን አይተገብራቸውም።
- **Backupዎች**፦ የbuild ታሪክ እና የአብዛኞቹ pluginዎች አጠቃላይ ቅንብሮች አይካተቱም። ነባሪ backup credentialዎችዎን መፍታት (decrypt) ያስችላል፤ ስለዚህ እንደ የይለፍ ቃል ይጠብቁት። ቅድመ እይታ ካልጠየቁ በስተቀር restore ወዲያውኑ ይጽፋል። አስተዳዳሪ ካልፈቀደ በስተቀር buildዎች backup ማድረግም ሆነ restore ማድረግ አይችሉም።
- **Helm**፦ ሚስጥራዊ እሴቶችን በvalues ፋይል ውስጥ ያስተላልፉ። `setValues` እንደ ትዕዛዙ አካል በbuild log ውስጥ ይታያሉ። dry run እንደ Helm hook የተገለጹ Secretዎችን በbuild log ውስጥ ሙሉ በሙሉ ያትማል።

## በእውነተኛ Jenkins ላይ የተሞከረ

Jenkins የጋራ ቤተ-መጻሕፍትን በራሱ Groovy 2.4 ስለሚያሄድ፣ በbuild ጊዜ ኮምፓይል የሚሆን ኮድ በcontroller ላይ አሁንም ሊወድቅ ይችላል። ስለዚህ ወደ `main` የሚቀርብ እያንዳንዱ pull request በJava 25 ላይ በሚሰራ እውነተኛ የJenkins controller ላይ ይሞከራል፤ የአሃድ ሙከራዎችም በJava 21 እና 25 ላይ ይካሄዳሉ።

## ሰነዶች

ዝርዝር ሰነዶቹ በእንግሊዝኛ ናቸው።

- [ሁሉም የPipeline ደረጃዎች](../../../README.md#shared-library-pipeline-steps-vars)
- [የኮንሶል ስክሪፕቶች](../../../docs/scripts.md)
- [የአቅርቦት ሰንሰለት መመሪያ](../../../docs/supply-chain.md)
- [መገንባት እና መሞከር](../../../docs/testing.md)
- [የማሻሻያ መመሪያ](../../../docs/upgrading.md)
- [የለውጦች መዝገብ](../../../CHANGELOG.md)

## አስተዋጽኦ ማበርከት

አስተዋጽኦዎች በደስታ ይቀበላሉ! እባክዎ [የአስተዋጽኦ መመሪያዎች](../../../CONTRIBUTING.md)ን ይከተሉ።

## ደህንነት

ለደህንነት ጉዳዮች እባክዎ [የደህንነት ፖሊሲ](../../../SECURITY.md)ን ይገምግሙ።

## ፈቃድ

ይህ ፕሮጀክት በMIT ፈቃድ ሥር የተፈቀደ ነው - ለዝርዝሮች የ[LICENSE](../../../LICENSE) ፋይልን ይመልከቱ።
