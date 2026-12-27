<!-- translations:start -->
**Languages:** [English](../../../README.md) · **العربية (المغرب)** · [Deutsch](../de/README.md) · [Español](../es/README.md) · [Français](../fr/README.md) · [Português (BR)](../pt-BR/README.md) · [Русский](../ru/README.md) · [日本語](../ja/README.md) · [한국어](../ko/README.md) · [简体中文](../zh-CN/README.md) · [العربية](../ar/README.md) · [हिन्दी](../hi/README.md)

<details>
<summary>All 48 languages (Tier 1, Africa, Asia, Balkans)</summary>

- **Tier 1:** [English](../../../README.md) · [Deutsch](../de/README.md) · [Español](../es/README.md) · [Français](../fr/README.md) · [Italiano](../it/README.md) · [Português (BR)](../pt-BR/README.md) · [Nederlands](../nl/README.md) · [Русский](../ru/README.md) · [Українська](../uk/README.md) · [日本語](../ja/README.md) · [한국어](../ko/README.md) · [简体中文](../zh-CN/README.md) · [繁體中文](../zh-TW/README.md) · [العربية](../ar/README.md) · [हिन्दी](../hi/README.md) · [Polski](../pl/README.md) · [Türkçe](../tr/README.md) · [Svenska](../sv/README.md) · [Tiếng Việt](../vi/README.md) · [Bahasa Indonesia](../id/README.md)
- **Africa:** [Afrikaans](../af-ZA/README.md) · [አማርኛ](../am-ET/README.md) · [العربية (مصر)](../ar-EG/README.md) · **العربية (المغرب)** · [Français (Maroc)](../fr-MA/README.md) · [Français (Sénégal)](../fr-SN/README.md) · [Hausa](../ha-NG/README.md) · [Igbo](../ig-NG/README.md) · [Malagasy](../mg-MG/README.md) · [Kinyarwanda](../rw-RW/README.md) · [Soomaali](../so-SO/README.md) · [Kiswahili](../sw-KE/README.md) · [isiXhosa](../xh-ZA/README.md) · [Yorùbá](../yo-NG/README.md) · [isiZulu](../zu-ZA/README.md)
- **Asia:** [বাংলা](../bn/README.md) · [فارسی](../fa/README.md) · [עברית](../he/README.md) · [मराठी](../mr/README.md) · [தமிழ்](../ta/README.md) · [తెలుగు](../te/README.md) · [ไทย](../th/README.md) · [اردو](../ur/README.md) · [Bahasa Melayu](../ms/README.md) · [Filipino](../fil/README.md)
- **Balkans:** [Bosanski](../bs/README.md) · [Hrvatski](../hr/README.md) · [Српски](../sr/README.md)

</details>
<!-- translations:end -->

النسخة الإنجليزية من [README](../../../README.md) هي النسخة المعتمدة.

# Jenkins Script Library

[![CI](https://github.com/somethingwithproof/jenkins-script-library/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/somethingwithproof/jenkins-script-library/actions/workflows/ci.yml)
[![Quality Gate](https://sonarcloud.io/api/project_badges/measure?project=somethingwithproof_jenkins-script-library&metric=alert_status)](https://sonarcloud.io/summary/new_code?id=somethingwithproof_jenkins-script-library)
[![Release](https://img.shields.io/github/v/release/somethingwithproof/jenkins-script-library)](https://github.com/somethingwithproof/jenkins-script-library/releases)
[![License](https://img.shields.io/badge/license-MIT-blue)](../../../LICENSE)
[![OpenSSF Scorecard](https://api.scorecard.dev/projects/github.com/somethingwithproof/jenkins-script-library/badge)](https://scorecard.dev/viewer/?uri=github.com/somethingwithproof/jenkins-script-library)

**خدّم Jenkins بحال شي منتوج، ماشي كومة ديال السكريبتات فـ Script Console.** دقّق الـ controller ديالك، وسجّل داكشي اللي بنيتي، ودير نسخة احتياطية من الإعدادات الأساسية، واستافد من سعة Spot، وكلشي مباشرة من `Jenkinsfile`.

`jenkins-script-library` كتعطي لمسؤولي Jenkins ومهندسي المنصات 18 خطوة Pipeline واجدة للاستعمال وكثر من 25 سكريبت ديال Script Console، كتغطي AWS وAzure وGoogle Cloud وKubernetes وOracle Cloud. ما كاين والو اللي خاصو compile: وجّه Jenkins LTS جديد لهاد الـ repository وبدا عيّط على الخطوات.

## واجدة لـ 2027

Jenkins [غادي يحبس دعم Java 21 فشتنبر 2027](https://www.jenkins.io/doc/book/platform-information/support-policy-java/)، و[Helm 3 ما غادي يخرج ليه حتى إصدار من بعد 10 فبراير 2027](https://helm.sh/blog/helm-v3-end-of-life). سبقهم بجوج:

- **لقا Java القديمة قبل ما تخسر ليك شي ترقية.** `auditJavaRuntimes` كتشوف الـ controller وكل agent متصل واش موافقين لسياسة الدعم ديال Jenkins.
- **عرف بالضبط شنو مخدّم الـ controller ديالك.** `controllerSbom` كتكتب جرد بصيغة CycloneDX لـ Jenkins core وكاع الـ plugins، ومعاه التنبيهات الأمنية المنشورة لداك الإصدارات.
- **بيّن منين جاو الـ artifacts ديالك.** `buildProvenance` كتحسب الـ hash ديال الـ artifacts المؤرشفين على الـ controller وكتكتب SLSA v1 provenance بلا توقيع، واجد باش توقّعو.
- **دوز لـ Helm 4.** `helmDeploy.setup()` كتأنسطاليه على الـ build agent، وباقي تقدر تحدد إصدار 3.x وانت كدير الترحيل.

## البداية السريعة

1. من **Manage Jenkins > System > Global Trusted Pipeline Libraries**، زيد مكتبة سميتها `jenkins-script-library` بعنوان Git هذا `https://github.com/somethingwithproof/jenkins-script-library.git` والإصدار الافتراضي `main`.
2. خدّم هاد الـ Pipeline. غادي يعطيك أول تقرير على الحالة وما غادي يبدّل حتى إعداد فالـ controller.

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

الـ build كيأرشف الجرد الكامل فملف `jenkins-controller.cdx.json`.

> [!IMPORTANT]
> استعمل `main` ولا commit SHA دابا. الـ tag `v1.0.0` فيه غير 7 من 18 خطوة وما فيه حتى ميزة من ميزات 2027.

## شنو تقدر دير

- **سدّ مزيان على الـ controller**: تدقيقات أمنية، ومراقبة أي اختلاف فالـ plugins على ملف الـ manifest، وفحص الثغرات على حساب التنبيهات الأمنية ديال Jenkins براسو.
- **استرجع وانت متهني**: نسخ احتياطية للإعدادات الأساسية والـ credentials والمستعملين والـ jobs والـ nodes والـ plugins، واسترجاع انتقائي مع معاينة، ونسخ من كل ملف كيعوضو الاسترجاع.
- **نقّص مصاريف السحابة**: تقديرات ديال التكلفة وميزانيات وتوزيع المصاريف، وزيد عليها `provisionSpot` باش تطلب سعة اللي تقدر تتقطع و`withSpotAgent` باش تخدّم الـ builds غير على agents اللي تأكدنا أنهم يقدرو يتقطعو.
- **تحكم فالفوضى ديال الـ jobs**: صاوب jobs من قوالب، وانسخهم وأرشفهم ودقّقهم وعطّلهم، ولقا التبعيات الدائرية.
- **سرّع الـ pipelines**: توقيت المراحل، ونقط الاختناق، والاتجاهات والحوايج الشاذة، ومخرجات Prometheus للتوقيتات اللي كتسجّل.
- **نشر بـ Helm**: دير lint للـ charts ونشرهم بـ arguments متحقق منهم ومدار ليهم shell escaping.
- **رجّع الـ agents للخدمة**: فحوصات صحة كدوز مرة وحدة وتقدر تعاود توصل الـ agents اللي مفصولين، بلا حتى thread خدام فالخلفية.

### الحدود المعروفة

- **الـ credentials**: `rotateCredentials` يقدر يدوّر غير كلمات السر والنصوص السرية. كيتشملو غير الـ credentials ديال النظام اللي فالنطاق العام (global domain)، أما الـ credentials ديال المجلدات والنطاقات الأخرى ما داخلينش. الـ builds يقدرو غير يعرضو الـ credentials، إلا إذا المسؤول سمح بكثر من هادشي.
- **التكاليف**: الأرقام غير تقديرات تقريبية من أثمنة مدمجة لـ AWS وAzure وGoogle Cloud وKubernetes. الـ optimizer كيخطط للتغييرات ولكن ما كيطبقهاش.
- **النسخ الاحتياطية**: ما فيهاش تاريخ الـ builds ولا الإعدادات العامة ديال أغلب الـ plugins. النسخة الاحتياطية الافتراضية تقدر تفك تشفير الـ credentials ديالك، داكشي علاش حميها بحال كلمة السر. الاسترجاع كيكتب فالبلاصة إلا إذا طلبتي معاينة. الـ builds ما يقدروش يديرو النسخ الاحتياطي ولا الاسترجاع، إلا إذا المسؤول سمح بهادشي.
- **Helm**: دوّز القيم الحساسة فملف values. القيم ديال `setValues` كتبان فالـ build log حيت هي جزء من الأمر. الـ dry run كيطبع الـ Secrets المعرّفة كـ Helm hooks كاملة فالـ build log.

## مجرّبة على Jenkins حقيقي

Jenkins كيخدّم الـ shared libraries بـ Groovy 2.4 ديالو هو، يعني الكود اللي كيدوز الـ compile فالـ build يقدر يفشل فالـ controller. داكشي علاش كل pull request لـ `main` كيتجرب على Jenkins controller خدام بصح على Java 25، مع unit tests على Java 21 و25.

## التوثيق

التوثيق المفصّل بالإنجليزية.

- [كاع خطوات Pipeline](../../../README.md#shared-library-pipeline-steps-vars)
- [سكريبتات Script Console](../../../docs/scripts.md)
- [دليل سلسلة التوريد](../../../docs/supply-chain.md)
- [البناء والاختبار](../../../docs/testing.md)
- [دليل الترقية](../../../docs/upgrading.md)
- [سجل التغييرات](../../../CHANGELOG.md)

## المساهمة

المساهمات مرحب بيها! عافاك تبع [إرشادات المساهمة](../../../CONTRIBUTING.md) ديالنا.

## الأمان

لأي مسائل متعلقة بالأمان، راجع [سياسة الأمان](../../../SECURITY.md) ديالنا.

## الرخصة

هاد المشروع مرخص تحت رخصة MIT - شوف ملف [LICENSE](../../../LICENSE) للتفاصيل.
