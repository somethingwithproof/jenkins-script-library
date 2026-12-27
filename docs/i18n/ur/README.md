<!-- translations:start -->
**Languages:** [English](../../../README.md) · **اردو** · [Deutsch](../de/README.md) · [Español](../es/README.md) · [Français](../fr/README.md) · [Português (BR)](../pt-BR/README.md) · [Русский](../ru/README.md) · [日本語](../ja/README.md) · [한국어](../ko/README.md) · [简体中文](../zh-CN/README.md) · [العربية](../ar/README.md) · [हिन्दी](../hi/README.md)

<details>
<summary>All 48 languages (Tier 1, Africa, Asia, Balkans)</summary>

- **Tier 1:** [English](../../../README.md) · [Deutsch](../de/README.md) · [Español](../es/README.md) · [Français](../fr/README.md) · [Italiano](../it/README.md) · [Português (BR)](../pt-BR/README.md) · [Nederlands](../nl/README.md) · [Русский](../ru/README.md) · [Українська](../uk/README.md) · [日本語](../ja/README.md) · [한국어](../ko/README.md) · [简体中文](../zh-CN/README.md) · [繁體中文](../zh-TW/README.md) · [العربية](../ar/README.md) · [हिन्दी](../hi/README.md) · [Polski](../pl/README.md) · [Türkçe](../tr/README.md) · [Svenska](../sv/README.md) · [Tiếng Việt](../vi/README.md) · [Bahasa Indonesia](../id/README.md)
- **Africa:** [Afrikaans](../af-ZA/README.md) · [አማርኛ](../am-ET/README.md) · [العربية (مصر)](../ar-EG/README.md) · [العربية (المغرب)](../ar-MA/README.md) · [Français (Maroc)](../fr-MA/README.md) · [Français (Sénégal)](../fr-SN/README.md) · [Hausa](../ha-NG/README.md) · [Igbo](../ig-NG/README.md) · [Malagasy](../mg-MG/README.md) · [Kinyarwanda](../rw-RW/README.md) · [Soomaali](../so-SO/README.md) · [Kiswahili](../sw-KE/README.md) · [isiXhosa](../xh-ZA/README.md) · [Yorùbá](../yo-NG/README.md) · [isiZulu](../zu-ZA/README.md)
- **Asia:** [বাংলা](../bn/README.md) · [فارسی](../fa/README.md) · [עברית](../he/README.md) · [मराठी](../mr/README.md) · [தமிழ்](../ta/README.md) · [తెలుగు](../te/README.md) · [ไทย](../th/README.md) · **اردو** · [Bahasa Melayu](../ms/README.md) · [Filipino](../fil/README.md)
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

**Jenkins کو ایک پروڈکٹ کی طرح چلائیں، Script Console کے بکھرے ہوئے ٹکڑوں کے ڈھیر کی طرح نہیں۔** اپنے کنٹرولر کا آڈٹ کریں، جو کچھ آپ نے بنایا اسے ریکارڈ کریں، اس کی بنیادی کنفیگریشن کا بیک اپ لیں، اور Spot گنجائش کو کام پر لگائیں، سب کچھ براہِ راست ایک `Jenkinsfile` سے۔

`jenkins-script-library` Jenkins ایڈمنسٹریٹرز اور پلیٹ فارم انجینئرز کو 18 تیار Pipeline اسٹیپس اور 25 سے زیادہ کنسول اسکرپٹس دیتی ہے، جو AWS، Azure، Google Cloud، Kubernetes اور Oracle Cloud کا احاطہ کرتی ہیں۔ کچھ بھی کمپائل کرنے کی ضرورت نہیں: کسی موجودہ Jenkins LTS کو اس ریپوزٹری کی طرف پوائنٹ کریں اور اسٹیپس کال کرنا شروع کر دیں۔

## 2027 کے لیے تیار

Jenkins [ستمبر 2027 میں Java 21 کی سپورٹ ختم کر رہا ہے](https://www.jenkins.io/doc/book/platform-information/support-policy-java/)، اور [10 فروری 2027 کے بعد Helm 3 کی کوئی ریلیز نہیں آئے گی](https://helm.sh/blog/helm-v3-end-of-life)۔ دونوں سے پہلے ہی آگے نکل جائیں:

- **پرانا Java ڈھونڈ لیں، اس سے پہلے کہ وہ کسی اپ گریڈ کو خراب کرے۔** `auditJavaRuntimes` کنٹرولر اور ہر منسلک ایجنٹ کو Jenkins کی سپورٹ پالیسی کے مطابق جانچتا ہے۔
- **بالکل ٹھیک جانیں کہ آپ کا کنٹرولر کیا چلا رہا ہے۔** `controllerSbom` Jenkins core اور ہر پلگ اِن کی CycloneDX انوینٹری لکھتا ہے، ساتھ ہی ان ورژنز کے لیے شائع شدہ سیکیورٹی ایڈوائزریز بھی۔
- **دکھائیں کہ آپ کے آرٹیفیکٹس کہاں سے آئے۔** `buildProvenance` کنٹرولر پر آرکائیو شدہ آرٹیفیکٹس کا hash بناتا ہے اور بغیر دستخط والی SLSA v1 provenance لکھتا ہے، جو آپ کے دستخط کے لیے تیار ہوتی ہے۔
- **Helm 4 پر منتقل ہوں۔** `helmDeploy.setup()` اسے بلڈ ایجنٹ پر انسٹال کرتا ہے، اور مائیگریشن کے دوران آپ اب بھی کوئی 3.x ورژن بتا سکتے ہیں۔

## فوری آغاز

1. **Manage Jenkins > System > Global Trusted Pipeline Libraries** میں `jenkins-script-library` نام کی ایک لائبریری شامل کریں، جس کا Git URL `https://github.com/somethingwithproof/jenkins-script-library.git` اور ڈیفالٹ ورژن `main` ہو۔
2. یہ Pipeline چلائیں۔ یہ آپ کو پہلی ہیلتھ رپورٹ دیتی ہے اور کنٹرولر کی کوئی سیٹنگ تبدیل نہیں کرتی۔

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

بلڈ مکمل انوینٹری کو `jenkins-controller.cdx.json` کے نام سے آرکائیو کرتا ہے۔

> [!IMPORTANT]
> فی الحال `main` یا کوئی commit SHA استعمال کریں۔ `v1.0.0` ٹیگ میں 18 میں سے صرف 7 اسٹیپس ہیں اور 2027 کا کوئی فیچر نہیں ہے۔

## آپ کیا کر سکتے ہیں

- **کنٹرولر کو محفوظ بنائیں**: سیکیورٹی آڈٹ، مینی فیسٹ کے مقابلے میں پلگ اِنز کے فرق کی جانچ، اور Jenkins کی اپنی ایڈوائزریز پر مبنی کمزوریوں کے اسکین۔
- **اعتماد کے ساتھ بحالی**: بنیادی سیٹنگز، کریڈینشلز، صارفین، جابز، نوڈز اور پلگ اِنز کے بیک اپ، پیش منظر کے ساتھ منتخب بحالی، اور ہر اس فائل کی کاپی جسے بحالی تبدیل کرتی ہے۔
- **کلاؤڈ کا خرچ گھٹائیں**: لاگت کے تخمینے، بجٹ اور الوکیشن، اس کے علاوہ قابلِ تعطل گنجائش طلب کرنے کے لیے `provisionSpot` اور صرف تصدیق شدہ قابلِ تعطل ایجنٹس پر بلڈز چلانے کے لیے `withSpotAgent`۔
- **جابز کے پھیلاؤ پر قابو پائیں**: ٹیمپلیٹس سے جابز بنائیں، انہیں کاپی، آرکائیو، آڈٹ اور غیر فعال کریں، اور دائروی انحصار تلاش کریں۔
- **پائپ لائنز کی رفتار بڑھائیں**: مراحل کے اوقات، رکاوٹیں، رجحانات اور بے قاعدگیاں، اور آپ کے ریکارڈ کردہ اوقات کے لیے Prometheus آؤٹ پٹ۔
- **Helm کے ساتھ ڈیلیور کریں**: توثیق شدہ اور شیل کے لیے escape کیے گئے آرگومنٹس کے ساتھ چارٹس کو lint اور ڈیپلائے کریں۔
- **ایجنٹس کو واپس لائیں**: ایک ہی پاس والے ہیلتھ چیکس جو آف لائن ایجنٹس کو دوبارہ جوڑ سکتے ہیں، بغیر کسی بیک گراؤنڈ تھریڈ کے۔

### معلوم حدود

- **کریڈینشلز**: `rotateCredentials` صرف پاس ورڈز اور خفیہ متن کو روٹیٹ کر سکتا ہے۔ صرف گلوبل ڈومین کے سسٹم کریڈینشلز اس کے دائرے میں آتے ہیں؛ فولڈر کے کریڈینشلز اور دوسرے ڈومین شامل نہیں ہوتے۔ جب تک کوئی ایڈمنسٹریٹر مزید اجازت نہ دے، بلڈز صرف کریڈینشلز کی فہرست دیکھ سکتی ہیں۔
- **لاگت**: اعداد AWS، Azure، Google Cloud اور Kubernetes کی پہلے سے شامل قیمتوں پر مبنی موٹے تخمینے ہیں۔ آپٹیمائزر تبدیلیوں کی منصوبہ بندی کرتا ہے لیکن انہیں لاگو نہیں کرتا۔
- **بیک اپ**: بلڈ ہسٹری اور زیادہ تر پلگ اِنز کی گلوبل سیٹنگز شامل نہیں ہوتیں۔ ڈیفالٹ بیک اپ سے آپ کے کریڈینشلز ڈیکرپٹ کیے جا سکتے ہیں، اس لیے اسے پاس ورڈ کی طرح محفوظ رکھیں۔ اگر آپ پیش منظر نہ مانگیں تو بحالی فوراً لکھ دیتی ہے۔ جب تک کوئی ایڈمنسٹریٹر اجازت نہ دے، بلڈز بیک اپ یا بحالی نہیں کر سکتیں۔
- **Helm**: حساس ویلیوز کو values فائل میں دیں۔ `setValues` کمانڈ کے حصے کے طور پر بلڈ لاگ میں نظر آتی ہیں۔ ڈرائی رن Helm ہکس کے طور پر متعین Secrets کو بلڈ لاگ میں مکمل پرنٹ کرتا ہے۔

## اصلی Jenkins پر آزمودہ

Jenkins شیئرڈ لائبریریز کو اپنے Groovy 2.4 کے ساتھ چلاتا ہے، اس لیے جو کوڈ بلڈ میں کمپائل ہو جاتا ہے وہ کنٹرولر پر پھر بھی ناکام ہو سکتا ہے۔ اسی لیے `main` کی ہر pull request، Java 25 پر چلنے والے ایک لائیو Jenkins کنٹرولر کے خلاف چلتی ہے، اور یونٹ ٹیسٹس Java 21 اور 25 پر ہوتے ہیں۔

## دستاویزات

تفصیلی دستاویزات انگریزی میں ہیں۔

- [تمام Pipeline اسٹیپس](../../../README.md#shared-library-pipeline-steps-vars)
- [کنسول اسکرپٹس](../../../docs/scripts.md)
- [سپلائی چین گائیڈ](../../../docs/supply-chain.md)
- [بلڈ اور ٹیسٹ](../../../docs/testing.md)
- [اپ گریڈ گائیڈ](../../../docs/upgrading.md)
- [تبدیلیوں کا ریکارڈ](../../../CHANGELOG.md)

## تعاون

تعاون کا خیرمقدم ہے! براہِ کرم ہماری [تعاون کی رہنمائی](../../../CONTRIBUTING.md) پر عمل کریں۔

## سیکیورٹی

سیکیورٹی خدشات کے لیے، براہِ کرم ہماری [سیکیورٹی پالیسی](../../../SECURITY.md) کا جائزہ لیں۔

## لائسنس

یہ پروجیکٹ MIT لائسنس کے تحت لائسنس یافتہ ہے - تفصیلات کے لیے [LICENSE](../../../LICENSE) فائل دیکھیں۔
