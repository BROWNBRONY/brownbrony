package com.web.vehiclecloud.entity;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Heartbeatクラスの単体テストクラス
 *
 * このクラスはHeartbeatエンティティの各メソッドの動作を検証します。
 * 主にコンストラクタ、ゲッタ/セッタ、toString、equals、hashCodeメソッドをテストします。
 */
class HeartbeatTest {

    /**
     * デフォルトコンストラクタのテスト
     *
     * テスト内容：
     * - デフォルトコンストラクタでインスタンス化した場合、
     *   全てのフィールドが初期値(nullまたは0)であること
     */
    @Test
    void testNoArgsConstructor() {
        Heartbeat heartbeat = new Heartbeat();
        assertAll("デフォルトコンストラクタのテスト",
                () -> assertNull(heartbeat.getVehicleId()),
                () -> assertEquals(0L, heartbeat.getLastHeartbeatTime())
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
        Heartbeat heartbeat = new Heartbeat("V123", 1697600000000L);
        assertAll("全引数コンストラクタのテスト",
                () -> assertEquals("V123", heartbeat.getVehicleId()),
                () -> assertEquals(1697600000000L, heartbeat.getLastHeartbeatTime())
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
        Heartbeat heartbeat = new Heartbeat();
        heartbeat.setVehicleId("V456");
        heartbeat.setLastHeartbeatTime(1697700000000L);

        assertAll("セッターメソッドのテスト",
                () -> assertEquals("V456", heartbeat.getVehicleId()),
                () -> assertEquals(1697700000000L, heartbeat.getLastHeartbeatTime())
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
        Heartbeat heartbeat = new Heartbeat("V123", 1697600000000L);
        String expected = "Heartbeat{vehicleId='V123', lastHeartbeatTime=1697600000000}";
        assertEquals(expected, heartbeat.toString());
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
        Heartbeat h1 = new Heartbeat("V123", 1697600000000L);
        Heartbeat h2 = new Heartbeat("V123", 1697600000000L);
        Heartbeat h3 = new Heartbeat("V456", 1697600000000L);

        assertAll("equalsメソッドのテスト",
                () -> assertTrue(h1.equals(h1)),            // 同一オブジェクト
                () -> assertTrue(h1.equals(h2)),            // 同一属性
                () -> assertFalse(h1.equals(null)),         // null
                () -> assertFalse(h1.equals("not a Heartbeat")), // 異なる型
                () -> assertFalse(h1.equals(h3))            // 異なるvehicleId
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
        Heartbeat h1 = new Heartbeat("V123", 1697600000000L);
        Heartbeat h2 = new Heartbeat("V123", 1697600000000L);
        Heartbeat h3 = new Heartbeat("V456", 1697700000000L);

        assertAll("hashCodeメソッドのテスト",
                () -> assertEquals(h1.hashCode(), h2.hashCode()),  // 同一属性
                () -> assertNotEquals(h1.hashCode(), h3.hashCode()) // 異なる属性
        );
    }

    /**
     * ハートビート時間の0値テスト
     *
     * テスト内容：
     * - lastHeartbeatTimeに0を設定した場合、
     *   正しく設定されること
     */
    @Test
    void testZeroHeartbeatTime() {
        Heartbeat heartbeat = new Heartbeat();
        heartbeat.setLastHeartbeatTime(0L);
        assertEquals(0L, heartbeat.getLastHeartbeatTime());
    }

    /**
     * ハートビート時間の負値テスト
     *
     * テスト内容：
     * - lastHeartbeatTimeに負の値を設定した場合、
     *   正しく設定されること（業務ルールにより許可される場合）
     */
    @Test
    void testNegativeHeartbeatTime() {
        Heartbeat heartbeat = new Heartbeat();
        heartbeat.setLastHeartbeatTime(-1000L);
        assertEquals(-1000L, heartbeat.getLastHeartbeatTime());
    }

    /**
     * 空の車両IDのテスト
     *
     * テスト内容：
     * - vehicleIdに空文字列を設定した場合、
     *   正しく設定されること
     */
    @Test
    void testEmptyVehicleId() {
        Heartbeat heartbeat = new Heartbeat();
        heartbeat.setVehicleId("");
        assertEquals("", heartbeat.getVehicleId());
    }

    /**
     * nullの車両IDのテスト
     *
     * テスト内容：
     * - vehicleIdにnullを設定した場合、
     *   特に例外が発生せず、nullが保持されること（業務ルールにより許可される場合）
     */
    @Test
    void testNullVehicleId() {
        Heartbeat heartbeat = new Heartbeat();
        heartbeat.setVehicleId(null);
        assertNull(heartbeat.getVehicleId());
    }
}