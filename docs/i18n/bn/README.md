<!-- translations:start -->
**Languages:** [English](../../../README.md) · **বাংলা** · [Deutsch](../de/README.md) · [Español](../es/README.md) · [Français](../fr/README.md) · [Português (BR)](../pt-BR/README.md) · [Русский](../ru/README.md) · [日本語](../ja/README.md) · [한국어](../ko/README.md) · [简体中文](../zh-CN/README.md) · [العربية](../ar/README.md) · [हिन्दी](../hi/README.md)

<details>
<summary>All 48 languages (Tier 1, Africa, Asia, Balkans)</summary>

- **Tier 1:** [English](../../../README.md) · [Deutsch](../de/README.md) · [Español](../es/README.md) · [Français](../fr/README.md) · [Italiano](../it/README.md) · [Português (BR)](../pt-BR/README.md) · [Nederlands](../nl/README.md) · [Русский](../ru/README.md) · [Українська](../uk/README.md) · [日本語](../ja/README.md) · [한국어](../ko/README.md) · [简体中文](../zh-CN/README.md) · [繁體中文](../zh-TW/README.md) · [العربية](../ar/README.md) · [हिन्दी](../hi/README.md) · [Polski](../pl/README.md) · [Türkçe](../tr/README.md) · [Svenska](../sv/README.md) · [Tiếng Việt](../vi/README.md) · [Bahasa Indonesia](../id/README.md)
- **Africa:** [Afrikaans](../af-ZA/README.md) · [አማርኛ](../am-ET/README.md) · [العربية (مصر)](../ar-EG/README.md) · [العربية (المغرب)](../ar-MA/README.md) · [Français (Maroc)](../fr-MA/README.md) · [Français (Sénégal)](../fr-SN/README.md) · [Hausa](../ha-NG/README.md) · [Igbo](../ig-NG/README.md) · [Malagasy](../mg-MG/README.md) · [Kinyarwanda](../rw-RW/README.md) · [Soomaali](../so-SO/README.md) · [Kiswahili](../sw-KE/README.md) · [isiXhosa](../xh-ZA/README.md) · [Yorùbá](../yo-NG/README.md) · [isiZulu](../zu-ZA/README.md)
- **Asia:** **বাংলা** · [فارسی](../fa/README.md) · [עברית](../he/README.md) · [मराठी](../mr/README.md) · [தமிழ்](../ta/README.md) · [తెలుగు](../te/README.md) · [ไทย](../th/README.md) · [اردو](../ur/README.md) · [Bahasa Melayu](../ms/README.md) · [Filipino](../fil/README.md)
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

**Jenkins চালান একটি প্রোডাক্টের মতো, Script Console স্নিপেটের স্তূপের মতো নয়।** আপনার কন্ট্রোলার অডিট করুন, কী বিল্ড করলেন তার রেকর্ড রাখুন, এর মূল কনফিগারেশন ব্যাকআপ নিন এবং স্পট ক্যাপাসিটি কাজে লাগান, সরাসরি একটি `Jenkinsfile` থেকেই।

`jenkins-script-library` Jenkins অ্যাডমিনিস্ট্রেটর ও প্ল্যাটফর্ম ইঞ্জিনিয়ারদের দেয় সরাসরি কল করার মতো 18টি Pipeline স্টেপ এবং 25টিরও বেশি কনসোল স্ক্রিপ্ট, যা AWS, Azure, Google Cloud, Kubernetes ও Oracle Cloud জুড়ে কাজ করে। কিছুই কম্পাইল করতে হবে না: একটি বর্তমান Jenkins LTS-কে এই রিপোজিটরির দিকে নির্দেশ করুন আর স্টেপ কল করা শুরু করুন।

## 2027-এর জন্য প্রস্তুত

Jenkins [2027 সালের সেপ্টেম্বরে Java 21 সমর্থন বন্ধ করছে](https://www.jenkins.io/doc/book/platform-information/support-policy-java/), আর [10 ফেব্রুয়ারি 2027-এর পর Helm 3-এর কোনো রিলিজ আসবে না](https://helm.sh/blog/helm-v3-end-of-life)। দুটো থেকেই এগিয়ে থাকুন:

- **কোনো আপগ্রেড ভেঙে দেওয়ার আগেই পুরোনো Java খুঁজে বের করুন।** `auditJavaRuntimes` কন্ট্রোলার ও সংযুক্ত প্রতিটি এজেন্টকে Jenkins-এর সাপোর্ট নীতির সঙ্গে মিলিয়ে যাচাই করে।
- **আপনার কন্ট্রোলারে ঠিক কী চলছে তা জানুন।** `controllerSbom` Jenkins কোর ও প্রতিটি প্লাগইনের একটি CycloneDX ইনভেন্টরি লেখে, সঙ্গে সেই ভার্সনগুলোর জন্য প্রকাশিত নিরাপত্তা অ্যাডভাইজরি।
- **দেখান আপনার আর্টিফ্যাক্ট কোথা থেকে এসেছে।** `buildProvenance` কন্ট্রোলারে আর্কাইভ করা আর্টিফ্যাক্টের হ্যাশ তৈরি করে এবং স্বাক্ষরবিহীন SLSA v1 provenance লেখে, যা আপনার স্বাক্ষরের জন্য প্রস্তুত।
- **Helm 4-এ চলে আসুন।** `helmDeploy.setup()` বিল্ড এজেন্টে এটি ইনস্টল করে, আর মাইগ্রেশন চলাকালে আপনি চাইলে এখনও একটি 3.x ভার্সন উল্লেখ করতে পারেন।

## দ্রুত শুরু

1. **Manage Jenkins > System > Global Trusted Pipeline Libraries**-এ `jenkins-script-library` নামে একটি লাইব্রেরি যোগ করুন, যার Git URL `https://github.com/somethingwithproof/jenkins-script-library.git` এবং ডিফল্ট ভার্সন `main`।
2. এই Pipeline-টি চালান। এতে আপনি প্রথম হেলথ রিপোর্ট পাবেন এবং কন্ট্রোলারের কোনো সেটিং বদলাবে না।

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

বিল্ডটি সম্পূর্ণ ইনভেন্টরি `jenkins-controller.cdx.json` নামে আর্কাইভ করে।

> [!IMPORTANT]
> আপাতত `main` বা কোনো commit SHA ব্যবহার করুন। `v1.0.0` ট্যাগে 18টি স্টেপের মধ্যে মাত্র 7টি আছে এবং 2027-এর কোনো ফিচারই নেই।

## আপনি যা করতে পারেন

- **কন্ট্রোলার সুরক্ষিত করুন**: নিরাপত্তা অডিট, ম্যানিফেস্টের সঙ্গে মিলিয়ে প্লাগইন ড্রিফট পরীক্ষা, এবং Jenkins-এর নিজস্ব অ্যাডভাইজরিভিত্তিক দুর্বলতা স্ক্যান।
- **আত্মবিশ্বাসের সঙ্গে পুনরুদ্ধার করুন**: মূল সেটিংস, ক্রেডেনশিয়াল, ইউজার, জব, নোড ও প্লাগইনের ব্যাকআপ, প্রিভিউসহ বাছাই করা রিস্টোর, এবং রিস্টোরে প্রতিস্থাপিত প্রতিটি ফাইলের কপি।
- **ক্লাউড খরচ কমান**: খরচের প্রাক্কলন, বাজেট ও বরাদ্দ, সঙ্গে বাধাগ্রস্ত হতে পারে এমন ক্যাপাসিটি চাওয়ার জন্য `provisionSpot` এবং কেবল বাধাগ্রস্ত হতে পারে বলে যাচাই করা এজেন্টে বিল্ড চালানোর জন্য `withSpotAgent`।
- **ছড়িয়ে পড়া জব বাগে আনুন**: টেমপ্লেট থেকে জব তৈরি করুন, সেগুলো কপি, আর্কাইভ, অডিট ও নিষ্ক্রিয় করুন, আর চক্রাকার নির্ভরতা খুঁজে বের করুন।
- **পাইপলাইনের গতি বাড়ান**: স্টেজের সময়, বটলনেক, প্রবণতা ও অস্বাভাবিকতা, এবং আপনার রেকর্ড করা সময়ের জন্য Prometheus আউটপুট।
- **Helm দিয়ে শিপ করুন**: যাচাই করা ও শেল-এস্কেপ করা আর্গুমেন্ট দিয়ে চার্ট lint ও deploy করুন।
- **এজেন্ট ফিরিয়ে আনুন**: এক দফার হেলথ চেক, যা অফলাইন এজেন্ট পুনরায় সংযুক্ত করতে পারে, কোনো ব্যাকগ্রাউন্ড থ্রেড ছাড়াই।

### জানা সীমাবদ্ধতা

- **ক্রেডেনশিয়াল**: `rotateCredentials` শুধু পাসওয়ার্ড ও সিক্রেট টেক্সট রোটেট করতে পারে। শুধু গ্লোবাল ডোমেইনের সিস্টেম ক্রেডেনশিয়াল এর আওতায় পড়ে; ফোল্ডারের ক্রেডেনশিয়াল ও অন্যান্য ডোমেইন বাদ থাকে। অ্যাডমিনিস্ট্রেটর বেশি অনুমতি না দিলে বিল্ড শুধু ক্রেডেনশিয়ালের তালিকা দেখতে পারে।
- **খরচ**: সংখ্যাগুলো AWS, Azure, Google Cloud ও Kubernetes-এর অন্তর্নির্মিত মূল্য থেকে করা মোটামুটি প্রাক্কলন। অপ্টিমাইজার পরিবর্তনের পরিকল্পনা করে, কিন্তু তা প্রয়োগ করে না।
- **ব্যাকআপ**: বিল্ড ইতিহাস এবং বেশিরভাগ প্লাগইনের গ্লোবাল সেটিংস অন্তর্ভুক্ত নয়। ডিফল্ট ব্যাকআপ দিয়ে আপনার ক্রেডেনশিয়াল ডিক্রিপ্ট করা যায়, তাই এটিকে পাসওয়ার্ডের মতো সুরক্ষিত রাখুন। প্রিভিউ না চাইলে রিস্টোর সঙ্গে সঙ্গেই লিখে ফেলে। অ্যাডমিনিস্ট্রেটর অনুমতি না দিলে বিল্ড ব্যাকআপ বা রিস্টোর করতে পারে না।
- **Helm**: সংবেদনশীল মান values ফাইলে দিন। `setValues` কমান্ডের অংশ হিসেবে বিল্ড লগে দেখা যায়। ড্রাই রান Helm হুক হিসেবে সংজ্ঞায়িত Secret বিল্ড লগে সম্পূর্ণ প্রিন্ট করে।

## আসল Jenkins-এ পরীক্ষিত

Jenkins শেয়ার্ড লাইব্রেরি চালায় নিজের Groovy 2.4 দিয়ে, তাই বিল্ডে কম্পাইল হওয়া কোডও কন্ট্রোলারে ব্যর্থ হতে পারে। এ কারণে `main`-এ আসা প্রতিটি pull request Java 25-এ চলমান একটি লাইভ Jenkins কন্ট্রোলারে চালানো হয়, আর ইউনিট টেস্ট চলে Java 21 ও 25-এ।

## ডকুমেন্টেশন

বিস্তারিত ডকুমেন্টেশন ইংরেজিতে রয়েছে।

- [সব Pipeline স্টেপ](../../../README.md#shared-library-pipeline-steps-vars)
- [কনসোল স্ক্রিপ্ট](../../../docs/scripts.md)
- [সাপ্লাই চেইন গাইড](../../../docs/supply-chain.md)
- [বিল্ড ও টেস্ট](../../../docs/testing.md)
- [আপগ্রেড গাইড](../../../docs/upgrading.md)
- [পরিবর্তনের তালিকা](../../../CHANGELOG.md)

## অবদান রাখুন

অবদান স্বাগত! অনুগ্রহ করে আমাদের [অবদান রাখার নির্দেশিকা](../../../CONTRIBUTING.md) অনুসরণ করুন।

## নিরাপত্তা

নিরাপত্তা সংক্রান্ত বিষয়ের জন্য অনুগ্রহ করে আমাদের [নিরাপত্তা নীতি](../../../SECURITY.md) পর্যালোচনা করুন।

## লাইসেন্স

এই প্রকল্পটি MIT লাইসেন্সের অধীনে লাইসেন্সকৃত - বিস্তারিত জানতে [LICENSE](../../../LICENSE) ফাইলটি দেখুন।
