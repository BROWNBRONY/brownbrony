package com.web.vehiclecloud.service;

import com.web.vehiclecloud.entity.CustomData;

import java.util.List;

/**
 * カスタムデータ管理サービスインターフェース。
 * このインターフェースは、カスタムデータに関する業務ロジックの操作方法を定義し、
 * サービス層で統一的な呼び出し規範を提供する。
 * 実装クラスで具体的なデータベース連携などの処理を実装する。
 */
public interface CustomDataService {

    /**
     * カスタムデータをデータベースに保存する。
     * 入力されたCustomDataオブジェクトをデータベースに永続化する。
     *
     * @param customData 保存するカスタムデータ（車両ID、データ方向、データ長、データ内容、登録日時などを含む）
     * @return 挿入操作で影響を与えた行数（正常時は1）
     */
    int saveCustomData(CustomData customData);

    /**
     * 全てのカスタムデータを取得する。
     * データベースから保存されている全てのカスタムデータを検索する。
     *
     * @return 全カスタムデータのリスト（データなし時は空リスト）
     */
    List<CustomData> getAllCustomData();

    /**
     * 車両IDとデータ方向でカスタムデータを検索する。
     * 指定された車両IDとデータ方向（0:アップリンク, 1:ダウンリンク）に一致するデータを検索する。
     *
     * @param vehicleId 検索対象の車両を識別するID
     * @param direction データの送信方向
     * @return 検索条件に合致するカスタムデータのリスト
     */
    List<CustomData> getCustomDataByVehicleIdAndDirection(String vehicleId, Integer direction);

    /**
     * データIDでカスタムデータを検索する。
     * 指定されたIDのカスタムデータをデータベースから取得する。
     *
     * @param id 検索対象のデータID
     * @return 該当するカスタムデータ（存在しない場合はnull）
     */
    CustomData getCustomDataById(Long id);

    /**
     * データIDでカスタムデータを削除する。
     * 指定されたIDのカスタムデータをデータベースから物理削除する。
     *
     * @param id 削除対象のデータID
     * @return 削除操作で影響を与えた行数（正常時は1）
     */
    int deleteById(Long id);
}