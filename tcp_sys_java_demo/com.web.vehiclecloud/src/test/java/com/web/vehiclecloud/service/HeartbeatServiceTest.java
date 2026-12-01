package com.web.vehiclecloud.service;

import com.web.vehiclecloud.entity.Heartbeat;
import com.web.vehiclecloud.service.impl.HeartbeatServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * ハートビートサービスのテストクラス
 * 車両のハートビート状態の更新・取得・タイムアウト判定を検証
 */
public class HeartbeatServiceTest {

    private HeartbeatService heartbeatService; // テスト対象のハートビートサービス

    /**
     * 各テスト実行前の初期化処理
     * サービスインスタンスを生成
     */
    @BeforeEach
    public void setUp() {
        heartbeatService = new HeartbeatServiceImpl();
    }

    /**
     * ハートビートの更新と取得機能をテスト
     * 正常系の動作確認（データの保存と取得が正しく行われること）
     */
    @Test
    public void testUpdateAndGetHeartbeat() {
        String vehicleId = "V0000001"; // テスト用の車両ID
        long now = System.currentTimeMillis(); // 現在時刻を取得

        // ハートビートを更新
        heartbeatService.updateHeartbeat(vehicleId, now);

        // ハートビートデータを取得
        Heartbeat hb = heartbeatService.getHeartbeat(vehicleId);

        // 取得結果の検証
        assertNotNull(hb, "ハートビートデータがnullであってはならない");
        assertEquals(vehicleId, hb.getVehicleId(), "車両IDが一致すること");
        assertEquals(now, hb.getLastHeartbeatTime(), "更新時刻が一致すること");
    }

    /**
     * ハートビートのタイムアウト判定機能をテスト
     * 過去時刻のハートビートが設定時間を超えた場合の判定確認
     */
    @Test
    public void testIsTimeout() {
        String vehicleId = "V0000002"; // テスト用の車両ID
        // 10秒前の時刻でハートビートを更新
        heartbeatService.updateHeartbeat(vehicleId, System.currentTimeMillis() - 10000);

        // 1秒のタイムアウト設定で判定
        boolean isTimeout = heartbeatService.isTimeout(vehicleId, 1000);

        // タイムアウト判定結果の検証
        assertTrue(isTimeout, "設定時間を超えた場合にtrueを返すこと");
    }

    /**
     * ハートビートの削除機能をテスト
     * データの削除後、取得できなくなることを確認
     */
    @Test
    public void testRemoveHeartbeat() {
        String vehicleId = "V0000003"; // テスト用の車両ID

        // ハートビートを更新（存在させる）
        heartbeatService.updateHeartbeat(vehicleId, System.currentTimeMillis());

        // ハートビートを削除
        heartbeatService.removeHeartbeat(vehicleId);

        // 削除後のデータ取得結果の検証
        assertNull(heartbeatService.getHeartbeat(vehicleId), "削除後はnullを返すこと");
    }
}