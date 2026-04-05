# ddd-kotlin-clinic

「Kotlinで学ぶドメイン駆動設計 — Spring Bootで実装するDDDの実践ガイド」のコンパニオンリポジトリです。

病院予約・診察スケジューリングシステムを題材に、DDD（Domain-Driven Design）のパターンをKotlin + Spring Boot 4.0で実装しています。章を追うごとにドメイン概念が追加され、コードが発展します。

## 技術スタック

| 項目 | バージョン |
|------|---------|
| Kotlin | 2.2.0 |
| Spring Boot | 4.0.5 |
| Java | 21 LTS |
| Jakarta EE | 10 |
| Hibernate | 7.x |

## モジュール構成

```
ddd-kotlin-clinic/
├── scheduling/      # 予約管理 Bounded Context（主要モジュール）
├── notification/    # 通知 Bounded Context
├── billing/         # 請求 Bounded Context
└── before/          # 第1章: DDD適用前のアンチパターン例
```

## 章とコードの対応

| 章 | タイトル | 主要ファイル |
|----|---------|------------|
| 第3章 | Value Object（値オブジェクト） | `TimeRange.kt`, `DoctorId.kt`, `AppointmentStatus.kt`, `Money.kt` |
| 第4章 | Entity（エンティティ） | `Appointment.kt`, `AppointmentId.kt`, `JpaAppointmentEntity.kt`, `AppointmentMapper.kt` |
| 第5章 | Aggregate（集約） | `DaySchedule.kt`, `TimeSlot.kt` |
| 第6章 | Repository（リポジトリ） | `DayScheduleRepository.kt`, `DayScheduleRepositoryImpl.kt`, `InMemoryDayScheduleRepository.kt` |
| 第7章 | Domain Service / Application Service | `AvailabilityChecker.kt`, `BookAppointmentUseCase.kt`, `ArchitectureTest.kt` |
| 第8章 | Domain Event（ドメインイベント） | `AppointmentEvent.kt`, `AppointmentNotificationListener.kt` |
| 第9章 | Bounded Context | `BillingAppointmentAdapter.kt` |
| 第10章 | レイヤードアーキテクチャ | `AppointmentController.kt` |

## パッケージ構造（scheduling モジュール）

```
scheduling/
└── src/main/kotlin/com/example/clinic/scheduling/
    ├── domain/
    │   ├── model/          # Entity / Value Object / Aggregate / Repository interface
    │   ├── service/        # Domain Service
    │   └── event/          # Domain Event
    ├── application/        # Application Service（ユースケース）
    ├── infrastructure/
    │   └── jpa/            # JPA Entity / Spring Data Repository / Mapper
    └── presentation/       # REST Controller
```

## 設計の要点

### Value Object と Kotlin

- `data class`: `TimeRange`、`Money` などの複数プロパティを持つ値オブジェクト
- `@JvmInline value class`: `DoctorId`、`PatientId` などのID型（ゼロコスト抽象化）
- `sealed class` / `sealed interface`: `AppointmentStatus`、`AppointmentEvent`（網羅的な型チェック）

### JPA との統合

- ドメイン層の `Appointment` と インフラ層の `JpaAppointmentEntity` を**別クラス**に分離
- `AttributeConverter` で `@JvmInline value class` と JPA の非互換を解決
- `Mapper` でドメインオブジェクトと JPA Entity を相互変換

### 集約の境界

- `DaySchedule` が Aggregate Root（集約ルート）
- `TimeSlot`、`Appointment` は内部 Entity（`internal` メソッドで保護）
- 集約間は ID（`DoctorId`、`PatientId`）で参照

### 依存の方向

```
Presentation → Application → Domain ← Infrastructure
```

ドメイン層はフレームワークのアノテーションを一切含まない純粋な Kotlin コード。

## ビルド方法

```bash
./gradlew build
```

## テスト実行

```bash
# 全テスト
./gradlew test

# scheduling モジュールのみ
./gradlew :scheduling:test
```

## 関連リンク

- 書籍: [Kotlinで学ぶドメイン駆動設計 — Spring Bootで実装するDDDの実践ガイド](https://www.amazon.co.jp/dp/B0CXMVSTMZ)
- 著者: 森川 陽介
