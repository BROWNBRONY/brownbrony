package com.web.vehiclecloud.service.impl;

import com.web.vehiclecloud.entity.VehicleStatic;
import com.web.vehiclecloud.mapper.VehicleStaticMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class VehicleStaticServiceImplTest {

    private static final Logger LOG = LoggerFactory.getLogger(VehicleStaticServiceImplTest.class);
    private VehicleStaticServiceImpl service;
    private VehicleStatic validData;
    private List<VehicleStatic> mockDataList;

    @BeforeEach
    public void setUp() {
        // Mapperのモック実装を作成
        VehicleStaticMapper mockMapper = new VehicleStaticMapper() {
            @Override
            public int insert(VehicleStatic vehicleStatic) {
                if (vehicleStatic == null) {
                    LOG.error("INSERT: 入力データがnullです");
                    throw new NullPointerException("VehicleStatic cannot be null");
                }
                LOG.info("INSERT: {}", vehicleStatic);
                return 1; // 挿入成功をシミュレート
            }

            @Override
            public List<VehicleStatic> selectAll() {
                LOG.info("SELECT ALL");
                return mockDataList;
            }

            @Override
            public List<VehicleStatic> selectByVehicleId(String vehicleId) {
                LOG.info("SELECT BY VEHICLE ID: {}", vehicleId);
                if (vehicleId == null || vehicleId.isEmpty()) {
                    return Collections.emptyList();
                }
                return mockDataList.stream()
                        .filter(data -> vehicleId.equals(data.getVehicleId()))
                        .toList();
            }

            @Override
            public VehicleStatic selectById(Long id) {
                LOG.info("SELECT BY ID: {}", id);
                if (id == null) return null;
                return id == 1L ? validData : null;
            }

            @Override
            public int updateResponse(Long id, Long seq, Integer res) {
                LOG.info("UPDATE RESPONSE: id={}, seq={}, res={}", id, seq, res);
                if (id == null || seq == null || res == null) return 0;
                return id == 1L ? 1 : 0; // IDが1の場合のみ更新成功
            }

            @Override
            public int deleteById(Long id) {
                LOG.info("DELETE BY ID: {}", id);
                if (id == null) return 0;
                return id > 0 ? 1 : 0;
            }
        };

        service = new VehicleStaticServiceImpl(mockMapper);

        // テストデータを初期化
        validData = new VehicleStatic();
        validData.setId(1L);
        validData.setVehicleId("V123");
        validData.setSeq(100L);
        validData.setRes(0);

        VehicleStatic data2 = new VehicleStatic();
        data2.setId(2L);
        data2.setVehicleId("V123");
        data2.setSeq(200L);
        data2.setRes(1);

        VehicleStatic data3 = new VehicleStatic();
        data3.setId(3L);
        data3.setVehicleId("V456");
        data3.setSeq(300L);
        data3.setRes(0);

        mockDataList = Arrays.asList(validData, data2, data3);
    }

    @Test
    public void testSaveStaticDataNormal() {
        LOG.info("=== TEST: 正常データ保存 ===");
        LOG.info("INPUT: {}", validData);
        int result = service.saveStaticData(validData);
        assertEquals(1, result, "保存成功は1を返すべき");
        LOG.info("OUTPUT: 保存成功 (result={})", result);
    }

    @Test
    public void testSaveStaticDataNull() {
        LOG.info("=== TEST: nullデータ保存 ===");
        LOG.info("INPUT: null");
        assertThrows(NullPointerException.class,
                () -> service.saveStaticData(null), "nullを渡すと例外がスローされるべき");
        LOG.info("OUTPUT: NullPointerException がスローされました");
    }

    @Test
    public void testGetAllStaticData() {
        LOG.info("=== TEST: 全データ取得 ===");
        List<VehicleStatic> result = service.getAllStaticData();
        assertNotNull(result, "結果はnullであってはなりません");
        assertEquals(3, result.size(), "3件のデータを返すべき");
        assertTrue(result.contains(validData), "テストデータを含むべき");
        LOG.info("OUTPUT: データ件数={}, テストデータ含まれる", result.size());
    }

    @Test
    public void testGetStaticDataByVehicleId() {
        LOG.info("=== TEST: 車両IDによるデータ取得 ===");

        // 存在する車両IDをテスト
        LOG.info("INPUT: 車両ID=V123");
        List<VehicleStatic> result = service.getStaticDataByVehicleId("V123");
        assertNotNull(result, "結果はnullであってはなりません");
        assertEquals(2, result.size(), "2件のデータを返すべき");
        assertTrue(result.stream().allMatch(data -> "V123".equals(data.getVehicleId())),
                "返却されるデータのvehicleIdが全て一致するべき");
        LOG.info("OUTPUT: データ件数={}, vehicleId一致", result.size());

        // 存在しない車両IDをテスト
        LOG.info("INPUT: 車両ID=V789");
        List<VehicleStatic> emptyResult = service.getStaticDataByVehicleId("V789");
        assertTrue(emptyResult.isEmpty(), "存在しないIDは空リストを返すべき");
        LOG.info("OUTPUT: 空リスト");

        // nullと空文字列をテスト
        LOG.info("INPUT: 車両ID=null");
        List<VehicleStatic> nullResult = service.getStaticDataByVehicleId(null);
        assertTrue(nullResult.isEmpty(), "nullは空リストを返すべき");
        LOG.info("OUTPUT: 空リスト");

        LOG.info("INPUT: 車両ID=''");
        List<VehicleStatic> emptyResult2 = service.getStaticDataByVehicleId("");
        assertTrue(emptyResult2.isEmpty(), "空文字列は空リストを返すべき");
        LOG.info("OUTPUT: 空リスト");
    }

    @Test
    public void testGetStaticDataByIdNormal() {
        LOG.info("=== TEST: IDによるデータ取得（正常ケース） ===");
        LOG.info("INPUT: ID=1");
        VehicleStatic result = service.getStaticDataById(1L);
        assertNotNull(result, "存在するIDはデータを返すべき");
        assertEquals(validData, result, "返却データが期待通りであるべき");
        LOG.info("OUTPUT: {}", result);
    }

    @Test
    public void testGetStaticDataByIdBoundary() {
        LOG.info("=== TEST: IDによるデータ取得（境界値テスト） ===");

        // ID=0とnullの境界ケースをテスト
        LOG.info("INPUT: ID=0");
        VehicleStatic resultZero = service.getStaticDataById(0L);
        assertNull(resultZero, "ID=0はnullを返すべき");
        LOG.info("OUTPUT: null");

        LOG.info("INPUT: ID=null");
        VehicleStatic resultNull = service.getStaticDataById(null);
        assertNull(resultNull, "ID=nullはnullを返すべき");
        LOG.info("OUTPUT: null");

        // 存在しないIDをテスト
        LOG.info("INPUT: ID=999");
        VehicleStatic resultNonExistent = service.getStaticDataById(999L);
        assertNull(resultNonExistent, "存在しないIDはnullを返すべき");
        LOG.info("OUTPUT: null");
    }

    @Test
    public void testUpdateResponseNormal() {
        LOG.info("=== TEST: レスポンス更新（正常ケース） ===");
        LOG.info("INPUT: ID=1, seq=100, res=0");
        int result = service.updateResponse(1L, 100L, 0);
        assertEquals(1, result, "更新成功は1を返すべき");
        LOG.info("OUTPUT: 更新成功 (result={})", result);
    }

    @Test
    public void testUpdateResponseException() {
        LOG.info("=== TEST: レスポンス更新（異常ケース） ===");

        // 各種無効パラメータをテスト
        LOG.info("INPUT: ID=null, seq=100, res=0");
        int resultNullId = service.updateResponse(null, 100L, 0);
        assertEquals(0, resultNullId, "ID=nullは0を返すべき");
        LOG.info("OUTPUT: 更新失敗 (result={})", resultNullId);

        LOG.info("INPUT: ID=1, seq=null, res=0");
        int resultNullSeq = service.updateResponse(1L, null, 0);
        assertEquals(0, resultNullSeq, "seq=nullは0を返すべき");
        LOG.info("OUTPUT: 更新失敗 (result={})", resultNullSeq);

        LOG.info("INPUT: ID=1, seq=100, res=null");
        int resultNullRes = service.updateResponse(1L, 100L, null);
        assertEquals(0, resultNullRes, "res=nullは0を返すべき");
        LOG.info("OUTPUT: 更新失敗 (result={})", resultNullRes);

        LOG.info("INPUT: ID=999, seq=100, res=0");
        int resultInvalidId = service.updateResponse(999L, 100L, 0);
        assertEquals(0, resultInvalidId, "無効IDは0を返すべき");
        LOG.info("OUTPUT: 更新失敗 (result={})", resultInvalidId);
    }

    @Test
    public void testDeleteByIdNormal() {
        LOG.info("=== TEST: IDによるデータ削除（正常ケース） ===");
        LOG.info("INPUT: ID=1");
        int result = service.deleteById(1L);
        assertEquals(1, result, "削除成功は1を返すべき");
        LOG.info("OUTPUT: 削除成功 (result={})", result);
    }

    @Test
    public void testDeleteByIdException() {
        LOG.info("=== TEST: IDによるデータ削除（異常ケース） ===");

        // IDが無効値の場合をテスト
        LOG.info("INPUT: ID=0");
        int resultZero = service.deleteById(0L);
        assertEquals(0, resultZero, "ID=0は0を返すべき");
        LOG.info("OUTPUT: 削除失敗 (result={})", resultZero);

        LOG.info("INPUT: ID=-1");
        int resultNegative = service.deleteById(-1L);
        assertEquals(0, resultNegative, "ID負数は0を返すべき");
        LOG.info("OUTPUT: 削除失敗 (result={})", resultNegative);

        LOG.info("INPUT: ID=null");
        int resultNull = service.deleteById(null);
        assertEquals(0, resultNull, "ID=nullは0を返すべき");
        LOG.info("OUTPUT: 削除失敗 (result={})", resultNull);
    }

    @Test
    public void testGetStaticDataByVehicleId_ExtremeLength() {
        LOG.info("=== TEST: 超長車両IDによるデータ取得 ===");
        // データベースフィールド長を超える車両IDをテスト
        String extremeVehicleId = "1234567890123456789012345678901234567890"; // 40文字
        LOG.info("INPUT: 車両ID={}", extremeVehicleId);
        List<VehicleStatic> result = service.getStaticDataByVehicleId(extremeVehicleId);
        assertTrue(result.isEmpty(), "超長IDは空リストを返すべき");
        LOG.info("OUTPUT: 空リスト");
    }

    @Test
    public void testUpdateResponse_EdgeCaseValues() {
        LOG.info("=== TEST: レスポンス更新（境界値テスト） ===");
        // seqとresの境界値をテスト

        LOG.info("INPUT: ID=1, seq=0, res=0");
        int resultMinSeq = service.updateResponse(1L, 0L, 0);
        assertEquals(1, resultMinSeq, "seq=0は更新成功");
        LOG.info("OUTPUT: 更新成功 (result={})", resultMinSeq);

        LOG.info("INPUT: ID=1, seq=Long.MAX_VALUE, res=1");
        int resultMaxSeq = service.updateResponse(1L, Long.MAX_VALUE, 1);
        assertEquals(1, resultMaxSeq, "seq=MAX_VALUEは更新成功");
        LOG.info("OUTPUT: 更新成功 (result={})", resultMaxSeq);

        LOG.info("INPUT: ID=1, seq=100, res=0");
        int resultMinRes = service.updateResponse(1L, 100L, 0);
        assertEquals(1, resultMinRes, "res=0は更新成功");
        LOG.info("OUTPUT: 更新成功 (result={})", resultMinRes);

        LOG.info("INPUT: ID=1, seq=100, res=255");
        int resultMaxRes = service.updateResponse(1L, 100L, 255); // resがバイト範囲と仮定
        assertEquals(1, resultMaxRes, "res=255は更新成功");
        LOG.info("OUTPUT: 更新成功 (result={})", resultMaxRes);
    }

    @Test
    public void testDeleteById_LargeId() {
        LOG.info("=== TEST: 大IDによるデータ削除 ===");
        // Long.MAX_VALUEに近い大ID値をテスト
        long largeId = Long.MAX_VALUE - 1000;
        LOG.info("INPUT: ID={}", largeId);
        int result = service.deleteById(largeId);
        assertEquals(1, result, "大IDは削除成功");
        LOG.info("OUTPUT: 削除成功 (result={})", result);
    }

    @Test
    public void testEntityFieldValidation() {
        LOG.info("=== TEST: エンティティフィールドバリデーション ===");
        // フィールドの境界値をテスト
        VehicleStatic boundaryData = new VehicleStatic();
        boundaryData.setVehicleId("V12345678"); // 8文字（データベースフィールドがvarchar(8)と仮定）
        boundaryData.setSeq(0L); // 最小seq値
        boundaryData.setRes(0); // 最小res値
        LOG.info("INPUT: {}", boundaryData);
        int result = service.saveStaticData(boundaryData);
        assertEquals(1, result, "境界値エンティティは保存成功");
        LOG.info("OUTPUT: 保存成功 (result={})", result);
    }

    @Test
    public void testGetAllStaticData_EmptyResult() {
        LOG.info("=== TEST: 空データの取得 ===");
        // Mapperが空リストを返すようにシミュレート
        mockDataList = Collections.emptyList();
        LOG.info("INPUT: モックデータを空に設定");
        List<VehicleStatic> result = service.getAllStaticData();
        assertNotNull(result, "空結果はnullであってはなりません");
        assertTrue(result.isEmpty(), "空リストを返すべき");
        LOG.info("OUTPUT: 空リスト");
    }

    @Test
    public void testUpdateResponse_NegativeValues() {
        LOG.info("=== TEST: 負数値によるレスポンス更新 ===");
        // 負数のseqとresをテスト

        LOG.info("INPUT: ID=1, seq=-100, res=0");
        int resultNegSeq = service.updateResponse(1L, -100L, 0);
        assertEquals(1, resultNegSeq, "負数seqは更新成功");
        LOG.info("OUTPUT: 更新成功 (result={})", resultNegSeq);

        LOG.info("INPUT: ID=1, seq=100, res=-5");
        int resultNegRes = service.updateResponse(1L, 100L, -5);
        assertEquals(1, resultNegRes, "負数resは更新成功");
        LOG.info("OUTPUT: 更新成功 (result={})", resultNegRes);
    }
}