package com.web.vehiclecloud.service;

import com.web.vehiclecloud.entity.Heartbeat;

/**
 * 車両ハートビート管理サービスインターフェース。
 * このインターフェースは、車両のハートビート情報に関する操作を定義し、
 * サービス層での統一的な呼び出し規範を提供する。
 */
public interface HeartbeatService {

    /**
     * 車両のハートビート情報を更新する。
     * 車両からハートビートパケットを受信した際に、
     * 該当車両の最後のハートビート時間を更新する。
     *
     * @param timestamp ハートビートパケットを受信した時間（ミリ秒）
     */
    void updateHeartbeat(String vehicleId, long timestamp);

    /**
     * 車両IDに基づいてハートビート情報を取得する。
     * 指定された車両の最新のハートビート情報を返す。
     *
     * @return ハートビート情報（存在しない場合はnull）
     */
    Heartbeat getHeartbeat(String vehicleId);

    /**
     * 車両のハートビートがタイムアウトしたか判定する。
     * 指定された時間（timeoutMillis）以上ハートビートがない場合、
     * タイムアウトと判定する。
     *
     * @param timeoutMillis タイムアウト判定時間（ミリ秒）
     * @return タイムアウトした場合はtrue、それ以外はfalse
     */
    boolean isTimeout(String vehicleId, long timeoutMillis);

    /**
     * 車両のハートビート情報を削除する。
     * 車両がオフラインになった場合など、不要になったハートビート情報を削除する。
     *
     */
    void removeHeartbeat(String vehicleId);
}