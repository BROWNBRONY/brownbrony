package com.web.vehiclecloud.entity;

import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

/**
 * CustomDataクラスの単体テストクラス
 *
 * このクラスはCustomDataエンティティの各メソッドの動作を検証します。
 * 主にコンストラクタ、ゲッタ/セッタ、toString、equals、hashCodeメソッドをテストします。
 */
class CustomDataTest {

    /**
     * デフォルトコンストラクタのテスト
     *
     * テスト内容：
     * - デフォルトコンストラクタでインスタンス化した場合、
     *   全てのフィールドが初期値(nullまたは0)であること
     */
    @Test
    void testNoArgsConstructor() {
        CustomData data = new CustomData();
        assertAll("デフォルトコンストラクタのテスト",
                () -> assertNull(data.getId()),
                () -> assertNull(data.getVehicleId()),
                () -> assertNull(data.getDirection()),
                () -> assertNull(data.getDataLen()),
                () -> assertNull(data.getData()),
                () -> assertNull(data.getCreateTime())
        );
    }

    /**
     * 全引数コンストラクタのテスト
     *
     * テスト内容：
     * - 全引数コンストラクタでインスタンス化した場合、
     *   渡した値が正しく設定されていること
     */
    @Test
    void testAllArgsConstructor() {
        LocalDateTime time = LocalDateTime.now();
        CustomData data = new CustomData(1L, "V123", 0, 1024, "test-data", time);

        assertAll("全引数コンストラクタのテスト",
                () -> assertEquals(1L, data.getId()),
                () -> assertEquals("V123", data.getVehicleId()),
                () -> assertEquals(0, data.getDirection()),
                () -> assertEquals(1024, data.getDataLen()),
                () -> assertEquals("test-data", data.getData()),
                () -> assertEquals(time, data.getCreateTime())
        );
    }

    /**
     * セッターメソッドのテスト
     *
     * テスト内容：
     * - 各セッターメソッドを呼び出した後、
     *   対応するゲッターメソッドで正しい値が取得できること
     */
    @Test
    void testSetters() {
        CustomData data = new CustomData();
        LocalDateTime time = LocalDateTime.now();

        data.setId(2L);
        data.setVehicleId("V456");
        data.setDirection(1);
        data.setDataLen(2048);
        data.setData("new-data");
        data.setCreateTime(time);

        assertAll("セッターメソッドのテスト",
                () -> assertEquals(2L, data.getId()),
                () -> assertEquals("V456", data.getVehicleId()),
                () -> assertEquals(1, data.getDirection()),
                () -> assertEquals(2048, data.getDataLen()),
                () -> assertEquals("new-data", data.getData()),
                () -> assertEquals(time, data.getCreateTime())
        );
    }

    /**
     * toStringメソッドのテスト
     *
     * テスト内容：
     * - toStringメソッドが正しい形式の文字列を返却すること
     */
    @Test
    void testToString() {
        LocalDateTime time = LocalDateTime.of(2023, 10, 15, 12, 0);
        CustomData data = new CustomData(1L, "V123", 0, 1024, "test-data", time);

        String expected = "CustomData{" +
                "id=1" +
                ", vehicleId='V123'" +
                ", direction=0" +
                ", dataLen=1024" +
                ", data='test-data'" +
                ", createTime=2023-10-15T12:00" +
                '}';

        assertEquals(expected, data.toString());
    }

    /**
     * equalsメソッドのテスト
     *
     * テスト内容：
     * - 同一オブジェクト、同一属性のオブジェクト、
     *   異なる属性のオブジェクト、異なる型のオブジェクト、nullに対する
     *   equalsの返却値が正しいこと
     */
    @Test
    void testEquals() {
        LocalDateTime time = LocalDateTime.now();
        CustomData data1 = new CustomData(1L, "V123", 0, 1024, "test-data", time);
        CustomData data2 = new CustomData(1L, "V123", 0, 1024, "test-data", time);
        CustomData data3 = new CustomData(2L, "V123", 0, 1024, "test-data", time);

        assertAll("equalsメソッドのテスト",
                () -> assertTrue(data1.equals(data1)),                      // 同一オブジェクト
                () -> assertTrue(data1.equals(data2)),                      // 同一属性
                () -> assertFalse(data1.equals(null)),                     // null
                () -> assertFalse(data1.equals("not a CustomData")),        // 異なる型
                () -> assertFalse(data1.equals(data3))                      // 異なるID
        );
    }

    /**
     * hashCodeメソッドのテスト
     *
     * テスト内容：
     * - 同一属性のオブジェクトは同一のhashCodeを返し、
     *   異なる属性のオブジェクトは異なるhashCodeを返すこと
     */
    @Test
    void testHashCode() {
        LocalDateTime time = LocalDateTime.now();
        CustomData data1 = new CustomData(1L, "V123", 0, 1024, "test-data", time);
        CustomData data2 = new CustomData(1L, "V123", 0, 1024, "test-data", time);
        CustomData data3 = new CustomData(2L, "V456", 1, 2048, "other-data", time.plusDays(1));

        assertAll("hashCodeメソッドのテスト",
                () -> assertEquals(data1.hashCode(), data2.hashCode()),    // 同一属性
                () -> assertNotEquals(data1.hashCode(), data3.hashCode())  // 異なる属性
        );
    }

    /**
     * データ長の境界値テスト
     *
     * テスト内容：
     * - データ長(dataLen)に0を設定した場合、
     *   正しく設定されること
     */
    @Test
    void testDataLenBoundary() {
        CustomData data = new CustomData();
        data.setDataLen(0);
        assertEquals(0, data.getDataLen());
    }

    /**
     * null値のテスト
     *
     * テスト内容：
     * - データにnullを設定した場合、
     *   特に例外が発生せず、nullが保持されること
     */
    @Test
    void testNullValues() {
        CustomData data = new CustomData();
        data.setVehicleId(null);        // nullを許容するフィールド
        data.setDirection(null);        // nullを許容するフィールド
        data.setData(null);             // nullを許容するフィールド

        assertAll("null値のテスト",
                () -> assertNull(data.getVehicleId()),
                () -> assertNull(data.getDirection()),
                () -> assertNull(data.getData())
        );
    }
}