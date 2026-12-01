package com.web.vehiclecloud.service.impl;

import com.web.vehiclecloud.entity.CustomData;
import com.web.vehiclecloud.mapper.CustomDataMapper;
import com.web.vehiclecloud.service.CustomDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * カスタムデータのビジネスロジック実装クラス。
 * CustomDataServiceインターフェースを実装し、カスタムデータの管理業務を担当する。
 * CustomDataMapperを介してデータベースとのやり取りを行う。
 */
@Service
public class CustomDataServiceImpl implements CustomDataService {

    private final CustomDataMapper customDataMapper;

    /**
     * コンストラクタを介した依存性注入
     *
     * @param customDataMapper データベースアクセス用のマッパー
     */
    @Autowired
    public CustomDataServiceImpl(CustomDataMapper customDataMapper) {
        this.customDataMapper = customDataMapper;
    }

    /**
     * カスタムデータをデータベースに保存する
     *
     * @param customData 保存するカスタムデータ
     * @return 影響を与えた行数（正常時は1）
     */
    @Override
    public int saveCustomData(CustomData customData) {
        return customDataMapper.insert(customData);
    }

    /**
     * 全てのカスタムデータを取得する
     *
     * @return カスタムデータのリスト（データなし時は空リスト）
     */
    @Override
    public List<CustomData> getAllCustomData() {
        return customDataMapper.selectAll();
    }

    /**
     * 車両IDとデータ方向でカスタムデータを検索する
     *
     * @param vehicleId 車両ID
     * @param direction データ方向（0: アップリンク, 1: ダウンリンク）
     * @return 検索結果のリスト
     */
    @Override
    public List<CustomData> getCustomDataByVehicleIdAndDirection(String vehicleId, Integer direction) {
        List<CustomData> result = customDataMapper.selectByVehicleIdAndDirection(vehicleId, direction);
        System.out.println("検索結果件数: " + result.size());
        return result;
    }

    /**
     * データIDでカスタムデータを取得する
     *
     * @param id データID
     * @return 該当するカスタムデータ（存在しない場合はnull）
     */
    @Override
    public CustomData getCustomDataById(Long id) {
        return customDataMapper.selectById(id);
    }

    /**
     * データIDでカスタムデータを削除する
     *
     * @param id 削除対象のデータID
     * @return 影響を与えた行数（正常時は1）
     */
    @Override
    public int deleteById(Long id) {
        return customDataMapper.deleteById(id);
    }
}