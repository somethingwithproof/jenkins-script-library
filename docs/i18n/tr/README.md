<!-- translations:start -->
**Languages:** [English](../../../README.md) · **Türkçe** · [Deutsch](../de/README.md) · [Español](../es/README.md) · [Français](../fr/README.md) · [Português (BR)](../pt-BR/README.md) · [Русский](../ru/README.md) · [日本語](../ja/README.md) · [한국어](../ko/README.md) · [简体中文](../zh-CN/README.md) · [العربية](../ar/README.md) · [हिन्दी](../hi/README.md)

<details>
<summary>All 48 languages (Tier 1, Africa, Asia, Balkans)</summary>

- **Tier 1:** [English](../../../README.md) · [Deutsch](../de/README.md) · [Español](../es/README.md) · [Français](../fr/README.md) · [Italiano](../it/README.md) · [Português (BR)](../pt-BR/README.md) · [Nederlands](../nl/README.md) · [Русский](../ru/README.md) · [Українська](../uk/README.md) · [日本語](../ja/README.md) · [한국어](../ko/README.md) · [简体中文](../zh-CN/README.md) · [繁體中文](../zh-TW/README.md) · [العربية](../ar/README.md) · [हिन्दी](../hi/README.md) · [Polski](../pl/README.md) · **Türkçe** · [Svenska](../sv/README.md) · [Tiếng Việt](../vi/README.md) · [Bahasa Indonesia](../id/README.md)
- **Africa:** [Afrikaans](../af-ZA/README.md) · [አማርኛ](../am-ET/README.md) · [العربية (مصر)](../ar-EG/README.md) · [العربية (المغرب)](../ar-MA/README.md) · [Français (Maroc)](../fr-MA/README.md) · [Français (Sénégal)](../fr-SN/README.md) · [Hausa](../ha-NG/README.md) · [Igbo](../ig-NG/README.md) · [Malagasy](../mg-MG/README.md) · [Kinyarwanda](../rw-RW/README.md) · [Soomaali](../so-SO/README.md) · [Kiswahili](../sw-KE/README.md) · [isiXhosa](../xh-ZA/README.md) · [Yorùbá](../yo-NG/README.md) · [isiZulu](../zu-ZA/README.md)
- **Asia:** [বাংলা](../bn/README.md) · [فارسی](../fa/README.md) · [עברית](../he/README.md) · [मराठी](../mr/README.md) · [தமிழ்](../ta/README.md) · [తెలుగు](../te/README.md) · [ไทย](../th/README.md) · [اردو](../ur/README.md) · [Bahasa Melayu](../ms/README.md) · [Filipino](../fil/README.md)
- **Balkans:** [Bosanski](../bs/README.md) · [Hrvatski](../hr/README.md) · [Српски](../sr/README.md)

</details>
<!-- translations:end -->

İngilizce [README](../../../README.md) geçerli sürümdür.

# Jenkins Script Library

[![CI](https://github.com/somethingwithproof/jenkins-script-library/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/somethingwithproof/jenkins-script-library/actions/workflows/ci.yml)
[![Quality Gate](https://sonarcloud.io/api/project_badges/measure?project=somethingwithproof_jenkins-script-library&metric=alert_status)](https://sonarcloud.io/summary/new_code?id=somethingwithproof_jenkins-script-library)
[![Release](https://img.shields.io/github/v/release/somethingwithproof/jenkins-script-library)](https://github.com/somethingwithproof/jenkins-script-library/releases)
[![License](https://img.shields.io/badge/license-MIT-blue)](../../../LICENSE)
[![OpenSSF Scorecard](https://api.scorecard.dev/projects/github.com/somethingwithproof/jenkins-script-library/badge)](https://scorecard.dev/viewer/?uri=github.com/somethingwithproof/jenkins-script-library)

**Jenkins'i bir Script Console kod parçacığı yığını gibi değil, bir ürün gibi çalıştırın.** Controller'ınızı denetleyin, ne derlediğinizi kayda geçirin, temel yapılandırmasını yedekleyin ve spot kapasiteyi işe koşun; hepsi doğrudan bir `Jenkinsfile` içinden.

`jenkins-script-library`, Jenkins yöneticilerine ve platform mühendislerine AWS, Azure, Google Cloud, Kubernetes ve Oracle Cloud'u kapsayan, çağrılmaya hazır 18 Pipeline adımı ve 25'ten fazla konsol betiği sunar. Derlenecek bir şey yok: güncel bir Jenkins LTS'i bu depoya yönlendirin ve adımları çağırmaya başlayın.

## 2027'ye hazır

Jenkins [Java 21 desteğini Eylül 2027'de sonlandırıyor](https://www.jenkins.io/doc/book/platform-information/support-policy-java/) ve [Helm 3 için 10 Şubat 2027'den sonra sürüm yayımlanmayacak](https://helm.sh/blog/helm-v3-end-of-life). İkisinin de önüne geçin:

- **Eski Java sürümlerini bir yükseltmeyi bozmadan önce bulun.** `auditJavaRuntimes`, controller'ı ve bağlı her agent'ı Jenkins destek politikasına göre kontrol eder.
- **Controller'ınızın tam olarak ne çalıştırdığını bilin.** `controllerSbom`, Jenkins core'un ve her plugin'in CycloneDX envanterini, bu sürümler için yayımlanmış güvenlik duyurularıyla birlikte yazar.
- **Artifact'lerinizin nereden geldiğini gösterin.** `buildProvenance`, arşivlenmiş artifact'lerin hash'ini controller üzerinde hesaplar ve imzalamanıza hazır, imzasız SLSA v1 provenance yazar.
- **Helm 4'e geçin.** `helmDeploy.setup()` onu build agent'ına kurar; geçiş sırasında yine de bir 3.x sürümü belirtebilirsiniz.

## Hızlı başlangıç

1. **Manage Jenkins > System > Global Trusted Pipeline Libraries** bölümünde, Git URL'si `https://github.com/somethingwithproof/jenkins-script-library.git` ve varsayılan sürümü `main` olan `jenkins-script-library` adlı bir kütüphane ekleyin.
2. Bu Pipeline'ı çalıştırın. Size ilk sağlık raporunuzu verir ve hiçbir controller ayarını değiştirmez.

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

Build, envanterin tamamını `jenkins-controller.cdx.json` olarak arşivler.

> [!IMPORTANT]
> Şimdilik `main` dalını veya bir commit SHA'sını kullanın. `v1.0.0` etiketinde 18 adımın yalnızca 7'si var ve 2027 özelliklerinin hiçbiri yok.

## Neler yapabilirsiniz

- **Controller'ı sıkıca koruyun**: güvenlik denetimleri, bir manifeste karşı plugin sapması kontrolleri ve Jenkins'in kendi güvenlik duyurularına dayanan zafiyet taramaları.
- **Güvenle kurtarın**: temel ayarların, kimlik bilgilerinin, kullanıcıların, işlerin, düğümlerin ve plugin'lerin yedekleri, önizlemeli seçmeli geri yükleme ve geri yüklemenin değiştirdiği her dosyanın kopyası.
- **Bulut harcamasını kısın**: maliyet tahminleri, bütçeler ve dağılımlar; ayrıca kesintiye uğrayabilir kapasite istemek için `provisionSpot` ve build'leri yalnızca kesintiye uğrayabilir olduğu doğrulanmış agent'larda çalıştırmak için `withSpotAgent`.
- **İş kalabalığını dizginleyin**: şablonlardan iş oluşturun; bu işleri kopyalayın, arşivleyin, denetleyin ve devre dışı bırakın; döngüsel bağımlılıkları bulun.
- **Pipeline'ları hızlandırın**: aşama süreleri, darboğazlar, eğilimler ve anormallikler, ayrıca kaydettiğiniz süreler için Prometheus çıktısı.
- **Helm ile yayına alın**: chart'ları doğrulanmış ve shell için kaçışlanmış argümanlarla lint edin ve dağıtın.
- **Agent'ları geri getirin**: çevrimdışı agent'ları yeniden bağlayabilen, arka plan iş parçacığı kullanmayan tek geçişli sağlık kontrolleri.

### Bilinen sınırlamalar

- **Kimlik bilgileri**: `rotateCredentials` yalnızca parolaları ve gizli metinleri döndürebilir (rotasyon). Yalnızca genel (global) alandaki sistem kimlik bilgileri kapsanır; klasör kimlik bilgileri ve diğer alanlar dahil edilmez. Bir yönetici daha fazlasına izin vermedikçe build'ler kimlik bilgilerini yalnızca listeleyebilir.
- **Maliyetler**: rakamlar AWS, Azure, Google Cloud ve Kubernetes için yerleşik fiyatlardan çıkarılan kaba tahminlerdir. Optimizer değişiklikleri planlar ama uygulamaz.
- **Yedekler**: build geçmişi ve çoğu plugin'in genel ayarları dahil değildir. Varsayılan bir yedekle kimlik bilgilerinizin şifresi çözülebilir; bu yüzden onu bir parola gibi koruyun. Önizleme istemediğiniz sürece geri yükleme hemen yazar. Bir yönetici izin vermedikçe build'ler yedekleme veya geri yükleme yapamaz.
- **Helm**: hassas değerleri bir values dosyasıyla verin. `setValues`, komutun parçası olarak build log'unda görünür. Dry run, Helm hook olarak tanımlanan Secret'ları build log'una eksiksiz yazdırır.

## Gerçek bir Jenkins üzerinde test edildi

Jenkins, paylaşımlı kütüphaneleri kendi Groovy 2.4 sürümüyle çalıştırır; bu yüzden bir build'de derlenen kod controller üzerinde yine de hata verebilir. Bu nedenle `main` dalına açılan her pull request, Java 25 üzerindeki canlı bir Jenkins controller'ında çalıştırılır; birim testleri ise Java 21 ve 25 üzerinde koşar.

## Belgeler

Ayrıntılı belgeler İngilizcedir.

- [Tüm Pipeline adımları](../../../README.md#shared-library-pipeline-steps-vars)
- [Konsol betikleri](../../../docs/scripts.md)
- [Tedarik zinciri rehberi](../../../docs/supply-chain.md)
- [Derleme ve test](../../../docs/testing.md)
- [Yükseltme rehberi](../../../docs/upgrading.md)
- [Değişiklik günlüğü](../../../CHANGELOG.md)

## Katkıda Bulunma

Katkılarınızı memnuniyetle karşılıyoruz! Lütfen [Katkıda Bulunma Kılavuzumuzu](../../../CONTRIBUTING.md) izleyin.

## Güvenlik

Güvenlikle ilgili endişeleriniz için lütfen [Güvenlik Politikamızı](../../../SECURITY.md) inceleyin.

## Lisans

Bu proje MIT Lisansı altında lisanslanmıştır - ayrıntılar için [LICENSE](../../../LICENSE) dosyasına bakın.
