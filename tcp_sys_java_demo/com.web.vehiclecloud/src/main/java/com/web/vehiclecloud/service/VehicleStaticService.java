package com.web.vehiclecloud.service;

import com.web.vehiclecloud.entity.VehicleStatic;

import java.util.List;

/**
 * 車両準静的パラメータサービスインターフェース。
 * このインターフェースは、車両の準静的パラメータデータ操作に関する業務ロジックを定義し、
 * サービス層で統一的な呼び出し規範を提供する。
 * 車両の準静的パラメータデータのCRUD操作を抽象化し、実装クラスで具体的な処理を実現する。
 */
public interface VehicleStaticService {
    /**
     * 車両の準静的パラメータデータを保存する。
     * 入力されたVehicleStaticオブジェクトをデータベースに永続化する。
     *
     * @param vehicleStatic 保存する準静的パラメータデータ（車両の各種パラメータを含む）
     * @return 挿入操作で影響を与えた行数（正常時は1）
     */
    int saveStaticData(VehicleStatic vehicleStatic);

    /**
     * 全ての車両準静的パラメータデータを取得する。
     * データベースから保存されている全ての準静的パラメータデータを検索する。
     *
     * @return 全VehicleStaticオブジェクトのリスト（データなし時は空リスト）
     */
    List<VehicleStatic> getAllStaticData();

    /**
     * 車両IDで準静的パラメータデータを検索する。
     * 指定された車両IDに関連付けられた準静的パラメータデータを検索する。
     *
     * @param vehicleId 検索対象の車両ID
     * @return 該当するVehicleStaticオブジェクトのリスト
     */
    List<VehicleStatic> getStaticDataByVehicleId(String vehicleId);

    /**
     * データIDで準静的パラメータデータを検索する。
     * 指定されたIDの準静的パラメータデータをデータベースから取得する。
     *
     * @param id 検索対象のデータID
     * @return 該当するVehicleStaticオブジェクト（存在しない場合はnull）
     */
    VehicleStatic getStaticDataById(Long id);

    /**
     * データIDで応答情報を更新する。
     * 指定されたIDのデータのseqとresフィールドを更新する。
     *
     * @param id 更新対象のデータID
     * @param seq 更新するメッセージシーケンス番号
     * @param res 更新する応答結果
     * @return 更新操作で影響を与えた行数（正常時は1）
     */
    int updateResponse(Long id, Long seq, Integer res);

    /**
     * データIDで準静的パラメータデータを削除する。
     * 指定されたIDの準静的パラメータデータをデータベースから物理削除する。
     *
     * @param id 削除対象のデータID
     * @return 削除操作で影響を与えた行数（正常時は1）
     */
    int deleteById(Long id);
}