package com.web.vehiclecloud.service.impl;

import com.web.vehiclecloud.entity.Heartbeat;
import com.web.vehiclecloud.service.HeartbeatService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * ハートビート管理サービスの実装クラス。
 * HeartbeatServiceインターフェースを実装し、車両のハートビート情報の更新・取得・タイムアウト判定・削除を担当する。
 * ConcurrentHashMapを使用してマルチスレッド環境下でのスレッドセーフな操作を実現し、
 * SLF4Jを用いたログ記録で動作監視を可能にする。
 */
@Service
public class HeartbeatServiceImpl implements HeartbeatService {
    /** SLF4Jロガー（このクラスの動作を記録するため） */
    private static final Logger logger = LoggerFactory.getLogger(HeartbeatServiceImpl.class);
    /** 車両IDをキーとしたハートビート情報の格納用Map（ConcurrentHashMapによるスレッドセーフな操作を実現） */
    private final Map<String, Heartbeat> heartbeatMap = new ConcurrentHashMap<>();

    /**
     * 車両のハートビート情報を更新する。
     * 指定された車両IDのハートビートタイムスタンプを更新する。
     *
     * @param vehicleId 車両を識別するID
     * @param timestamp ハートビートのタイムスタンプ（ミリ秒）
     */
    @Override
    public void updateHeartbeat(String vehicleId, long timestamp) {
        heartbeatMap.put(vehicleId, new Heartbeat(vehicleId, timestamp));
        logger.info("車両 {} のハートビート時刻を {} に更新", vehicleId, timestamp);
    }

    /**
     * 車両のハートビート情報を取得する。
     * 指定された車両IDに対応するハートビート情報を返却する。
     *
     * @param vehicleId 車両を識別するID
     * @return ハートビート情報（存在しない場合はnull）
     */
    @Override
    public Heartbeat getHeartbeat(String vehicleId) {
        Heartbeat heartbeat = heartbeatMap.get(vehicleId);
        if (heartbeat != null) {
            logger.info("車両 {} のハートビート情報取得: {}", vehicleId, heartbeat);
        } else {
            logger.info("車両 {} のハートビート情報未見つかり", vehicleId);
        }
        return heartbeat;
    }

    /**
     * 車両のハートビートがタイムアウトしたか判定する。
     * 指定された車両IDのハートビート時刻が指定時間を超過したかを判定する。
     *
     * @param vehicleId 車両を識別するID
     * @param timeoutMillis タイムアウト判定基準時間（ミリ秒）
     * @return タイムアウト時はtrue、それ以外はfalse
     */
    @Override
    public boolean isTimeout(String vehicleId, long timeoutMillis) {
        Heartbeat heartbeat = heartbeatMap.get(vehicleId);
        if (heartbeat == null) {
            logger.info("車両 {} のハートビート情報なし → タイムアウト判定", vehicleId);
            return true;
        }
        boolean isTimeout = System.currentTimeMillis() - heartbeat.getLastHeartbeatTime() > timeoutMillis;
        logger.info("車両 {} のタイムアウト判定結果: {}", vehicleId, isTimeout);
        return isTimeout;
    }

    /**
     * 車両のハートビート情報を削除する。
     * 指定された車両IDのハートビート情報をMapから削除する。
     *
     * @param vehicleId 車両を識別するID
     */
    @Override
    public void removeHeartbeat(String vehicleId) {
        heartbeatMap.remove(vehicleId);
        logger.info("車両 {} のハートビート情報を削除", vehicleId);
    }
}