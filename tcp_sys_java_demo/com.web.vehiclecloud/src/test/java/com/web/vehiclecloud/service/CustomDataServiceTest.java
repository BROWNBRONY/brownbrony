package com.web.vehiclecloud.service;

import com.web.vehiclecloud.entity.CustomData;
import com.web.vehiclecloud.mapper.CustomDataMapper;
import com.web.vehiclecloud.service.impl.CustomDataServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

/**
 * CustomDataServiceのテストクラス
 * データ保存と取得の基本機能を検証
 */
public class CustomDataServiceTest {

    private CustomDataMapper customDataMapper;
    private CustomDataService customDataService;

    /**
     * 各テスト実行前の初期化処理
     * Mockオブジェクトの設定とサービスインスタンスの生成
     */
    @BeforeEach
    public void setUp() {
        // Mockitoを使用してCustomDataMapperのモックを作成
        customDataMapper = Mockito.mock(CustomDataMapper.class);
        // モックを注入したサービスインスタンスを生成
        customDataService = new CustomDataServiceImpl(customDataMapper);
    }

    /**
     * カスタムデータの保存機能をテスト
     * 正常系のみを検証（nullチェック等は別のテストで）
     */
    @Test
    public void testSaveCustomData() {
        // テスト用のCustomDataオブジェクトを作成
        CustomData cd = new CustomData();
        // Mapperのinsertメソッドが1を返すように設定（成功を示す）
        Mockito.when(customDataMapper.insert(cd)).thenReturn(1);
        // サービスの戻り値が1（成功）であることを検証
        assertEquals(1, customDataService.saveCustomData(cd));
    }

    /**
     * 全カスタムデータの取得機能をテスト
     * データが存在しない場合の戻り値を検証
     */
    @Test
    public void testGetAllCustomData() {
        // MapperのselectAllメソッドが空リストを返すように設定
        Mockito.when(customDataMapper.selectAll()).thenReturn(Collections.emptyList());
        // サービスの戻り値が空リストであることを検証
        assertTrue(customDataService.getAllCustomData().isEmpty());
    }
}