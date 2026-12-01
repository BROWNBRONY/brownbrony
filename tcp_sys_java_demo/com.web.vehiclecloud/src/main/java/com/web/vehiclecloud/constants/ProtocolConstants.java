package com.web.vehiclecloud.constants;

/**
 * 通信プロトコルで使用される定数を定義するクラス。
 * これらの定数はパケット構造、データタイプ識別、バージョン管理などに利用される。
 */
public class ProtocolConstants {
    /** パケットの先頭を識別するフラグバイト。固定値0xF2 */
    public static final byte FLAG = (byte) 0xF2;

    /** パケットヘッダの固定長（バイト）。この長さはプロトコル仕様に基づく */
    public static final int HEADER_LENGTH = 15;

    /** データセグメントの最大長（バイト）。3バイトで表現可能な最大値（2^24-2） */
    public static final int MAX_DATA_LENGTH = 16777214;

    /** 車両からクラウドへの準静的パラメータデータを示すカテゴリID */
    public static final int VEH2CLOUD_INH = 0x34;

    /** クラウドから車両への準静的パラメータ応答データを示すカテゴリID */
    public static final int CLOUD2VEH_INH_RES = 0x35;

    /** カスタムデータ（車両→クラウド方向）を示すカテゴリID */
    public static final int TEST_UP = 0x19;

    /** カスタムデータ（クラウド→車両方向）を示すカテゴリID */
    public static final int TEST_DOWN = 0x20;

    /** ハートビート（接続確認）パケットを示すカテゴリID */
    public static final int HEARTBEAT = 0x0C;

    /** ハートビート応答パケットを示すカテゴリID */
    public static final int HEARTBEAT_RES = 0x0D;

    /** 現在使用中のプロトコルバージョン。互換性管理に使用される */
    public static final int VERSION = 0x01;
}