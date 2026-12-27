<!-- translations:start -->
**Languages:** [English](../../../README.md) · **मराठी** · [Deutsch](../de/README.md) · [Español](../es/README.md) · [Français](../fr/README.md) · [Português (BR)](../pt-BR/README.md) · [Русский](../ru/README.md) · [日本語](../ja/README.md) · [한국어](../ko/README.md) · [简体中文](../zh-CN/README.md) · [العربية](../ar/README.md) · [हिन्दी](../hi/README.md)

<details>
<summary>All 48 languages (Tier 1, Africa, Asia, Balkans)</summary>

- **Tier 1:** [English](../../../README.md) · [Deutsch](../de/README.md) · [Español](../es/README.md) · [Français](../fr/README.md) · [Italiano](../it/README.md) · [Português (BR)](../pt-BR/README.md) · [Nederlands](../nl/README.md) · [Русский](../ru/README.md) · [Українська](../uk/README.md) · [日本語](../ja/README.md) · [한국어](../ko/README.md) · [简体中文](../zh-CN/README.md) · [繁體中文](../zh-TW/README.md) · [العربية](../ar/README.md) · [हिन्दी](../hi/README.md) · [Polski](../pl/README.md) · [Türkçe](../tr/README.md) · [Svenska](../sv/README.md) · [Tiếng Việt](../vi/README.md) · [Bahasa Indonesia](../id/README.md)
- **Africa:** [Afrikaans](../af-ZA/README.md) · [አማርኛ](../am-ET/README.md) · [العربية (مصر)](../ar-EG/README.md) · [العربية (المغرب)](../ar-MA/README.md) · [Français (Maroc)](../fr-MA/README.md) · [Français (Sénégal)](../fr-SN/README.md) · [Hausa](../ha-NG/README.md) · [Igbo](../ig-NG/README.md) · [Malagasy](../mg-MG/README.md) · [Kinyarwanda](../rw-RW/README.md) · [Soomaali](../so-SO/README.md) · [Kiswahili](../sw-KE/README.md) · [isiXhosa](../xh-ZA/README.md) · [Yorùbá](../yo-NG/README.md) · [isiZulu](../zu-ZA/README.md)
- **Asia:** [বাংলা](../bn/README.md) · [فارسی](../fa/README.md) · [עברית](../he/README.md) · **मराठी** · [தமிழ்](../ta/README.md) · [తెలుగు](../te/README.md) · [ไทย](../th/README.md) · [اردو](../ur/README.md) · [Bahasa Melayu](../ms/README.md) · [Filipino](../fil/README.md)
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

**Jenkins एखाद्या प्रॉडक्टसारखे चालवा, Script Console मधील तुकड्यांच्या ढिगासारखे नाही.** तुमच्या कंट्रोलरचे ऑडिट करा, तुम्ही काय बिल्ड केले याची नोंद ठेवा, त्याच्या मुख्य कॉन्फिगरेशनचा बॅकअप घ्या आणि स्पॉट क्षमता कामाला लावा, थेट एका `Jenkinsfile` मधून.

`jenkins-script-library` Jenkins प्रशासक आणि प्लॅटफॉर्म इंजिनिअर्सना थेट कॉल करता येणारे 18 Pipeline स्टेप्स आणि 25 पेक्षा जास्त कन्सोल स्क्रिप्ट्स देते, ज्यात AWS, Azure, Google Cloud, Kubernetes आणि Oracle Cloud यांचा समावेश आहे. काहीही कंपाइल करण्याची गरज नाही: सध्याचे Jenkins LTS या रिपॉझिटरीकडे निर्देशित करा आणि स्टेप्स कॉल करायला सुरुवात करा.

## 2027 साठी सज्ज

Jenkins [सप्टेंबर 2027 मध्ये Java 21 चे समर्थन बंद करत आहे](https://www.jenkins.io/doc/book/platform-information/support-policy-java/), आणि [10 फेब्रुवारी 2027 नंतर Helm 3 चे कोणतेही रिलीज येणार नाही](https://helm.sh/blog/helm-v3-end-of-life). दोन्हींच्या एक पाऊल पुढे राहा:

- **जुने Java एखादे अपग्रेड बिघडवण्याआधीच ते शोधा.** `auditJavaRuntimes` कंट्रोलर आणि जोडलेल्या प्रत्येक एजंटची Jenkins च्या सपोर्ट धोरणानुसार तपासणी करते.
- **तुमचा कंट्रोलर नेमके काय चालवतो ते जाणून घ्या.** `controllerSbom` Jenkins कोअर आणि प्रत्येक प्लगइनची CycloneDX इन्व्हेंटरी लिहिते, सोबत त्या आवृत्त्यांसाठी प्रकाशित सुरक्षा ॲडव्हायझरीजही.
- **तुमचे आर्टिफॅक्ट्स कुठून आले ते दाखवा.** `buildProvenance` कंट्रोलरवरील आर्काइव्ह केलेल्या आर्टिफॅक्ट्सचे हॅश काढते आणि स्वाक्षरी नसलेले SLSA v1 provenance लिहिते, जे तुमच्या स्वाक्षरीसाठी तयार असते.
- **Helm 4 वर या.** `helmDeploy.setup()` ते बिल्ड एजंटवर इन्स्टॉल करते, आणि स्थलांतर सुरू असताना तुम्ही अजूनही 3.x आवृत्ती नमूद करू शकता.

## झटपट सुरुवात

1. **Manage Jenkins > System > Global Trusted Pipeline Libraries** मध्ये `jenkins-script-library` नावाची लायब्ररी जोडा, जिचा Git URL `https://github.com/somethingwithproof/jenkins-script-library.git` आणि डीफॉल्ट आवृत्ती `main` असेल.
2. हे Pipeline चालवा. यातून तुम्हाला पहिला हेल्थ रिपोर्ट मिळतो आणि कंट्रोलरची कोणतीही सेटिंग बदलत नाही.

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

बिल्ड संपूर्ण इन्व्हेंटरी `jenkins-controller.cdx.json` म्हणून आर्काइव्ह करते.

> [!IMPORTANT]
> सध्या `main` किंवा एखादा commit SHA वापरा. `v1.0.0` टॅगमध्ये 18 पैकी फक्त 7 स्टेप्स आहेत आणि 2027 चे एकही वैशिष्ट्य नाही.

## तुम्ही काय करू शकता

- **कंट्रोलर सुरक्षित करा**: सुरक्षा ऑडिट, मॅनिफेस्टच्या तुलनेत प्लगइन ड्रिफ्ट तपासणी आणि Jenkins च्या स्वतःच्या ॲडव्हायझरीजवर आधारित असुरक्षितता स्कॅन.
- **आत्मविश्वासाने पुनर्प्राप्ती करा**: मुख्य सेटिंग्ज, क्रेडेन्शियल्स, युजर्स, जॉब्स, नोड्स आणि प्लगइन्सचे बॅकअप, प्रीव्ह्यूसह निवडक रिस्टोर, आणि रिस्टोरमध्ये बदलल्या जाणाऱ्या प्रत्येक फाइलची प्रत.
- **क्लाउड खर्च कमी करा**: खर्चाचे अंदाज, बजेट आणि वाटप, शिवाय खंडित होऊ शकणारी क्षमता मागण्यासाठी `provisionSpot` आणि खंडित होऊ शकणारे म्हणून पडताळलेल्या एजंट्सवरच बिल्ड चालवण्यासाठी `withSpotAgent`.
- **अस्ताव्यस्त वाढलेले जॉब्स आटोक्यात आणा**: टेम्प्लेट्सवरून जॉब्स तयार करा, ते कॉपी, आर्काइव्ह, ऑडिट आणि अक्षम करा, आणि चक्रीय अवलंबित्वे शोधा.
- **पाइपलाइन्स वेगवान करा**: स्टेजचा कालावधी, अडथळे, कल आणि विसंगती, आणि तुम्ही नोंदवलेल्या वेळांसाठी Prometheus आउटपुट.
- **Helm सह शिप करा**: पडताळलेल्या आणि शेल-एस्केप केलेल्या आर्ग्युमेंट्ससह चार्ट्स lint आणि deploy करा.
- **एजंट्स परत आणा**: एकाच फेरीतील हेल्थ चेक, जे ऑफलाइन एजंट्स पुन्हा जोडू शकतात, कोणत्याही बॅकग्राउंड थ्रेडशिवाय.

### ज्ञात मर्यादा

- **क्रेडेन्शियल्स**: `rotateCredentials` फक्त पासवर्ड आणि सीक्रेट टेक्स्ट रोटेट करू शकते. फक्त ग्लोबल डोमेनमधील सिस्टम क्रेडेन्शियल्सचा समावेश होतो; फोल्डरमधील क्रेडेन्शियल्स आणि इतर डोमेन वगळले जातात. प्रशासकाने अधिक परवानगी दिल्याशिवाय बिल्ड फक्त क्रेडेन्शियल्सची यादी पाहू शकतात.
- **खर्च**: आकडे हे AWS, Azure, Google Cloud आणि Kubernetes च्या अंगभूत किमतींवरून काढलेले ढोबळ अंदाज आहेत. ऑप्टिमायझर बदलांचे नियोजन करतो, पण ते लागू करत नाही.
- **बॅकअप**: बिल्ड इतिहास आणि बहुतेक प्लगइन्सच्या ग्लोबल सेटिंग्ज समाविष्ट नाहीत. डीफॉल्ट बॅकअपमधून तुमचे क्रेडेन्शियल्स डिक्रिप्ट करता येतात, त्यामुळे तो पासवर्डप्रमाणे सुरक्षित ठेवा. तुम्ही पूर्वावलोकन मागितले नाही तर रिस्टोअर लगेच लिहिते. प्रशासकाने परवानगी दिल्याशिवाय बिल्ड बॅकअप किंवा रिस्टोअर करू शकत नाहीत.
- **Helm**: संवेदनशील मूल्ये values फाइलमध्ये द्या. `setValues` कमांडचा भाग म्हणून बिल्ड लॉगमध्ये दिसतात. ड्राय रन Helm हुक म्हणून परिभाषित केलेले Secret बिल्ड लॉगमध्ये पूर्णपणे छापते.

## खऱ्या Jenkins वर तपासलेले

Jenkins शेअर्ड लायब्ररीज स्वतःच्या Groovy 2.4 ने चालवते, त्यामुळे बिल्डमध्ये कंपाइल होणारा कोडही कंट्रोलरवर अयशस्वी होऊ शकतो. म्हणूनच `main` वरील प्रत्येक pull request Java 25 वर चालणाऱ्या लाइव्ह Jenkins कंट्रोलरवर चालवली जाते, आणि युनिट टेस्ट Java 21 व 25 वर चालतात.

## दस्तऐवजीकरण

सविस्तर दस्तऐवजीकरण इंग्रजीत आहे.

- [सर्व Pipeline स्टेप्स](../../../README.md#shared-library-pipeline-steps-vars)
- [कन्सोल स्क्रिप्ट्स](../../../docs/scripts.md)
- [सप्लाय चेन मार्गदर्शक](../../../docs/supply-chain.md)
- [बिल्ड आणि चाचणी](../../../docs/testing.md)
- [अपग्रेड मार्गदर्शक](../../../docs/upgrading.md)
- [बदलांची नोंद](../../../CHANGELOG.md)

## योगदान

योगदानाचे स्वागत आहे! कृपया आमच्या [योगदान मार्गदर्शक तत्त्वांचे](../../../CONTRIBUTING.md) पालन करा.

## सुरक्षा

सुरक्षाविषयक चिंतेसाठी, कृपया आमचे [सुरक्षा धोरण](../../../SECURITY.md) पहा.

## परवाना

हा प्रकल्प MIT परवान्याअंतर्गत परवानाकृत आहे - तपशीलांसाठी [LICENSE](../../../LICENSE) फाइल पहा.
