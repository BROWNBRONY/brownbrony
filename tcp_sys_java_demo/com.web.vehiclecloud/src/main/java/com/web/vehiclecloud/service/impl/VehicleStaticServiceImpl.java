package com.web.vehiclecloud.service.impl;

import com.web.vehiclecloud.entity.VehicleStatic;
import com.web.vehiclecloud.mapper.VehicleStaticMapper;
import com.web.vehiclecloud.service.VehicleStaticService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 車両準静的パラメータサービスの実装クラス。
 * VehicleStaticServiceインターフェースを実装し、車両の準静的パラメータデータの
 * 保存、検索、更新、削除などのビジネスロジックを提供する。
 * VehicleStaticMapperを介してデータベースとのやり取りを行う。
 */
@Service
public class VehicleStaticServiceImpl implements VehicleStaticService {

    private final VehicleStaticMapper vehicleStaticMapper;

    /**
     * コンストラクタを介した依存性注入
     *
     * @param vehicleStaticMapper 準静的パラメータのデータベースアクセス用マッパー
     */
    @Autowired
    public VehicleStaticServiceImpl(VehicleStaticMapper vehicleStaticMapper) {
        this.vehicleStaticMapper = vehicleStaticMapper;
    }

    /**
     * 車両の準静的パラメータデータをデータベースに保存する。
     *
     * @param vehicleStatic 保存する準静的パラメータデータ
     * @return 保存に成功した場合は1、失敗した場合は0
     */
    @Override
    public int saveStaticData(VehicleStatic vehicleStatic) {
        return vehicleStaticMapper.insert(vehicleStatic);
    }

    /**
     * 全ての車両の準静的パラメータデータを取得する。
     *
     * @return 準静的パラメータデータのリスト（データなし時は空リスト）
     */
    @Override
    public List<VehicleStatic> getAllStaticData() {
        return vehicleStaticMapper.selectAll();
    }

    /**
     * 車両IDで準静的パラメータデータを検索する。
     *
     * @param vehicleId 検索対象の車両ID
     * @return 該当する準静的パラメータデータのリスト
     */
    @Override
    public List<VehicleStatic> getStaticDataByVehicleId(String vehicleId) {
        return vehicleStaticMapper.selectByVehicleId(vehicleId);
    }

    /**
     * データIDで準静的パラメータデータを検索する。
     *
     * @return 該当する準静的パラメータデータ（存在しない場合はnull）
     */
    @Override
    public VehicleStatic getStaticDataById(Long id) {
        return vehicleStaticMapper.selectById(id);
    }

    /**
     * データIDで応答情報を更新する。
     * @param id 更新対象のデータID
     * @param seq 更新するシーケンス番号
     * @param res 更新する応答結果
     * @return 更新に成功した場合は1、失敗した場合は0
     */
    @Override
    public int updateResponse(Long id, Long seq, Integer res) {
        return vehicleStaticMapper.updateResponse(id, seq, res);
    }

    /**
     * データIDで準静的パラメータデータを削除する。
     *
     * @param id 削除対象のデータID
     * @return 削除に成功した場合は1、失敗した場合は0
     */
    @Override
    public int deleteById(Long id) {
        return vehicleStaticMapper.deleteById(id);
    }
}