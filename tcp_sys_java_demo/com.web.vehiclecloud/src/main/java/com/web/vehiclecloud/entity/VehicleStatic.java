package com.web.vehiclecloud.entity;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * 準静的パラメータ及び応答エンティティクラス。
 * データベーステーブルvehicle_cloud_inhに対応し、アップリンク13フィールド+ダウンリンク2フィールドを含む。
 */
public class VehicleStatic {
    /** データベーステーブルの自動採番主キー */
    private Long id;
    /** 車両を識別する一意のID */
    private String vehicleId;
    /** 車載端末ソフトウェアバージョンの長さ */
    private Integer swVersionLength;
    /** 車載端末ソフトウェアバージョン */
    private String swVersion;
    /** 自動運転システムハードウェアバージョンの長さ */
    private Integer hwVersionLength;
    /** 自動運転システムハードウェアバージョン */
    private String hwVersion;
    /** 自動運転システムソフトウェアバージョンの長さ */
    private Integer adVersionLength;
    /** 自動運転システムソフトウェアバージョン */
    private String adVersion;
    /** 無線通信タイプ（4G/5Gなど） */
    private Integer comType;
    /** 位置決め精度 */
    private Integer posConfidence;
    /** 時間同期方式（PTP/GNSSなど） */
    private Integer timeSync;
    /** 座標系タイプ */
    private Integer gnssType;
    /** カスタムデータの長さ */
    private Integer userdefinedDataLength;
    /** カスタムデータの内容 */
    private String userdefinedData;
    /** メッセージシーケンス番号 */
    private Long seq;
    /** 応答結果（確認/エラーなど） */
    private Integer res;
    /** レコード作成日時 */
    private LocalDateTime createTime;

    /** デフォルトコンストラクタ */
    public VehicleStatic() {}

    /**
     * 全フィールド指定コンストラクタ
     *
     * @param id データID
     * @param vehicleId 車両ID
     * @param swVersionLength ソフトウェアバージョン長
     * @param swVersion ソフトウェアバージョン
     * @param hwVersionLength ハードウェアバージョン長
     * @param hwVersion ハードウェアバージョン
     * @param adVersionLength 自動運転ソフトバージョン長
     * @param adVersion 自動運転ソフトバージョン
     * @param comType 通信タイプ
     * @param posConfidence 位置精度
     * @param timeSync 時間同期方式
     * @param gnssType GNSSタイプ
     * @param userdefinedDataLength ユーザ定義データ長
     * @param userdefinedData ユーザ定義データ
     * @param seq シーケンス番号
     * @param res 応答結果
     * @param createTime 作成日時
     */
    public VehicleStatic(Long id, String vehicleId, Integer swVersionLength, String swVersion, Integer hwVersionLength,
                         String hwVersion, Integer adVersionLength, String adVersion, Integer comType,
                         Integer posConfidence, Integer timeSync, Integer gnssType, Integer userdefinedDataLength,
                         String userdefinedData, Long seq, Integer res, LocalDateTime createTime) {
        this.id = id;
        this.vehicleId = vehicleId;
        this.swVersionLength = swVersionLength;
        this.swVersion = swVersion;
        this.hwVersionLength = hwVersionLength;
        this.hwVersion = hwVersion;
        this.adVersionLength = adVersionLength;
        this.adVersion = adVersion;
        this.comType = comType;
        this.posConfidence = posConfidence;
        this.timeSync = timeSync;
        this.gnssType = gnssType;
        this.userdefinedDataLength = userdefinedDataLength;
        this.userdefinedData = userdefinedData;
        this.seq = seq;
        this.res = res;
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
     * @param id 設定するID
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
     * 車両IDを設定する（null不許可）
     *
     * @param vehicleId 設定する車両ID
     * @throws NullPointerException vehicleIdがnullの場合
     */
    public void setVehicleId(String vehicleId) {
        if (vehicleId == null) {
            throw new NullPointerException("vehicleId はnullにできません");
        }
        this.vehicleId = vehicleId;
    }

    /**
     * ソフトウェアバージョン長を取得する
     *
     * @return ソフトウェアバージョン長
     */
    public Integer getSwVersionLength() {
        return swVersionLength;
    }

    /**
     * ソフトウェアバージョン長を設定する
     *
     * @param swVersionLength 設定する長さ
     */
    public void setSwVersionLength(Integer swVersionLength) {
        this.swVersionLength = swVersionLength;
    }

    /**
     * ソフトウェアバージョンを取得する
     *
     * @return ソフトウェアバージョン
     */
    public String getSwVersion() {
        return swVersion;
    }

    /**
     * ソフトウェアバージョンを設定する
     *
     * @param swVersion 設定するバージョン
     */
    public void setSwVersion(String swVersion) {
        this.swVersion = swVersion;
    }

    /**
     * ハードウェアバージョン長を取得する
     *
     * @return ハードウェアバージョン長
     */
    public Integer getHwVersionLength() {
        return hwVersionLength;
    }

    /**
     * ハードウェアバージョン長を設定する
     *
     * @param hwVersionLength 設定する長さ
     */
    public void setHwVersionLength(Integer hwVersionLength) {
        this.hwVersionLength = hwVersionLength;
    }

    /**
     * ハードウェアバージョンを取得する
     *
     * @return ハードウェアバージョン
     */
    public String getHwVersion() {
        return hwVersion;
    }

    /**
     * ハードウェアバージョンを設定する
     *
     * @param hwVersion 設定するバージョン
     */
    public void setHwVersion(String hwVersion) {
        this.hwVersion = hwVersion;
    }

    /**
     * 自動運転ソフトバージョン長を取得する
     *
     * @return 自動運転ソフトバージョン長
     */
    public Integer getAdVersionLength() {
        return adVersionLength;
    }

    /**
     * 自動運転ソフトバージョン長を設定する
     *
     * @param adVersionLength 設定する長さ
     */
    public void setAdVersionLength(Integer adVersionLength) {
        this.adVersionLength = adVersionLength;
    }

    /**
     * 自動運転ソフトバージョンを取得する
     *
     * @return 自動運転ソフトバージョン
     */
    public String getAdVersion() {
        return adVersion;
    }

    /**
     * 自動運転ソフトバージョンを設定する
     *
     * @param adVersion 設定するバージョン
     */
    public void setAdVersion(String adVersion) {
        this.adVersion = adVersion;
    }

    /**
     * 通信タイプを取得する
     *
     * @return 通信タイプ
     */
    public Integer getComType() {
        return comType;
    }

    /**
     * 通信タイプを設定する
     *
     * @param comType 設定する通信タイプ
     */
    public void setComType(Integer comType) {
        this.comType = comType;
    }

    /**
     * 位置精度を取得する
     *
     * @return 位置精度
     */
    public Integer getPosConfidence() {
        return posConfidence;
    }

    /**
     * 位置精度を設定する
     *
     * @param posConfidence 設定する精度
     */
    public void setPosConfidence(Integer posConfidence) {
        this.posConfidence = posConfidence;
    }

    /**
     * 時間同期方式を取得する
     *
     * @return 時間同期方式
     */
    public Integer getTimeSync() {
        return timeSync;
    }

    /**
     * 時間同期方式を設定する
     *
     * @param timeSync 設定する同期方式
     */
    public void setTimeSync(Integer timeSync) {
        this.timeSync = timeSync;
    }

    /**
     * GNSSタイプを取得する
     *
     * @return GNSSタイプ
     */
    public Integer getGnssType() {
        return gnssType;
    }

    /**
     * GNSSタイプを設定する
     *
     * @param gnssType 設定するタイプ
     */
    public void setGnssType(Integer gnssType) {
        this.gnssType = gnssType;
    }

    /**
     * ユーザ定義データ長を取得する
     *
     * @return ユーザ定義データ長
     */
    public Integer getUserdefinedDataLength() {
        return userdefinedDataLength;
    }

    /**
     * ユーザ定義データ長を設定する
     *
     * @param userdefinedDataLength 設定するデータ長
     */
    public void setUserdefinedDataLength(Integer userdefinedDataLength) {
        this.userdefinedDataLength = userdefinedDataLength;
    }

    /**
     * ユーザ定義データを取得する
     *
     * @return ユーザ定義データ
     */
    public String getUserdefinedData() {
        return userdefinedData;
    }

    /**
     * ユーザ定義データを設定する
     *
     * @param userdefinedData 設定するデータ
     */
    public void setUserdefinedData(String userdefinedData) {
        this.userdefinedData = userdefinedData;
    }

    /**
     * シーケンス番号を取得する
     *
     * @return シーケンス番号
     */
    public Long getSeq() {
        return seq;
    }

    /**
     * シーケンス番号を設定する
     *
     * @param seq 設定する番号
     */
    public void setSeq(Long seq) {
        this.seq = seq;
    }

    /**
     * 応答結果を取得する
     *
     * @return 応答結果
     */
    public Integer getRes() {
        return res;
    }

    /**
     * 応答結果を設定する
     *
     * @param res 設定する結果
     */
    public void setRes(Integer res) {
        this.res = res;
    }

    /**
     * 作成日時を取得する
     *
     * @return 作成日時
     */
    public LocalDateTime getCreateTime() {
        return createTime;
    }

    /**
     * 作成日時を設定する
     *
     * @param createTime 設定する日時
     */
    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    /**
     * オブジェクトの文字列表現を生成する（null値を明示的に表示）
     *
     * @return フィールド値を含む文字列
     */
    @Override
    public String toString() {
        return "VehicleStatic{" +
                "id=" + id +
                ", vehicleId='" + (vehicleId != null ? vehicleId : "null") + '\'' +
                ", swVersionLength=" + swVersionLength +
                ", swVersion='" + (swVersion != null ? swVersion : "null") + '\'' +
                ", hwVersionLength=" + hwVersionLength +
                ", hwVersion=" + (hwVersion != null ? "'" + hwVersion + "'" : "null") +
                ", adVersionLength=" + adVersionLength +
                ", adVersion=" + (adVersion != null ? "'" + adVersion + "'" : "null") +
                ", comType=" + comType +
                ", posConfidence=" + posConfidence +
                ", timeSync=" + timeSync +
                ", gnssType=" + gnssType +
                ", userdefinedDataLength=" + userdefinedDataLength +
                ", userdefinedData=" + (userdefinedData != null ? "'" + userdefinedData + "'" : "null") +
                ", seq=" + seq +
                ", res=" + res +
                ", createTime=" + createTime +
                '}';
    }

    /**
     * オブジェクトの等価性を判定する
     *
     * @param o 比較対象のオブジェクト
     * @return 全フィールドが一致する場合true
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof VehicleStatic)) return false;
        VehicleStatic that = (VehicleStatic) o;
        return Objects.equals(id, that.id) &&
                Objects.equals(vehicleId, that.vehicleId) &&
                Objects.equals(swVersionLength, that.swVersionLength) &&
                Objects.equals(swVersion, that.swVersion) &&
                Objects.equals(hwVersionLength, that.hwVersionLength) &&
                Objects.equals(hwVersion, that.hwVersion) &&
                Objects.equals(adVersionLength, that.adVersionLength) &&
                Objects.equals(adVersion, that.adVersion) &&
                Objects.equals(comType, that.comType) &&
                Objects.equals(posConfidence, that.posConfidence) &&
                Objects.equals(timeSync, that.timeSync) &&
                Objects.equals(gnssType, that.gnssType) &&
                Objects.equals(userdefinedDataLength, that.userdefinedDataLength) &&
                Objects.equals(userdefinedData, that.userdefinedData) &&
                Objects.equals(seq, that.seq) &&
                Objects.equals(res, that.res) &&
                Objects.equals(createTime, that.createTime);
    }

    /**
     * ハッシュコードを生成する
     *
     * @return 全フィールドのハッシュコードを組み合わせた値
     */
    @Override
    public int hashCode() {
        return Objects.hash(id, vehicleId, swVersionLength, swVersion, hwVersionLength, hwVersion, adVersionLength,
                adVersion, comType, posConfidence, timeSync, gnssType, userdefinedDataLength, userdefinedData, seq, res, createTime);
    }
}