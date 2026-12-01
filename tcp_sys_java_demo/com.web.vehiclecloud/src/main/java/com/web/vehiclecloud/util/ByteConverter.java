package com.web.vehiclecloud.util;

/**
 * バイトオーダー変換 utilities クラス（ビッグエンディアン/リトルエンディアン変換、int/long/byte[] 相互変換）
 * このクラスは整数（int と long）とビッグエンディアン形式のバイト配列の相互変換機能を提供する。
 * ネットワーク通信やデータストレージではシステムによってバイトオーダーが異なるため、
 * このユーティリティで簡便に変換処理を行うことができる。
 */
public class ByteConverter {

    /**
     * int をビッグエンディアン形式のバイト配列に変換する
     *
     * @param value 変換対象のint値
     * @param byteCount 変換後のバイト配列の長さ
     * @return ビッグエンディアン形式のバイト配列
     */
    public static byte[] intToBigEndian(int value, int byteCount) {
        byte[] result = new byte[byteCount];
        for (int i = 0; i < byteCount; i++) {
            // ビッグエンディアンは上位バイトが先頭に来るため、配列の後ろから格納する
            result[byteCount - 1 - i] = (byte) (value >>> (8 * i));
        }
        return result;
    }

    /**
     * ビッグエンディアン形式のバイト配列をintに変換する
     *
     * @param bytes 変換対象のビッグエンディアン形式のバイト配列
     * @return 変換後のint値
     */
    public static int bigEndianToInt(byte[] bytes) {
        int value = 0;
        for (byte b : bytes) {
            value = (value << 8) | (b & 0xFF);
        }
        return value;
    }

    /**
     * long をビッグエンディアン形式のバイト配列に変換する
     *
     * @param value 変換対象のlong値
     * @param byteCount 変換後のバイト配列の長さ
     * @return ビッグエンディアン形式のバイト配列
     */
    public static byte[] longToBigEndian(long value, int byteCount) {
        byte[] result = new byte[byteCount];
        for (int i = 0; i < byteCount; i++) {
            // ビッグエンディアン形式でバイト配列を構築する
            result[byteCount - 1 - i] = (byte) (value >>> (8 * i));
        }
        return result;
    }

    /**
     * ビッグエンディアン形式のバイト配列をlongに変換する
     *
     * @param bytes 変換対象のビッグエンディアン形式のバイト配列
     * @return 変換後のlong値
     */
    public static long bigEndianToLong(byte[] bytes) {
        long value = 0;
        for (byte b : bytes) {
            value = (value << 8) | (b & 0xFF);
        }
        return value;
    }
}