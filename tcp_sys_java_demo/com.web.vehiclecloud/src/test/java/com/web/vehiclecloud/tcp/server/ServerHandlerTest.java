package com.web.vehiclecloud.tcp.server;

import com.web.vehiclecloud.constants.ProtocolConstants;
import com.web.vehiclecloud.entity.CustomData;
import com.web.vehiclecloud.entity.Heartbeat;
import com.web.vehiclecloud.entity.VehicleStatic;
import com.web.vehiclecloud.service.CustomDataService;
import com.web.vehiclecloud.service.HeartbeatService;
import com.web.vehiclecloud.service.VehicleStaticService;
import com.web.vehiclecloud.util.ProtocolParser;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.embedded.EmbeddedChannel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.jupiter.api.Assertions.*;

/**
 * ServerHandlerの全プロセス単体テスト
 * メインプロセス、例外処理、境界値、プライベートメソッド、catch分岐を網羅
 */
class ServerHandlerTest {
    private ServerHandler serverHandler;
    private InMemoryVehicleStaticService vehicleStaticService;
    private InMemoryCustomDataService customDataService;
    private InMemoryHeartbeatService heartbeatService;
    private int priority = 1;
    private int encryptType = 0;

    @BeforeEach
    void setUp() throws Exception {
        serverHandler = new ServerHandler();
        vehicleStaticService = new InMemoryVehicleStaticService();
        customDataService = new InMemoryCustomDataService();
        heartbeatService = new InMemoryHeartbeatService();
        injectService("vehicleStaticService", vehicleStaticService);
        injectService("customDataService", customDataService);
        injectService("heartbeatService", heartbeatService);
    }

    /**
     * サービスインジェクション用リフレクション処理
     *
     * @param fieldName フィールド名
     * @param service インジェクション対象サービス
     * @throws Exception フィールド不在またはインジェクション失敗時
     */
    private void injectService(String fieldName, Object service) throws Exception {
        Class<?> clazz = serverHandler.getClass();
        while (clazz != null) {
            try {
                Field field = clazz.getDeclaredField(fieldName);
                field.setAccessible(true);
                field.set(serverHandler, service);
                return;
            } catch (NoSuchFieldException e) {
                clazz = clazz.getSuperclass();
            }
        }
        throw new NoSuchFieldException("Field " + fieldName + " not found");
    }

    // ========== メインプロセステスト ==========

    /**
     * ショートメッセージ処理の検証
     */
    @Test
    void testShortMessageHandling() {
        EmbeddedChannel channel = new EmbeddedChannel(serverHandler);
        ByteBuf buf = Unpooled.buffer(5);
        buf.writeBytes(new byte[5]);
        channel.writeInbound(buf);
        assertTrue(channel.isActive());
        assertEquals(0, vehicleStaticService.savedStaticData.size());
    }

    /**
     * VEH2CLOUD_INHメッセージ処理の検証
     */
    @Test
    void testVeh2CloudInhMessageProcessing() {
        VehicleStatic vehicleStatic = createVehicleStatic("V0000002");
        vehicleStatic.setId(1L);
        byte[] dataBytes = buildVehicleStaticData(vehicleStatic);
        byte[] headerBytes = buildHeaderBytes(ProtocolConstants.VEH2CLOUD_INH, dataBytes.length);
        ByteBuf msg = Unpooled.wrappedBuffer(headerBytes, dataBytes);
        EmbeddedChannel channel = new EmbeddedChannel(serverHandler);
        channel.writeInbound(msg);
        assertEquals(1, vehicleStaticService.savedStaticData.size());
    }

    /**
     * TEST_UPメッセージ処理の検証
     */
    @Test
    void testTestUpMessageProcessing() {
        CustomData customData = new CustomData();
        customData.setId(1L);
        customData.setVehicleId("V0000002");
        customData.setDirection(0);
        customData.setDataLen(8);
        customData.setData("NEWTEST2");
        customData.setCreateTime(LocalDateTime.now());
        byte[] dataBytes = ProtocolParser.buildCustomData(customData);
        byte[] headerBytes = buildHeaderBytes(ProtocolConstants.TEST_UP, dataBytes.length);
        ByteBuf msg = Unpooled.wrappedBuffer(headerBytes, dataBytes);
        EmbeddedChannel channel = new EmbeddedChannel(serverHandler);
        channel.writeInbound(msg);
        assertEquals(1, customDataService.savedCustomData.size());
    }

    /**
     * ハートビートメッセージ処理の検証
     */
    @Test
    void testHeartbeatMessageProcessing() {
        String vehicleId = "V0000002";
        byte[] dataBytes = vehicleId.getBytes(StandardCharsets.UTF_8);
        byte[] headerBytes = buildHeaderBytes(ProtocolConstants.HEARTBEAT, dataBytes.length);
        ByteBuf msg = Unpooled.wrappedBuffer(headerBytes, dataBytes);
        EmbeddedChannel channel = new EmbeddedChannel(serverHandler);
        channel.writeInbound(msg);
        assertEquals(1, heartbeatService.heartbeats.size());
        Heartbeat heartbeat = heartbeatService.getHeartbeat("V0000002");
        assertNotNull(heartbeat);
        assertEquals("V0000002", heartbeat.getVehicleId());
        assertTrue(System.currentTimeMillis() - heartbeat.getLastHeartbeatTime() < 1000);
        ByteBuf response = channel.readOutbound();
        assertNotNull(response);
        response.release();
    }

    /**
     * 無効データタイプ処理の検証
     */
    @Test
    void testInvalidDataTypeHandling() {
        byte[] dataBytes = "TEST_DATA".getBytes(StandardCharsets.UTF_8);
        byte[] headerBytes = buildHeaderBytes(999, dataBytes.length);
        ByteBuf msg = Unpooled.wrappedBuffer(headerBytes, dataBytes);
        EmbeddedChannel channel = new EmbeddedChannel(serverHandler);
        channel.writeInbound(msg);
        assertEquals(0, vehicleStaticService.savedStaticData.size());
        assertEquals(0, customDataService.savedCustomData.size());
        assertEquals(0, heartbeatService.heartbeats.size());
    }

    // ========== 例外処理/境界値/プライベートメソッド分岐 ==========

    /**
     * ショートメッセージ境界値処理の検証
     */
    @Test
    void testShortMessageHandlingBoundary() {
        EmbeddedChannel channel = new EmbeddedChannel(serverHandler);
        ByteBuf buf = Unpooled.buffer(ProtocolConstants.HEADER_LENGTH);
        buf.writeBytes(new byte[ProtocolConstants.HEADER_LENGTH]);
        channel.writeInbound(buf);
        assertTrue(channel.isActive());
    }

    /**
     * ショートメッセージ例外処理の検証
     */
    @Test
    void testShortMessageHandlingException() {
        EmbeddedChannel channel = new EmbeddedChannel(serverHandler);
        ByteBuf buf = Unpooled.buffer(0);
        channel.writeInbound(buf);
        assertTrue(channel.isActive());
    }

    /**
     * 車両静的情報パース処理（null入力）の検証
     */
    @Test
    void testParseVehicleStaticDataNull() throws Exception {
        Method m = ServerHandler.class.getDeclaredMethod("parseVehicleStaticData", byte[].class);
        m.setAccessible(true);
        assertNull(m.invoke(serverHandler, (Object) null));
    }

    /**
     * 車両静的情報パース処理（データ不足）の検証
     */
    @Test
    void testParseVehicleStaticDataShort() throws Exception {
        Method m = ServerHandler.class.getDeclaredMethod("parseVehicleStaticData", byte[].class);
        m.setAccessible(true);
        byte[] data = new byte[8];
        assertNull(m.invoke(serverHandler, data));
    }

    /**
     * 車両静的情報パース処理の正常系検証
     */
    @Test
    void testParseVehicleStaticDataMethod() throws Exception {
        VehicleStatic expected = createVehicleStatic("V0000002");
        expected.setId(1L);
        byte[] dataBytes = buildVehicleStaticData(expected);
        Method method = ServerHandler.class.getDeclaredMethod("parseVehicleStaticData", byte[].class);
        method.setAccessible(true);
        VehicleStatic result = (VehicleStatic) method.invoke(serverHandler, dataBytes);
        assertNotNull(result);
        assertEquals(expected.getVehicleId(), result.getVehicleId());
    }

    /**
     * 静的情報応答送信処理の検証
     */
    @Test
    void testSendStaticResponseMethod() throws Exception {
        EmbeddedChannel channel = new EmbeddedChannel(serverHandler);
        String vehicleId = "V0000002";
        Method method = ServerHandler.class.getDeclaredMethod("sendStaticResponse", io.netty.channel.ChannelHandlerContext.class, String.class);
        method.setAccessible(true);
        method.invoke(serverHandler, channel.pipeline().firstContext(), vehicleId);
        ByteBuf response = channel.readOutbound();
        assertNotNull(response);
        response.release();
    }

    /**
     * ハートビート応答送信処理の検証
     */
    @Test
    void testSendHeartbeatResponseMethod() throws Exception {
        EmbeddedChannel channel = new EmbeddedChannel(serverHandler);
        String vehicleId = "V0000002";
        Method method = ServerHandler.class.getDeclaredMethod("sendHeartbeatResponse", io.netty.channel.ChannelHandlerContext.class, String.class);
        method.setAccessible(true);
        method.invoke(serverHandler, channel.pipeline().firstContext(), vehicleId);
        ByteBuf response = channel.readOutbound();
        assertNotNull(response);
        response.release();
    }

    /**
     * 静的情報応答例外処理の検証
     */
    @Test
    void testSendStaticResponseException() throws Exception {
        EmbeddedChannel channel = new EmbeddedChannel(serverHandler);
        Method method = ServerHandler.class.getDeclaredMethod("sendStaticResponse", io.netty.channel.ChannelHandlerContext.class, String.class);
        method.setAccessible(true);
        method.invoke(serverHandler, channel.pipeline().firstContext(), "123");
    }

    /**
     * ハートビート応答例外処理の検証
     */
    @Test
    void testSendHeartbeatResponseException() throws Exception {
        EmbeddedChannel channel = new EmbeddedChannel(serverHandler);
        Method method = ServerHandler.class.getDeclaredMethod("sendHeartbeatResponse", io.netty.channel.ChannelHandlerContext.class, String.class);
        method.setAccessible(true);
        method.invoke(serverHandler, channel.pipeline().firstContext(), "123");
    }

    /**
     * サービス非nullチェック処理の検証
     */
    @Test
    void testRequireServiceNotNull() throws Exception {
        Method m = ServerHandler.class.getDeclaredMethod("requireServiceNotNull", Object.class, String.class);
        m.setAccessible(true);
        InvocationTargetException ex = assertThrows(InvocationTargetException.class, () -> m.invoke(serverHandler, null, "testService"));
        assertTrue(ex.getCause() instanceof NullPointerException);
        assertEquals("testService is not initialized", ex.getCause().getMessage());
    }

    /**
     * バイト列→16進変換処理の境界値検証
     */
    @Test
    void testBytesToHexEdgeCases() throws Exception {
        Method m = ServerHandler.class.getDeclaredMethod("bytesToHex", byte[].class, int.class, int.class);
        m.setAccessible(true);
        assertEquals("", m.invoke(serverHandler, null, 0, 0));
        assertEquals("", m.invoke(serverHandler, new byte[0], 0, 0));
        assertEquals("", m.invoke(serverHandler, new byte[]{1,2}, -1, 2));
        assertEquals("", m.invoke(serverHandler, new byte[]{1,2}, 0, -1));
        assertEquals("", m.invoke(serverHandler, new byte[]{1,2}, 1, 2));
    }

    /**
     * 例外捕捉処理の検証
     */
    @Test
    void testExceptionCaughtHandling() {
        EmbeddedChannel channel = new EmbeddedChannel(serverHandler);
        Throwable cause = new RuntimeException("テスト例外");
        serverHandler.exceptionCaught(channel.pipeline().firstContext(), cause);
        assertFalse(channel.isActive());
    }

    /**
     * 高優先度メッセージ処理の検証
     */
    @Test
    void testHighPriorityMessageProcessing() {
        this.priority = 7;
        VehicleStatic vehicleStatic = createVehicleStatic("V0000004");
        byte[] dataBytes = buildVehicleStaticData(vehicleStatic);
        byte[] headerBytes = buildHeaderBytes(ProtocolConstants.VEH2CLOUD_INH, dataBytes.length);
        ByteBuf msg = Unpooled.wrappedBuffer(headerBytes, dataBytes);
        this.priority = 1;
        EmbeddedChannel channel = new EmbeddedChannel(serverHandler);
        channel.writeInbound(msg);
        assertEquals(1, vehicleStaticService.savedStaticData.size());
    }

    /**
     * 暗号化メッセージ処理の検証
     */
    @Test
    void testEncryptedMessageProcessing() {
        this.encryptType = 1;
        String vehicleId = "V0000005";
        byte[] dataBytes = vehicleId.getBytes(StandardCharsets.UTF_8);
        byte[] headerBytes = buildHeaderBytes(ProtocolConstants.HEARTBEAT, dataBytes.length);
        ByteBuf msg = Unpooled.wrappedBuffer(headerBytes, dataBytes);
        this.encryptType = 0;
        EmbeddedChannel channel = new EmbeddedChannel(serverHandler);
        channel.writeInbound(msg);
        assertEquals(1, heartbeatService.heartbeats.size());
    }

    // ========== インメモリサービス実装 ==========

    /**
     * 車両静的情報サービス（インメモリ実装）
     */
    private static class InMemoryVehicleStaticService implements VehicleStaticService {
        private final List<VehicleStatic> savedStaticData = new ArrayList<>();
        @Override public int saveStaticData(VehicleStatic vehicleStatic) { savedStaticData.add(vehicleStatic); return 1; }
        @Override public List<VehicleStatic> getAllStaticData() { return savedStaticData; }
        @Override public List<VehicleStatic> getStaticDataByVehicleId(String vehicleId) {
            List<VehicleStatic> result = new ArrayList<>();
            for (VehicleStatic data : savedStaticData) {
                if (data.getVehicleId().equals(vehicleId)) { result.add(data); }
            }
            return result;
        }
        @Override public VehicleStatic getStaticDataById(Long id) {
            for (VehicleStatic data : savedStaticData) {
                if (data.getId().equals(id)) { return data; }
            }
            return null;
        }
        @Override public int updateResponse(Long id, Long seq, Integer res) {
            for (VehicleStatic data : savedStaticData) {
                if (data.getId().equals(id)) { return 1; }
            }
            return 0;
        }
        @Override public int deleteById(Long id) {
            return savedStaticData.removeIf(data -> data.getId().equals(id)) ? 1 : 0;
        }
    }

    /**
     * カスタムデータサービス（インメモリ実装）
     */
    private static class InMemoryCustomDataService implements CustomDataService {
        private final List<CustomData> savedCustomData = new ArrayList<>();
        @Override public int saveCustomData(CustomData customData) { savedCustomData.add(customData); return 1; }
        @Override public List<CustomData> getAllCustomData() { return savedCustomData; }
        @Override public List<CustomData> getCustomDataByVehicleIdAndDirection(String vehicleId, Integer direction) {
            List<CustomData> result = new ArrayList<>();
            for (CustomData data : savedCustomData) {
                if (data.getVehicleId().equals(vehicleId) && data.getDirection().equals(direction)) { result.add(data); }
            }
            return result;
        }
        @Override public CustomData getCustomDataById(Long id) {
            for (CustomData data : savedCustomData) {
                if (data.getId().equals(id)) { return data; }
            }
            return null;
        }
        @Override public int deleteById(Long id) {
            return savedCustomData.removeIf(data -> data.getId().equals(id)) ? 1 : 0;
        }
    }

    /**
     * ハートビートサービス（インメモリ実装）
     */
    private static class InMemoryHeartbeatService implements HeartbeatService {
        private final Map<String, Heartbeat> heartbeats = new ConcurrentHashMap<>();
        @Override public void updateHeartbeat(String vehicleId, long timestamp) { heartbeats.put(vehicleId, new Heartbeat(vehicleId, timestamp)); }
        @Override public Heartbeat getHeartbeat(String vehicleId) { return heartbeats.get(vehicleId); }
        @Override public boolean isTimeout(String vehicleId, long timeoutMillis) {
            Heartbeat heartbeat = heartbeats.get(vehicleId);
            return heartbeat == null || (System.currentTimeMillis() - heartbeat.getLastHeartbeatTime()) > timeoutMillis;
        }
        @Override public void removeHeartbeat(String vehicleId) { heartbeats.remove(vehicleId); }
    }

    // ========== ヘルパーメソッド ==========

    /**
     * プロトコルヘッダーデータ生成
     *
     * @param dataType データ種別
     * @param dataLen データ長
     * @return ヘッダーバイト配列
     */
    private byte[] buildHeaderBytes(int dataType, int dataLen) {
        ProtocolParser.ProtocolHeader header = new ProtocolParser.ProtocolHeader(
                ProtocolConstants.FLAG, dataLen, dataType, ProtocolConstants.VERSION, System.currentTimeMillis(), priority, encryptType);
        return ProtocolParser.buildHeader(header);
    }

    /**
     * 車両静的情報バイト配列生成
     *
     * @param vehicleStatic 車両静的情報オブジェクト
     * @return シリアライズ済みバイト配列
     */
    private byte[] buildVehicleStaticData(VehicleStatic vehicleStatic) {
        ByteBuffer buffer = ByteBuffer.allocate(100);
        byte[] vehicleIdBytes = vehicleStatic.getVehicleId().getBytes(StandardCharsets.UTF_8);
        buffer.put(vehicleIdBytes, 0, Math.min(vehicleIdBytes.length, 8));
        byte[] swVersion = vehicleStatic.getSwVersion().getBytes(StandardCharsets.UTF_8);
        buffer.put((byte) swVersion.length); buffer.put(swVersion);
        byte[] hwVersion = vehicleStatic.getHwVersion().getBytes(StandardCharsets.UTF_8);
        buffer.put((byte) hwVersion.length); buffer.put(hwVersion);
        byte[] adVersion = vehicleStatic.getAdVersion().getBytes(StandardCharsets.UTF_8);
        buffer.put((byte) adVersion.length); buffer.put(adVersion);
        buffer.put(vehicleStatic.getComType() != null ? vehicleStatic.getComType().byteValue() : 0);
        buffer.put(vehicleStatic.getPosConfidence() != null ? vehicleStatic.getPosConfidence().byteValue() : 0);
        buffer.put(vehicleStatic.getTimeSync() != null ? vehicleStatic.getTimeSync().byteValue() : 0);
        buffer.put(vehicleStatic.getGnssType() != null ? vehicleStatic.getGnssType().byteValue() : 0);
        if (vehicleStatic.getUserdefinedData() != null) {
            byte[] userData = hexToBytes(vehicleStatic.getUserdefinedData());
            buffer.put((byte) userData.length); buffer.put(userData);
        } else { buffer.put((byte) 0); }
        byte[] result = new byte[buffer.position()]; buffer.flip(); buffer.get(result); return result;
    }

    /**
     * 車両静的情報オブジェクト生成
     *
     * @param vehicleId 車両ID
     * @return 初期化済み車両静的情報オブジェクト
     */
    private VehicleStatic createVehicleStatic(String vehicleId) {
        VehicleStatic vs = new VehicleStatic();
        vs.setVehicleId(vehicleId);
        vs.setSwVersion("V2.3.8"); vs.setSwVersionLength(6);
        vs.setHwVersion("H1.2.3"); vs.setHwVersionLength(6);
        vs.setAdVersion("AD_20250604"); vs.setAdVersionLength(10);
        vs.setComType(4); vs.setPosConfidence(5); vs.setTimeSync(3); vs.setGnssType(3);
        vs.setUserdefinedData("010203040509"); vs.setUserdefinedDataLength(6);
        vs.setSeq(10001L); vs.setRes(0); vs.setCreateTime(LocalDateTime.now());
        return vs;
    }

    /**
     * 16進文字列→バイト配列変換
     *
     * @param hex 16進文字列
     * @return 変換後バイト配列
     */
    private byte[] hexToBytes(String hex) {
        if (hex == null || hex.length() == 0) return new byte[0];
        byte[] bytes = new byte[hex.length() / 2];
        for (int i = 0; i < hex.length(); i += 2) {
            bytes[i / 2] = (byte) ((Character.digit(hex.charAt(i), 16) << 4)
                    + Character.digit(hex.charAt(i + 1), 16));
        }
        return bytes;
    }
}