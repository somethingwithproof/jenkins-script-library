<!-- translations:start -->
**Languages:** [English](../../../README.md) · **العربية (مصر)** · [Deutsch](../de/README.md) · [Español](../es/README.md) · [Français](../fr/README.md) · [Português (BR)](../pt-BR/README.md) · [Русский](../ru/README.md) · [日本語](../ja/README.md) · [한국어](../ko/README.md) · [简体中文](../zh-CN/README.md) · [العربية](../ar/README.md) · [हिन्दी](../hi/README.md)

<details>
<summary>All 48 languages (Tier 1, Africa, Asia, Balkans)</summary>

- **Tier 1:** [English](../../../README.md) · [Deutsch](../de/README.md) · [Español](../es/README.md) · [Français](../fr/README.md) · [Italiano](../it/README.md) · [Português (BR)](../pt-BR/README.md) · [Nederlands](../nl/README.md) · [Русский](../ru/README.md) · [Українська](../uk/README.md) · [日本語](../ja/README.md) · [한국어](../ko/README.md) · [简体中文](../zh-CN/README.md) · [繁體中文](../zh-TW/README.md) · [العربية](../ar/README.md) · [हिन्दी](../hi/README.md) · [Polski](../pl/README.md) · [Türkçe](../tr/README.md) · [Svenska](../sv/README.md) · [Tiếng Việt](../vi/README.md) · [Bahasa Indonesia](../id/README.md)
- **Africa:** [Afrikaans](../af-ZA/README.md) · [አማርኛ](../am-ET/README.md) · **العربية (مصر)** · [العربية (المغرب)](../ar-MA/README.md) · [Français (Maroc)](../fr-MA/README.md) · [Français (Sénégal)](../fr-SN/README.md) · [Hausa](../ha-NG/README.md) · [Igbo](../ig-NG/README.md) · [Malagasy](../mg-MG/README.md) · [Kinyarwanda](../rw-RW/README.md) · [Soomaali](../so-SO/README.md) · [Kiswahili](../sw-KE/README.md) · [isiXhosa](../xh-ZA/README.md) · [Yorùbá](../yo-NG/README.md) · [isiZulu](../zu-ZA/README.md)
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

**شغّل Jenkins كإنه منتج، مش كوم سكربتات مرمية في Script Console.** راجع الـ controller بتاعك، وسجّل اللي بنيته، وخد نسخة احتياطية من إعداداته الأساسية، واستغل سعة الـ Spot، وكل ده على طول من `Jenkinsfile`.

`jenkins-script-library` بتدي لمديري Jenkins ومهندسي المنصات 18 خطوة Pipeline جاهزة للاستدعاء وأكتر من 25 سكربت لـ Script Console، بتغطي AWS وAzure وGoogle Cloud وKubernetes وOracle Cloud. مفيش أي حاجة محتاجة compile: وجّه Jenkins LTS حديث على الـ repository ده وابدأ استدعي الخطوات.

## جاهزة لـ 2027

Jenkins [هيوقف دعم Java 21 في سبتمبر 2027](https://www.jenkins.io/doc/book/platform-information/support-policy-java/)، و[Helm 3 مش هينزل له أي إصدارات بعد 10 فبراير 2027](https://helm.sh/blog/helm-v3-end-of-life). اسبق الاتنين:

- **اعرف مكان Java القديمة قبل ما تكسرلك ترقية.** `auditJavaRuntimes` بتفحص الـ controller وكل agent متصل على حسب سياسة الدعم بتاعة Jenkins.
- **اعرف بالظبط الـ controller بتاعك مشغّل إيه.** `controllerSbom` بتكتب جرد بصيغة CycloneDX لـ Jenkins core وكل الـ plugins، ومعاه التنبيهات الأمنية المنشورة للإصدارات دي.
- **وضّح الـ artifacts بتاعتك جت منين.** `buildProvenance` بتعمل hash للـ artifacts المؤرشفة على الـ controller وبتكتب SLSA v1 provenance من غير توقيع، جاهز إنك توقّعه.
- **انقل على Helm 4.** `helmDeploy.setup()` بتسطّبه على الـ build agent، ولسه تقدر تحدد إصدار 3.x وإنت بتنقل.

## البدء السريع

1. من **Manage Jenkins > System > Global Trusted Pipeline Libraries**، ضيف مكتبة اسمها `jenkins-script-library` بعنوان Git ده `https://github.com/somethingwithproof/jenkins-script-library.git` والإصدار الافتراضي `main`.
2. شغّل الـ Pipeline ده. هيديك أول تقرير عن حالة النظام ومش هيغيّر أي إعدادات في الـ controller.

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

الـ build بيأرشف الجرد الكامل في ملف `jenkins-controller.cdx.json`.

> [!IMPORTANT]
> استخدم `main` أو commit SHA في الوقت الحالي. الـ tag `v1.0.0` فيه 7 بس من الـ 18 خطوة ومفيهوش أي ميزة من ميزات 2027.

## تقدر تعمل إيه

- **أمّن الـ controller كويس**: مراجعات أمنية، وفحص أي اختلاف في الـ plugins عن ملف الـ manifest، وفحص ثغرات مبني على التنبيهات الأمنية بتاعة Jenkins نفسه.
- **استرجع وإنت مطمّن**: نسخ احتياطية للإعدادات الأساسية والـ credentials والمستخدمين والـ jobs والـ nodes والـ plugins، واسترجاع انتقائي مع معاينة، ونسخ من كل ملف الاسترجاع بيستبدله.
- **قلّل مصاريف السحابة**: تقديرات للتكلفة وميزانيات وتوزيع للمصاريف، ده غير `provisionSpot` علشان تطلب سعة ممكن تتقطع، و`withSpotAgent` علشان تشغّل الـ builds بس على agents متأكدين إنها ممكن تتقطع.
- **اتحكم في زحمة الـ jobs**: اعمل jobs من قوالب، وانسخها وأرشفها وراجعها وعطّلها، واكتشف الاعتماديات الدائرية.
- **سرّع الـ pipelines**: أوقات المراحل، ونقط الاختناق، والاتجاهات والحاجات الشاذة، ومخرجات Prometheus للأوقات اللي بتسجّلها.
- **انشر بـ Helm**: اعمل lint للـ charts وانشرها بـ arguments متحقق منها ومعمول لها shell escaping.
- **رجّع الـ agents للشغل**: فحوصات صحة بتلف مرة واحدة وتقدر تعيد توصيل الـ agents المفصولة، من غير أي threads شغالة في الخلفية.

### القيود المعروفة

- **الـ credentials**: `rotateCredentials` يقدر يدوّر كلمات السر والنصوص السرية بس. بتتغطى بس الـ credentials بتاعة النظام اللي في النطاق العام (global domain)، أما الـ credentials بتاعة المجلدات والنطاقات التانية فمش داخلة. الـ builds تقدر بس تعرض الـ credentials، إلا لو المسؤول سمح بأكتر من كده.
- **التكاليف**: الأرقام تقديرات تقريبية من أسعار مدمجة لـ AWS وAzure وGoogle Cloud وKubernetes. الـ optimizer بيخطط للتغييرات بس مش بيطبّقها.
- **النسخ الاحتياطية**: مش بتشمل تاريخ الـ builds ولا الإعدادات العامة لمعظم الـ plugins. النسخة الاحتياطية الافتراضية ممكن تفك تشفير الـ credentials بتاعتك، فاحميها زي كلمة السر. الاسترجاع بيكتب على طول إلا لو طلبت معاينة. الـ builds متقدرش تعمل نسخ احتياطي ولا استرجاع إلا لو المسؤول سمح بده.
- **Helm**: ابعت القيم الحساسة في ملف values. قيم `setValues` بتظهر في الـ build log كجزء من الأمر. الـ dry run بيطبع الـ Secrets المتعرّفة كـ Helm hooks كاملة في الـ build log.

## متجربة على Jenkins حقيقي

Jenkins بيشغّل الـ shared libraries بنسخة Groovy 2.4 بتاعته هو، فممكن كود يعمل compile في الـ build ويفشل برضه على الـ controller. علشان كده كل pull request على `main` بيتجرب على Jenkins controller شغال فعلًا على Java 25، مع unit tests على Java 21 و25.

## التوثيق

التوثيق المفصّل بالإنجليزي.

- [كل خطوات الـ Pipeline](../../../README.md#shared-library-pipeline-steps-vars)
- [سكربتات Script Console](../../../docs/scripts.md)
- [دليل سلسلة التوريد](../../../docs/supply-chain.md)
- [البناء والاختبار](../../../docs/testing.md)
- [دليل الترقية](../../../docs/upgrading.md)
- [سجل التغييرات](../../../CHANGELOG.md)

## المساهمة

المساهمات مرحب بيها! يرجى اتباع [إرشادات المساهمة](../../../CONTRIBUTING.md).

## الأمان

لو عندك أي مخاوف أمنية، يرجى مراجعة [سياسة الأمان](../../../SECURITY.md).

## الرخصة

المشروع ده مرخّص برخصة MIT — راجع ملف [LICENSE](../../../LICENSE) للتفاصيل.
