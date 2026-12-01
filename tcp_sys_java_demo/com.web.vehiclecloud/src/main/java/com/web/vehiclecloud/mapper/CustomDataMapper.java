package com.web.vehiclecloud.mapper;

import com.web.vehiclecloud.entity.CustomData;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * カスタムデータテーブル(custom_data)のMyBatisマッパーインターフェース。
 * このインターフェースは、カスタムデータのデータベース操作（登録、検索、削除）を定義する。
 * MyBatisフレームワークを使用してデータベースとのやり取りを実現する。
 */
@Mapper
public interface CustomDataMapper {

    /**
     * カスタムデータをデータベースに登録する。
     *
     * @param customData 登録するカスタムデータオブジェクト
     * @return 登録に成功した場合は1、失敗した場合は0
     */
    int insert(CustomData customData);

    /**
     * 車両IDとデータ方向でカスタムデータを検索する。
     * 結果は登録日時の降順で返却される（最新のデータが先頭）。
     *
     * @param vehicleId 対象の車両ID
     * @param direction データ方向（0: アップリンク, 1: ダウンリンク）
     * @return 検索結果のカスタムデータリスト（該当データなし時は空リスト）
     */
    List<CustomData> selectByVehicleIdAndDirection(@Param("vehicleId") String vehicleId, @Param("direction") Integer direction);

    /**
     * 全てのカスタムデータを検索する。
     * 結果は登録日時の降順で返却される（最新のデータが先頭）。
     *
     * @return 全カスタムデータのリスト（データなし時は空リスト）
     */
    List<CustomData> selectAll();

    /**
     * データIDでカスタムデータを検索する。
     *
     * @param id 検索対象のデータID
     * @return 該当するカスタムデータオブジェクト（存在しない場合はnull）
     */
    CustomData selectById(Long id);

    /**
     * データIDでカスタムデータを削除する。
     *
     * @param id 削除対象のデータID
     * @return 削除に成功した場合は1、失敗した場合は0
     */
    int deleteById(Long id);
}