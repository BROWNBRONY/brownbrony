# TCP通信による車両クラウドプラットフォーム

車両端末とクラウド間でカスタムTCPプロトコルによる双方向通信を行い、準静的パラメータ、カスタムデータ、ハートビート（オンライン状態）、およびシステムログを管理・可視化するプラットフォームです。

- **作成者**: brownbrony
- **作成日**: 2025/05/28（設計仕様書 初版・第1版）/ 2025/06/25（単体テスト報告書 v1）

---

## プロジェクト概要

IoT技術の進展に伴い、車両の運行状況やセンサー情報、位置情報などのリアルタイムデータの価値が高まっています。本プロジェクトでは、車両とクラウド間で信頼性の高い双方向通信を実現し、収集したデータを管理・可視化することを目的としています。

### 主な目標・機能

1. **TCP通信およびプロトコル処理**
   - Nettyフレームワークを用いたTCPサーバー（`TcpServer` / `ServerHandler`）およびクライアント（`TcpClient` / `ClientHandler`）の実装
   - 固定長ヘッダ（先頭15バイト）と可変長データボディから成るカスタムTCPプロトコルの解析・組立（`ProtocolParser`、`ByteConverter`、`TimeUtils`、`ProtocolConstants`）
2. **データ管理**
   - 車両から受信した「準静的パラメータ」および「カスタムデータ」のデータベース永続化（MyBatis / MySQL）
   - クラウドから車両へのカスタム下りデータ送信の指示・管理
   - 車両からのハートビートをメモリ上（`ConcurrentHashMap`）でリアルタイム管理し、タイムアウト判定を実施
3. **Webインターフェイス（Thymeleaf）**
   - 準静的パラメータ一覧表示（`GET /static-data`）
   - カスタム上り・下りデータ履歴表示および新規下りデータ送信（`GET /custom-data`、`POST /send-custom-data`）
   - システムログ閲覧（`GET /log-page`、`logs/application.log`）

---

## システムアーキテクチャ

責務の分離と拡張性を重視した階層型アーキテクチャを採用しています。

- **プレゼンテーション層（Controller）**: Spring MVC を用いて HTTP リクエストを処理し、ビジネス層のサービスを呼び出して Web ページを表示（`CustomDataController`、`LogController`、`StaticDataController`）
- **ビジネスロジック層（Service）**: ビジネスルールを実装し、データ永続化や TCP 通信のトリガーを調整（`CustomDataServiceImpl`、`VehicleStaticServiceImpl`、`HeartbeatServiceImpl`）
- **データアクセス層（Mapper/Repository）**: MyBatis を利用して MySQL データベースとの CRUD 操作を抽象化（`CustomDataMapper`、`VehicleStaticMapper`）
- **TCP通信層（TCP/Netty）**: Netty フレームワークを用いて Web アプリケーションとは独立したスレッドで TCP 通信を処理
- **ドメイン層（Entity）**: システムのオブジェクトを定義（`VehicleStatic`、`CustomData`、`Heartbeat`）
- **ユーティリティ層（Util）**: バイト配列変換、タイムスタンプ変換、プロトコル定数・解析処理（`ProtocolParser`、`ByteConverter`、`TimeUtils`、`ProtocolConstants`）

---

## TCP データカテゴリ仕様

| カテゴリ ID（16進） | カテゴリ名 | 説明 |
| :--- | :--- | :--- |
| `0x34` | `VEH2CLOUD_INH` | 車両からクラウドへの準静的パラメータ上り |
| `0x35` | `CLOUD2VEH_INH_RES` | クラウドから車両への準静的パラメータ応答 |
| `0x19` | `TEST_UP` | 車両からクラウドへのカスタムデータ上り |
| `0x20` | `TEST_DOWN` | クラウドから車両へのカスタムデータ下り |
| `0x0C` | `HEARTBEAT` | 車両からクラウドへの心拍 |
| `0x0D` | `HEARTBEAT_RES` | クラウドから車両への心拍応答 |

---

## データベース設計

第三正規形（3NF）を原則とし、各テーブルに自動採番の代理主キー（`BIGINT` `id`）を設定しています。

### 1. 準静的パラメータテーブル（`vehicle_cloud_inh`）
車両接続時に送信される初期情報・準静的パラメータとクラウドからの応答情報を格納するマスターテーブルです。
- 主なカラム: `id` (PK), `vehicle_id` (CHAR(8), UNI), `sw_version_length`, `sw_version`, `hw_version_length`, `hw_version`, `ad_version_length`, `ad_version`, `com_type`, `pos_confidence`, `time_sync`, `gnss_type` (IDX), `userdefined_data_length`, `userdefined_data`, `seq` (UNI), `res`, `create_time` (IDX)

### 2. カスタムデータテーブル（`custom_data`）
車両端末とクラウド間で送受信されるカスタムデータ（`0: 上り（車両→クラウド）`、`1: 下り（クラウド→車両）`）をトランザクションデータとして格納します。
- 主なカラム: `id` (PK), `vehicle_id` (CHAR(8), IDX), `direction`, `data_len`, `data`, `create_time`

---

## デプロイ環境と手順

### 動作環境
- **サーバーサイド**: Spring Boot（Java 17 / OpenJDK 17 または Oracle JDK 17、内蔵 Tomcat）
- **データベース**: MySQL 8.0
- **対応OS**:
  - Linux: Ubuntu 22.04 LTS
  - Windows: Windows 10/11

### デプロイ手順（概要）
1. **ビルド**: `target/vehicle-cloud-platform-1.0.0.jar` を作成します。
2. **ファイル転送**: Linux は `scp` や `rsync`、Windows はエクスプローラーまたは `WinSCP` でサーバーへ転送します。
3. **設定ファイル配置**: JAR と同じ場所に `application.yml` を配置し、データベース接続情報を設定します。
4. **データベース初期化**: MySQL クライアントで初期化 SQL スクリプト（`inti.sql`）を実行します。
5. **アプリケーション起動**: `java -jar vehicle-cloud-platform-1.0.0.jar` で起動します。
6. **バックグラウンド実行・サービス化**: Linux では `nohup` や `systemd`、Windows では `start /b` や `nssm` を利用します。

---

## テストカバレッジ概要（単体テスト報告書 v1）

- **命令カバレッジ（Instruction Coverage）**: 96%
- **分岐カバレッジ（Branch Coverage）**: 75%
- **行カバレッジ（Line Coverage）**: 約88%

※ `com.web.vehiclecloud.constants` パッケージは定数クラスのみで構成されており、Java の仕様上 `final static` 定数はテストやカバレッジツールでカウントされないため、0% と表示されるのは正常です。
