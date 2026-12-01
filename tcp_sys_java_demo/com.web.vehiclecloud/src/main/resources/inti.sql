-- 車両クラウドプラットフォーム データベース初期化スクリプト

CREATE DATABASE IF NOT EXISTS vehicle_system CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE vehicle_system;

-- テーブル1：準静的パラメータおよび応答テーブル

DROP TABLE IF EXISTS vehicle_cloud_inh;
CREATE TABLE vehicle_cloud_inh (
    id BIGINT AUTO_INCREMENT COMMENT '自動増分主キー',
    vehicle_id CHAR(8) NOT NULL COMMENT '車両ID（8桁文字列、必須）',
    sw_version_length TINYINT COMMENT '車載端末ソフトウェアバージョン長（0-255、255=未取得）',
    sw_version VARCHAR(255) COMMENT '車載端末ソフトウェアバージョン（sw_version_lengthで定義）',
    hw_version_length TINYINT COMMENT '自動運転システムハードウェアバージョン長（0-255、255=未取得）',
    hw_version VARCHAR(255) COMMENT '自動運転システムハードウェアバージョン（hw_version_lengthで定義）',
    ad_version_length TINYINT COMMENT '自動運転システムソフトウェアバージョン長（0-255、255=未取得）',
    ad_version VARCHAR(255) COMMENT '自動運転システムソフトウェアバージョン（ad_version_lengthで定義）',
    com_type TINYINT COMMENT '無線通信方式（0=4G、1=5G、2=DSRC、3=その他、255=デフォルト）',
    pos_confidence TINYINT COMMENT '測位精度（列挙値、D.1表参照）',
    time_sync TINYINT COMMENT '時刻同期方式（0=不明、1=PTP、2=GNSS、3=LAN NTP、4=インターネットNTP、5=その他、255=デフォルト）',
    gnss_type TINYINT NOT NULL COMMENT '座標系タイプ（0=GCJ02、1=CGCS2000、2=WGS84、3=カスタム、必須）',
    userdefined_data_length TINYINT COMMENT 'ユーザー定義フィールド長（0-255、255=未設定）',
    userdefined_data VARCHAR(512) COMMENT 'ユーザー定義データ内容（16進文字列、userdefined_data_lengthで定義）',
    seq BIGINT COMMENT 'メッセージシーケンス番号（下り必須、クラウド側一意、[0...2^64-1]、上りはNULL可）',
    res TINYINT COMMENT '応答結果（0=確認、1=失敗、2=メッセージエラー、3=未対応、上りはNULL可）',
    create_time DATETIME(3) DEFAULT CURRENT_TIMESTAMP(3) COMMENT '報告時刻（UTC+8、ミリ秒精度）',
    PRIMARY KEY (id),
    UNIQUE KEY uniq_vehicle_id_seq (vehicle_id, seq),
    INDEX idx_gnss_type (gnss_type),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB CHARSET=utf8mb4 COMMENT='準静的パラメータおよび応答テーブル（上り13項目＋下り2項目、計15項目）';

-- テーブル2：カスタム上下データテーブル

DROP TABLE IF EXISTS custom_data;
CREATE TABLE custom_data (
    id BIGINT AUTO_INCREMENT COMMENT '自動増分主キー',
    vehicle_id CHAR(8) NOT NULL COMMENT '車両ID（8桁文字列、必須）',
    direction TINYINT NOT NULL COMMENT 'データ方向（0=上り、1=下り）',
    data_len SMALLINT NOT NULL COMMENT 'データ長（0-2048バイト、0はデータなし）',
    data VARCHAR(128) COMMENT 'データ内容（最大128文字）',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '作成時刻（UTC+8）',
    PRIMARY KEY (id),
    INDEX idx_vehicle_id_direction (vehicle_id, direction)
) ENGINE=InnoDB CHARSET=utf8mb4 COMMENT='カスタム上下データテーブル（上り/下り共通、3コア項目＋方向識別）';

-- テストデータ挿入
INSERT INTO vehicle_cloud_inh (
    vehicle_id, sw_version_length, sw_version, hw_version_length, hw_version, ad_version_length, ad_version,
    com_type, pos_confidence, time_sync, gnss_type, userdefined_data_length, userdefined_data, seq, res
) VALUES (
    'V0000001', 10, 'V2.3.5', 8, 'H1.2.0', 12, 'AD_20250601', 1, 2, 4, 0, 6, '010203040506', NULL, NULL
);

INSERT INTO vehicle_cloud_inh (
    vehicle_id, seq, res, create_time, gnss_type
) VALUES (
    'V0000001', 10001, 0, NOW(), 0
);

INSERT INTO custom_data (
    vehicle_id, direction, data_len, data
) VALUES (
    'V0000001', 0, 0, NULL
);

INSERT INTO custom_data (
    vehicle_id, direction, data_len, data
) VALUES (
    'V0000001', 1, 4, UNHEX('54455354')
);

-- テーブル構造・データ確認
-- DESC vehicle_cloud_inh;
-- DESC custom_data;
-- SELECT * FROM vehicle_cloud_inh;
-- SELECT * FROM custom_data;