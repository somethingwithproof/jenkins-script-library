<!-- translations:start -->
**Languages:** [English](../../../README.md) · [Deutsch](../de/README.md) · [Español](../es/README.md) · [Français](../fr/README.md) · [Português (BR)](../pt-BR/README.md) · [Русский](../ru/README.md) · [日本語](../ja/README.md) · [한국어](../ko/README.md) · [简体中文](../zh-CN/README.md) · **العربية** · [हिन्दी](../hi/README.md)

<details>
<summary>All 48 languages (Tier 1, Africa, Asia, Balkans)</summary>

- **Tier 1:** [English](../../../README.md) · [Deutsch](../de/README.md) · [Español](../es/README.md) · [Français](../fr/README.md) · [Italiano](../it/README.md) · [Português (BR)](../pt-BR/README.md) · [Nederlands](../nl/README.md) · [Русский](../ru/README.md) · [Українська](../uk/README.md) · [日本語](../ja/README.md) · [한국어](../ko/README.md) · [简体中文](../zh-CN/README.md) · [繁體中文](../zh-TW/README.md) · **العربية** · [हिन्दी](../hi/README.md) · [Polski](../pl/README.md) · [Türkçe](../tr/README.md) · [Svenska](../sv/README.md) · [Tiếng Việt](../vi/README.md) · [Bahasa Indonesia](../id/README.md)
- **Africa:** [Afrikaans](../af-ZA/README.md) · [አማርኛ](../am-ET/README.md) · [العربية (مصر)](../ar-EG/README.md) · [العربية (المغرب)](../ar-MA/README.md) · [Français (Maroc)](../fr-MA/README.md) · [Français (Sénégal)](../fr-SN/README.md) · [Hausa](../ha-NG/README.md) · [Igbo](../ig-NG/README.md) · [Malagasy](../mg-MG/README.md) · [Kinyarwanda](../rw-RW/README.md) · [Soomaali](../so-SO/README.md) · [Kiswahili](../sw-KE/README.md) · [isiXhosa](../xh-ZA/README.md) · [Yorùbá](../yo-NG/README.md) · [isiZulu](../zu-ZA/README.md)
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

**شغّل Jenkins كمنتج حقيقي، لا ككومة من مقتطفات Script Console.** دقّق وحدة التحكم لديك، ووثّق ما بنيته، وانسخ إعداداتها الأساسية احتياطيًا، واستثمر سعة Spot، وكل ذلك مباشرة من ملف `Jenkinsfile`.

تمنح `jenkins-script-library` مديري Jenkins ومهندسي المنصات 18 خطوة Pipeline جاهزة للاستدعاء وأكثر من 25 نصًا برمجيًا لوحدة Script Console، تغطي AWS وAzure وGoogle Cloud وKubernetes وOracle Cloud. لا حاجة إلى ترجمة أي شيء: وجّه إصدار Jenkins LTS حديثًا إلى هذا المستودع وابدأ باستدعاء الخطوات.

## جاهزة لعام 2027

سوف [ينهي Jenkins دعم Java 21 في سبتمبر 2027](https://www.jenkins.io/doc/book/platform-information/support-policy-java/)، و[لن يحصل Helm 3 على أي إصدارات بعد 10 فبراير 2027](https://helm.sh/blog/helm-v3-end-of-life). استبق الموعدين:

- **اكتشف إصدارات Java القديمة قبل أن تعطّل الترقية.** تفحص `auditJavaRuntimes` وحدة التحكم وكل وكيل متصل وفق سياسة الدعم في Jenkins.
- **اعرف بالضبط ما تشغّله وحدة التحكم لديك.** تكتب `controllerSbom` جردًا بصيغة CycloneDX لنواة Jenkins وكل الإضافات، مع التنبيهات الأمنية المنشورة لتلك الإصدارات.
- **أظهر من أين جاءت مخرجات البناء.** تحسب `buildProvenance` قيم التجزئة للمخرجات المؤرشفة على وحدة التحكم وتكتب بيان منشأ بصيغة SLSA v1 غير موقّع، جاهزًا لتوقّعه بنفسك.
- **انتقل إلى Helm 4.** تثبّته `helmDeploy.setup()` على وكيل البناء، ولا يزال بإمكانك تحديد إصدار 3.x أثناء الانتقال.

## البدء السريع

1. من **Manage Jenkins > System > Global Trusted Pipeline Libraries**، أضف مكتبة باسم `jenkins-script-library` بعنوان Git التالي `https://github.com/somethingwithproof/jenkins-script-library.git` والإصدار الافتراضي `main`.
2. شغّل هذا الـ Pipeline. يمنحك تقرير الحالة الأول ولا يغيّر أي إعدادات في وحدة التحكم.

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

تؤرشف عملية البناء الجرد الكامل في الملف `jenkins-controller.cdx.json`.

> [!IMPORTANT]
> استخدم `main` أو SHA لإيداع محدد في الوقت الحالي. لا يحتوي الوسم `v1.0.0` إلا على 7 خطوات من أصل 18 ولا يتضمن أيًا من ميزات 2027.

## ما الذي يمكنك فعله

- **أحكم حماية وحدة التحكم**: عمليات تدقيق أمني، وفحص انحراف الإضافات عن ملف البيان، وفحص الثغرات استنادًا إلى التنبيهات الأمنية الصادرة عن Jenkins نفسه.
- **استعد بثقة**: نسخ احتياطية للإعدادات الأساسية وبيانات الاعتماد والمستخدمين والمهام والعقد والإضافات، واستعادة انتقائية مع معاينة، ونسخ من كل ملف تستبدله الاستعادة.
- **قلّص الإنفاق السحابي**: تقديرات للتكاليف وميزانيات وتوزيع للمصروفات، إضافة إلى `provisionSpot` لطلب سعة قابلة للمقاطعة و`withSpotAgent` لتشغيل عمليات البناء على الوكلاء المتحقق من أنهم قابلون للمقاطعة فقط.
- **سيطر على تكاثر المهام**: أنشئ المهام من القوالب، وانسخها وأرشفها ودقّقها وعطّلها، واكتشف الاعتماديات الدائرية.
- **سرّع خطوط الأنابيب**: أزمنة المراحل، ونقاط الاختناق، والاتجاهات والحالات الشاذة، ومخرجات Prometheus للأزمنة التي تسجّلها.
- **انشر باستخدام Helm**: افحص المخططات وانشرها بوسائط متحقق من صحتها ومهيأة بأمان لسطر الأوامر.
- **أعد الوكلاء إلى العمل**: فحوصات سلامة من جولة واحدة يمكنها إعادة توصيل الوكلاء غير المتصلين، دون أي خيوط تعمل في الخلفية.

### القيود المعروفة

- **بيانات الاعتماد**: يمكن لـ `rotateCredentials` تدوير كلمات المرور والنصوص السرية فقط. لا تُشمل إلا بيانات اعتماد النظام الموجودة في النطاق العام (global domain)، ولا تُدرج بيانات اعتماد المجلدات ولا النطاقات الأخرى. لا يمكن لعمليات البناء سوى سرد بيانات الاعتماد ما لم يسمح المسؤول بأكثر من ذلك.
- **التكاليف**: الأرقام تقديرات تقريبية مبنية على أسعار مدمجة لخدمات AWS وAzure وGoogle Cloud وKubernetes. أداة التحسين تخطط للتغييرات لكنها لا تطبقها.
- **النسخ الاحتياطية**: لا تشمل سجل عمليات البناء ولا الإعدادات العامة لمعظم الإضافات. يمكن للنسخة الاحتياطية الافتراضية فك تشفير بيانات اعتمادك، لذا احمِها كما تحمي كلمة المرور. تكتب الاستعادة فورًا ما لم تطلب معاينة. لا يمكن لعمليات البناء إجراء النسخ الاحتياطي أو الاستعادة ما لم يسمح المسؤول بذلك.
- **Helm**: مرّر القيم الحساسة في ملف قيم. تظهر قيم `setValues` في سجل البناء بوصفها جزءًا من الأمر. يطبع التشغيل التجريبي (dry run) كائنات Secret المعرّفة كـ Helm hooks كاملةً في سجل البناء.

## مُختبرة على Jenkins حقيقي

يشغّل Jenkins المكتبات المشتركة بإصدار Groovy 2.4 الخاص به، لذا فإن الشيفرة التي تُترجم بنجاح في عملية البناء قد تفشل مع ذلك على وحدة التحكم. ولهذا يُختبر كل طلب سحب إلى `main` على وحدة تحكم Jenkins حية تعمل بـ Java 25، مع اختبارات وحدة على Java 21 و25.

## التوثيق

التوثيق المفصّل متاح باللغة الإنجليزية.

- [جميع خطوات Pipeline](../../../README.md#shared-library-pipeline-steps-vars)
- [نصوص Script Console البرمجية](../../../docs/scripts.md)
- [دليل سلسلة التوريد](../../../docs/supply-chain.md)
- [البناء والاختبار](../../../docs/testing.md)
- [دليل الترقية](../../../docs/upgrading.md)
- [سجل التغييرات](../../../CHANGELOG.md)

## المساهمة

المساهمات مرحّب بها! يُرجى اتباع [إرشادات المساهمة](../../../CONTRIBUTING.md).

## الأمان

للمسائل المتعلقة بالأمان، يُرجى مراجعة [سياسة الأمان](../../../SECURITY.md).

## الترخيص

هذا المشروع مرخّص بموجب رخصة MIT — راجع ملف [LICENSE](../../../LICENSE) للتفاصيل.
