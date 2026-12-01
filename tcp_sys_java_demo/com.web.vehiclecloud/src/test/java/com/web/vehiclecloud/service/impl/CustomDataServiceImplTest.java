package com.web.vehiclecloud.service.impl;

import com.web.vehiclecloud.entity.CustomData;
import com.web.vehiclecloud.mapper.CustomDataMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * CustomDataServiceImplクラスの単体テストクラス
 *
 * このクラスはCustomDataServiceImplの各メソッドの動作を検証します。
 */
class CustomDataServiceImplTest {

    private static final Logger log = LoggerFactory.getLogger(CustomDataServiceImplTest.class);
    private CustomDataServiceImpl service;
    private CustomData validData;

    /**
     * テスト前の準備処理
     *
     * モックMapperを作成し、サービスインスタンスを初期化します。
     */
    @BeforeEach
    public void setUp() {
        // 自作のMapperモック実装（nullパラメータ処理付き）
        CustomDataMapper mockMapper = new CustomDataMapper() {
            @Override
            public int insert(CustomData customData) {
                if (customData == null) {
                    throw new NullPointerException("CustomData cannot be null");
                }
                return 1; // 挿入成功をシミュレート
            }

            @Override
            public CustomData selectById(Long id) {
                return (id != null && id == 1L) ? validData : null;
            }

            @Override
            public int deleteById(Long id) {
                return (id != null && id > 0) ? 1 : 0;
            }

            // 使用しないメソッドの簡易実装
            @Override
            public List<CustomData> selectAll() {
                return List.of(validData); // テスト用に固定データを返す
            }

            @Override
            public List<CustomData> selectByVehicleIdAndDirection(String vehicleId, Integer direction) {
                return (vehicleId.equals("V123") && direction == 0) ?
                        List.of(validData) : List.of();
            }
        };

        service = new CustomDataServiceImpl(mockMapper);
        validData = new CustomData(
                1L, "V123", 0, 1024, "test-data", LocalDateTime.now()
        );
        log.info("=== テスト初期化完了 ===");
    }

    /**
     * 正常系：データ保存テスト
     *
     * 有効なデータを保存し、成功を確認します。
     */
    @Test
    public void testSaveCustomDataNormal() {
        log.info("=== TEST: データ保存（正常系） ===");
        log.info("入力データ: id={}, vehicleId={}, direction={}, dataLength={}, data={}",
                validData.getId(), validData.getVehicleId(), validData.getDirection(),
                validData.getDataLen(), validData.getData());

        int result = service.saveCustomData(validData);
        assertEquals(1, result, "保存成功時は1を返すべき");

        log.info("出力結果: result={}", result);
    }

    /**
     * 異常系：nullデータ保存テスト
     *
     * nullのデータを保存し、NullPointerExceptionが発生することを確認します。
     */
    @Test
    public void testSaveCustomDataNull() {
        log.info("=== TEST: データ保存（nullデータ） ===");
        log.info("入力データ: customData=null");

        assertThrows(NullPointerException.class,
                () -> service.saveCustomData(null), "nullを渡した際に例外が発生するべき");

        log.info("出力結果: java.lang.NullPointerException");
        log.info("  メッセージ: CustomData cannot be null");
    }

    /**
     * 正常系：全データ取得テスト
     *
     * データ一覧取得機能を確認します。
     */
    @Test
    public void testGetAllCustomData() {
        log.info("=== TEST: 全データ取得 ===");

        List<CustomData> result = service.getAllCustomData();
        assertFalse(result.isEmpty(), "データが存在すること");
        assertEquals(1, result.size(), "1件のデータが取得できること");
        assertEquals(validData.getId(), result.get(0).getId(), "IDが一致すること");

        log.info("出力結果: データ件数={}", result.size());
    }

    /**
     * 正常系：IDによるデータ取得テスト
     *
     * 存在するIDでデータを取得し、正しく取得できることを確認します。
     */
    @Test
    public void testGetCustomDataByIdNormal() {
        log.info("=== TEST: IDによるデータ取得（正常系） ===");
        log.info("入力データ: id=1");

        CustomData result = service.getCustomDataById(1L);
        assertNotNull(result, "存在するIDではデータが返るべき");
        assertEquals(validData.getVehicleId(), result.getVehicleId(), "vehicleIdが一致するべき");
        assertEquals(validData.getDirection(), result.getDirection(), "directionが一致するべき");

        log.info("出力結果:");
        log.info("  id: {}", result.getId());
        log.info("  vehicleId: {}", result.getVehicleId());
        log.info("  direction: {}", result.getDirection());
    }

    /**
     * 境界値：IDによるデータ取得テスト
     *
     * IDが0またはnullの場合、データが取得できないことを確認します。
     */
    @Test
    public void testGetCustomDataByIdBoundary() {
        // IDが0の場合
        log.info("=== TEST: IDによるデータ取得（境界値: id=0） ===");
        log.info("入力データ: id=0");

        CustomData resultZero = service.getCustomDataById(0L);
        assertNull(resultZero, "IDが0の場合nullを返すべき");

        log.info("出力結果: result=null");

        // IDがnullの場合
        log.info("=== TEST: IDによるデータ取得（境界値: id=null） ===");
        log.info("入力データ: id=null");

        CustomData resultNull = service.getCustomDataById(null);
        assertNull(resultNull, "IDがnullの場合nullを返すべき");

        log.info("出力結果: result=null");
    }

    /**
     * 正常系：車両IDと方向での検索テスト
     *
     * 有効な条件でデータを検索し、正しく取得できることを確認します。
     */
    @Test
    public void testGetCustomDataByVehicleIdAndDirection() {
        log.info("=== TEST: 車両IDと方向でのデータ検索 ===");
        log.info("入力データ: vehicleId=V123, direction=0");

        List<CustomData> result = service.getCustomDataByVehicleIdAndDirection("V123", 0);
        assertFalse(result.isEmpty(), "検索結果が存在すること");
        assertEquals(1, result.size(), "1件のデータが取得できること");
        assertEquals(validData.getData(), result.get(0).getData(), "データ内容が一致すること");

        log.info("出力結果: 検索結果件数={}", result.size());
    }

    /**
     * 正常系：IDによるデータ削除テスト
     *
     * 有効なIDでデータを削除し、成功を確認します。
     */
    @Test
    public void testDeleteByIdNormal() {
        log.info("=== TEST: IDによるデータ削除（正常系） ===");
        log.info("入力データ: id=1");

        int result = service.deleteById(1L);
        assertEquals(1, result, "削除成功時は1を返すべき");

        log.info("出力結果: result={}", result);
    }

    /**
     * 異常系：IDによるデータ削除テスト
     *
     * 無効なID（0、負数、null）でデータを削除し、失敗を確認します。
     */
    @Test
    public void testDeleteByIdException() {
        // IDが0の場合
        log.info("=== TEST: IDによるデータ削除（異常系: id=0） ===");
        log.info("入力データ: id=0");

        int resultZero = service.deleteById(0L);
        assertEquals(0, resultZero, "IDが0の場合0を返すべき");

        log.info("出力結果: result={}", resultZero);

        // IDが負数の場合
        log.info("=== TEST: IDによるデータ削除（異常系: id=-1） ===");
        log.info("入力データ: id=-1");

        int resultNegative = service.deleteById(-1L);
        assertEquals(0, resultNegative, "IDが負数の場合0を返すべき");

        log.info("出力結果: result={}", resultNegative);

        // IDがnullの場合
        log.info("=== TEST: IDによるデータ削除（異常系: id=null） ===");
        log.info("入力データ: id=null");

        int resultNull = service.deleteById(null);
        assertEquals(0, resultNull, "IDがnullの場合0を返すべき");

        log.info("出力結果: result={}", resultNull);
    }
}