package com.web.vehiclecloud.service;

import com.web.vehiclecloud.entity.VehicleStatic;
import com.web.vehiclecloud.mapper.VehicleStaticMapper;
import com.web.vehiclecloud.service.impl.VehicleStaticServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

/**
 * VehicleStaticServiceのテストクラス
 * 車両静的データの保存と一覧取得機能を検証
 */
public class VehicleStaticServiceTest {

    private VehicleStaticMapper vehicleStaticMapper; // Mapperのモックオブジェクト
    private VehicleStaticService vehicleStaticService; // テスト対象のサービス

    /**
     * 各テスト実行前の初期化処理
     * Mapperモックを生成してサービスに注入
     */
    @BeforeEach
    public void setUp() {
        vehicleStaticMapper = Mockito.mock(VehicleStaticMapper.class);
        vehicleStaticService = new VehicleStaticServiceImpl(vehicleStaticMapper);
    }

    /**
     * 車両静的データの保存機能テスト
     * 正常系：有効なデータを保存し、成功を示す1が返ること
     */
    @Test
    public void testSaveStaticData() {
        // テスト用のVehicleStaticオブジェクト生成
        VehicleStatic vs = new VehicleStatic();
        // Mapperのinsertメソッドが1（成功）を返すように設定
        Mockito.when(vehicleStaticMapper.insert(vs)).thenReturn(1);
        // サービスメソッドの実行と結果検証
        assertEquals(1, vehicleStaticService.saveStaticData(vs), "保存成功時は1を返すべき");
    }

    /**
     * 全車両静的データの取得機能テスト
     * 異常系：データが存在しない場合、空リストが返ること
     */
    @Test
    public void testGetAllStaticData() {
        // MapperのselectAllメソッドが空リストを返すように設定
        Mockito.when(vehicleStaticMapper.selectAll()).thenReturn(Collections.emptyList());
        // サービスメソッドの実行と結果検証
        assertTrue(vehicleStaticService.getAllStaticData().isEmpty(), "データなし時は空リストを返すべき");
    }
}