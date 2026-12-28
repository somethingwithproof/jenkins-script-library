<!-- translations:start -->
**Languages:** [English](../../../README.md) · **Tiếng Việt** · [Deutsch](../de/README.md) · [Español](../es/README.md) · [Français](../fr/README.md) · [Português (BR)](../pt-BR/README.md) · [Русский](../ru/README.md) · [日本語](../ja/README.md) · [한국어](../ko/README.md) · [简体中文](../zh-CN/README.md) · [العربية](../ar/README.md) · [हिन्दी](../hi/README.md)

<details>
<summary>All 48 languages (Tier 1, Africa, Asia, Balkans)</summary>

- **Tier 1:** [English](../../../README.md) · [Deutsch](../de/README.md) · [Español](../es/README.md) · [Français](../fr/README.md) · [Italiano](../it/README.md) · [Português (BR)](../pt-BR/README.md) · [Nederlands](../nl/README.md) · [Русский](../ru/README.md) · [Українська](../uk/README.md) · [日本語](../ja/README.md) · [한국어](../ko/README.md) · [简体中文](../zh-CN/README.md) · [繁體中文](../zh-TW/README.md) · [العربية](../ar/README.md) · [हिन्दी](../hi/README.md) · [Polski](../pl/README.md) · [Türkçe](../tr/README.md) · [Svenska](../sv/README.md) · **Tiếng Việt** · [Bahasa Indonesia](../id/README.md)
- **Africa:** [Afrikaans](../af-ZA/README.md) · [አማርኛ](../am-ET/README.md) · [العربية (مصر)](../ar-EG/README.md) · [العربية (المغرب)](../ar-MA/README.md) · [Français (Maroc)](../fr-MA/README.md) · [Français (Sénégal)](../fr-SN/README.md) · [Hausa](../ha-NG/README.md) · [Igbo](../ig-NG/README.md) · [Malagasy](../mg-MG/README.md) · [Kinyarwanda](../rw-RW/README.md) · [Soomaali](../so-SO/README.md) · [Kiswahili](../sw-KE/README.md) · [isiXhosa](../xh-ZA/README.md) · [Yorùbá](../yo-NG/README.md) · [isiZulu](../zu-ZA/README.md)
- **Asia:** [বাংলা](../bn/README.md) · [فارسی](../fa/README.md) · [עברית](../he/README.md) · [मराठी](../mr/README.md) · [தமிழ்](../ta/README.md) · [తెలుగు](../te/README.md) · [ไทย](../th/README.md) · [اردو](../ur/README.md) · [Bahasa Melayu](../ms/README.md) · [Filipino](../fil/README.md)
- **Balkans:** [Bosanski](../bs/README.md) · [Hrvatski](../hr/README.md) · [Српски](../sr/README.md)

</details>
<!-- translations:end -->

[README](../../../README.md) tiếng Anh là phiên bản chính thức.

# Thư viện Script Jenkins

[![CI](https://github.com/somethingwithproof/jenkins-script-library/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/somethingwithproof/jenkins-script-library/actions/workflows/ci.yml)
[![Quality Gate](https://sonarcloud.io/api/project_badges/measure?project=somethingwithproof_jenkins-script-library&metric=alert_status)](https://sonarcloud.io/summary/new_code?id=somethingwithproof_jenkins-script-library)
[![Release](https://img.shields.io/github/v/release/somethingwithproof/jenkins-script-library)](https://github.com/somethingwithproof/jenkins-script-library/releases)
[![License](https://img.shields.io/badge/license-MIT-blue)](../../../LICENSE)
[![OpenSSF Scorecard](https://api.scorecard.dev/projects/github.com/somethingwithproof/jenkins-script-library/badge)](https://scorecard.dev/viewer/?uri=github.com/somethingwithproof/jenkins-script-library)

**Vận hành Jenkins như một sản phẩm, đừng như một đống đoạn mã Script Console.** Kiểm tra controller, ghi lại những gì bạn đã build, sao lưu cấu hình cốt lõi và tận dụng tài nguyên spot, tất cả ngay từ một `Jenkinsfile`.

`jenkins-script-library` mang đến cho quản trị viên Jenkins và kỹ sư nền tảng 18 bước Pipeline sẵn sàng để gọi và hơn 25 script console, hỗ trợ AWS, Azure, Google Cloud, Kubernetes và Oracle Cloud. Không cần biên dịch gì cả: chỉ cần trỏ một bản Jenkins LTS hiện hành tới kho mã này và bắt đầu gọi các bước.

## Sẵn sàng cho năm 2027

Jenkins [ngừng hỗ trợ Java 21 vào tháng 9 năm 2027](https://www.jenkins.io/doc/book/platform-information/support-policy-java/), còn [Helm 3 không có bản phát hành nào sau ngày 10 tháng 2 năm 2027](https://helm.sh/blog/helm-v3-end-of-life). Hãy đi trước cả hai:

- **Tìm ra Java lỗi thời trước khi nó làm hỏng việc nâng cấp.** `auditJavaRuntimes` đối chiếu controller và mọi agent đang kết nối với chính sách hỗ trợ của Jenkins.
- **Biết chính xác controller của bạn đang chạy gì.** `controllerSbom` ghi ra bản kiểm kê CycloneDX gồm lõi Jenkins và mọi plugin, kèm các khuyến cáo bảo mật đã công bố cho những phiên bản đó.
- **Chứng minh artifact của bạn đến từ đâu.** `buildProvenance` băm các artifact đã lưu trữ ngay trên controller và ghi ra provenance SLSA v1 chưa ký, sẵn sàng để bạn ký.
- **Chuyển sang Helm 4.** `helmDeploy.setup()` cài đặt nó trên build agent, và bạn vẫn có thể chỉ định phiên bản 3.x trong khi di chuyển.

## Bắt đầu nhanh

1. Trong **Manage Jenkins > System > Global Trusted Pipeline Libraries**, thêm một thư viện tên `jenkins-script-library` với Git URL `https://github.com/somethingwithproof/jenkins-script-library.git` và phiên bản mặc định `main`.
2. Chạy Pipeline sau. Bạn sẽ có báo cáo tình trạng đầu tiên mà không thay đổi bất kỳ thiết lập nào của controller.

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

Bản build lưu trữ toàn bộ bản kiểm kê dưới tên `jenkins-controller.cdx.json`.

> [!IMPORTANT]
> Hiện tại hãy dùng `main` hoặc một commit SHA. Thẻ `v1.0.0` chỉ có 7 trong số 18 bước và không có tính năng 2027 nào.

## Bạn có thể làm gì

- **Khóa chặt controller**: kiểm tra bảo mật, kiểm tra sai lệch plugin so với manifest và quét lỗ hổng dựa trên khuyến cáo của chính Jenkins.
- **Khôi phục đầy tự tin**: sao lưu thiết lập cốt lõi, thông tin xác thực, người dùng, job, node và plugin, khôi phục chọn lọc có xem trước, và giữ bản sao của mọi tệp bị thay thế khi khôi phục.
- **Cắt giảm chi phí đám mây**: ước tính chi phí, ngân sách và phân bổ, cùng với `provisionSpot` để yêu cầu tài nguyên có thể bị gián đoạn và `withSpotAgent` để chỉ chạy build trên các agent đã được xác minh là có thể bị gián đoạn.
- **Dẹp loạn job**: tạo job từ mẫu, sao chép, lưu trữ, kiểm tra và vô hiệu hóa chúng, đồng thời tìm ra các phụ thuộc vòng.
- **Tăng tốc pipeline**: thời gian từng stage, điểm nghẽn, xu hướng và bất thường, cùng đầu ra Prometheus cho các số đo thời gian bạn ghi lại.
- **Phát hành với Helm**: lint và triển khai chart với các đối số đã được kiểm tra hợp lệ và escape cho shell.
- **Đưa agent trở lại**: kiểm tra tình trạng một lượt, có thể kết nối lại các agent ngoại tuyến, không dùng luồng chạy nền.

### Hạn chế đã biết

- **Thông tin xác thực**: `rotateCredentials` chỉ có thể xoay vòng mật khẩu và văn bản bí mật. Chỉ thông tin xác thực hệ thống trong miền toàn cục (global domain) được xử lý; thông tin xác thực của thư mục và các miền khác không được đưa vào. Các build chỉ có thể liệt kê thông tin xác thực, trừ khi quản trị viên cho phép nhiều hơn.
- **Chi phí**: các con số chỉ là ước tính sơ bộ từ bảng giá tích hợp sẵn cho AWS, Azure, Google Cloud và Kubernetes. Trình tối ưu lập kế hoạch thay đổi nhưng không áp dụng chúng.
- **Sao lưu**: không bao gồm lịch sử build và thiết lập toàn cục của hầu hết plugin. Bản sao lưu mặc định có thể dùng để giải mã thông tin xác thực của bạn, vì vậy hãy bảo vệ nó như mật khẩu. Thao tác khôi phục ghi ngay lập tức trừ khi bạn yêu cầu xem trước. Các build không thể sao lưu hoặc khôi phục trừ khi quản trị viên cho phép.
- **Helm**: hãy truyền giá trị nhạy cảm qua tệp values. `setValues` xuất hiện trong log build như một phần của lệnh. Chạy thử (dry run) in đầy đủ các Secret được định nghĩa là Helm hook vào log build.

## Được kiểm thử trên Jenkins thật

Jenkins chạy thư viện dùng chung bằng Groovy 2.4 của riêng nó, nên mã biên dịch được khi build vẫn có thể lỗi trên controller. Vì vậy, mọi pull request vào `main` đều được chạy trên một Jenkins controller thật chạy Java 25, cùng kiểm thử đơn vị trên Java 21 và 25.

## Tài liệu

Tài liệu chi tiết được viết bằng tiếng Anh.

- [Tất cả các bước Pipeline](../../../README.md#shared-library-pipeline-steps-vars)
- [Script console](../../../docs/scripts.md)
- [Hướng dẫn chuỗi cung ứng](../../../docs/supply-chain.md)
- [Build và kiểm thử](../../../docs/testing.md)
- [Hướng dẫn nâng cấp](../../../docs/upgrading.md)
- [Nhật ký thay đổi](../../../CHANGELOG.md)

## Đóng góp

Mọi đóng góp đều được hoan nghênh! Vui lòng tuân theo [Hướng dẫn đóng góp](../../../CONTRIBUTING.md) của chúng tôi.

## Bảo mật

Đối với các vấn đề về bảo mật, vui lòng xem [Chính sách bảo mật](../../../SECURITY.md) của chúng tôi.

## Giấy phép

Dự án này được cấp phép theo Giấy phép MIT — xem tệp [LICENSE](../../../LICENSE) để biết chi tiết.
