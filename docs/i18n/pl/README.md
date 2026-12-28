<!-- translations:start -->
**Languages:** [English](../../../README.md) · **Polski** · [Deutsch](../de/README.md) · [Español](../es/README.md) · [Français](../fr/README.md) · [Português (BR)](../pt-BR/README.md) · [Русский](../ru/README.md) · [日本語](../ja/README.md) · [한국어](../ko/README.md) · [简体中文](../zh-CN/README.md) · [العربية](../ar/README.md) · [हिन्दी](../hi/README.md)

<details>
<summary>All 48 languages (Tier 1, Africa, Asia, Balkans)</summary>

- **Tier 1:** [English](../../../README.md) · [Deutsch](../de/README.md) · [Español](../es/README.md) · [Français](../fr/README.md) · [Italiano](../it/README.md) · [Português (BR)](../pt-BR/README.md) · [Nederlands](../nl/README.md) · [Русский](../ru/README.md) · [Українська](../uk/README.md) · [日本語](../ja/README.md) · [한국어](../ko/README.md) · [简体中文](../zh-CN/README.md) · [繁體中文](../zh-TW/README.md) · [العربية](../ar/README.md) · [हिन्दी](../hi/README.md) · **Polski** · [Türkçe](../tr/README.md) · [Svenska](../sv/README.md) · [Tiếng Việt](../vi/README.md) · [Bahasa Indonesia](../id/README.md)
- **Africa:** [Afrikaans](../af-ZA/README.md) · [አማርኛ](../am-ET/README.md) · [العربية (مصر)](../ar-EG/README.md) · [العربية (المغرب)](../ar-MA/README.md) · [Français (Maroc)](../fr-MA/README.md) · [Français (Sénégal)](../fr-SN/README.md) · [Hausa](../ha-NG/README.md) · [Igbo](../ig-NG/README.md) · [Malagasy](../mg-MG/README.md) · [Kinyarwanda](../rw-RW/README.md) · [Soomaali](../so-SO/README.md) · [Kiswahili](../sw-KE/README.md) · [isiXhosa](../xh-ZA/README.md) · [Yorùbá](../yo-NG/README.md) · [isiZulu](../zu-ZA/README.md)
- **Asia:** [বাংলা](../bn/README.md) · [فارسی](../fa/README.md) · [עברית](../he/README.md) · [मराठी](../mr/README.md) · [தமிழ்](../ta/README.md) · [తెలుగు](../te/README.md) · [ไทย](../th/README.md) · [اردو](../ur/README.md) · [Bahasa Melayu](../ms/README.md) · [Filipino](../fil/README.md)
- **Balkans:** [Bosanski](../bs/README.md) · [Hrvatski](../hr/README.md) · [Српски](../sr/README.md)

</details>
<!-- translations:end -->

Angielski [README](../../../README.md) jest wersją wiążącą.

# Jenkins Script Library

[![CI](https://github.com/somethingwithproof/jenkins-script-library/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/somethingwithproof/jenkins-script-library/actions/workflows/ci.yml)
[![Quality Gate](https://sonarcloud.io/api/project_badges/measure?project=somethingwithproof_jenkins-script-library&metric=alert_status)](https://sonarcloud.io/summary/new_code?id=somethingwithproof_jenkins-script-library)
[![Release](https://img.shields.io/github/v/release/somethingwithproof/jenkins-script-library)](https://github.com/somethingwithproof/jenkins-script-library/releases)
[![License](https://img.shields.io/badge/license-MIT-blue)](../../../LICENSE)
[![OpenSSF Scorecard](https://api.scorecard.dev/projects/github.com/somethingwithproof/jenkins-script-library/badge)](https://scorecard.dev/viewer/?uri=github.com/somethingwithproof/jenkins-script-library)

**Prowadź Jenkins jak produkt, a nie jak stertę fragmentów kodu do Script Console.** Audytuj swój controller, dokumentuj to, co budujesz, twórz kopie zapasowe jego podstawowej konfiguracji i zaprzęgnij do pracy zasoby spot, prosto z pliku `Jenkinsfile`.

`jenkins-script-library` daje administratorom Jenkins i inżynierom platform 18 gotowych do wywołania kroków Pipeline oraz ponad 25 skryptów konsolowych obejmujących AWS, Azure, Google Cloud, Kubernetes i Oracle Cloud. Nie ma czego kompilować: wskaż aktualnemu Jenkins LTS to repozytorium i zacznij wywoływać kroki.

## Gotowość na 2027 rok

Jenkins [kończy obsługę Java 21 we wrześniu 2027 roku](https://www.jenkins.io/doc/book/platform-information/support-policy-java/), a [Helm 3 po 10 lutego 2027 roku nie otrzyma już żadnych wydań](https://helm.sh/blog/helm-v3-end-of-life). Wyprzedź oba terminy:

- **Znajdź przestarzałą Java, zanim zepsuje aktualizację.** `auditJavaRuntimes` sprawdza controller i każdego podłączonego agenta pod kątem polityki wsparcia Jenkins.
- **Wiedz dokładnie, co działa na Twoim controllerze.** `controllerSbom` zapisuje inwentarz CycloneDX rdzenia Jenkins i wszystkich wtyczek wraz z ostrzeżeniami bezpieczeństwa opublikowanymi dla tych wersji.
- **Pokaż, skąd pochodzą Twoje artefakty.** `buildProvenance` oblicza na controllerze skróty zarchiwizowanych artefaktów i zapisuje niepodpisane poświadczenie pochodzenia SLSA v1, gotowe do podpisania przez Ciebie.
- **Przejdź na Helm 4.** `helmDeploy.setup()` instaluje go na agencie budującym, a w trakcie migracji nadal możesz wskazać wersję 3.x.

## Szybki start

1. W **Manage Jenkins > System > Global Trusted Pipeline Libraries** dodaj bibliotekę o nazwie `jenkins-script-library` z adresem Git URL `https://github.com/somethingwithproof/jenkins-script-library.git` i domyślną wersją `main`.
2. Uruchom ten Pipeline. Otrzymasz pierwszy raport o stanie, a ustawienia controllera pozostaną bez zmian.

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

Build archiwizuje pełny inwentarz jako `jenkins-controller.cdx.json`.

> [!IMPORTANT]
> Na razie używaj `main` lub SHA commita. Tag `v1.0.0` zawiera tylko 7 z 18 kroków i żadnej z funkcji na 2027 rok.

## Co możesz zrobić

- **Zabezpiecz controller**: audyty bezpieczeństwa, wykrywanie rozbieżności wtyczek względem manifestu i skanowanie podatności oparte na ostrzeżeniach samego Jenkins.
- **Odtwarzaj z pewnością**: kopie zapasowe podstawowych ustawień, poświadczeń, użytkowników, zadań, węzłów i wtyczek, selektywne przywracanie z podglądem oraz kopie każdego pliku zastępowanego podczas przywracania.
- **Tnij wydatki na chmurę**: szacunki kosztów, budżety i alokacje, a do tego `provisionSpot` do zamawiania zasobów z możliwością przerwania oraz `withSpotAgent` do uruchamiania buildów wyłącznie na agentach zweryfikowanych jako przerywalne.
- **Okiełznaj rozrost zadań**: twórz zadania z szablonów, kopiuj je, archiwizuj, audytuj i wyłączaj oraz wykrywaj zależności cykliczne.
- **Przyspiesz potoki**: czasy etapów, wąskie gardła, trendy i anomalie oraz dane dla Prometheus z rejestrowanych przez Ciebie czasów.
- **Wdrażaj z Helm**: sprawdzaj (lint) i wdrażaj charty ze zweryfikowanymi argumentami, zabezpieczonymi przed interpretacją przez powłokę.
- **Przywracaj agentów**: jednoprzebiegowe kontrole stanu, które potrafią ponownie połączyć agentów offline, bez wątków w tle.

### Znane ograniczenia

- **Poświadczenia**: `rotateCredentials` potrafi rotować tylko hasła i tajne teksty. Obejmowane są tylko poświadczenia systemowe w domenie globalnej; poświadczenia folderów i inne domeny są pomijane. Buildy mogą jedynie wyświetlać listę poświadczeń, chyba że administrator zezwoli na więcej.
- **Koszty**: liczby to przybliżone szacunki na podstawie wbudowanych cen dla AWS, Azure, Google Cloud i Kubernetes. Optymalizator planuje zmiany, ale ich nie wprowadza.
- **Kopie zapasowe**: nie obejmują historii buildów ani globalnych ustawień większości wtyczek. Domyślna kopia zapasowa pozwala odszyfrować poświadczenia, więc chroń ją jak hasło. Przywracanie zapisuje dane od razu, chyba że poprosisz o podgląd. Buildy nie mogą tworzyć kopii zapasowych ani przywracać danych, chyba że administrator na to zezwoli.
- **Helm**: wrażliwe wartości przekazuj w pliku values. `setValues` pojawiają się w logu builda jako część polecenia. Próbne uruchomienie (dry run) wypisuje w całości w logu builda obiekty Secret zdefiniowane jako hooki Helm.

## Przetestowane na prawdziwym Jenkins

Jenkins uruchamia biblioteki współdzielone własnym Groovy 2.4, więc kod, który kompiluje się w buildzie, może mimo to zawieść na controllerze. Dlatego każdy pull request do `main` jest sprawdzany na działającym controllerze Jenkins z Java 25, z testami jednostkowymi na Java 21 i 25.

## Dokumentacja

Szczegółowa dokumentacja jest w języku angielskim.

- [Wszystkie kroki Pipeline](../../../README.md#shared-library-pipeline-steps-vars)
- [Skrypty konsolowe](../../../docs/scripts.md)
- [Przewodnik po łańcuchu dostaw](../../../docs/supply-chain.md)
- [Budowanie i testowanie](../../../docs/testing.md)
- [Przewodnik aktualizacji](../../../docs/upgrading.md)
- [Dziennik zmian](../../../CHANGELOG.md)

## Współtworzenie

Wszelki wkład w projekt jest mile widziany! Prosimy o przestrzeganie naszych [wytycznych dotyczących współtworzenia](../../../CONTRIBUTING.md).

## Bezpieczeństwo

W sprawach dotyczących bezpieczeństwa zapoznaj się z naszą [polityką bezpieczeństwa](../../../SECURITY.md).

## Licencja

Projekt jest udostępniany na licencji MIT – szczegóły znajdują się w pliku [LICENSE](../../../LICENSE).
