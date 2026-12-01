package com.web.vehiclecloud.util;

import com.web.vehiclecloud.constants.ProtocolConstants;
import com.web.vehiclecloud.entity.CustomData;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

/**
 * プロトコルパケット解析ユーティリティクラス
 * 固定ヘッダとデータセグメントのパース（拆包）とパッケージング（组包）を担当する
 */
public class ProtocolParser {

    /**
     * プロトコル固定ヘッダの構造定義
     * ネットワーク通信時のプロトコルヘッダフィールドを保持する
     */
    public static class ProtocolHeader {
        public byte flag;          // プロトコル識別フラグ
        public int dataLen;       // データセグメントの長さ
        public int dataType;      // データ種別を示すタイプコード
        public int version;       // プロトコルバージョン
        public long timestamp;    // タイムスタンプ（ミリ秒）
        public int control;       // 制御フラグ（優先度と暗号化方式を含む）
        public int priority;      // メッセージ優先度（controlフラグの下位4ビット）
        public int encryptType;   // 暗号化方式（controlフラグの上位4ビット）

        public ProtocolHeader() {}

        /**
         * 制御フラグから優先度と暗号化方式を自動設定するコンストラクタ
         * @param flag プロトコル識別フラグ
         * @param dataLen データセグメント長
         * @param dataType データ種別
         * @param version プロトコルバージョン
         * @param timestamp タイムスタンプ
         * @param control 制御フラグ（優先度と暗号化方式を含む）
         */
        public ProtocolHeader(byte flag, int dataLen, int dataType, int version, long timestamp, int control) {
            this.flag = flag;
            this.dataLen = dataLen;
            this.dataType = dataType;
            this.version = version;
            this.timestamp = timestamp;
            this.control = control;
            this.priority = control & 0x0F;         // 制御フラグの下位4ビットが優先度
            this.encryptType = (control >> 4) & 0x0F; // 制御フラグの上位4ビットが暗号化方式
        }

        /**
         * 優先度と暗号化方式を個別指定するコンストラクタ
         * @param flag プロトコル識別フラグ
         * @param dataLen データセグメント長
         * @param dataType データ種別
         * @param version プロトコルバージョン
         * @param timestamp タイムスタンプ
         * @param priority メッセージ優先度（0-15）
         * @param encryptType 暗号化方式（0-15）
         */
        public ProtocolHeader(byte flag, int dataLen, int dataType, int version, long timestamp, int priority, int encryptType) {
            this.flag = flag;
            this.dataLen = dataLen;
            this.dataType = dataType;
            this.version = version;
            this.timestamp = timestamp;
            this.priority = priority & 0x0F;         // 有効ビット数制限
            this.encryptType = encryptType & 0x0F;   // 有効ビット数制限
            this.control = ((this.encryptType & 0x0F) << 4) | (this.priority & 0x0F); // 制御フラグ生成
        }
    }

    /**
     * 固定ヘッダの解析処理
     * @param headerBytes ヘッダバイト列（15バイト必須）
     * @return 解析後のプロトコルヘッダオブジェクト
     * @throws IllegalArgumentException ヘッダ長が不正な場合
     */
    public static ProtocolHeader parseHeader(byte[] headerBytes) {
        if (headerBytes == null || headerBytes.length != ProtocolConstants.HEADER_LENGTH) {
            throw new IllegalArgumentException("ヘッダバイトは15バイトである必要があります");
        }
        ByteBuffer buffer = ByteBuffer.wrap(headerBytes);
        byte flag = buffer.get();                              // フラグバイト取得
        byte[] lenBytes = new byte[3];                         // データ長バイト列（3バイト）
        buffer.get(lenBytes);
        int dataLen = ByteConverter.bigEndianToInt(lenBytes);  // ビッグエンディアン形式でintに変換
        int dataType = buffer.get() & 0xFF;                    // データタイプ（1バイト）
        int version = buffer.get() & 0xFF;                     // バージョン（1バイト）
        byte[] tsBytes = new byte[8];                          // タイムスタンプバイト列（8バイト）
        buffer.get(tsBytes);
        long timestamp = ByteConverter.bigEndianToLong(tsBytes);// ビッグエンディアン形式でlongに変換
        int control = buffer.get() & 0xFF;                      // 制御フラグ（1バイト）
        int priority = control & 0x0F;                         // 優先度抽出
        int encryptType = (control >> 4) & 0x0F;               // 暗号化方式抽出

        // コンストラクタでヘッダ生成
        ProtocolHeader header = new ProtocolHeader(flag, dataLen, dataType, version, timestamp, control);
        header.priority = priority;
        header.encryptType = encryptType;
        return header;
    }

    /**
     * 固定ヘッダの組み立て処理
     * @param header 組み立てるプロトコルヘッダオブジェクト
     * @return バイト列形式の固定ヘッダ
     */
    public static byte[] buildHeader(ProtocolHeader header) {
        ByteBuffer buffer = ByteBuffer.allocate(ProtocolConstants.HEADER_LENGTH);
        buffer.put(header.flag);                              // フラグバイト設定
        buffer.put(ByteConverter.intToBigEndian(header.dataLen, 3)); // データ長を3バイトビッグエンディアン形式で設定
        buffer.put((byte) header.dataType);                   // データタイプ設定
        buffer.put((byte) header.version);                    // バージョン設定
        buffer.put(ByteConverter.longToBigEndian(header.timestamp, 8)); // タイムスタンプを8バイトビッグエンディアン形式で設定

        // 制御フラグ生成（暗号化方式+優先度）
        int control = ((header.encryptType & 0x0F) << 4) | (header.priority & 0x0F);
        buffer.put((byte) control);                           // 制御フラグ設定

        return buffer.array();                                // バイト列返却
    }

    /**
     * カスタムデータセグメントの解析処理
     * @param data データセグメント（分割）バイト列
     * @return 解析後のCustomDataオブジェクト
     * @throws IllegalArgumentException データ長さが不足している場合
     */
    public static CustomData parseCustomData(byte[] data) {
        if (data == null || data.length < 10) {
            throw new IllegalArgumentException("カスタムデータが短すぎます（少なくとも10バイト必要）");
        }
        String vehicleId = new String(data, 0, 8, StandardCharsets.UTF_8);  // 車両ID（8バイト）
        int dataLen = ByteConverter.bigEndianToInt(new byte[]{0, data[8], data[9]}); // データ長さ（2バイト+ゼロ埋め）
        String content = new String(data, 10, dataLen, StandardCharsets.UTF_8);      // データ内容

        // カスタムデータオブジェクト生成
        CustomData customData = new CustomData();
        customData.setVehicleId(vehicleId);
        customData.setDataLen(dataLen);
        customData.setData(content);
        return customData;
    }

    /**
     * カスタムデータセグメントの組み立て処理
     * @param customData 組み立てるカスタムデータオブジェクト
     * @return バイト列形式のカスタムデータセグメント
     */
    public static byte[] buildCustomData(CustomData customData) {
        String vehicleId = customData.getVehicleId();
        // 車両IDを8バイトに正規化（不足分を半角スペースで埋める）
        String paddedVehicleId = (vehicleId + "        ").substring(0, 8);
        byte[] vehicleIdBytes = paddedVehicleId.getBytes(StandardCharsets.UTF_8);

        byte[] dataLenBytes = ByteConverter.intToBigEndian(customData.getDataLen(), 2); // データ長を2バイトビッグエンディアン形式で設定
        byte[] data = customData.getData() != null ?
                customData.getData().getBytes(StandardCharsets.UTF_8) : new byte[0];    // データ内容

        // バッファに組み立て
        ByteBuffer buffer = ByteBuffer.allocate(8 + 2 + data.length);
        buffer.put(vehicleIdBytes);
        buffer.put(dataLenBytes);
        buffer.put(data);
        return buffer.array();
    }
}