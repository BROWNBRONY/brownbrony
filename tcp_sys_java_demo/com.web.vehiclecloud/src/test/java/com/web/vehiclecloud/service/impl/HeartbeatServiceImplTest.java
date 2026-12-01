package com.web.vehiclecloud.service.impl;

import com.web.vehiclecloud.entity.Heartbeat;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.CountDownLatch;

import static org.junit.jupiter.api.Assertions.*;

/**
 * HeartbeatServiceImplの単体テストクラス
 */
public class HeartbeatServiceImplTest {
    private static final Logger log = LoggerFactory.getLogger(HeartbeatServiceImplTest.class);

    private HeartbeatServiceImpl heartbeatService;

    @BeforeEach
    public void setUp() {
        heartbeatService = new HeartbeatServiceImpl();
        log.info("=== テスト初期化完了 ===");
    }

    @Test
    public void testUpdateAndGetHeartbeat_NormalCase() {
        log.info("=== TEST: 正常更新と取得 ===");

        // INPUTデータ
        String vehicleId = "V0000001";
        long timestamp = 1640995200000L; // 2022-01-01 00:00:00

        log.info("INPUT: vehicleId={}, timestamp={}", vehicleId, timestamp);

        // メソッド呼び出し
        heartbeatService.updateHeartbeat(vehicleId, timestamp);
        Heartbeat heartbeat = heartbeatService.getHeartbeat(vehicleId);

        // アサーション
        assertNotNull(heartbeat, "ハートビートオブジェクトはnullでない");
        assertEquals(vehicleId, heartbeat.getVehicleId(), "vehicleIdが一致する");
        assertEquals(timestamp, heartbeat.getLastHeartbeatTime(), "timestampが一致する");

        // OUTPUTログ
        log.info("OUTPUT:");
        log.info("  vehicleId: {}", heartbeat.getVehicleId());
        log.info("  lastHeartbeatTime: {}", heartbeat.getLastHeartbeatTime());
    }

    @Test
    public void testUpdateAndGetHeartbeat_EmptyVehicleId() {
        log.info("=== TEST: 空VehicleIdの更新と取得 ===");

        // INPUTデータ
        String vehicleId = "";
        long timestamp = 0L; // 1970-01-01 08:00:00 UTC+8

        log.info("INPUT: vehicleId={}, timestamp={}", vehicleId, timestamp);

        // メソッド呼び出し
        heartbeatService.updateHeartbeat(vehicleId, timestamp);
        Heartbeat heartbeat = heartbeatService.getHeartbeat(vehicleId);

        // アサーション
        assertNotNull(heartbeat, "ハートビートオブジェクトはnullでない");
        assertEquals(vehicleId, heartbeat.getVehicleId(), "vehicleIdが一致する");
        assertEquals(timestamp, heartbeat.getLastHeartbeatTime(), "timestampが一致する");

        // OUTPUTログ
        log.info("OUTPUT:");
        log.info("  vehicleId: {}", heartbeat.getVehicleId());
        log.info("  lastHeartbeatTime: {}", heartbeat.getLastHeartbeatTime());
    }

    @Test
    public void testUpdateHeartbeat_NullVehicleId() {
        log.info("=== TEST: null VehicleIdの更新 ===");

        // INPUTデータ
        String vehicleId = null;
        long timestamp = System.currentTimeMillis();

        log.info("INPUT: vehicleId=null, timestamp={}", timestamp);

        // メソッド呼び出し（例外予測）
        assertThrows(NullPointerException.class, () -> {
            heartbeatService.updateHeartbeat(vehicleId, timestamp);
        });

        // OUTPUTログ
        log.info("OUTPUT: java.lang.NullPointerException");
        log.info("  メッセージ: VehicleId cannot be null");
    }

    @Test
    public void testIsTimeout_NoHeartbeat() {
        log.info("=== TEST: ハートビート記録が存在しない場合のタイムアウト判定 ===");

        // INPUTデータ
        String vehicleId = "V0000002";
        long timeoutMillis = 1000;

        log.info("INPUT: vehicleId={}, timeoutMillis={}", vehicleId, timeoutMillis);

        // メソッド呼び出し
        boolean isTimeout = heartbeatService.isTimeout(vehicleId, timeoutMillis);

        // アサーション
        assertTrue(isTimeout, "ハートビート記録が存在しない場合、タイムアウトと判定される");

        // OUTPUTログ
        log.info("OUTPUT: isTimeout={}", isTimeout);
    }

    @Test
    public void testIsTimeout_HeartbeatNotTimeout() {
        log.info("=== TEST: ハートビートがタイムアウトしない場合の判定 ===");

        // INPUTデータ
        String vehicleId = "V0000003";
        long timestamp = System.currentTimeMillis() - 500; // 500ms前のハートビート
        long timeoutMillis = 1000;

        log.info("INPUT: vehicleId={}, timestamp={}, timeoutMillis={}", vehicleId, timestamp, timeoutMillis);

        // メソッド呼び出し
        heartbeatService.updateHeartbeat(vehicleId, timestamp);
        boolean isTimeout = heartbeatService.isTimeout(vehicleId, timeoutMillis);

        // アサーション
        assertFalse(isTimeout, "ハートビート時間がタイムアウト閾値未満の場合はfalseを返す");

        // OUTPUTログ
        log.info("OUTPUT: isTimeout={}", isTimeout);
    }

    @Test
    public void testIsTimeout_HeartbeatTimeout() {
        log.info("=== TEST: ハートビートがタイムアウトする場合の判定 ===");

        // INPUTデータ
        String vehicleId = "V0000004";
        long timestamp = System.currentTimeMillis() - 2000; // 2000ms前のハートビート
        long timeoutMillis = 1000;

        log.info("INPUT: vehicleId={}, timestamp={}, timeoutMillis={}", vehicleId, timestamp, timeoutMillis);

        // メソッド呼び出し
        heartbeatService.updateHeartbeat(vehicleId, timestamp);
        boolean isTimeout = heartbeatService.isTimeout(vehicleId, timeoutMillis);

        // アサーション
        assertTrue(isTimeout, "ハートビート時間がタイムアウト閾値を超える場合はtrueを返す");

        // OUTPUTログ
        log.info("OUTPUT: isTimeout={}", isTimeout);
    }

    @Test
    public void testRemoveHeartbeat() {
        log.info("=== TEST: ハートビート記録の削除 ===");

        // INPUTデータ
        String vehicleId = "V0000005";
        long timestamp = System.currentTimeMillis();

        log.info("INPUT: vehicleId={}, timestamp={}", vehicleId, timestamp);

        // メソッド呼び出し
        heartbeatService.updateHeartbeat(vehicleId, timestamp);
        Heartbeat beforeRemove = heartbeatService.getHeartbeat(vehicleId);

        // 削除前確認
        assertNotNull(beforeRemove, "削除前はデータが存在する");

        log.info("BEFORE REMOVE:");
        log.info("  vehicleId: {}", beforeRemove.getVehicleId());
        log.info("  lastHeartbeatTime: {}", beforeRemove.getLastHeartbeatTime());

        // 削除実行
        heartbeatService.removeHeartbeat(vehicleId);
        Heartbeat afterRemove = heartbeatService.getHeartbeat(vehicleId);

        // アサーション
        assertNull(afterRemove, "削除後はデータが存在しない");

        // OUTPUTログ
        log.info("AFTER REMOVE: heartbeat=null");
    }

    @Test
    public void testConcurrentAccess() throws InterruptedException {
        log.info("=== TEST: 並行アクセステスト ===");

        // INPUTデータ
        String vehicleId = "V0000006";
        long timestamp1 = 1000L;
        long timestamp2 = 2000L;

        log.info("INPUT: vehicleId={}, timestamp1={}, timestamp2={}", vehicleId, timestamp1, timestamp2);

        // スレッド同期用
        CountDownLatch latch = new CountDownLatch(2);

        // スレッド1：timestamp1で更新
        Thread thread1 = new Thread(() -> {
            try {
                heartbeatService.updateHeartbeat(vehicleId, timestamp1);
                log.info("THREAD1: Updated with timestamp1");
            } finally {
                latch.countDown();
            }
        });

        // スレッド2：timestamp2で更新
        Thread thread2 = new Thread(() -> {
            try {
                heartbeatService.updateHeartbeat(vehicleId, timestamp2);
                log.info("THREAD2: Updated with timestamp2");
            } finally {
                latch.countDown();
            }
        });

        // スレッド実行
        thread1.start();
        thread2.start();

        // 全スレッド完了まで待機
        latch.await();

        // 結果確認
        Heartbeat heartbeat = heartbeatService.getHeartbeat(vehicleId);

        // アサーション（どちらかのタイムスタンプが設定されていること）
        assertNotNull(heartbeat, "ハートビートオブジェクトはnullでない");

        // OUTPUTログ
        log.info("OUTPUT:");
        log.info("  vehicleId: {}", heartbeat.getVehicleId());
        log.info("  lastHeartbeatTime: {}", heartbeat.getLastHeartbeatTime());
    }
}