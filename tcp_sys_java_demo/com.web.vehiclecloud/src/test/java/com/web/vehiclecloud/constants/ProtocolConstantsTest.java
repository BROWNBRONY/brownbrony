package com.web.vehiclecloud.constants;

import com.web.vehiclecloud.constants.ProtocolConstants;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * ProtocolConstants クラスの単体テスト
 * プロトコル定数の値が正確に定義されていることを検証する
 */
public class ProtocolConstantsTest {

    /**
     * プロトコルフラグ定数の検証
     * 期待値: (byte)0xF2
     */
    @Test
    public void testFlagConstant() {
        assertEquals((byte) 0xF2, ProtocolConstants.FLAG);
    }

    /**
     * ヘッダ長定数の検証
     * 期待値: 15
     */
    @Test
    public void testHeaderLengthConstant() {
        assertEquals(15, ProtocolConstants.HEADER_LENGTH);
    }

    /**
     * 最大データ長定数の検証
     * 期待値: 16777214
     */
    @Test
    public void testMaxDataLengthConstant() {
        assertEquals(16777214, ProtocolConstants.MAX_DATA_LENGTH);
    }

    /**
     * 車両→クラウドデータタイプ定数の検証
     * 期待値: 0x34
     */
    @Test
    public void testVeh2CloudInhConstant() {
        assertEquals(0x34, ProtocolConstants.VEH2CLOUD_INH);
    }

    /**
     * クラウド→車両応答データタイプ定数の検証
     * 期待値: 0x35
     */
    @Test
    public void testCloud2VehInhResConstant() {
        assertEquals(0x35, ProtocolConstants.CLOUD2VEH_INH_RES);
    }

    /**
     * テストアップデータタイプ定数の検証
     * 期待値: 0x19
     */
    @Test
    public void testTestUpConstant() {
        assertEquals(0x19, ProtocolConstants.TEST_UP);
    }

    /**
     * テストダウンデータタイプ定数の検証
     * 期待値: 0x20
     */
    @Test
    public void testTestDownConstant() {
        assertEquals(0x20, ProtocolConstants.TEST_DOWN);
    }

    /**
     * ハートビートデータタイプ定数の検証
     * 期待値: 0x0C
     */
    @Test
    public void testHeartbeatConstant() {
        assertEquals(0x0C, ProtocolConstants.HEARTBEAT);
    }

    /**
     * ハートビート応答データタイプ定数の検証
     * 期待値: 0x0D
     */
    @Test
    public void testHeartbeatResConstant() {
        assertEquals(0x0D, ProtocolConstants.HEARTBEAT_RES);
    }

    /**
     * プロトコルバージョン定数の検証
     * 期待値: 0x01
     */
    @Test
    public void testVersionConstant() {
        assertEquals(0x01, ProtocolConstants.VERSION);
    }
}