<!-- translations:start -->
**Languages:** [English](../../../README.md) · **עברית** · [Deutsch](../de/README.md) · [Español](../es/README.md) · [Français](../fr/README.md) · [Português (BR)](../pt-BR/README.md) · [Русский](../ru/README.md) · [日本語](../ja/README.md) · [한국어](../ko/README.md) · [简体中文](../zh-CN/README.md) · [العربية](../ar/README.md) · [हिन्दी](../hi/README.md)

<details>
<summary>All 48 languages (Tier 1, Africa, Asia, Balkans)</summary>

- **Tier 1:** [English](../../../README.md) · [Deutsch](../de/README.md) · [Español](../es/README.md) · [Français](../fr/README.md) · [Italiano](../it/README.md) · [Português (BR)](../pt-BR/README.md) · [Nederlands](../nl/README.md) · [Русский](../ru/README.md) · [Українська](../uk/README.md) · [日本語](../ja/README.md) · [한국어](../ko/README.md) · [简体中文](../zh-CN/README.md) · [繁體中文](../zh-TW/README.md) · [العربية](../ar/README.md) · [हिन्दी](../hi/README.md) · [Polski](../pl/README.md) · [Türkçe](../tr/README.md) · [Svenska](../sv/README.md) · [Tiếng Việt](../vi/README.md) · [Bahasa Indonesia](../id/README.md)
- **Africa:** [Afrikaans](../af-ZA/README.md) · [አማርኛ](../am-ET/README.md) · [العربية (مصر)](../ar-EG/README.md) · [العربية (المغرب)](../ar-MA/README.md) · [Français (Maroc)](../fr-MA/README.md) · [Français (Sénégal)](../fr-SN/README.md) · [Hausa](../ha-NG/README.md) · [Igbo](../ig-NG/README.md) · [Malagasy](../mg-MG/README.md) · [Kinyarwanda](../rw-RW/README.md) · [Soomaali](../so-SO/README.md) · [Kiswahili](../sw-KE/README.md) · [isiXhosa](../xh-ZA/README.md) · [Yorùbá](../yo-NG/README.md) · [isiZulu](../zu-ZA/README.md)
- **Asia:** [বাংলা](../bn/README.md) · [فارسی](../fa/README.md) · **עברית** · [मराठी](../mr/README.md) · [தமிழ்](../ta/README.md) · [తెలుగు](../te/README.md) · [ไทย](../th/README.md) · [اردو](../ur/README.md) · [Bahasa Melayu](../ms/README.md) · [Filipino](../fil/README.md)
- **Balkans:** [Bosanski](../bs/README.md) · [Hrvatski](../hr/README.md) · [Српски](../sr/README.md)

</details>
<!-- translations:end -->

ה-[README](../../../README.md) באנגלית הוא הגרסה המחייבת.

# Jenkins Script Library

[![CI](https://github.com/somethingwithproof/jenkins-script-library/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/somethingwithproof/jenkins-script-library/actions/workflows/ci.yml)
[![Quality Gate](https://sonarcloud.io/api/project_badges/measure?project=somethingwithproof_jenkins-script-library&metric=alert_status)](https://sonarcloud.io/summary/new_code?id=somethingwithproof_jenkins-script-library)
[![Release](https://img.shields.io/github/v/release/somethingwithproof/jenkins-script-library)](https://github.com/somethingwithproof/jenkins-script-library/releases)
[![License](https://img.shields.io/badge/license-MIT-blue)](../../../LICENSE)
[![OpenSSF Scorecard](https://api.scorecard.dev/projects/github.com/somethingwithproof/jenkins-script-library/badge)](https://scorecard.dev/viewer/?uri=github.com/somethingwithproof/jenkins-script-library)

**הריצו את Jenkins כמו מוצר, לא כמו ערימה של קטעי קוד ב-Script Console.** בצעו ביקורת ל-controller, תעדו את מה שבניתם, גבו את תצורת הליבה שלו והעמידו קיבולת Spot לעבודה, ישירות מתוך `Jenkinsfile`.

`jenkins-script-library` מעניקה למנהלי Jenkins ולמהנדסי פלטפורמה 18 שלבי Pipeline מוכנים לקריאה ויותר מ-25 סקריפטים לקונסולה, המכסים את AWS, Azure, Google Cloud, Kubernetes ו-Oracle Cloud. אין שום דבר לקמפל: הפנו Jenkins LTS עדכני אל המאגר הזה והתחילו לקרוא לשלבים.

## מוכנים ל-2027

Jenkins [מסיים את התמיכה ב-Java 21 בספטמבר 2027](https://www.jenkins.io/doc/book/platform-information/support-policy-java/), ו-[Helm 3 לא יקבל גרסאות אחרי 10 בפברואר 2027](https://helm.sh/blog/helm-v3-end-of-life). הקדימו את שניהם:

- **מצאו גרסאות Java מיושנות לפני שהן שוברות שדרוג.** `auditJavaRuntimes` בודק את ה-controller ואת כל agent מחובר מול מדיניות התמיכה של Jenkins.
- **דעו בדיוק מה ה-controller שלכם מריץ.** `controllerSbom` כותב מצאי בפורמט CycloneDX של ליבת Jenkins ושל כל plugin, יחד עם התראות האבטחה שפורסמו לגרסאות האלה.
- **הראו מאין הגיעו התוצרים שלכם.** `buildProvenance` מחשב hash לתוצרים שבארכיון על ה-controller וכותב מסמך מקוריות SLSA v1 לא חתום, מוכן לחתימה שלכם.
- **עברו ל-Helm 4.** `helmDeploy.setup()` מתקין אותו על ה-build agent, ועדיין אפשר לציין גרסת 3.x בזמן המעבר.

## התחלה מהירה

1. תחת **Manage Jenkins > System > Global Trusted Pipeline Libraries**, הוסיפו ספרייה בשם `jenkins-script-library` עם כתובת ה-Git `https://github.com/somethingwithproof/jenkins-script-library.git` וגרסת ברירת המחדל `main`.
2. הריצו את ה-Pipeline הזה. תקבלו דוח תקינות ראשון, בלי לשנות שום הגדרה ב-controller.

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

ה-build שומר בארכיון את המצאי המלא בשם `jenkins-controller.cdx.json`.

> [!IMPORTANT]
> בינתיים השתמשו ב-`main` או ב-SHA של commit. בתג `v1.0.0` יש רק 7 מתוך 18 השלבים ואף אחת מתכונות 2027.

## מה אפשר לעשות

- **נעלו את ה-controller**: ביקורות אבטחה, בדיקות סטייה של plugins מול מניפסט וסריקות פגיעויות המבוססות על התראות האבטחה של Jenkins עצמו.
- **שחזרו בביטחון**: גיבויים של הגדרות הליבה, פרטי הגישה, המשתמשים, המשימות, הצמתים וה-plugins, שחזור סלקטיבי עם תצוגה מקדימה ועותקים של כל קובץ שהשחזור מחליף.
- **חתכו בהוצאות הענן**: אומדני עלות, תקציבים והקצאות, ובנוסף `provisionSpot` לבקשת קיבולת הניתנת להפסקה ו-`withSpotAgent` להרצת builds רק על agents שאומתו כניתנים להפסקה.
- **השתלטו על ריבוי המשימות**: צרו משימות מתבניות, העתיקו אותן, העבירו אותן לארכיון, בצעו להן ביקורת והשביתו אותן, ומצאו תלויות מעגליות.
- **האיצו את ה-pipelines**: זמני שלבים, צווארי בקבוק, מגמות וחריגות, ופלט Prometheus לזמנים שאתם מתעדים.
- **שחררו עם Helm**: בצעו lint ופריסה של charts עם ארגומנטים מאומתים ועם escaping ל-shell.
- **החזירו agents לפעולה**: בדיקות תקינות במעבר יחיד שיכולות לחבר מחדש agents מנותקים, בלי תהליכונים ברקע.

### מגבלות ידועות

- **פרטי גישה**: `rotateCredentials` יכול לבצע רוטציה רק לסיסמאות ולטקסט סודי. נכללים רק פרטי גישה של המערכת בדומיין הגלובלי; פרטי גישה של תיקיות ודומיינים אחרים אינם נכללים. ה-builds יכולים רק להציג את רשימת פרטי הגישה, אלא אם מנהל מתיר יותר מזה.
- **עלויות**: המספרים הם אומדנים גסים לפי מחירים מובנים עבור AWS, Azure, Google Cloud ו-Kubernetes. ה-optimizer מתכנן שינויים אבל לא מחיל אותם.
- **גיבויים**: היסטוריית ה-builds וההגדרות הגלובליות של רוב ה-plugins אינן כלולות. גיבוי ברירת מחדל מאפשר לפענח את פרטי הגישה שלכם, ולכן הגנו עליו כמו על סיסמה. שחזור כותב מיד, אלא אם ביקשתם תצוגה מקדימה. ה-builds אינם יכולים לגבות או לשחזר, אלא אם מנהל מתיר זאת.
- **Helm**: העבירו ערכים רגישים בקובץ values. `setValues` מופיעים ביומן ה-build כחלק מהפקודה. הרצת ניסיון (dry run) מדפיסה במלואם ביומן ה-build אובייקטי Secret שהוגדרו כ-Helm hooks.

## נבדק על Jenkins אמיתי

Jenkins מריץ ספריות משותפות עם Groovy 2.4 משלו, ולכן קוד שמתקמפל ב-build עדיין עלול להיכשל על controller. לכן כל pull request אל `main` רץ מול Jenkins controller חי על Java 25, עם בדיקות יחידה על Java 21 ו-25.

## תיעוד

התיעוד המפורט כתוב באנגלית.

- [כל שלבי ה-Pipeline](../../../README.md#shared-library-pipeline-steps-vars)
- [סקריפטים לקונסולה](../../../docs/scripts.md)
- [מדריך שרשרת האספקה](../../../docs/supply-chain.md)
- [בנייה ובדיקות](../../../docs/testing.md)
- [מדריך שדרוג](../../../docs/upgrading.md)
- [יומן שינויים](../../../CHANGELOG.md)

## תרומה לפרויקט

תרומות מתקבלות בברכה! אנא פעלו לפי [הנחיות התרומה](../../../CONTRIBUTING.md).

## אבטחה

בנושאי אבטחה, אנא עיינו ב[מדיניות האבטחה](../../../SECURITY.md).

## רישיון

פרויקט זה מופץ תחת רישיון MIT - ראו את הקובץ [LICENSE](../../../LICENSE) לפרטים.
