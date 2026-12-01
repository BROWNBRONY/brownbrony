package com.web.vehiclecloud.mapper;

import com.web.vehiclecloud.entity.VehicleStatic;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 準静的パラメータ及び応答テーブルのMyBatisマッパーインターフェース。
 * このインターフェースは、データベーステーブルvehicle_cloud_inhとのやり取りを定義し、
 * MyBatisフレームワークを使用した永続化操作を実現する。
 * MyBatisが自動的にこのインターフェースの代理実装クラスを生成する。
 */
@Mapper
public interface VehicleStaticMapper {

    /**
     * vehicle_cloud_inhテーブルに準静的パラメータ及び応答のレコードを挿入する。
     *
     * @param vehicleStatic 挿入するデータを含むVehicleStaticオブジェクト
     * @return 挿入成功時は1、失敗時は0
     */
    int insert(VehicleStatic vehicleStatic);

    /**
     * 車両IDでvehicle_cloud_inhテーブルのレコードを検索する。
     * 結果は登録日時の降順で返却される（最新のレコードが先頭）。
     *
     * @param vehicleId 検索対象の車両ID
     * @return 該当するVehicleStaticオブジェクトのリスト（データなし時は空リスト）
     */
    List<VehicleStatic> selectByVehicleId(String vehicleId);

    /**
     * vehicle_cloud_inhテーブルの全レコードを検索する。
     * 結果は登録日時の降順で返却される（最新のレコードが先頭）。
     *
     * @return 全VehicleStaticオブジェクトのリスト（データなし時は空リスト）
     */
    List<VehicleStatic> selectAll();

    /**
     * データIDでvehicle_cloud_inhテーブルの単一レコードを検索する。
     *
     * @param id 検索対象のデータID
     * @return 該当するVehicleStaticオブジェクト（存在しない場合はnull）
     */
    VehicleStatic selectById(Long id);

    /**
     * データIDで指定したレコードのseqとresフィールドを更新する。
     *
     * @param id 更新対象のデータID
     * @param seq 更新するseqフィールドの値
     * @param res 更新するresフィールドの値
     * @return 更新成功時は1、失敗時は0
     */
    int updateResponse(@Param("id") Long id, @Param("seq") Long seq, @Param("res") Integer res);

    /**
     * データIDでvehicle_cloud_inhテーブルからレコードを削除する。
     *
     * @param id 削除対象のデータID
     * @return 削除成功時は1、失敗時は0
     */
    int deleteById(Long id);
}