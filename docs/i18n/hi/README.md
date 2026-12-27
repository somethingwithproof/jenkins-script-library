<!-- translations:start -->
**Languages:** [English](../../../README.md) · [Deutsch](../de/README.md) · [Español](../es/README.md) · [Français](../fr/README.md) · [Português (BR)](../pt-BR/README.md) · [Русский](../ru/README.md) · [日本語](../ja/README.md) · [한국어](../ko/README.md) · [简体中文](../zh-CN/README.md) · [العربية](../ar/README.md) · **हिन्दी**

<details>
<summary>All 48 languages (Tier 1, Africa, Asia, Balkans)</summary>

- **Tier 1:** [English](../../../README.md) · [Deutsch](../de/README.md) · [Español](../es/README.md) · [Français](../fr/README.md) · [Italiano](../it/README.md) · [Português (BR)](../pt-BR/README.md) · [Nederlands](../nl/README.md) · [Русский](../ru/README.md) · [Українська](../uk/README.md) · [日本語](../ja/README.md) · [한국어](../ko/README.md) · [简体中文](../zh-CN/README.md) · [繁體中文](../zh-TW/README.md) · [العربية](../ar/README.md) · **हिन्दी** · [Polski](../pl/README.md) · [Türkçe](../tr/README.md) · [Svenska](../sv/README.md) · [Tiếng Việt](../vi/README.md) · [Bahasa Indonesia](../id/README.md)
- **Africa:** [Afrikaans](../af-ZA/README.md) · [አማርኛ](../am-ET/README.md) · [العربية (مصر)](../ar-EG/README.md) · [العربية (المغرب)](../ar-MA/README.md) · [Français (Maroc)](../fr-MA/README.md) · [Français (Sénégal)](../fr-SN/README.md) · [Hausa](../ha-NG/README.md) · [Igbo](../ig-NG/README.md) · [Malagasy](../mg-MG/README.md) · [Kinyarwanda](../rw-RW/README.md) · [Soomaali](../so-SO/README.md) · [Kiswahili](../sw-KE/README.md) · [isiXhosa](../xh-ZA/README.md) · [Yorùbá](../yo-NG/README.md) · [isiZulu](../zu-ZA/README.md)
- **Asia:** [বাংলা](../bn/README.md) · [فارسی](../fa/README.md) · [עברית](../he/README.md) · [मराठी](../mr/README.md) · [தமிழ்](../ta/README.md) · [తెలుగు](../te/README.md) · [ไทย](../th/README.md) · [اردو](../ur/README.md) · [Bahasa Melayu](../ms/README.md) · [Filipino](../fil/README.md)
- **Balkans:** [Bosanski](../bs/README.md) · [Hrvatski](../hr/README.md) · [Српски](../sr/README.md)

</details>
<!-- translations:end -->

अंग्रेज़ी [README](../../../README.md) ही आधिकारिक संस्करण है।

# Jenkins Script Library

[![CI](https://github.com/somethingwithproof/jenkins-script-library/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/somethingwithproof/jenkins-script-library/actions/workflows/ci.yml)
[![Quality Gate](https://sonarcloud.io/api/project_badges/measure?project=somethingwithproof_jenkins-script-library&metric=alert_status)](https://sonarcloud.io/summary/new_code?id=somethingwithproof_jenkins-script-library)
[![Release](https://img.shields.io/github/v/release/somethingwithproof/jenkins-script-library)](https://github.com/somethingwithproof/jenkins-script-library/releases)
[![License](https://img.shields.io/badge/license-MIT-blue)](../../../LICENSE)
[![OpenSSF Scorecard](https://api.scorecard.dev/projects/github.com/somethingwithproof/jenkins-script-library/badge)](https://scorecard.dev/viewer/?uri=github.com/somethingwithproof/jenkins-script-library)

**Jenkins को एक प्रोडक्ट की तरह चलाएँ, Script Console के टुकड़ों के ढेर की तरह नहीं।** अपने कंट्रोलर का ऑडिट करें, आपने जो बिल्ड किया उसका रिकॉर्ड रखें, उसके मुख्य कॉन्फ़िगरेशन का बैकअप लें और स्पॉट क्षमता को काम पर लगाएँ, सीधे एक `Jenkinsfile` से।

`jenkins-script-library` Jenkins एडमिनिस्ट्रेटर और प्लेटफ़ॉर्म इंजीनियरों को तुरंत कॉल करने योग्य 18 Pipeline स्टेप और 25 से अधिक कंसोल स्क्रिप्ट देती है, जो AWS, Azure, Google Cloud, Kubernetes और Oracle Cloud को कवर करती हैं। कुछ भी कंपाइल करने की ज़रूरत नहीं: किसी मौजूदा Jenkins LTS को इस रिपॉज़िटरी की ओर इंगित करें और स्टेप कॉल करना शुरू करें।

## 2027 के लिए तैयार

Jenkins [सितंबर 2027 में Java 21 का समर्थन समाप्त कर रहा है](https://www.jenkins.io/doc/book/platform-information/support-policy-java/), और [10 फ़रवरी 2027 के बाद Helm 3 की कोई रिलीज़ नहीं आएगी](https://helm.sh/blog/helm-v3-end-of-life)। दोनों से एक कदम आगे रहें:

- **पुराना Java किसी अपग्रेड को तोड़े, उससे पहले उसे खोज निकालें।** `auditJavaRuntimes` कंट्रोलर और हर कनेक्टेड एजेंट को Jenkins की समर्थन नीति के आधार पर जाँचता है।
- **ठीक-ठीक जानें कि आपका कंट्रोलर क्या चला रहा है।** `controllerSbom` Jenkins कोर और हर प्लगइन की CycloneDX इन्वेंटरी लिखता है, साथ में उन संस्करणों के लिए प्रकाशित सुरक्षा एडवाइज़री भी।
- **दिखाएँ कि आपके आर्टिफ़ैक्ट कहाँ से आए हैं।** `buildProvenance` कंट्रोलर पर आर्काइव किए गए आर्टिफ़ैक्ट का हैश निकालता है और बिना हस्ताक्षर वाला SLSA v1 provenance लिखता है, जो आपके हस्ताक्षर के लिए तैयार है।
- **Helm 4 पर आएँ।** `helmDeploy.setup()` इसे बिल्ड एजेंट पर इंस्टॉल करता है, और माइग्रेशन के दौरान आप अब भी कोई 3.x संस्करण बता सकते हैं।

## त्वरित शुरुआत

1. **Manage Jenkins > System > Global Trusted Pipeline Libraries** में `jenkins-script-library` नाम की लाइब्रेरी जोड़ें, जिसका Git URL `https://github.com/somethingwithproof/jenkins-script-library.git` और डिफ़ॉल्ट संस्करण `main` हो।
2. यह Pipeline चलाएँ। इससे आपको पहली हेल्थ रिपोर्ट मिलती है और कंट्रोलर की कोई सेटिंग नहीं बदलती।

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

बिल्ड पूरी इन्वेंटरी को `jenkins-controller.cdx.json` के रूप में आर्काइव करता है।

> [!IMPORTANT]
> फ़िलहाल `main` या किसी commit SHA का उपयोग करें। `v1.0.0` टैग में 18 में से केवल 7 स्टेप हैं और 2027 की कोई भी सुविधा नहीं है।

## आप क्या कर सकते हैं

- **कंट्रोलर को सुरक्षित करें**: सुरक्षा ऑडिट, मैनिफ़ेस्ट के मुकाबले प्लगइन ड्रिफ़्ट की जाँच, और Jenkins की अपनी एडवाइज़री पर आधारित भेद्यता स्कैन।
- **भरोसे के साथ रिकवर करें**: मुख्य सेटिंग्स, क्रेडेंशियल, यूज़र, जॉब, नोड और प्लगइन के बैकअप, प्रीव्यू के साथ चुनिंदा रीस्टोर, और रीस्टोर से बदली जाने वाली हर फ़ाइल की कॉपी।
- **क्लाउड खर्च घटाएँ**: लागत अनुमान, बजट और आवंटन, साथ ही बाधित हो सकने वाली क्षमता माँगने के लिए `provisionSpot` और केवल बाधित हो सकने वाले के रूप में सत्यापित एजेंटों पर बिल्ड चलाने के लिए `withSpotAgent`।
- **जॉब के बेतहाशा फैलाव पर काबू पाएँ**: टेम्पलेट से जॉब बनाएँ, उन्हें कॉपी करें, आर्काइव करें, ऑडिट करें और अक्षम करें, और चक्रीय निर्भरताएँ खोजें।
- **पाइपलाइन तेज़ करें**: स्टेज की अवधि, अड़चनें, रुझान और विसंगतियाँ, और आपके दर्ज किए समय-आँकड़ों के लिए Prometheus आउटपुट।
- **Helm से शिप करें**: सत्यापित और शेल-एस्केप किए गए आर्ग्युमेंट के साथ चार्ट को lint और deploy करें।
- **एजेंटों को वापस लाएँ**: एक बार में पूरी होने वाली हेल्थ जाँच, जो ऑफ़लाइन एजेंटों को फिर से कनेक्ट कर सकती है, बिना किसी बैकग्राउंड थ्रेड के।

### ज्ञात सीमाएँ

- **क्रेडेंशियल**: `rotateCredentials` केवल पासवर्ड और सीक्रेट टेक्स्ट को रोटेट कर सकता है। केवल ग्लोबल डोमेन के सिस्टम क्रेडेंशियल इसके दायरे में आते हैं; फ़ोल्डर के क्रेडेंशियल और अन्य डोमेन शामिल नहीं होते। जब तक कोई एडमिनिस्ट्रेटर अधिक की अनुमति न दे, बिल्ड केवल क्रेडेंशियल की सूची देख सकते हैं।
- **लागत**: आँकड़े AWS, Azure, Google Cloud और Kubernetes की अंतर्निहित कीमतों से निकाले गए मोटे अनुमान हैं। ऑप्टिमाइज़र बदलावों की योजना बनाता है, पर उन्हें लागू नहीं करता।
- **बैकअप**: बिल्ड इतिहास और अधिकतर प्लगइन की ग्लोबल सेटिंग्स शामिल नहीं हैं। डिफ़ॉल्ट बैकअप से आपके क्रेडेंशियल डिक्रिप्ट किए जा सकते हैं, इसलिए उसे पासवर्ड की तरह सुरक्षित रखें। अगर आप पूर्वावलोकन नहीं माँगते, तो रीस्टोर तुरंत लिख देता है। जब तक कोई एडमिनिस्ट्रेटर अनुमति न दे, बिल्ड बैकअप या रीस्टोर नहीं कर सकते।
- **Helm**: संवेदनशील मान values फ़ाइल में दें। `setValues` कमांड के हिस्से के रूप में बिल्ड लॉग में दिखाई देते हैं। ड्राई रन Helm हुक के रूप में परिभाषित Secret को बिल्ड लॉग में पूरा प्रिंट करता है।

## असली Jenkins पर परखा गया

Jenkins शेयर्ड लाइब्रेरी को अपने Groovy 2.4 से चलाता है, इसलिए बिल्ड में कंपाइल होने वाला कोड भी कंट्रोलर पर फ़ेल हो सकता है। इसीलिए `main` पर आने वाला हर pull request Java 25 पर चल रहे लाइव Jenkins कंट्रोलर पर चलाया जाता है, और यूनिट टेस्ट Java 21 और 25 पर चलते हैं।

## दस्तावेज़

विस्तृत दस्तावेज़ अंग्रेज़ी में हैं।

- [सभी Pipeline स्टेप](../../../README.md#shared-library-pipeline-steps-vars)
- [कंसोल स्क्रिप्ट](../../../docs/scripts.md)
- [सप्लाई चेन गाइड](../../../docs/supply-chain.md)
- [बिल्ड और टेस्ट](../../../docs/testing.md)
- [अपग्रेड गाइड](../../../docs/upgrading.md)
- [परिवर्तन लॉग](../../../CHANGELOG.md)

## योगदान

योगदान का स्वागत है! कृपया हमारे [योगदान दिशानिर्देश](../../../CONTRIBUTING.md) का पालन करें।

## सुरक्षा

सुरक्षा संबंधी चिंताओं के लिए, कृपया हमारी [सुरक्षा नीति](../../../SECURITY.md) की समीक्षा करें।

## लाइसेंस

यह प्रोजेक्ट MIT लाइसेंस के अंतर्गत लाइसेंस प्राप्त है - विवरण के लिए [LICENSE](../../../LICENSE) फ़ाइल देखें।
