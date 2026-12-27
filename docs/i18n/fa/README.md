<!-- translations:start -->
**Languages:** [English](../../../README.md) · **فارسی** · [Deutsch](../de/README.md) · [Español](../es/README.md) · [Français](../fr/README.md) · [Português (BR)](../pt-BR/README.md) · [Русский](../ru/README.md) · [日本語](../ja/README.md) · [한국어](../ko/README.md) · [简体中文](../zh-CN/README.md) · [العربية](../ar/README.md) · [हिन्दी](../hi/README.md)

<details>
<summary>All 48 languages (Tier 1, Africa, Asia, Balkans)</summary>

- **Tier 1:** [English](../../../README.md) · [Deutsch](../de/README.md) · [Español](../es/README.md) · [Français](../fr/README.md) · [Italiano](../it/README.md) · [Português (BR)](../pt-BR/README.md) · [Nederlands](../nl/README.md) · [Русский](../ru/README.md) · [Українська](../uk/README.md) · [日本語](../ja/README.md) · [한국어](../ko/README.md) · [简体中文](../zh-CN/README.md) · [繁體中文](../zh-TW/README.md) · [العربية](../ar/README.md) · [हिन्दी](../hi/README.md) · [Polski](../pl/README.md) · [Türkçe](../tr/README.md) · [Svenska](../sv/README.md) · [Tiếng Việt](../vi/README.md) · [Bahasa Indonesia](../id/README.md)
- **Africa:** [Afrikaans](../af-ZA/README.md) · [አማርኛ](../am-ET/README.md) · [العربية (مصر)](../ar-EG/README.md) · [العربية (المغرب)](../ar-MA/README.md) · [Français (Maroc)](../fr-MA/README.md) · [Français (Sénégal)](../fr-SN/README.md) · [Hausa](../ha-NG/README.md) · [Igbo](../ig-NG/README.md) · [Malagasy](../mg-MG/README.md) · [Kinyarwanda](../rw-RW/README.md) · [Soomaali](../so-SO/README.md) · [Kiswahili](../sw-KE/README.md) · [isiXhosa](../xh-ZA/README.md) · [Yorùbá](../yo-NG/README.md) · [isiZulu](../zu-ZA/README.md)
- **Asia:** [বাংলা](../bn/README.md) · **فارسی** · [עברית](../he/README.md) · [मराठी](../mr/README.md) · [தமிழ்](../ta/README.md) · [తెలుగు](../te/README.md) · [ไทย](../th/README.md) · [اردو](../ur/README.md) · [Bahasa Melayu](../ms/README.md) · [Filipino](../fil/README.md)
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

**Jenkins را مثل یک محصول اداره کنید، نه انبوهی از تکه‌کدهای Script Console.** کنترلر خود را ممیزی کنید، آنچه ساخته‌اید را ثبت کنید، از پیکربندی اصلی آن پشتیبان بگیرید و ظرفیت Spot را به کار بیندازید، همه مستقیماً از یک `Jenkinsfile`.

`jenkins-script-library` در اختیار مدیران Jenkins و مهندسان پلتفرم 18 گام آمادهٔ Pipeline و بیش از 25 اسکریپت کنسول می‌گذارد که AWS، Azure، Google Cloud، Kubernetes و Oracle Cloud را پوشش می‌دهند. چیزی برای کامپایل وجود ندارد: یک Jenkins LTS به‌روز را به این مخزن وصل کنید و فراخوانی گام‌ها را شروع کنید.

## آماده برای 2027

Jenkins [پشتیبانی از Java 21 را در سپتامبر 2027 پایان می‌دهد](https://www.jenkins.io/doc/book/platform-information/support-policy-java/) و [Helm 3 پس از 10 فوریهٔ 2027 هیچ انتشاری دریافت نمی‌کند](https://helm.sh/blog/helm-v3-end-of-life). از هر دو جلو بیفتید:

- **نسخه‌های قدیمی Java را پیش از آنکه ارتقا را خراب کنند پیدا کنید.** `auditJavaRuntimes` کنترلر و همهٔ عامل‌های متصل را با سیاست پشتیبانی Jenkins تطبیق می‌دهد.
- **دقیقاً بدانید کنترلر شما چه چیزی اجرا می‌کند.** `controllerSbom` فهرستی با قالب CycloneDX از هستهٔ Jenkins و همهٔ افزونه‌ها می‌نویسد، همراه با هشدارهای امنیتی منتشرشده برای آن نسخه‌ها.
- **نشان دهید مصنوعات شما از کجا آمده‌اند.** `buildProvenance` مصنوعات بایگانی‌شده را روی کنترلر هش می‌کند و سند منشأ SLSA v1 بدون امضا می‌نویسد که آمادهٔ امضای شماست.
- **به Helm 4 مهاجرت کنید.** `helmDeploy.setup()` آن را روی عامل ساخت نصب می‌کند و در حین مهاجرت همچنان می‌توانید یک نسخهٔ 3.x را مشخص کنید.

## شروع سریع

1. در **Manage Jenkins > System > Global Trusted Pipeline Libraries** کتابخانه‌ای با نام `jenkins-script-library` با نشانی Git `https://github.com/somethingwithproof/jenkins-script-library.git` و نسخهٔ پیش‌فرض `main` اضافه کنید.
2. این Pipeline را اجرا کنید. اولین گزارش سلامت را به شما می‌دهد و هیچ تنظیمی از کنترلر را تغییر نمی‌دهد.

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

این ساخت فهرست کامل را با نام `jenkins-controller.cdx.json` بایگانی می‌کند.

> [!IMPORTANT]
> فعلاً از `main` یا SHA یک کامیت استفاده کنید. تگ `v1.0.0` فقط 7 گام از 18 گام را دارد و هیچ‌یک از قابلیت‌های 2027 را ندارد.

## چه کارهایی می‌توانید انجام دهید

- **کنترلر را محکم ایمن کنید**: ممیزی‌های امنیتی، بررسی انحراف افزونه‌ها نسبت به فایل مانیفست، و پویش آسیب‌پذیری بر پایهٔ هشدارهای امنیتی خود Jenkins.
- **با خیال راحت بازیابی کنید**: پشتیبان‌گیری از تنظیمات اصلی، اعتبارنامه‌ها، کاربران، کارها، گره‌ها و افزونه‌ها، بازیابی گزینشی همراه با پیش‌نمایش، و نگه داشتن نسخه‌ای از هر فایلی که بازیابی جایگزین می‌کند.
- **هزینهٔ ابری را کم کنید**: برآورد هزینه، بودجه و تخصیص، به‌علاوهٔ `provisionSpot` برای درخواست ظرفیت قطع‌شدنی و `withSpotAgent` برای اجرای ساخت‌ها فقط روی عامل‌هایی که قطع‌شدنی بودنشان تأیید شده است.
- **پراکندگی کارها را مهار کنید**: کارها را از روی قالب‌ها بسازید، آن‌ها را کپی، بایگانی، ممیزی و غیرفعال کنید و وابستگی‌های حلقوی را بیابید.
- **پایپ‌لاین‌ها را سریع‌تر کنید**: زمان‌بندی مراحل، گلوگاه‌ها، روندها و ناهنجاری‌ها، و خروجی Prometheus برای زمان‌هایی که ثبت می‌کنید.
- **با Helm تحویل دهید**: چارت‌ها را با آرگومان‌های اعتبارسنجی‌شده و escape‌شده برای شل، lint و مستقر کنید.
- **عامل‌ها را برگردانید**: بررسی‌های سلامت تک‌مرحله‌ای که می‌توانند عامل‌های آفلاین را دوباره وصل کنند، بدون هیچ رشتهٔ پس‌زمینه.

### محدودیت‌های شناخته‌شده

- **اعتبارنامه‌ها**: `rotateCredentials` فقط می‌تواند گذرواژه‌ها و متن‌های محرمانه را بچرخاند. فقط اعتبارنامه‌های سیستمی در دامنهٔ سراسری (global domain) پوشش داده می‌شوند؛ اعتبارنامه‌های پوشه‌ها و دامنه‌های دیگر کنار گذاشته می‌شوند. ساخت‌ها فقط می‌توانند اعتبارنامه‌ها را فهرست کنند، مگر اینکه مدیر اجازهٔ بیشتری بدهد.
- **هزینه‌ها**: ارقام برآوردهای تقریبی بر پایهٔ قیمت‌های گنجانده‌شده در کتابخانه برای AWS، Azure، Google Cloud و Kubernetes هستند. بهینه‌ساز تغییرات را برنامه‌ریزی می‌کند اما آن‌ها را اعمال نمی‌کند.
- **پشتیبان‌ها**: تاریخچهٔ ساخت‌ها و تنظیمات سراسری بیشتر افزونه‌ها را شامل نمی‌شوند. با پشتیبان پیش‌فرض می‌توان اعتبارنامه‌های شما را رمزگشایی کرد، پس مانند گذرواژه از آن محافظت کنید. بازیابی بلافاصله می‌نویسد، مگر اینکه پیش‌نمایش بخواهید. ساخت‌ها نمی‌توانند پشتیبان‌گیری یا بازیابی کنند، مگر اینکه مدیر اجازه دهد.
- **Helm**: مقادیر حساس را در یک فایل values بدهید. `setValues` به‌عنوان بخشی از فرمان در گزارش ساخت ظاهر می‌شوند. اجرای آزمایشی (dry run)، Secretهایی را که به‌عنوان هوک Helm تعریف شده‌اند به‌طور کامل در گزارش ساخت چاپ می‌کند.

## آزموده‌شده روی Jenkins واقعی

Jenkins کتابخانه‌های مشترک را با Groovy 2.4 خودش اجرا می‌کند، بنابراین کدی که در ساخت کامپایل می‌شود ممکن است باز هم روی کنترلر شکست بخورد. به همین دلیل هر pull request به `main` روی یک کنترلر زندهٔ Jenkins با Java 25 اجرا می‌شود و آزمون‌های واحد روی Java 21 و 25 انجام می‌شوند.

## مستندات

مستندات تفصیلی به زبان انگلیسی است.

- [همهٔ گام‌های Pipeline](../../../README.md#shared-library-pipeline-steps-vars)
- [اسکریپت‌های کنسول](../../../docs/scripts.md)
- [راهنمای زنجیرهٔ تأمین](../../../docs/supply-chain.md)
- [ساخت و آزمون](../../../docs/testing.md)
- [راهنمای ارتقا](../../../docs/upgrading.md)
- [تاریخچهٔ تغییرات](../../../CHANGELOG.md)

## مشارکت

از مشارکت شما استقبال می‌کنیم! لطفاً از [راهنمای مشارکت](../../../CONTRIBUTING.md) ما پیروی کنید.

## امنیت

برای مسائل امنیتی، لطفاً [سیاست امنیتی](../../../SECURITY.md) ما را بررسی کنید.

## مجوز

این پروژه تحت مجوز MIT منتشر شده است - برای جزئیات فایل [LICENSE](../../../LICENSE) را ببینید.
