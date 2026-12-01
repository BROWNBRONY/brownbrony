package com.web.vehiclecloud.util;

import com.web.vehiclecloud.constants.ProtocolConstants;
import com.web.vehiclecloud.entity.CustomData;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static org.junit.jupiter.api.Assertions.*;

/**
 * ProtocolParserクラスの単体テスト
 * プロトコルヘッダーとカスタムデータの組み立て/解析機能を検証する
 */
public class ProtocolParserTest {
    private static final Logger logger = LoggerFactory.getLogger(ProtocolParserTest.class);

    @Test
    public void testHeaderBuildAndParse() {
        logger.info("=== プロトコルヘッダーの組み立てと解析テスト ===");

        int priority = 3;         // テスト用優先度
        int encryptType = 1;      // テスト用暗号化タイプ

        // テスト用ヘッダーオブジェクト生成
        ProtocolParser.ProtocolHeader header = new ProtocolParser.ProtocolHeader(
                ProtocolConstants.FLAG,
                123,
                ProtocolConstants.TEST_UP,
                ProtocolConstants.VERSION,
                123456789L,
                priority,
                encryptType
        );

        // ヘッダーをバイト列に変換
        byte[] headerBytes = ProtocolParser.buildHeader(header);
        logger.debug("生成されたヘッダーバイト列: {}", bytesToHex(headerBytes));

        // バイト列からヘッダーを解析
        ProtocolParser.ProtocolHeader parsedHeader = ProtocolParser.parseHeader(headerBytes);

        // 解析結果の検証
        assertEquals(header.flag, parsedHeader.flag, "フラグバイトが一致しません");
        assertEquals(header.dataLen, parsedHeader.dataLen, "データ長が一致しません");
        assertEquals(header.dataType, parsedHeader.dataType, "データタイプが一致しません");
        assertEquals(header.version, parsedHeader.version, "バージョンが一致しません");
        assertEquals(header.timestamp, parsedHeader.timestamp, "タイムスタンプが一致しません");
        assertEquals(header.control, parsedHeader.control, "制御バイトが一致しません");
        assertEquals(header.priority, parsedHeader.priority, "優先度が一致しません");
        assertEquals(header.encryptType, parsedHeader.encryptType, "暗号化タイプが一致しません");

        logger.info("→ ヘッダーの組み立てと解析に成功");
    }

    @Test
    public void testParseHeader_NullInput() {
        logger.info("=== ヘッダー解析時のnull入力テスト ===");

        // null入力時の例外検証
        assertThrows(IllegalArgumentException.class, () -> {
            ProtocolParser.parseHeader(null);
        }, "null入力時に例外が発生しません");

        logger.info("→ null入力時の例外処理が正常に動作");
    }

    @Test
    public void testParseHeader_InvalidLength() {
        logger.info("=== ヘッダー解析時の不正な長さテスト ===");

        // 15バイト以外の入力時の例外検証
        assertThrows(IllegalArgumentException.class, () -> {
            ProtocolParser.parseHeader(new byte[14]);
        }, "15バイト以外の入力時に例外が発生しません");

        logger.info("→ 不正なバイト長入力時の例外処理が正常に動作");
    }

    @Test
    public void testParseCustomData_NullInput() {
        logger.info("=== カスタムデータ解析時のnull入力テスト ===");

        // null入力時の例外検証
        assertThrows(IllegalArgumentException.class, () -> {
            ProtocolParser.parseCustomData(null);
        }, "null入力時に例外が発生しません");

        logger.info("→ カスタムデータnull入力時の例外処理が正常に動作");
    }

    @Test
    public void testParseCustomData_TooShort() {
        logger.info("=== カスタムデータ解析時の不足長テスト ===");

        // 最小長未満の入力時の例外検証
        assertThrows(IllegalArgumentException.class, () -> {
            ProtocolParser.parseCustomData(new byte[9]);
        }, "最小長未満の入力時に例外が発生しません");

        logger.info("→ 不足長入力時の例外処理が正常に動作");
    }

    @Test
    public void testBuildAndParseCustomData() {
        logger.info("=== カスタムデータの組み立てと解析テスト ===");

        // テスト用カスタムデータ生成
        CustomData data = new CustomData();
        data.setVehicleId("ABC12345");
        data.setDataLen(5);
        data.setData("Hello");

        // データをバイト列に変換
        byte[] dataBytes = ProtocolParser.buildCustomData(data);
        logger.debug("生成されたカスタムデータバイト列: {}", bytesToHex(dataBytes));

        // バイト列からデータを解析
        CustomData parsedData = ProtocolParser.parseCustomData(dataBytes);

        // 解析結果の検証
        assertEquals(data.getVehicleId(), parsedData.getVehicleId(), "車両IDが一致しません");
        assertEquals(data.getDataLen(), parsedData.getDataLen(), "データ長が一致しません");
        assertEquals(data.getData(), parsedData.getData(), "データ内容が一致しません");

        logger.info("→ カスタムデータの組み立てと解析に成功");
    }

    @Test
    public void testBuildCustomData_VehicleIdPadding() {
        logger.info("=== 車両IDパディング処理テスト ===");

        // 8バイト未満の車両IDを設定
        CustomData data = new CustomData();
        data.setVehicleId("SHORT");
        data.setDataLen(0);
        data.setData("");

        // データをバイト列に変換
        byte[] dataBytes = ProtocolParser.buildCustomData(data);
        logger.debug("生成されたパディング付きバイト列: {}", bytesToHex(dataBytes));

        // バイト列からデータを解析
        CustomData parsedData = ProtocolParser.parseCustomData(dataBytes);

        // パディング後の車両IDを検証
        assertEquals("SHORT   ", parsedData.getVehicleId(), "車両IDのパディング処理が正しくありません");

        logger.info("→ 車両IDのパディング処理が正常に動作");
    }

    @Test
    public void testProtocolHeaderDefaultConstructor() {
        logger.info("=== プロトコルヘッダーデフォルトコンストラクタテスト ===");

        // デフォルトコンストラクタでインスタンス生成
        ProtocolParser.ProtocolHeader header = new ProtocolParser.ProtocolHeader();

        // インスタンスが正常に生成されたことを検証
        assertNotNull(header, "デフォルトコンストラクタでインスタンスが生成できません");

        logger.info("→ デフォルトコンストラクタが正常に動作");
    }

    @Test
    public void testProtocolHeaderControlByte() {
        logger.info("=== 制御バイトの生成と解析テスト ===");

        int priority = 7;         // 0111 (2^3-1)
        int encryptType = 2;      // 0010 (2^1)

        // 制御バイトを含むヘッダー生成
        ProtocolParser.ProtocolHeader header = new ProtocolParser.ProtocolHeader(
                (byte)0xAA, 100, 1, 1, System.currentTimeMillis(), priority, encryptType
        );

        // 期待される制御バイト値 (encryptType<<4 | priority = 00100111 = 0x27)
        int expectedControl = (encryptType << 4) | priority;
        assertEquals(expectedControl, header.control, "制御バイトの生成が正しくありません");

        // 制御バイトから優先度と暗号化タイプを解析
        assertEquals(priority, header.priority, "制御バイトから優先度が正しく解析できません");
        assertEquals(encryptType, header.encryptType, "制御バイトから暗号化タイプが正しく解析できません");

        logger.info("→ 制御バイトの生成と解析が正常に動作");
    }

    @Test
    public void testBuildCustomData_MaxLength() {
        logger.info("=== 最大長カスタムデータの組み立てと解析テスト ===");

        // 最大長データを設定
        CustomData data = new CustomData();
        data.setVehicleId("12345678");  // 8バイト

        // 1024文字のデータ生成
        StringBuilder largeContent = new StringBuilder();
        for (int i = 0; i < 1024; i++) {
            largeContent.append("X");
        }
        data.setData(largeContent.toString());
        data.setDataLen(largeContent.length());

        // データをバイト列に変換
        byte[] dataBytes = ProtocolParser.buildCustomData(data);
        logger.debug("生成された最大長バイト列 (長さ: {}): {}",
                dataBytes.length, bytesToHex(dataBytes, 0, Math.min(32, dataBytes.length)));

        // バイト列からデータを解析
        CustomData parsedData = ProtocolParser.parseCustomData(dataBytes);

        // 解析結果の検証
        assertEquals(data.getVehicleId(), parsedData.getVehicleId(), "車両IDが一致しません");
        assertEquals(data.getDataLen(), parsedData.getDataLen(), "データ長が一致しません");
        assertEquals(data.getData(), parsedData.getData(), "データ内容が一致しません");

        logger.info("→ 最大長データの組み立てと解析に成功");
    }

    /**
     * バイト配列を16進文字列に変換する
     */
    private String bytesToHex(byte[] bytes) {
        return bytesToHex(bytes, 0, bytes.length);
    }

    /**
     * バイト配列の指定範囲を16進文字列に変換する
     */
    private String bytesToHex(byte[] bytes, int offset, int length) {
        if (bytes == null) return "null";
        if (length == 0) return "[]";

        StringBuilder sb = new StringBuilder();
        sb.append("[");
        int end = Math.min(offset + length, bytes.length);
        for (int i = offset; i < end; i++) {
            sb.append(String.format("%02X", bytes[i] & 0xFF));
            if (i < end - 1) {
                sb.append(" ");
            }
        }
        if (end < bytes.length) {
            sb.append(" ... (残り").append(bytes.length - end).append("バイト)");
        }
        sb.append("]");
        return sb.toString();
    }
}