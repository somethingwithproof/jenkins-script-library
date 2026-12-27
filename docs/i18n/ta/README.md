<!-- translations:start -->
**Languages:** [English](../../../README.md) · **தமிழ்** · [Deutsch](../de/README.md) · [Español](../es/README.md) · [Français](../fr/README.md) · [Português (BR)](../pt-BR/README.md) · [Русский](../ru/README.md) · [日本語](../ja/README.md) · [한국어](../ko/README.md) · [简体中文](../zh-CN/README.md) · [العربية](../ar/README.md) · [हिन्दी](../hi/README.md)

<details>
<summary>All 48 languages (Tier 1, Africa, Asia, Balkans)</summary>

- **Tier 1:** [English](../../../README.md) · [Deutsch](../de/README.md) · [Español](../es/README.md) · [Français](../fr/README.md) · [Italiano](../it/README.md) · [Português (BR)](../pt-BR/README.md) · [Nederlands](../nl/README.md) · [Русский](../ru/README.md) · [Українська](../uk/README.md) · [日本語](../ja/README.md) · [한국어](../ko/README.md) · [简体中文](../zh-CN/README.md) · [繁體中文](../zh-TW/README.md) · [العربية](../ar/README.md) · [हिन्दी](../hi/README.md) · [Polski](../pl/README.md) · [Türkçe](../tr/README.md) · [Svenska](../sv/README.md) · [Tiếng Việt](../vi/README.md) · [Bahasa Indonesia](../id/README.md)
- **Africa:** [Afrikaans](../af-ZA/README.md) · [አማርኛ](../am-ET/README.md) · [العربية (مصر)](../ar-EG/README.md) · [العربية (المغرب)](../ar-MA/README.md) · [Français (Maroc)](../fr-MA/README.md) · [Français (Sénégal)](../fr-SN/README.md) · [Hausa](../ha-NG/README.md) · [Igbo](../ig-NG/README.md) · [Malagasy](../mg-MG/README.md) · [Kinyarwanda](../rw-RW/README.md) · [Soomaali](../so-SO/README.md) · [Kiswahili](../sw-KE/README.md) · [isiXhosa](../xh-ZA/README.md) · [Yorùbá](../yo-NG/README.md) · [isiZulu](../zu-ZA/README.md)
- **Asia:** [বাংলা](../bn/README.md) · [فارسی](../fa/README.md) · [עברית](../he/README.md) · [मराठी](../mr/README.md) · **தமிழ்** · [తెలుగు](../te/README.md) · [ไทย](../th/README.md) · [اردو](../ur/README.md) · [Bahasa Melayu](../ms/README.md) · [Filipino](../fil/README.md)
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

**Jenkins-ஐ Script Console துணுக்குகளின் குவியலாக அல்ல, ஒரு தயாரிப்பைப் போல இயக்குங்கள்.** உங்கள் controller-ஐத் தணிக்கை செய்யுங்கள், நீங்கள் build செய்தவற்றைப் பதிவு செய்யுங்கள், அதன் அடிப்படைக் கட்டமைப்பைக் காப்புப்பிரதி எடுங்கள், Spot திறனைப் பயன்படுத்துங்கள், அனைத்தும் நேரடியாக ஒரு `Jenkinsfile`-இலிருந்தே.

`jenkins-script-library` Jenkins நிர்வாகிகளுக்கும் தளப் பொறியாளர்களுக்கும் அழைக்கத் தயாரான 18 Pipeline படிகளையும் 25-க்கும் மேற்பட்ட console ஸ்கிரிப்டுகளையும் வழங்குகிறது. இவை AWS, Azure, Google Cloud, Kubernetes மற்றும் Oracle Cloud ஆகியவற்றை உள்ளடக்குகின்றன. compile செய்ய எதுவும் இல்லை: தற்போதைய Jenkins LTS-ஐ இந்தக் களஞ்சியத்துடன் இணைத்து படிகளை அழைக்கத் தொடங்குங்கள்.

## 2027-க்குத் தயார்

Jenkins [செப்டம்பர் 2027-இல் Java 21 ஆதரவை நிறுத்துகிறது](https://www.jenkins.io/doc/book/platform-information/support-policy-java/), மேலும் [10 பிப்ரவரி 2027-க்குப் பிறகு Helm 3-க்கு எந்த வெளியீடும் கிடையாது](https://helm.sh/blog/helm-v3-end-of-life). இரண்டுக்கும் முன்கூட்டியே தயாராகுங்கள்:

- **பழைய Java ஒரு மேம்படுத்தலை உடைப்பதற்கு முன்பே அதைக் கண்டறியுங்கள்.** `auditJavaRuntimes` controller-ஐயும் இணைக்கப்பட்ட ஒவ்வொரு agent-ஐயும் Jenkins ஆதரவுக் கொள்கையுடன் ஒப்பிட்டுச் சரிபார்க்கிறது.
- **உங்கள் controller என்ன இயக்குகிறது என்பதைத் துல்லியமாக அறியுங்கள்.** `controllerSbom` Jenkins core மற்றும் ஒவ்வொரு plugin-இன் CycloneDX பட்டியலை, அந்தப் பதிப்புகளுக்கு வெளியிடப்பட்ட பாதுகாப்பு அறிவிப்புகளுடன் எழுதுகிறது.
- **உங்கள் artifacts எங்கிருந்து வந்தன என்பதைக் காட்டுங்கள்.** `buildProvenance` காப்பகப்படுத்தப்பட்ட artifacts-ஐ controller-இல் hash செய்து, கையொப்பமிடப்படாத SLSA v1 provenance-ஐ எழுதுகிறது; நீங்கள் கையொப்பமிடத் தயாராக இருக்கும்.
- **Helm 4-க்கு மாறுங்கள்.** `helmDeploy.setup()` அதை build agent-இல் நிறுவுகிறது; இடம்பெயரும் காலத்தில் நீங்கள் இன்னும் ஒரு 3.x பதிப்பைக் குறிப்பிடலாம்.

## விரைவுத் தொடக்கம்

1. **Manage Jenkins > System > Global Trusted Pipeline Libraries** பகுதியில், `jenkins-script-library` என்ற பெயரில், Git URL `https://github.com/somethingwithproof/jenkins-script-library.git` மற்றும் இயல்புநிலைப் பதிப்பு `main` கொண்ட ஒரு நூலகத்தைச் சேர்க்கவும்.
2. இந்த Pipeline-ஐ இயக்குங்கள். இது உங்களுக்கு முதல் health report-ஐத் தரும்; controller அமைப்புகள் எதையும் மாற்றாது.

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

build முழுப் பட்டியலையும் `jenkins-controller.cdx.json` என்ற பெயரில் காப்பகப்படுத்துகிறது.

> [!IMPORTANT]
> தற்போதைக்கு `main` அல்லது ஒரு commit SHA-ஐப் பயன்படுத்துங்கள். `v1.0.0` tag-இல் 18 படிகளில் 7 மட்டுமே உள்ளன; 2027 அம்சங்கள் எதுவும் இல்லை.

## நீங்கள் என்ன செய்யலாம்

- **controller-ஐப் பூட்டிப் பாதுகாக்கவும்**: பாதுகாப்புத் தணிக்கைகள், manifest-உடன் ஒப்பிட்டு plugin விலகல் சோதனைகள், Jenkins-இன் சொந்தப் பாதுகாப்பு அறிவிப்புகளின் அடிப்படையிலான பாதிப்பு ஸ்கேன்கள்.
- **நம்பிக்கையுடன் மீட்டெடுங்கள்**: அடிப்படை அமைப்புகள், credentials, பயனர்கள், பணிகள், nodes மற்றும் plugins ஆகியவற்றின் காப்புப்பிரதிகள், முன்னோட்டத்துடன் தேர்ந்தெடுத்த மீட்டமைப்பு, மீட்டமைப்பு பதிலீடு செய்யும் ஒவ்வொரு கோப்பின் நகல்கள்.
- **cloud செலவைக் குறையுங்கள்**: செலவு மதிப்பீடுகள், வரவுசெலவுத் திட்டங்கள், ஒதுக்கீடுகள், மேலும் இடைநிறுத்தப்படக்கூடிய திறனைக் கோர `provisionSpot` மற்றும் இடைநிறுத்தப்படக்கூடியவை எனச் சரிபார்க்கப்பட்ட agents-இல் மட்டும் builds இயக்க `withSpotAgent`.
- **பணிகளின் பெருக்கத்தைக் கட்டுப்படுத்துங்கள்**: வார்ப்புருக்களிலிருந்து பணிகளை உருவாக்கவும், அவற்றை நகலெடுக்கவும், காப்பகப்படுத்தவும், தணிக்கை செய்யவும், முடக்கவும், சுழற்சிச் சார்புகளைக் கண்டறியவும்.
- **pipelines-ஐ வேகப்படுத்துங்கள்**: stage நேரங்கள், இடையூறுகள், போக்குகள், அசாதாரணங்கள், நீங்கள் பதிவு செய்யும் நேரங்களுக்கான Prometheus வெளியீடு.
- **Helm மூலம் வெளியிடுங்கள்**: சரிபார்க்கப்பட்ட, shell-escape செய்யப்பட்ட arguments-உடன் charts-ஐ lint செய்து deploy செய்யுங்கள்.
- **agents-ஐ மீண்டும் கொண்டு வாருங்கள்**: ஆஃப்லைன் agents-ஐ மீண்டும் இணைக்கக்கூடிய ஒரே சுற்று நிலைச் சோதனைகள், பின்னணி threads எதுவும் இல்லாமல்.

### அறியப்பட்ட வரம்புகள்

- **Credentials**: `rotateCredentials` கடவுச்சொற்களையும் ரகசிய உரையையும் மட்டுமே சுழற்சி முறையில் மாற்ற முடியும். global domain-இல் உள்ள system credentials மட்டுமே இதில் அடங்கும்; folder credentials மற்றும் பிற domain-கள் சேர்க்கப்படுவதில்லை. நிர்வாகி கூடுதல் அனுமதி அளிக்காவிட்டால், builds credentials-ஐப் பட்டியலிட மட்டுமே முடியும்.
- **செலவுகள்**: AWS, Azure, Google Cloud மற்றும் Kubernetes-க்கான உள்ளமைந்த விலைகளிலிருந்து பெறப்பட்ட தோராயமான மதிப்பீடுகளே இந்தத் தொகைகள். optimizer மாற்றங்களைத் திட்டமிடுகிறது, ஆனால் அவற்றைச் செயல்படுத்துவதில்லை.
- **காப்புப்பிரதிகள்**: build வரலாறும் பெரும்பாலான plugins-இன் பொது அமைப்புகளும் இதில் அடங்காது. இயல்புநிலை காப்புப்பிரதியைக் கொண்டு உங்கள் credentials-ஐ மறைகுறியாக்கம் நீக்க முடியும், எனவே அதை கடவுச்சொல்லைப் போலப் பாதுகாக்கவும். முன்னோட்டத்தைக் கேட்காவிட்டால், மீட்டெடுப்பு உடனடியாக எழுதும். நிர்வாகி அனுமதிக்காவிட்டால், builds காப்புப்பிரதி எடுக்கவோ மீட்டெடுக்கவோ முடியாது.
- **Helm**: ரகசிய மதிப்புகளை values கோப்பில் அனுப்புங்கள். `setValues` கட்டளையின் பகுதியாக build log-இல் தோன்றும். Helm hook-களாக வரையறுக்கப்பட்ட Secret-களை dry run, build log-இல் முழுமையாக அச்சிடும்.

## உண்மையான Jenkins-இல் சோதிக்கப்பட்டது

Jenkins பகிர்ந்த நூலகங்களைத் தனது சொந்த Groovy 2.4 கொண்டு இயக்குகிறது; எனவே ஒரு build-இல் compile ஆகும் code கூட controller-இல் தோல்வியடையலாம். ஆகவே `main`-க்கான ஒவ்வொரு pull request-உம் Java 25-இல் இயங்கும் நேரடி Jenkins controller-இல் சோதிக்கப்படுகிறது; unit tests Java 21 மற்றும் 25-இல் இயங்குகின்றன.

## ஆவணங்கள்

விரிவான ஆவணங்கள் ஆங்கிலத்தில் உள்ளன.

- [அனைத்து Pipeline படிகள்](../../../README.md#shared-library-pipeline-steps-vars)
- [Console ஸ்கிரிப்டுகள்](../../../docs/scripts.md)
- [விநியோகச் சங்கிலி வழிகாட்டி](../../../docs/supply-chain.md)
- [Build மற்றும் சோதனை](../../../docs/testing.md)
- [மேம்படுத்தல் வழிகாட்டி](../../../docs/upgrading.md)
- [மாற்றப் பதிவு](../../../CHANGELOG.md)

## பங்களித்தல்

பங்களிப்புகள் வரவேற்கப்படுகின்றன! தயவுசெய்து எங்கள் [பங்களிப்பு வழிகாட்டுதல்களைப்](../../../CONTRIBUTING.md) பின்பற்றவும்.

## பாதுகாப்பு

பாதுகாப்பு குறித்த கவலைகளுக்கு, தயவுசெய்து எங்கள் [பாதுகாப்புக் கொள்கையை](../../../SECURITY.md) மதிப்பாய்வு செய்யவும்.

## உரிமம்

இந்தத் திட்டம் MIT உரிமத்தின் கீழ் உரிமம் பெற்றுள்ளது - விவரங்களுக்கு [LICENSE](../../../LICENSE) கோப்பைப் பார்க்கவும்.
