<!-- translations:start -->
**Languages:** [English](../../../README.md) · **Bahasa Indonesia** · [Deutsch](../de/README.md) · [Español](../es/README.md) · [Français](../fr/README.md) · [Português (BR)](../pt-BR/README.md) · [Русский](../ru/README.md) · [日本語](../ja/README.md) · [한국어](../ko/README.md) · [简体中文](../zh-CN/README.md) · [العربية](../ar/README.md) · [हिन्दी](../hi/README.md)

<details>
<summary>All 48 languages (Tier 1, Africa, Asia, Balkans)</summary>

- **Tier 1:** [English](../../../README.md) · [Deutsch](../de/README.md) · [Español](../es/README.md) · [Français](../fr/README.md) · [Italiano](../it/README.md) · [Português (BR)](../pt-BR/README.md) · [Nederlands](../nl/README.md) · [Русский](../ru/README.md) · [Українська](../uk/README.md) · [日本語](../ja/README.md) · [한국어](../ko/README.md) · [简体中文](../zh-CN/README.md) · [繁體中文](../zh-TW/README.md) · [العربية](../ar/README.md) · [हिन्दी](../hi/README.md) · [Polski](../pl/README.md) · [Türkçe](../tr/README.md) · [Svenska](../sv/README.md) · [Tiếng Việt](../vi/README.md) · **Bahasa Indonesia**
- **Africa:** [Afrikaans](../af-ZA/README.md) · [አማርኛ](../am-ET/README.md) · [العربية (مصر)](../ar-EG/README.md) · [العربية (المغرب)](../ar-MA/README.md) · [Français (Maroc)](../fr-MA/README.md) · [Français (Sénégal)](../fr-SN/README.md) · [Hausa](../ha-NG/README.md) · [Igbo](../ig-NG/README.md) · [Malagasy](../mg-MG/README.md) · [Kinyarwanda](../rw-RW/README.md) · [Soomaali](../so-SO/README.md) · [Kiswahili](../sw-KE/README.md) · [isiXhosa](../xh-ZA/README.md) · [Yorùbá](../yo-NG/README.md) · [isiZulu](../zu-ZA/README.md)
- **Asia:** [বাংলা](../bn/README.md) · [فارسی](../fa/README.md) · [עברית](../he/README.md) · [मराठी](../mr/README.md) · [தமிழ்](../ta/README.md) · [తెలుగు](../te/README.md) · [ไทย](../th/README.md) · [اردو](../ur/README.md) · [Bahasa Melayu](../ms/README.md) · [Filipino](../fil/README.md)
- **Balkans:** [Bosanski](../bs/README.md) · [Hrvatski](../hr/README.md) · [Српски](../sr/README.md)

</details>
<!-- translations:end -->

[README](../../../README.md) bahasa Inggris adalah versi resmi.

# Jenkins Script Library

[![CI](https://github.com/somethingwithproof/jenkins-script-library/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/somethingwithproof/jenkins-script-library/actions/workflows/ci.yml)
[![Quality Gate](https://sonarcloud.io/api/project_badges/measure?project=somethingwithproof_jenkins-script-library&metric=alert_status)](https://sonarcloud.io/summary/new_code?id=somethingwithproof_jenkins-script-library)
[![Release](https://img.shields.io/github/v/release/somethingwithproof/jenkins-script-library)](https://github.com/somethingwithproof/jenkins-script-library/releases)
[![License](https://img.shields.io/badge/license-MIT-blue)](../../../LICENSE)
[![OpenSSF Scorecard](https://api.scorecard.dev/projects/github.com/somethingwithproof/jenkins-script-library/badge)](https://scorecard.dev/viewer/?uri=github.com/somethingwithproof/jenkins-script-library)

**Jalankan Jenkins layaknya sebuah produk, bukan tumpukan cuplikan Script Console.** Audit controller Anda, catat apa yang Anda build, cadangkan konfigurasi intinya, dan manfaatkan kapasitas spot, langsung dari sebuah `Jenkinsfile`.

`jenkins-script-library` memberi administrator Jenkins dan engineer platform 18 langkah Pipeline siap panggil dan lebih dari 25 skrip konsol, mencakup AWS, Azure, Google Cloud, Kubernetes, dan Oracle Cloud. Tidak ada yang perlu dikompilasi: arahkan Jenkins LTS terkini ke repositori ini dan mulailah memanggil langkahnya.

## Siap menyambut 2027

Jenkins [mengakhiri dukungan Java 21 pada September 2027](https://www.jenkins.io/doc/book/platform-information/support-policy-java/), dan [Helm 3 tidak mendapat rilis lagi setelah 10 Februari 2027](https://helm.sh/blog/helm-v3-end-of-life). Selangkah lebih maju untuk keduanya:

- **Temukan Java usang sebelum merusak proses upgrade.** `auditJavaRuntimes` memeriksa controller dan setiap agen yang terhubung terhadap kebijakan dukungan Jenkins.
- **Ketahui persis apa yang dijalankan controller Anda.** `controllerSbom` menulis inventaris CycloneDX berisi inti Jenkins dan setiap plugin, beserta peringatan keamanan yang diterbitkan untuk versi tersebut.
- **Tunjukkan asal artefak Anda.** `buildProvenance` menghitung hash artefak yang diarsipkan di controller dan menulis provenance SLSA v1 yang belum ditandatangani, siap untuk Anda tandatangani.
- **Beralih ke Helm 4.** `helmDeploy.setup()` memasangnya di agen build, dan Anda tetap bisa menyebut versi 3.x selama bermigrasi.

## Mulai cepat

1. Di **Manage Jenkins > System > Global Trusted Pipeline Libraries**, tambahkan pustaka bernama `jenkins-script-library` dengan URL Git `https://github.com/somethingwithproof/jenkins-script-library.git` dan versi default `main`.
2. Jalankan Pipeline ini. Anda akan mendapat laporan kesehatan pertama tanpa mengubah pengaturan controller apa pun.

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

Build mengarsipkan inventaris lengkap sebagai `jenkins-controller.cdx.json`.

> [!IMPORTANT]
> Untuk saat ini, gunakan `main` atau SHA commit. Tag `v1.0.0` hanya memiliki 7 dari 18 langkah dan tidak memiliki satu pun fitur 2027.

## Yang bisa Anda lakukan

- **Kunci controller**: audit keamanan, pemeriksaan penyimpangan plugin terhadap manifes, dan pemindaian kerentanan berdasarkan peringatan resmi Jenkins.
- **Pulihkan dengan percaya diri**: pencadangan pengaturan inti, kredensial, pengguna, job, node, dan plugin, pemulihan selektif dengan pratinjau, serta salinan setiap berkas yang digantikan saat pemulihan.
- **Pangkas biaya cloud**: estimasi biaya, anggaran, dan alokasi, ditambah `provisionSpot` untuk meminta kapasitas yang dapat diinterupsi dan `withSpotAgent` untuk menjalankan build hanya di agen yang terverifikasi dapat diinterupsi.
- **Jinakkan job yang menjamur**: buat job dari templat, salin, arsipkan, audit, dan nonaktifkan job tersebut, serta temukan dependensi melingkar.
- **Percepat pipeline**: waktu tiap stage, hambatan, tren dan anomali, serta keluaran Prometheus untuk data waktu yang Anda catat.
- **Rilis dengan Helm**: lint dan deploy chart dengan argumen yang tervalidasi dan sudah di-escape untuk shell.
- **Hidupkan kembali agen**: pemeriksaan kesehatan sekali jalan yang dapat menyambungkan ulang agen offline, tanpa thread latar belakang.

### Keterbatasan yang diketahui

- **Kredensial**: `rotateCredentials` hanya dapat merotasi kata sandi dan teks rahasia. Hanya kredensial sistem di domain global yang dicakup; kredensial folder dan domain lain tidak disertakan. Build hanya dapat mencantumkan daftar kredensial, kecuali administrator mengizinkan lebih.
- **Biaya**: angkanya adalah estimasi kasar dari harga bawaan untuk AWS, Azure, Google Cloud, dan Kubernetes. Pengoptimal merencanakan perubahan tetapi tidak menerapkannya.
- **Pencadangan**: riwayat build dan pengaturan global sebagian besar plugin tidak disertakan. Cadangan bawaan dapat mendekripsi kredensial Anda, jadi lindungi seperti kata sandi. Pemulihan langsung menulis kecuali Anda meminta pratinjau. Build tidak dapat mencadangkan atau memulihkan kecuali administrator mengizinkannya.
- **Helm**: kirim nilai sensitif melalui berkas values. `setValues` muncul di log build sebagai bagian dari perintah. Dry run mencetak Secret yang didefinisikan sebagai hook Helm secara lengkap di log build.

## Diuji pada Jenkins sungguhan

Jenkins menjalankan shared library dengan Groovy 2.4 miliknya sendiri, sehingga kode yang berhasil dikompilasi saat build masih bisa gagal di controller. Karena itu, setiap pull request ke `main` dijalankan pada controller Jenkins sungguhan di Java 25, dengan pengujian unit pada Java 21 dan 25.

## Dokumentasi

Dokumentasi lengkap tersedia dalam bahasa Inggris.

- [Semua langkah Pipeline](../../../README.md#shared-library-pipeline-steps-vars)
- [Skrip konsol](../../../docs/scripts.md)
- [Panduan rantai pasok](../../../docs/supply-chain.md)
- [Build dan pengujian](../../../docs/testing.md)
- [Panduan upgrade](../../../docs/upgrading.md)
- [Catatan perubahan](../../../CHANGELOG.md)

## Berkontribusi

Kontribusi sangat diterima! Harap ikuti [Panduan Kontribusi](../../../CONTRIBUTING.md) kami.

## Keamanan

Untuk masalah keamanan, silakan tinjau [Kebijakan Keamanan](../../../SECURITY.md) kami.

## Lisensi

Proyek ini dilisensikan di bawah Lisensi MIT - lihat berkas [LICENSE](../../../LICENSE) untuk rinciannya.
