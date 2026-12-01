package com.web.vehiclecloud.util;

import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static org.junit.jupiter.api.Assertions.*;

/**
 * ByteConverterクラスの単体テスト
 * ビッグエンディアン形式での数値変換機能を検証する
 */
public class ByteConverterTest {
    private static final Logger logger = LoggerFactory.getLogger(ByteConverterTest.class);

    @Test
    public void testIntToBigEndianAndBack() {
        logger.info("=== testIntToBigEndianAndBack 開始 ===");

        executeConversionTest(0x123456, 3,
                this::convertIntToBytes,
                this::convertBytesToInt,
                "int");

        executeConversionTest(0x5A, 1,
                this::convertIntToBytes,
                this::convertBytesToInt,
                "int");

        executeConversionTest(0xABCD, 2,
                this::convertIntToBytes,
                this::convertBytesToInt,
                "int");

        executeConversionTest(0x7FFFFFFF, 4,
                this::convertIntToBytes,
                this::convertBytesToInt,
                "int");

        logger.info("=== testIntToBigEndianAndBack 完了 ===");
    }

    @Test
    public void testLongToBigEndianAndBack() {
        logger.info("=== testLongToBigEndianAndBack 開始 ===");

        executeConversionTest(0x123456789ABCDEF0L, 8,
                this::convertLongToBytes,
                this::convertBytesToLong,
                "long");

        executeConversionTest(0x12345678L, 4,
                this::convertLongToBytes,
                this::convertBytesToLong,
                "long");

        executeConversionTest(0xABCDL, 2,
                this::convertLongToBytes,
                this::convertBytesToLong,
                "long");

        executeConversionTest(Long.MIN_VALUE, 8,
                this::convertLongToBytes,
                this::convertBytesToLong,
                "long");

        logger.info("=== testLongToBigEndianAndBack 完了 ===");
    }

    @Test
    public void testEdgeCases() {
        logger.info("=== testEdgeCases 開始 ===");

        executeConversionTest(0, 4,
                this::convertIntToBytes,
                this::convertBytesToInt,
                "int");

        executeConversionTest(0L, 8,
                this::convertLongToBytes,
                this::convertBytesToLong,
                "long");

        executeConversionTest(0xFF, 1,
                this::convertIntToBytes,
                this::convertBytesToInt,
                "int");

        logger.info("=== testEdgeCases 完了 ===");
    }

    // 関数型インターフェースの定義
    @FunctionalInterface
    private interface ToBytesConverter<T> {
        byte[] convert(T value, int byteCount);
    }

    @FunctionalInterface
    private interface FromBytesConverter<T> {
        T convert(byte[] bytes);
    }

    /**
     * 汎用的な変換テスト実行メソッド
     */
    private <T> void executeConversionTest(T inputValue, int byteCount,
                                           ToBytesConverter<T> toBytes,
                                           FromBytesConverter<T> fromBytes,
                                           String typeName) {
        logger.info(" {}変換テスト: input={}, byteCount={}",
                typeName, formatValue(inputValue), byteCount);

        // 入力値をログに出力
        logger.debug("  INPUT: {}", formatValue(inputValue));

        // 変換処理
        byte[] byteArray = toBytes.convert(inputValue, byteCount);

        // 変換結果（バイト配列）をログに出力
        logger.debug("  OUTPUT: {}", formatByteArray(byteArray));

        // 復元処理
        T result = fromBytes.convert(byteArray);

        // 復元結果をログに出力
        logger.debug("  RESULT: {}", formatValue(result));

        // 検証
        assertEquals(inputValue, result,
                String.format("%s変換が元に戻せません: input=%s, result=%s",
                        typeName, formatValue(inputValue), formatValue(result)));

        logger.info("  → 変換成功: {} → {} → {}",
                formatValue(inputValue),
                formatByteArray(byteArray),
                formatValue(result));
    }

    /**
     * intをバイト配列に変換
     */
    private byte[] convertIntToBytes(int value, int byteCount) {
        return ByteConverter.intToBigEndian(value, byteCount);
    }

    /**
     * バイト配列をintに変換
     */
    private int convertBytesToInt(byte[] bytes) {
        return ByteConverter.bigEndianToInt(bytes);
    }

    /**
     * longをバイト配列に変換
     */
    private byte[] convertLongToBytes(long value, int byteCount) {
        return ByteConverter.longToBigEndian(value, byteCount);
    }

    /**
     * バイト配列をlongに変換
     */
    private long convertBytesToLong(byte[] bytes) {
        return ByteConverter.bigEndianToLong(bytes);
    }

    /**
     * 値をフォーマットしてログ出力用の文字列を生成する
     */
    private String formatValue(Object value) {
        if (value instanceof Integer) {
            return String.format("0x%08X", value);
        } else if (value instanceof Long) {
            return String.format("0x%016X", value);
        }
        return value.toString();
    }

    /**
     * バイト配列をフォーマットしてログ出力用の文字列を生成する
     */
    private String formatByteArray(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        sb.append("[");

        for (int i = 0; i < bytes.length; i++) {
            sb.append(String.format("0x%02X", bytes[i] & 0xFF));
            if (i < bytes.length - 1) {
                sb.append(" ");
            }
        }

        sb.append("]");
        return sb.toString();
    }
}