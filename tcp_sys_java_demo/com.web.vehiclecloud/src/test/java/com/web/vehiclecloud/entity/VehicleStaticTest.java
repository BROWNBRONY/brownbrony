package com.web.vehiclecloud.entity;

import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

/**
 * VehicleStaticクラスの単体テストクラス
 *
 * このクラスはVehicleStaticエンティティの各メソッドの動作を検証します。
 * 主にコンストラクタ、ゲッタ/セッタ、toString、equals、hashCodeメソッドをテストします。
 */
public class VehicleStaticTest {

    /**
     * 全フィールドの正常値テスト
     *
     * テスト内容：
     * - 全てのフィールドに正常な値を設定し、
     *   ゲッターで正しく取得できること
     */
    @Test
    public void testAllFieldsNormalValues() {
        LocalDateTime now = LocalDateTime.now();
        VehicleStatic vs = new VehicleStatic();

        // 全フィールドに正常値を設定
        vs.setId(1L);
        vs.setVehicleId("V0000001");
        vs.setSwVersionLength(6);
        vs.setSwVersion("V1.2.3");
        vs.setHwVersionLength(8);
        vs.setHwVersion("HW-2023");
        vs.setAdVersionLength(7);
        vs.setAdVersion("AD-v4.5");
        vs.setComType(1); // 5G
        vs.setPosConfidence(2); // 高精度
        vs.setTimeSync(2); // GNSS同期
        vs.setGnssType(1); // CGCS2000座標系
        vs.setUserdefinedDataLength(10);
        vs.setUserdefinedData("custom_data");
        vs.setSeq(123456789L);
        vs.setRes(0); // 確認
        vs.setCreateTime(now);

        // 全フィールドの値を検証
        assertAll("全フィールド正常値テスト",
                () -> assertEquals(1L, vs.getId()),
                () -> assertEquals("V0000001", vs.getVehicleId()),
                () -> assertEquals(6, vs.getSwVersionLength()),
                () -> assertEquals("V1.2.3", vs.getSwVersion()),
                () -> assertEquals(8, vs.getHwVersionLength()),
                () -> assertEquals("HW-2023", vs.getHwVersion()),
                () -> assertEquals(7, vs.getAdVersionLength()),
                () -> assertEquals("AD-v4.5", vs.getAdVersion()),
                () -> assertEquals(1, vs.getComType()),
                () -> assertEquals(2, vs.getPosConfidence()),
                () -> assertEquals(2, vs.getTimeSync()),
                () -> assertEquals(1, vs.getGnssType()),
                () -> assertEquals(10, vs.getUserdefinedDataLength()),
                () -> assertEquals("custom_data", vs.getUserdefinedData()),
                () -> assertEquals(123456789L, vs.getSeq()),
                () -> assertEquals(0, vs.getRes()),
                () -> assertEquals(now, vs.getCreateTime())
        );
    }

    /**
     * 車両IDの境界値と異常値テスト
     *
     * テスト内容：
     * - 車両IDに空文字列、正常文字列、null、長文字列などを設定し、
     *   正しく処理されること
     */
    @Test
    public void testVehicleIdBoundaryAndException() {
        VehicleStatic vs = new VehicleStatic();

        // 境界値：空文字列
        vs.setVehicleId("");
        assertEquals("", vs.getVehicleId());

        // 正常値：長さ8の文字列
        vs.setVehicleId("V1234567");
        assertEquals("V1234567", vs.getVehicleId());

        // 異常値：null（NPEを期待）
        assertThrows(NullPointerException.class, () -> vs.setVehicleId(null));

        // 異常値：長さ超過文字列（現行ロジックでは許容）
        assertDoesNotThrow(() -> vs.setVehicleId("V12345678")); // 長さ8
        assertDoesNotThrow(() -> vs.setVehicleId("V123456789")); // 長さ9
    }

    /**
     * 数値フィールドの境界値テスト
     *
     * テスト内容：
     * - 各数値フィールドに最小値、最大値、中間値を設定し、
     *   正しく処理されること
     */
    @Test
    public void testNumericFieldsBoundaryValues() {
        VehicleStatic vs = new VehicleStatic();

        // swVersionLength境界値（0～255）
        vs.setSwVersionLength(0);
        assertEquals(0, vs.getSwVersionLength());
        vs.setSwVersionLength(255);
        assertEquals(255, vs.getSwVersionLength());

        // comType境界値（0～255）
        vs.setComType(0); // 4G
        assertEquals(0, vs.getComType());
        vs.setComType(3); // その他
        assertEquals(3, vs.getComType());
        vs.setComType(255); // デフォルト
        assertEquals(255, vs.getComType());

        // posConfidence境界値（0～255）
        vs.setPosConfidence(0);
        assertEquals(0, vs.getPosConfidence());
        vs.setPosConfidence(255);
        assertEquals(255, vs.getPosConfidence());

        // userdefinedDataLength境界値（0～255）
        vs.setUserdefinedDataLength(0);
        assertEquals(0, vs.getUserdefinedDataLength());
        vs.setUserdefinedDataLength(255);
        assertEquals(255, vs.getUserdefinedDataLength());

        // res境界値（0～255）
        vs.setRes(0); // 確認
        assertEquals(0, vs.getRes());
        vs.setRes(2); // メッセージエラー
        assertEquals(2, vs.getRes());
        vs.setRes(255); // デフォルト
        assertEquals(255, vs.getRes());
    }

    /**
     * 文字列フィールドの境界値テスト
     *
     * テスト内容：
     * - 文字列フィールドに空文字列、長さ指定文字列などを設定し、
     *   正しく処理されること
     */
    @Test
    public void testStringFieldsBoundaryValues() {
        VehicleStatic vs = new VehicleStatic();

        // swVersion境界値：長さ0
        vs.setSwVersionLength(0);
        vs.setSwVersion("");
        assertEquals("", vs.getSwVersion());

        // swVersion境界値：指定長さ
        vs.setSwVersionLength(5);
        vs.setSwVersion("12345");
        assertEquals("12345", vs.getSwVersion());

        // userdefinedData境界値：長さ0
        vs.setUserdefinedDataLength(0);
        vs.setUserdefinedData("");
        assertEquals("", vs.getUserdefinedData());

        // userdefinedData境界値：指定長さ
        vs.setUserdefinedDataLength(10);
        vs.setUserdefinedData("0123456789");
        assertEquals("0123456789", vs.getUserdefinedData());
    }

    /**
     * null値テスト
     *
     * テスト内容：
     * - 許可されるフィールドにnullを設定し、
     *   許可されないフィールドにnullを設定した場合の動作を検証
     */
    @Test
    public void testNullValues() {
        VehicleStatic vs = new VehicleStatic();

        // 許可されるフィールドにnullを設定
        vs.setSwVersion(null);
        assertNull(vs.getSwVersion());

        vs.setHwVersion(null);
        assertNull(vs.getHwVersion());

        vs.setAdVersion(null);
        assertNull(vs.getAdVersion());

        vs.setUserdefinedData(null);
        assertNull(vs.getUserdefinedData());

        // 許可されないフィールドにnullを設定（NPEを期待）
        assertThrows(NullPointerException.class, () -> vs.setVehicleId(null));
    }

    /**
     * 全引数コンストラクタテスト
     *
     * テスト内容：
     * - 全引数コンストラクタを使用してインスタンス化し、
     *   渡した値が正しく設定されていること
     */
    @Test
    public void testAllArgsConstructor() {
        LocalDateTime now = LocalDateTime.now();
        VehicleStatic vs = new VehicleStatic(
                1L, "V0000001", 6, "V1.2.3", 8, "HW-2023", 7, "AD-v4.5",
                1, 2, 2, 1, 10, "custom_data", 123456789L, 0, now
        );

        assertAll("全引数コンストラクタテスト",
                () -> assertEquals(1L, vs.getId()),
                () -> assertEquals("V0000001", vs.getVehicleId()),
                () -> assertEquals(6, vs.getSwVersionLength()),
                () -> assertEquals("V1.2.3", vs.getSwVersion()),
                () -> assertEquals(8, vs.getHwVersionLength()),
                () -> assertEquals("HW-2023", vs.getHwVersion()),
                () -> assertEquals(7, vs.getAdVersionLength()),
                () -> assertEquals("AD-v4.5", vs.getAdVersion()),
                () -> assertEquals(1, vs.getComType()),
                () -> assertEquals(2, vs.getPosConfidence()),
                () -> assertEquals(2, vs.getTimeSync()),
                () -> assertEquals(1, vs.getGnssType()),
                () -> assertEquals(10, vs.getUserdefinedDataLength()),
                () -> assertEquals("custom_data", vs.getUserdefinedData()),
                () -> assertEquals(123456789L, vs.getSeq()),
                () -> assertEquals(0, vs.getRes()),
                () -> assertEquals(now, vs.getCreateTime())
        );
    }

    /**
     * toStringメソッドテスト
     *
     * テスト内容：
     * - toStringメソッドが正しい形式の文字列を返却すること
     */
    @Test
    public void testToString() {
        VehicleStatic vs = new VehicleStatic();
        vs.setVehicleId("V0000001");
        vs.setSwVersion("V1.0");

        String expected = "VehicleStatic{id=null, vehicleId='V0000001', swVersionLength=null, swVersion='V1.0', " +
                "hwVersionLength=null, hwVersion=null, adVersionLength=null, adVersion=null, " +
                "comType=null, posConfidence=null, timeSync=null, gnssType=null, " +
                "userdefinedDataLength=null, userdefinedData=null, seq=null, res=null, createTime=null}";

        assertEquals(expected, vs.toString());
    }

    /**
     * equalsとhashCodeメソッドテスト
     *
     * テスト内容：
     * - 同一属性のオブジェクトは等価であり、同一のhashCodeを返すこと
     * - 異なる属性のオブジェクトは等価でなく、異なるhashCodeを返すこと
     */
    @Test
    public void testEqualsAndHashCode() {
        LocalDateTime now = LocalDateTime.now();
        VehicleStatic vs1 = new VehicleStatic(
                1L, "V0000001", 6, "V1.2.3", 8, "HW-2023", 7, "AD-v4.5",
                1, 2, 2, 1, 10, "custom_data", 123456789L, 0, now
        );

        VehicleStatic vs2 = new VehicleStatic(
                1L, "V0000001", 6, "V1.2.3", 8, "HW-2023", 7, "AD-v4.5",
                1, 2, 2, 1, 10, "custom_data", 123456789L, 0, now
        );

        VehicleStatic vs3 = new VehicleStatic(
                2L, "V0000002", 6, "V1.2.3", 8, "HW-2023", 7, "AD-v4.5",
                1, 2, 2, 1, 10, "custom_data", 123456789L, 0, now
        );

        // 同一オブジェクト
        assertTrue(vs1.equals(vs1));
        assertEquals(vs1.hashCode(), vs1.hashCode());

        // 同一属性
        assertTrue(vs1.equals(vs2));
        assertEquals(vs1.hashCode(), vs2.hashCode());

        // 異なる属性
        assertFalse(vs1.equals(vs3));
        assertNotEquals(vs1.hashCode(), vs3.hashCode());

        // 異なる型
        assertFalse(vs1.equals("not a VehicleStatic"));

        // null値
        assertFalse(vs1.equals(null));
    }
}