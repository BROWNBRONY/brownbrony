package com.web.vehiclecloud.entity;

import java.util.Objects;

/**
 * ハートビートエンティティクラス。
 * メモリ内状態管理のみに使用し、データベースに保存しない。
 * 車両のハートビート情報（車両IDと最終ハートビート時刻）を保持する。
 */
public class Heartbeat {
    /** 車両を識別する一意のID */
    private String vehicleId;
    /** 最後のハートビート送信時刻（ミリ秒） */
    private long lastHeartbeatTime;

    /** デフォルトコンストラクタ */
    public Heartbeat() {}

    /**
     * フィールド指定コンストラクタ
     *
     * @param vehicleId 車両ID
     * @param lastHeartbeatTime 最終ハートビート時刻（ミリ秒）
     */
    public Heartbeat(String vehicleId, long lastHeartbeatTime) {
        this.vehicleId = vehicleId;
        this.lastHeartbeatTime = lastHeartbeatTime;
    }

    /**
     * 車両IDを取得する
     *
     * @return 車両ID
     */
    public String getVehicleId() {
        return vehicleId;
    }

    /**
     * 車両IDを設定する
     *
     * @param vehicleId 設定する車両ID
     */
    public void setVehicleId(String vehicleId) {
        this.vehicleId = vehicleId;
    }

    /**
     * 最終ハートビート時刻を取得する
     *
     * @return 時刻（ミリ秒）
     */
    public long getLastHeartbeatTime() {
        return lastHeartbeatTime;
    }

    /**
     * 最終ハートビート時刻を設定する
     *
     * @param lastHeartbeatTime 設定する時刻（ミリ秒）
     */
    public void setLastHeartbeatTime(long lastHeartbeatTime) {
        this.lastHeartbeatTime = lastHeartbeatTime;
    }

    /**
     * オブジェクトの文字列表現を生成する
     *
     * @return フィールド値を含む文字列
     */
    @Override
    public String toString() {
        return "Heartbeat{" +
                "vehicleId='" + vehicleId + '\'' +
                ", lastHeartbeatTime=" + lastHeartbeatTime +
                '}';
    }

    /**
     * オブジェクトの等価性を判定する
     *
     * @param o 比較対象のオブジェクト
     * @return 車両IDと時刻が一致する場合true
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Heartbeat)) return false;
        Heartbeat that = (Heartbeat) o;
        return lastHeartbeatTime == that.lastHeartbeatTime &&
                Objects.equals(vehicleId, that.vehicleId);
    }

    /**
     * ハッシュコードを生成する
     *
     * @return 車両IDと時刻のハッシュコードを組み合わせた値
     */
    @Override
    public int hashCode() {
        return Objects.hash(vehicleId, lastHeartbeatTime);
    }
}