<!-- translations:start -->
**Languages:** [English](../../../README.md) · **Bahasa Melayu** · [Deutsch](../de/README.md) · [Español](../es/README.md) · [Français](../fr/README.md) · [Português (BR)](../pt-BR/README.md) · [Русский](../ru/README.md) · [日本語](../ja/README.md) · [한국어](../ko/README.md) · [简体中文](../zh-CN/README.md) · [العربية](../ar/README.md) · [हिन्दी](../hi/README.md)

<details>
<summary>All 48 languages (Tier 1, Africa, Asia, Balkans)</summary>

- **Tier 1:** [English](../../../README.md) · [Deutsch](../de/README.md) · [Español](../es/README.md) · [Français](../fr/README.md) · [Italiano](../it/README.md) · [Português (BR)](../pt-BR/README.md) · [Nederlands](../nl/README.md) · [Русский](../ru/README.md) · [Українська](../uk/README.md) · [日本語](../ja/README.md) · [한국어](../ko/README.md) · [简体中文](../zh-CN/README.md) · [繁體中文](../zh-TW/README.md) · [العربية](../ar/README.md) · [हिन्दी](../hi/README.md) · [Polski](../pl/README.md) · [Türkçe](../tr/README.md) · [Svenska](../sv/README.md) · [Tiếng Việt](../vi/README.md) · [Bahasa Indonesia](../id/README.md)
- **Africa:** [Afrikaans](../af-ZA/README.md) · [አማርኛ](../am-ET/README.md) · [العربية (مصر)](../ar-EG/README.md) · [العربية (المغرب)](../ar-MA/README.md) · [Français (Maroc)](../fr-MA/README.md) · [Français (Sénégal)](../fr-SN/README.md) · [Hausa](../ha-NG/README.md) · [Igbo](../ig-NG/README.md) · [Malagasy](../mg-MG/README.md) · [Kinyarwanda](../rw-RW/README.md) · [Soomaali](../so-SO/README.md) · [Kiswahili](../sw-KE/README.md) · [isiXhosa](../xh-ZA/README.md) · [Yorùbá](../yo-NG/README.md) · [isiZulu](../zu-ZA/README.md)
- **Asia:** [বাংলা](../bn/README.md) · [فارسی](../fa/README.md) · [עברית](../he/README.md) · [मराठी](../mr/README.md) · [தமிழ்](../ta/README.md) · [తెలుగు](../te/README.md) · [ไทย](../th/README.md) · [اردو](../ur/README.md) · **Bahasa Melayu** · [Filipino](../fil/README.md)
- **Balkans:** [Bosanski](../bs/README.md) · [Hrvatski](../hr/README.md) · [Српски](../sr/README.md)

</details>
<!-- translations:end -->

[README](../../../README.md) bahasa Inggeris ialah versi rasmi.

# Jenkins Script Library

[![CI](https://github.com/somethingwithproof/jenkins-script-library/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/somethingwithproof/jenkins-script-library/actions/workflows/ci.yml)
[![Quality Gate](https://sonarcloud.io/api/project_badges/measure?project=somethingwithproof_jenkins-script-library&metric=alert_status)](https://sonarcloud.io/summary/new_code?id=somethingwithproof_jenkins-script-library)
[![Release](https://img.shields.io/github/v/release/somethingwithproof/jenkins-script-library)](https://github.com/somethingwithproof/jenkins-script-library/releases)
[![License](https://img.shields.io/badge/license-MIT-blue)](../../../LICENSE)
[![OpenSSF Scorecard](https://api.scorecard.dev/projects/github.com/somethingwithproof/jenkins-script-library/badge)](https://scorecard.dev/viewer/?uri=github.com/somethingwithproof/jenkins-script-library)

**Jalankan Jenkins seperti sebuah produk, bukan longgokan cebisan Script Console.** Audit pengawal anda, rekodkan apa yang anda bina, sandarkan konfigurasi terasnya, dan manfaatkan kapasiti spot, terus daripada sebuah `Jenkinsfile`.

`jenkins-script-library` memberi pentadbir Jenkins dan jurutera platform 18 langkah Pipeline yang sedia dipanggil serta lebih daripada 25 skrip konsol, meliputi AWS, Azure, Google Cloud, Kubernetes dan Oracle Cloud. Tiada apa yang perlu dikompil: halakan Jenkins LTS semasa ke repositori ini dan mula memanggil langkah.

## Bersedia untuk 2027

Jenkins [menamatkan sokongan Java 21 pada September 2027](https://www.jenkins.io/doc/book/platform-information/support-policy-java/), dan [Helm 3 tidak menerima sebarang keluaran selepas 10 Februari 2027](https://helm.sh/blog/helm-v3-end-of-life). Dahului kedua-duanya:

- **Cari Java lapuk sebelum ia merosakkan naik taraf.** `auditJavaRuntimes` menyemak pengawal dan setiap ejen yang bersambung berdasarkan dasar sokongan Jenkins.
- **Ketahui dengan tepat apa yang dijalankan oleh pengawal anda.** `controllerSbom` menulis inventori CycloneDX bagi teras Jenkins dan setiap plugin, berserta nasihat keselamatan yang diterbitkan untuk versi tersebut.
- **Tunjukkan dari mana artifak anda datang.** `buildProvenance` mencincang artifak yang diarkibkan pada pengawal dan menulis provenans SLSA v1 yang tidak ditandatangani, sedia untuk anda tandatangani.
- **Beralih ke Helm 4.** `helmDeploy.setup()` memasangnya pada ejen binaan, dan anda masih boleh menamakan versi 3.x semasa berhijrah.

## Mula pantas

1. Dalam **Manage Jenkins > System > Global Trusted Pipeline Libraries**, tambah pustaka bernama `jenkins-script-library` dengan URL Git `https://github.com/somethingwithproof/jenkins-script-library.git` dan versi lalai `main`.
2. Jalankan Pipeline ini. Ia memberi anda laporan kesihatan pertama tanpa mengubah sebarang tetapan pengawal.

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

Binaan ini mengarkibkan inventori penuh sebagai `jenkins-controller.cdx.json`.

> [!IMPORTANT]
> Buat masa ini, gunakan `main` atau SHA commit. Tag `v1.0.0` hanya mempunyai 7 daripada 18 langkah dan tiada satu pun ciri 2027.

## Apa yang boleh anda lakukan

- **Kunci pengawal**: audit keselamatan, semakan hanyutan plugin berbanding manifes, dan imbasan kerentanan berdasarkan nasihat keselamatan Jenkins sendiri.
- **Pulihkan dengan yakin**: sandaran tetapan teras, bukti kelayakan, pengguna, tugas, nod dan plugin, pemulihan terpilih dengan pratonton, serta salinan setiap fail yang digantikan semasa pemulihan.
- **Jimatkan perbelanjaan awan**: anggaran kos, belanjawan dan peruntukan, serta `provisionSpot` untuk meminta kapasiti yang boleh diganggu dan `withSpotAgent` untuk menjalankan binaan hanya pada ejen yang disahkan boleh diganggu.
- **Jinakkan tugas yang bersepah**: cipta tugas daripada templat, salin, arkibkan, audit dan lumpuhkan tugas tersebut, serta kesan kebergantungan kitaran.
- **Percepatkan pipeline**: pemasaan peringkat, kesesakan, trend dan anomali, serta output Prometheus untuk pemasaan yang anda rekodkan.
- **Keluarkan dengan Helm**: lint dan deploy carta dengan argumen yang disahkan dan di-escape untuk shell.
- **Bawa ejen kembali**: semakan kesihatan sekali laluan yang boleh menyambung semula ejen luar talian, tanpa bebenang latar belakang.

### Had yang diketahui

- **Bukti kelayakan**: `rotateCredentials` hanya boleh menggilirkan kata laluan dan teks rahsia. Hanya bukti kelayakan sistem dalam domain global diliputi; bukti kelayakan folder dan domain lain tidak disertakan. Binaan hanya boleh menyenaraikan bukti kelayakan melainkan pentadbir membenarkan lebih daripada itu.
- **Kos**: angka ialah anggaran kasar daripada harga terbina dalam untuk AWS, Azure, Google Cloud dan Kubernetes. Pengoptimum merancang perubahan tetapi tidak melaksanakannya.
- **Sandaran**: sejarah binaan dan tetapan global kebanyakan plugin tidak disertakan. Sandaran lalai boleh menyahsulit bukti kelayakan anda, jadi lindungilah seperti kata laluan. Pemulihan menulis serta-merta melainkan anda meminta pratonton. Binaan tidak boleh membuat sandaran atau pemulihan melainkan pentadbir membenarkannya.
- **Helm**: hantar nilai sensitif melalui fail values. `setValues` muncul dalam log binaan sebagai sebahagian daripada arahan. Dry run mencetak Secret yang ditakrifkan sebagai hook Helm sepenuhnya dalam log binaan.

## Diuji pada Jenkins sebenar

Jenkins menjalankan pustaka kongsi dengan Groovy 2.4 miliknya sendiri, jadi kod yang berjaya dikompil dalam binaan masih boleh gagal pada pengawal. Oleh itu, setiap pull request ke `main` dijalankan pada pengawal Jenkins sebenar di Java 25, dengan ujian unit pada Java 21 dan 25.

## Dokumentasi

Dokumentasi terperinci adalah dalam bahasa Inggeris.

- [Semua langkah Pipeline](../../../README.md#shared-library-pipeline-steps-vars)
- [Skrip konsol](../../../docs/scripts.md)
- [Panduan rantaian bekalan](../../../docs/supply-chain.md)
- [Bina dan uji](../../../docs/testing.md)
- [Panduan naik taraf](../../../docs/upgrading.md)
- [Log perubahan](../../../CHANGELOG.md)

## Menyumbang

Sumbangan amat dialu-alukan! Sila ikuti [Garis Panduan Sumbangan](../../../CONTRIBUTING.md) kami.

## Keselamatan

Untuk kebimbangan keselamatan, sila semak [Dasar Keselamatan](../../../SECURITY.md) kami.

## Lesen

Projek ini dilesenkan di bawah Lesen MIT - lihat fail [LICENSE](../../../LICENSE) untuk butiran.
