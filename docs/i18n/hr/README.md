<!-- translations:start -->
**Languages:** [English](../../../README.md) · **Hrvatski** · [Deutsch](../de/README.md) · [Español](../es/README.md) · [Français](../fr/README.md) · [Português (BR)](../pt-BR/README.md) · [Русский](../ru/README.md) · [日本語](../ja/README.md) · [한국어](../ko/README.md) · [简体中文](../zh-CN/README.md) · [العربية](../ar/README.md) · [हिन्दी](../hi/README.md)

<details>
<summary>All 48 languages (Tier 1, Africa, Asia, Balkans)</summary>

- **Tier 1:** [English](../../../README.md) · [Deutsch](../de/README.md) · [Español](../es/README.md) · [Français](../fr/README.md) · [Italiano](../it/README.md) · [Português (BR)](../pt-BR/README.md) · [Nederlands](../nl/README.md) · [Русский](../ru/README.md) · [Українська](../uk/README.md) · [日本語](../ja/README.md) · [한국어](../ko/README.md) · [简体中文](../zh-CN/README.md) · [繁體中文](../zh-TW/README.md) · [العربية](../ar/README.md) · [हिन्दी](../hi/README.md) · [Polski](../pl/README.md) · [Türkçe](../tr/README.md) · [Svenska](../sv/README.md) · [Tiếng Việt](../vi/README.md) · [Bahasa Indonesia](../id/README.md)
- **Africa:** [Afrikaans](../af-ZA/README.md) · [አማርኛ](../am-ET/README.md) · [العربية (مصر)](../ar-EG/README.md) · [العربية (المغرب)](../ar-MA/README.md) · [Français (Maroc)](../fr-MA/README.md) · [Français (Sénégal)](../fr-SN/README.md) · [Hausa](../ha-NG/README.md) · [Igbo](../ig-NG/README.md) · [Malagasy](../mg-MG/README.md) · [Kinyarwanda](../rw-RW/README.md) · [Soomaali](../so-SO/README.md) · [Kiswahili](../sw-KE/README.md) · [isiXhosa](../xh-ZA/README.md) · [Yorùbá](../yo-NG/README.md) · [isiZulu](../zu-ZA/README.md)
- **Asia:** [বাংলা](../bn/README.md) · [فارسی](../fa/README.md) · [עברית](../he/README.md) · [मराठी](../mr/README.md) · [தமிழ்](../ta/README.md) · [తెలుగు](../te/README.md) · [ไทย](../th/README.md) · [اردو](../ur/README.md) · [Bahasa Melayu](../ms/README.md) · [Filipino](../fil/README.md)
- **Balkans:** [Bosanski](../bs/README.md) · **Hrvatski** · [Српски](../sr/README.md)

</details>
<!-- translations:end -->

Engleski [README](../../../README.md) je mjerodavna verzija.

# Jenkins Script Library

[![CI](https://github.com/somethingwithproof/jenkins-script-library/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/somethingwithproof/jenkins-script-library/actions/workflows/ci.yml)
[![Quality Gate](https://sonarcloud.io/api/project_badges/measure?project=somethingwithproof_jenkins-script-library&metric=alert_status)](https://sonarcloud.io/summary/new_code?id=somethingwithproof_jenkins-script-library)
[![Release](https://img.shields.io/github/v/release/somethingwithproof/jenkins-script-library)](https://github.com/somethingwithproof/jenkins-script-library/releases)
[![License](https://img.shields.io/badge/license-MIT-blue)](../../../LICENSE)
[![OpenSSF Scorecard](https://api.scorecard.dev/projects/github.com/somethingwithproof/jenkins-script-library/badge)](https://scorecard.dev/viewer/?uri=github.com/somethingwithproof/jenkins-script-library)

**Vodite Jenkins kao proizvod, a ne kao hrpu isječaka iz Script Console.** Revidirajte svoj kontroler, zabilježite što ste izgradili, izradite sigurnosnu kopiju njegove temeljne konfiguracije i uposlite spot kapacitete, sve izravno iz datoteke `Jenkinsfile`.

`jenkins-script-library` administratorima Jenkinsa i platformskim inženjerima donosi 18 Pipeline koraka spremnih za pozivanje i više od 25 konzolnih skripti, koji pokrivaju AWS, Azure, Google Cloud, Kubernetes i Oracle Cloud. Nema se što kompajlirati: usmjerite aktualni Jenkins LTS na ovaj repozitorij i počnite pozivati korake.

## Spremno za 2027.

Jenkins [ukida podršku za Java 21 u rujnu 2027.](https://www.jenkins.io/doc/book/platform-information/support-policy-java/), a [Helm 3 nakon 10. veljače 2027. više ne dobiva nova izdanja](https://helm.sh/blog/helm-v3-end-of-life). Preduhitrite oboje:

- **Pronađite zastarjelu Javu prije nego što vam pokvari nadogradnju.** `auditJavaRuntimes` provjerava kontroler i svakog povezanog agenta prema Jenkinsovim pravilima podrške.
- **Znajte točno što vaš kontroler pokreće.** `controllerSbom` zapisuje CycloneDX popis Jenkins jezgre i svakog dodatka, zajedno sa sigurnosnim upozorenjima objavljenima za te verzije.
- **Pokažite odakle potječu vaši artefakti.** `buildProvenance` na kontroleru izračunava hash arhiviranih artefakata i zapisuje nepotpisani SLSA v1 zapis o podrijetlu, spreman da ga potpišete.
- **Prijeđite na Helm 4.** `helmDeploy.setup()` instalira ga na build agentu, a tijekom migracije i dalje možete navesti neku 3.x verziju.

## Brzi početak

1. U **Manage Jenkins > System > Global Trusted Pipeline Libraries** dodajte biblioteku naziva `jenkins-script-library` s Git URL-om `https://github.com/somethingwithproof/jenkins-script-library.git` i zadanom verzijom `main`.
2. Pokrenite ovaj Pipeline. Daje vam prvo izvješće o stanju i ne mijenja nijednu postavku kontrolera.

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

Build arhivira cjelovit popis kao `jenkins-controller.cdx.json`.

> [!IMPORTANT]
> Zasad koristite `main` ili SHA određenog commita. Oznaka `v1.0.0` sadrži samo 7 od 18 koraka i nijednu značajku za 2027.

## Što sve možete

- **Zaključajte kontroler**: sigurnosne revizije, provjere odstupanja dodataka od manifesta i skeniranje ranjivosti na temelju sigurnosnih upozorenja samog Jenkinsa.
- **Oporavite se bez brige**: sigurnosne kopije temeljnih postavki, vjerodajnica, korisnika, poslova, čvorova i dodataka, selektivno vraćanje uz pretpregled te kopije svake datoteke koju vraćanje zamijeni.
- **Srežite troškove oblaka**: procjene troškova, proračuni i raspodjele, uz to `provisionSpot` za traženje prekidivog kapaciteta i `withSpotAgent` za pokretanje buildova samo na agentima za koje je potvrđeno da su prekidivi.
- **Ukrotite bujanje poslova**: stvarajte poslove iz predložaka, kopirajte ih, arhivirajte, revidirajte i onemogućujte te pronađite kružne ovisnosti.
- **Ubrzajte cjevovode**: trajanje faza, uska grla, trendovi i anomalije te Prometheus izlaz za vremena koja bilježite.
- **Isporučujte uz Helm**: provjeravajte (lint) i postavljajte chartove s validiranim argumentima, escapiranima za ljusku.
- **Vratite agente u pogon**: jednoprolazne provjere stanja koje mogu ponovno povezati nedostupne agente, bez pozadinskih dretvi.

### Poznata ograničenja

- **Vjerodajnice**: `rotateCredentials` može rotirati samo lozinke i tajni tekst. Obuhvaćene su samo sistemske vjerodajnice u globalnoj domeni; vjerodajnice mapa i druge domene su izostavljene. Buildovi mogu samo ispisati popis vjerodajnica, osim ako administrator dopusti više od toga.
- **Troškovi**: iznosi su grube procjene na temelju ugrađenih cijena za AWS, Azure, Google Cloud i Kubernetes. Optimizator planira izmjene, ali ih ne primjenjuje.
- **Sigurnosne kopije**: povijest buildova i globalne postavke većine dodataka nisu uključene. Zadana sigurnosna kopija može dešifrirati vaše vjerodajnice, stoga je čuvajte kao lozinku. Vraćanje odmah zapisuje podatke, osim ako ne zatražite pretpregled. Buildovi ne mogu izrađivati sigurnosne kopije ni vraćati podatke, osim ako to administrator ne dopusti.
- **Helm**: osjetljive vrijednosti proslijedite u values datoteci. `setValues` pojavljuju se u zapisniku builda kao dio naredbe. Probno pokretanje (dry run) ispisuje Secrete definirane kao Helm hookove u cijelosti u zapisnik builda.

## Testirano na stvarnom Jenkinsu

Jenkins pokreće dijeljene biblioteke vlastitim Groovyjem 2.4, pa kôd koji se kompajlira u buildu svejedno može pasti na kontroleru. Zato se svaki pull request prema `main` izvodi na živom Jenkins kontroleru na Javi 25, uz jedinične testove na Javi 21 i 25.

## Dokumentacija

Detaljna dokumentacija dostupna je na engleskom jeziku.

- [Svi Pipeline koraci](../../../README.md#shared-library-pipeline-steps-vars)
- [Konzolne skripte](../../../docs/scripts.md)
- [Vodič za opskrbni lanac](../../../docs/supply-chain.md)
- [Izgradnja i testiranje](../../../docs/testing.md)
- [Vodič za nadogradnju](../../../docs/upgrading.md)
- [Popis promjena](../../../CHANGELOG.md)

## Doprinos projektu

Doprinosi su dobrodošli! Slijedite naše [smjernice za doprinos](../../../CONTRIBUTING.md).

## Sigurnost

Za sigurnosna pitanja pregledajte naša [pravila sigurnosti](../../../SECURITY.md).

## Licenca

Ovaj je projekt licenciran pod MIT licencom - pojedinosti potražite u datoteci [LICENSE](../../../LICENSE).
