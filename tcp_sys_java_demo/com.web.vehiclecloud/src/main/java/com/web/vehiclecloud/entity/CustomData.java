package com.web.vehiclecloud.entity;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * カスタムデータ（アップリンク/ダウンリンク）のエンティティクラス。
 * データベーステーブルcustom_dataとのマッピングを行うためのJavaBean。
 */
public class CustomData {
    /** データの一意識別子（主キー） */
    private Long id;
    /** データが属する車両を識別するID */
    private String vehicleId;
    /** データの送信方向（0: アップリンク, 1: ダウンリンク） */
    private Integer direction;
    /** データ本体のバイト数 */
    private Integer dataLen;
    /** データ本体（文字列形式） */
    private String data;
    /** データ登録日時 */
    private LocalDateTime createTime;

    /** デフォルトコンストラクタ */
    public CustomData() {}

    /**
     * 全フィールド指定コンストラクタ
     *
     * @param id データID
     * @param vehicleId 車両ID
     * @param direction データ方向
     * @param dataLen データ長
     * @param data データ内容
     * @param createTime 登録日時
     */
    public CustomData(Long id, String vehicleId, Integer direction, Integer dataLen, String data, LocalDateTime createTime) {
        this.id = id;
        this.vehicleId = vehicleId;
        this.direction = direction;
        this.dataLen = dataLen;
        this.data = data;
        this.createTime = createTime;
    }

    /**
     * データIDを取得する
     *
     * @return データID
     */
    public Long getId() {
        return id;
    }

    /**
     * データIDを設定する
     *
     * @param id 設定するデータID
     */
    public void setId(Long id) {
        this.id = id;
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
     * データ方向を取得する
     *
     * @return データ方向（0: アップリンク, 1: ダウンリンク）
     */
    public Integer getDirection() {
        return direction;
    }

    /**
     * データ方向を設定する
     *
     * @param direction 設定するデータ方向
     */
    public void setDirection(Integer direction) {
        this.direction = direction;
    }

    /**
     * データ長を取得する
     *
     * @return データ長（バイト数）
     */
    public Integer getDataLen() {
        return dataLen;
    }

    /**
     * データ長を設定する
     *
     * @param dataLen 設定するデータ長
     */
    public void setDataLen(Integer dataLen) {
        this.dataLen = dataLen;
    }

    /**
     * データ内容を取得する
     *
     * @return データ内容
     */
    public String getData() {
        return data;
    }

    /**
     * データ内容を設定する
     *
     * @param data 設定するデータ内容
     */
    public void setData(String data) {
        this.data = data;
    }

    /**
     * 登録日時を取得する
     *
     * @return 登録日時
     */
    public LocalDateTime getCreateTime() {
        return createTime;
    }

    /**
     * 登録日時を設定する
     *
     * @param createTime 設定する登録日時
     */
    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    /**
     * オブジェクトの文字列表現を生成する
     *
     * @return フィールド値を含む文字列
     */
    @Override
    public String toString() {
        return "CustomData{" +
                "id=" + id +
                ", vehicleId='" + vehicleId + '\'' +
                ", direction=" + direction +
                ", dataLen=" + dataLen +
                ", data='" + data + '\'' +
                ", createTime=" + createTime +
                '}';
    }

    /**
     * オブジェクトの等価性を判定する
     *
     * @param o 比較対象のオブジェクト
     * @return フィールド値が全て一致する場合true
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CustomData)) return false;
        CustomData that = (CustomData) o;
        return Objects.equals(id, that.id) &&
                Objects.equals(vehicleId, that.vehicleId) &&
                Objects.equals(direction, that.direction) &&
                Objects.equals(dataLen, that.dataLen) &&
                Objects.equals(data, that.data) &&
                Objects.equals(createTime, that.createTime);
    }

    /**
     * ハッシュコードを生成する
     *
     * @return フィールド値から計算されたハッシュコード
     */
    @Override
    public int hashCode() {
        return Objects.hash(id, vehicleId, direction, dataLen, data, createTime);
    }
}