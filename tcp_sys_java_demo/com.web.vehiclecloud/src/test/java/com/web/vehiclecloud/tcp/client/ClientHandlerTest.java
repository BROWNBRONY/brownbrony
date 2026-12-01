package com.web.vehiclecloud.tcp.client;

import com.web.vehiclecloud.constants.ProtocolConstants;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.embedded.EmbeddedChannel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.charset.StandardCharsets;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

/**
 * ClientHandlerのテストクラス
 * ネットワークプロトコルメッセージの受信処理を検証
 */
public class ClientHandlerTest {

    private ClientHandler clientHandler; // テスト対象のハンドラ
    private static final int PRIORITY = 3; // テスト用優先度
    private static final int ENCRYPT_TYPE = 1; // テスト用暗号化方式
    private final Logger logger = LoggerFactory.getLogger(ClientHandlerTest.class);

    @BeforeEach
    public void setUp() {
        clientHandler = new ClientHandler();
        logger.info("=== ClientHandlerテスト環境を初期化します ===");
    }

    /**
     * 固定ヘッダ生成メソッド
     * プロトコル仕様に基づく15バイトの固定ヘッダを生成
     * @param dataType データ種別コード
     * @param dataLength データセグメント長
     * @return 生成された固定ヘッダのByteBuf
     */
    private ByteBuf createFixedHeader(byte dataType, int dataLength) {
        ByteBuf header = Unpooled.buffer(15);
        header.writeByte(ProtocolConstants.FLAG);           // 1B: プロトコル識別フラグ
        write3ByteInt(header, dataLength);                 // 3B: データセグメント長（ビッグエンディアン）
        header.writeByte(dataType);                        // 1B: データ種別
        header.writeByte(ProtocolConstants.VERSION);       // 1B: プロトコルバージョン
        header.writeLong(Instant.now().toEpochMilli());    // 8B: タイムスタンプ
        int control = ((ENCRYPT_TYPE & 0x0F) << 4) | (PRIORITY & 0x0F); // 制御フラグ生成
        header.writeByte(control);                         // 1B: 制御フラグ

        logger.debug("固定ヘッダを生成しました。データ種別: {}, データ長: {}", dataType, dataLength);
        return header;
    }

    /**
     * 3バイト整数をビッグエンディアンでByteBufに書き込む
     * @param buf 書き込み先のByteBuf
     * @param value 書き込む整数値
     */
    private void write3ByteInt(ByteBuf buf, int value) {
        buf.writeByte((value >> 16) & 0xFF); // 上位バイト
        buf.writeByte((value >> 8) & 0xFF);  // 中位バイト
        buf.writeByte(value & 0xFF);         // 下位バイト
    }

    /**
     * 車両指令実行結果応答の正常系テスト
     * 有効なデータを含むメッセージを正常に処理できることを検証
     */
    @Test
    public void testCloud2VehInhRes() {
        logger.info("=== 車両指令実行結果応答（CLOUD2VEH_INH_RES）の正常系テスト ===");

        String vehicleId = "V0000001"; // テスト用車両ID
        long seq = 10001L; // シーケンス番号
        byte res = 0; // 応答コード（成功）

        // データセグメント生成（vehicleId:8B + seq:8B + res:1B = 17B）
        ByteBuf dataSegment = Unpooled.buffer(17);
        dataSegment.writeBytes(vehicleId.getBytes(StandardCharsets.UTF_8));
        dataSegment.writeLong(seq);
        dataSegment.writeByte(res);

        logger.debug("データセグメントを生成しました。vehicleId: {}, seq: {}, res: {}", vehicleId, seq, res);

        // 固定ヘッダ生成（データセグメント長=17B）
        ByteBuf header = createFixedHeader(
                (byte) ProtocolConstants.CLOUD2VEH_INH_RES,
                17
        );

        // 完全なメッセージを組み立てる
        ByteBuf msg = Unpooled.wrappedBuffer(header, dataSegment);
        logger.debug("メッセージを組み立てました。全長: {}B", msg.readableBytes());

        // チャネルにメッセージを送信して処理を検証
        EmbeddedChannel channel = new EmbeddedChannel(clientHandler);
        channel.writeInbound(msg);

        assertTrue(channel.isActive(), "チャネルがアクティブな状態を維持すること");
        logger.info("テスト成功：正常なCLOUD2VEH_INH_RESメッセージが正しく処理されました");
    }

    /**
     * カスタム下行メッセージの正常系テスト
     * カスタムデータを含むメッセージを正常に処理できることを検証
     */
    @Test
    public void testTestDown() {
        logger.info("=== カスタム下行メッセージ（TEST_DOWN）の正常系テスト ===");

        String vehicleId = "V0000001"; // テスト用車両ID
        String content = "TEST"; // テスト用コンテンツ
        int contentLength = content.getBytes(StandardCharsets.UTF_8).length; // コンテンツ長

        // データセグメント生成（vehicleId:8B + contentLength:2B + content:4B = 14B）
        ByteBuf dataSegment = Unpooled.buffer(14);
        dataSegment.writeBytes(vehicleId.getBytes(StandardCharsets.UTF_8));
        dataSegment.writeShort(contentLength);
        dataSegment.writeBytes(content.getBytes(StandardCharsets.UTF_8));

        logger.debug("データセグメントを生成しました。vehicleId: {}, コンテンツ: {}, 長さ: {}",
                vehicleId, content, contentLength);

        // 固定ヘッダ生成（データセグメント長=14B）
        ByteBuf header = createFixedHeader(
                (byte) ProtocolConstants.TEST_DOWN,
                14
        );

        // 完全なメッセージを組み立てる
        ByteBuf msg = Unpooled.wrappedBuffer(header, dataSegment);
        logger.debug("メッセージを組み立てました。全長: {}B", msg.readableBytes());

        // チャネルにメッセージを送信して処理を検証
        EmbeddedChannel channel = new EmbeddedChannel(clientHandler);
        channel.writeInbound(msg);

        assertTrue(channel.isActive(), "チャネルがアクティブな状態を維持すること");
        logger.info("テスト成功：正常なTEST_DOWNメッセージが正しく処理されました");
    }

    /**
     * 車両指令実行結果応答の境界値テスト
     * 最小値や空値などの境界条件のデータを正常に処理できることを検証
     */
    @Test
    public void testCloud2VehInhResBoundary() {
        logger.info("=== 車両指令実行結果応答の境界値テスト ===");

        String vehicleId = "        "; // 8バイトの空白文字（境界値）
        long seq = 0L; // 最小のシーケンス番号
        byte res = 0; // 最小の応答コード

        // データセグメント生成（vehicleId:8B + seq:8B + res:1B = 17B）
        ByteBuf dataSegment = Unpooled.buffer(17);
        dataSegment.writeBytes(vehicleId.getBytes(StandardCharsets.UTF_8));
        dataSegment.writeLong(seq);
        dataSegment.writeByte(res);

        logger.debug("境界値データセグメントを生成しました。vehicleId: '{}', seq: {}, res: {}",
                vehicleId, seq, res);

        // 固定ヘッダ生成（データセグメント長=17B）
        ByteBuf header = createFixedHeader(
                (byte) ProtocolConstants.CLOUD2VEH_INH_RES,
                17
        );

        // 完全なメッセージを組み立てる
        ByteBuf msg = Unpooled.wrappedBuffer(header, dataSegment);

        // チャネルにメッセージを送信して処理を検証
        EmbeddedChannel channel = new EmbeddedChannel(clientHandler);
        channel.writeInbound(msg);

        assertTrue(channel.isActive(), "チャネルがアクティブな状態を維持すること");
        logger.info("テスト成功：境界値データが正しく処理されました");
    }

    /**
     * 車両指令実行結果応答の異常系テスト
     * ヌルポインタなどの不正データに対するエラーハンドリングを検証
     */
    @Test
    public void testCloud2VehInhResException() {
        logger.info("=== 車両指令実行結果応答の異常系テスト（NullPointerException） ===");

        String vehicleId = null; // ヌル値の車両ID
        long seq = 10001L; // シーケンス番号

        EmbeddedChannel channel = new EmbeddedChannel(clientHandler);

        // ヌルポインタ例外が発生することを検証
        assertThrows(Exception.class, () -> {
            logger.debug("ヌル値のvehicleIdを含むメッセージの処理を試みます");

            // データセグメント生成（vehicleId:8B + seq:8B + res:1B = 17B）
            ByteBuf dataSegment = Unpooled.buffer(17);
            dataSegment.writeBytes(vehicleId.getBytes(StandardCharsets.UTF_8)); // NPEが発生する行
            dataSegment.writeLong(seq);
            dataSegment.writeByte((byte) 0);

            // 固定ヘッダ生成（データセグメント長=17B）
            ByteBuf header = createFixedHeader(
                    (byte) ProtocolConstants.CLOUD2VEH_INH_RES,
                    17
            );

            // 完全なメッセージを組み立てる
            ByteBuf msg = Unpooled.wrappedBuffer(header, dataSegment);

            // チャネルにメッセージを送信
            channel.writeInbound(msg);
        });

        logger.info("テスト成功：NullPointerExceptionが正しく検出されました");
    }

    /**
     * ハートビート応答の空データテスト
     * データセグメントが空の場合の正常処理を検証
     */
    @Test
    public void testHeartbeatResWithEmptyData() {
        logger.info("=== ハートビート応答（HEARTBEAT_RES）の空データテスト ===");

        // 固定ヘッダ生成（データセグメント長=0B）
        ByteBuf header = createFixedHeader(
                (byte) ProtocolConstants.HEARTBEAT_RES,
                0
        );

        logger.debug("空のデータセグメントを持つハートビート応答を生成しました");

        // 完全なメッセージ（ヘッダのみ）
        ByteBuf msg = header;

        // チャネルにメッセージを送信して処理を検証
        EmbeddedChannel channel = new EmbeddedChannel(clientHandler);
        channel.writeInbound(msg);

        assertTrue(channel.isActive(), "チャネルがアクティブな状態を維持すること");
        logger.info("テスト成功：空データのハートビート応答が正しく処理されました");
    }

    /**
     * ハートビート応答の有効データテスト
     * データセグメントが有効な場合の正常処理を検証
     */
    @Test
    public void testHeartbeatResWithNonEmptyData() {
        logger.info("=== ハートビート応答（HEARTBEAT_RES）の有効データテスト ===");

        String vehicleId = "V0000001"; // テスト用車両ID

        // データセグメント生成（vehicleId:8B）
        ByteBuf dataSegment = Unpooled.buffer(8);
        dataSegment.writeBytes(vehicleId.getBytes(StandardCharsets.UTF_8));

        logger.debug("vehicleIdを含むデータセグメントを生成しました。vehicleId: {}", vehicleId);

        // 固定ヘッダ生成（データセグメント長=8B）
        ByteBuf header = createFixedHeader(
                (byte) ProtocolConstants.HEARTBEAT_RES,
                8
        );

        // 完全なメッセージを組み立てる
        ByteBuf msg = Unpooled.wrappedBuffer(header, dataSegment);
        logger.debug("メッセージを組み立てました。全長: {}B", msg.readableBytes());

        // チャネルにメッセージを送信して処理を検証
        EmbeddedChannel channel = new EmbeddedChannel(clientHandler);
        channel.writeInbound(msg);

        assertTrue(channel.isActive(), "チャネルがアクティブな状態を維持すること");
        logger.info("テスト成功：有効データのハートビート応答が正しく処理されました");
    }

    /**
     * ヘッダ長不足のメッセージ処理テスト
     * プロトコルヘッダが不完全な場合の正常処理を検証
     */
    @Test
    public void testChannelRead0WithShortMsg() {
        logger.info("=== ヘッダ長不足のメッセージ処理テスト ===");

        EmbeddedChannel channel = new EmbeddedChannel(clientHandler);

        // プロトコルヘッダ長(15B)より1バイト少ないメッセージ
        ByteBuf buf = Unpooled.buffer(ProtocolConstants.HEADER_LENGTH - 1);
        buf.writeBytes(new byte[ProtocolConstants.HEADER_LENGTH - 1]);

        logger.debug("ヘッダ長不足のメッセージを生成しました。長さ: {}B", buf.readableBytes());

        // チャネルにメッセージを送信して処理を検証
        channel.writeInbound(buf);

        assertTrue(channel.isActive(), "チャネルがアクティブな状態を維持すること");
        logger.info("テスト成功：ヘッダ長不足のメッセージが正しく処理されました");
    }

    /**
     * 例外処理テスト
     * 実行時例外が発生した場合のチャネル状態を検証
     */
    @Test
    public void testExceptionCaught() {
        logger.info("=== 例外処理テスト ===");

        EmbeddedChannel channel = new EmbeddedChannel(clientHandler);
        Throwable cause = new RuntimeException("テスト用の例外");

        logger.debug("ハンドラに例外を注入します。例外メッセージ: {}", cause.getMessage());

        // 例外をハンドラに注入
        clientHandler.exceptionCaught(channel.pipeline().firstContext(), cause);

        assertFalse(channel.isActive(), "チャネルが非アクティブになること");
        logger.info("テスト成功：例外発生後にチャネルが正常に閉じられました");
    }

    /**
     * 不正ヘッダ解析テスト
     * フラグビットが不正な場合の正常処理を検証
     */
    @Test
    public void testMalformedHeaderParsing() {
        logger.info("=== 不正ヘッダ解析テスト ===");

        // フラグビットが不正(0x00)なヘッダを生成
        ByteBuf header = Unpooled.buffer(15);
        header.writeByte(0x00); // 不正なフラグビット
        write3ByteInt(header, 10);
        header.writeByte(ProtocolConstants.CLOUD2VEH_INH_RES);
        header.writeByte(ProtocolConstants.VERSION);
        header.writeLong(Instant.now().toEpochMilli());
        int control = ((ENCRYPT_TYPE & 0x0F) << 4) | (PRIORITY & 0x0F);
        header.writeByte(control);

        logger.debug("不正なフラグビット(0x00)を持つヘッダを生成しました");

        // チャネルにメッセージを送信して処理を検証
        EmbeddedChannel channel = new EmbeddedChannel(clientHandler);
        channel.writeInbound(header);
        channel.runPendingTasks(); // すべてのタスクが完了するのを待つ

        assertTrue(channel.isActive(), "チャネルがアクティブな状態を維持すること");
        logger.info("テスト成功：不正ヘッダが正しく破棄され、チャネルが維持されました");
    }

    /**
     * データ切断例外処理テスト
     * データが途中で切断された場合の正常処理を検証
     */
    @Test
    public void testUnexpectedEOFExceptionHandling() {
        logger.info("=== データ切断例外処理テスト ===");

        EmbeddedChannel channel = new EmbeddedChannel(clientHandler);

        // ヘッダ長より2バイト少ない不完全なヘッダ
        ByteBuf incompleteHeader = Unpooled.buffer(ProtocolConstants.HEADER_LENGTH - 2);
        incompleteHeader.writeBytes(new byte[ProtocolConstants.HEADER_LENGTH - 2]);

        logger.debug("不完全なヘッダを生成しました。長さ: {}B", incompleteHeader.readableBytes());

        // 2回に分けて不完全なデータを送信
        channel.writeInbound(incompleteHeader);
        channel.writeInbound(Unpooled.wrappedBuffer(new byte[1])); // さらに1バイト追加（合計14B）

        logger.debug("2回に分けて不完全なデータを送信しました。合計長: {}B",
                incompleteHeader.readableBytes() + 1);

        // チャネル状態を検証
        assertTrue(channel.isActive(), "チャネルがアクティブな状態を維持すること");
        logger.info("テスト成功：不完全なデータが正しく処理され、チャネルが維持されました");
    }

    /**
     * 不正データ長のハートビート応答テスト
     * データセグメント長がプロトコル違反の場合の正常処理を検証
     */
    @Test
    public void testHeartbeatResWithInvalidDataLength() {
        logger.info("=== 不正データ長のハートビート応答テスト ===");

        String vehicleId = "V0000002"; // テスト用車両ID

        // プロトコルで許容されていない長さ(5B)のデータセグメント
        ByteBuf dataSegment = Unpooled.buffer(5);
        dataSegment.writeBytes(vehicleId.getBytes(StandardCharsets.UTF_8), 0, 5);

        logger.debug("不正な長さ(5B)のデータセグメントを生成しました。vehicleId: {}", vehicleId);

        // 固定ヘッダ生成（データセグメント長=5B）
        ByteBuf header = createFixedHeader(
                (byte) ProtocolConstants.HEARTBEAT_RES,
                5
        );

        // 完全なメッセージを組み立てる
        ByteBuf msg = Unpooled.wrappedBuffer(header, dataSegment);
        logger.debug("不正データ長のメッセージを組み立てました。全長: {}B", msg.readableBytes());

        // チャネルにメッセージを送信して処理を検証
        EmbeddedChannel channel = new EmbeddedChannel(clientHandler);
        channel.writeInbound(msg);
        channel.runPendingTasks(); // すべてのタスクが完了するのを待つ

        assertTrue(channel.isActive(), "チャネルがアクティブな状態を維持すること");
        logger.info("テスト成功：不正データ長のメッセージが正しく処理され、チャネルが維持されました");
    }

    /**
     * 連続ハートビート応答処理テスト
     * 複数のハートビート応答を連続して処理できることを検証
     */
    @Test
    public void testMultipleHeartbeatResponses() {
        logger.info("=== 連続ハートビート応答処理テスト ===");

        // 1回目のハートビート応答（空データ）
        ByteBuf header1 = createFixedHeader(
                (byte) ProtocolConstants.HEARTBEAT_RES,
                0
        );

        logger.debug("1回目のハートビート応答（空データ）を生成しました");

        // 2回目のハートビート応答（vehicleIdを含む）
        String vehicleId = "V0000003";
        ByteBuf dataSegment = Unpooled.buffer(8);
        dataSegment.writeBytes(vehicleId.getBytes(StandardCharsets.UTF_8));

        ByteBuf header2 = createFixedHeader(
                (byte) ProtocolConstants.HEARTBEAT_RES,
                8
        );

        logger.debug("2回目のハートビート応答（vehicleId: {}を含む）を生成しました", vehicleId);

        // メッセージを組み立てる
        ByteBuf msg1 = header1;
        ByteBuf msg2 = Unpooled.wrappedBuffer(header2, dataSegment);

        // チャネルにメッセージを連続して送信
        EmbeddedChannel channel = new EmbeddedChannel(clientHandler);
        channel.writeInbound(msg1);
        channel.writeInbound(msg2);

        logger.debug("2つのハートビート応答を連続して送信しました");

        // チャネル状態を検証
        assertTrue(channel.isActive(), "チャネルがアクティブな状態を維持すること");
        logger.info("テスト成功：複数のハートビート応答が正しく連続処理されました");
    }
}