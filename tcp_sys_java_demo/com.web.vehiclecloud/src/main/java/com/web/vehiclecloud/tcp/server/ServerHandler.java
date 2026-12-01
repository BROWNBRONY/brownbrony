package com.web.vehiclecloud.tcp.server;

import com.web.vehiclecloud.constants.ProtocolConstants;
import com.web.vehiclecloud.entity.CustomData;
import com.web.vehiclecloud.entity.VehicleStatic;
import com.web.vehiclecloud.service.CustomDataService;
import com.web.vehiclecloud.service.HeartbeatService;
import com.web.vehiclecloud.service.VehicleStaticService;
import com.web.vehiclecloud.util.ByteConverter;
import com.web.vehiclecloud.util.ProtocolParser;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

/**
 * Nettyサーバ側業務処理ハンドラ
 * ネットワークで受信したプロトコルパケットを解析し、車両データ・ハートビートなどの業務ロジックを処理する。
 */
@Component
public class ServerHandler extends SimpleChannelInboundHandler<ByteBuf> {

    private static final Logger logger = LoggerFactory.getLogger(ServerHandler.class);

    @Autowired
    private VehicleStaticService vehicleStaticService;
    @Autowired
    private CustomDataService customDataService;
    @Autowired
    private HeartbeatService heartbeatService;

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, ByteBuf msg) {
        if (msg.readableBytes() < ProtocolConstants.HEADER_LENGTH) {
            logger.warn("受信メッセージの長さが不足、メッセージを破棄: {}", msg.readableBytes());
            return;
        }

        ByteBuf retainedMsg = msg.retainedDuplicate();
        try {
            byte[] headerBytes = new byte[ProtocolConstants.HEADER_LENGTH];
            retainedMsg.readBytes(headerBytes);
            ProtocolParser.ProtocolHeader header = ProtocolParser.parseHeader(headerBytes);

            // 優先度と暗号化方式を出力
            logger.info("受信メッセージ: 優先度={}, 暗号化タイプ={}, データタイプ={}",
                    header.priority, header.encryptType, header.dataType);

            byte[] dataBytes = null;
            if (header.dataLen > 0 && retainedMsg.readableBytes() >= header.dataLen) {
                dataBytes = new byte[header.dataLen];
                retainedMsg.readBytes(dataBytes);
            } else if (header.dataLen > 0) {
                logger.warn("メッセージデータの長さが不足: 期待={}, 実際={}", header.dataLen, retainedMsg.readableBytes());
                return;
            }

            processMessageByType(ctx, header, dataBytes);
        } catch (Exception e) {
            logger.error("メッセージ処理中に例外発生", e);
        } finally {
            retainedMsg.release();
        }
    }

    private void processMessageByType(ChannelHandlerContext ctx, ProtocolParser.ProtocolHeader header, byte[] dataBytes) {
        switch (header.dataType) {
            case ProtocolConstants.VEH2CLOUD_INH:
                processVehicleStaticData(ctx, dataBytes);
                break;
            case ProtocolConstants.TEST_UP:
                processCustomData(ctx, dataBytes);
                break;
            case ProtocolConstants.HEARTBEAT:
                processHeartbeat(ctx, dataBytes);
                break;
            default:
                logger.info("未知のタイプのメッセージを受信: {}", header.dataType);
                break;
        }
    }

    private void processVehicleStaticData(ChannelHandlerContext ctx, byte[] dataBytes) {
        requireServiceNotNull(vehicleStaticService, "vehicleStaticService");

        VehicleStatic vehicleStatic = parseVehicleStaticData(dataBytes);
        vehicleStatic.setCreateTime(LocalDateTime.now());

        try {
            vehicleStaticService.saveStaticData(vehicleStatic);
            logger.info("車両準静的データ保存成功: {}", vehicleStatic.getVehicleId());
            sendStaticResponse(ctx, vehicleStatic.getVehicleId());
        } catch (Exception e) {
            logger.error("車両準静的データ保存失敗", e);
        }
    }

    private void processCustomData(ChannelHandlerContext ctx, byte[] dataBytes) {
        requireServiceNotNull(customDataService, "customDataService");

        CustomData customData = ProtocolParser.parseCustomData(dataBytes);
        customData.setDirection(0);
        customData.setCreateTime(LocalDateTime.now());

        try {
            customDataService.saveCustomData(customData);
            logger.info("カスタムデータ保存成功: {}", customData.getVehicleId());
        } catch (Exception e) {
            logger.error("カスタムデータ保存失敗", e);
        }
    }

    private void processHeartbeat(ChannelHandlerContext ctx, byte[] dataBytes) {
        requireServiceNotNull(heartbeatService, "heartbeatService");

        String vehicleId = new String(dataBytes, 0, Math.min(8, dataBytes.length), StandardCharsets.UTF_8);

        try {
            heartbeatService.updateHeartbeat(vehicleId, System.currentTimeMillis());
            logger.info("ハートビート更新成功: {}", vehicleId);
            sendHeartbeatResponse(ctx, vehicleId);
        } catch (Exception e) {
            logger.error("ハートビート更新失敗: {}", vehicleId, e);
        }
    }

    private void requireServiceNotNull(Object service, String serviceName) {
        if (service == null) {
            String message = serviceName + " is not initialized";
            logger.error(message);
            throw new NullPointerException(message);
        }
    }

    /**
     * バイト配列から車両の準静的パラメータを解析します。
     * バイト配列は特定のフォーマットに従っており、
     * 順次各フィールドを読み取ってVehicleStaticオブジェクトに変換します。
     *
     * @param data 解析対象のバイト配列
     * @return 解析された車両準静的パラメータを保持するVehicleStaticオブジェクト
     *         データがnullまたは長さ不足の場合はnullを返します
     */
    private VehicleStatic parseVehicleStaticData(byte[] data) {
        if (data == null || data.length < 9) {
            logger.warn("車両準静的データが未設定、もしくは長さ不足");
            return null;
        }

        VehicleStatic vs = new VehicleStatic();// 解析結果
        int pos = 0;// バイト配列内の現在位置を追跡する変数

        try {
            vs.setVehicleId(new String(data, pos, 8, StandardCharsets.UTF_8)); pos += 8;
            vs.setSwVersionLength(data[pos++] & 0xFF);
            int swLen = vs.getSwVersionLength();
            if (pos + swLen > data.length) {
                logger.warn("ソフトウェアバージョンの長さがデータ範囲を超えています");
                return vs;
            }
            vs.setSwVersion(new String(data, pos, swLen, StandardCharsets.UTF_8)); pos += swLen;

            vs.setHwVersionLength(data[pos++] & 0xFF);
            int hwLen = vs.getHwVersionLength();
            if (pos + hwLen > data.length) {
                logger.warn("ハードウェアバージョンの長さがデータ範囲を超えています");
                return vs;
            }
            vs.setHwVersion(new String(data, pos, hwLen, StandardCharsets.UTF_8)); pos += hwLen;

            vs.setAdVersionLength(data[pos++] & 0xFF);
            int adLen = vs.getAdVersionLength();
            if (pos + adLen > data.length) {
                logger.warn("ADバージョンの長さがデータ範囲を超えます");
                return vs;
            }
            vs.setAdVersion(new String(data, pos, adLen, StandardCharsets.UTF_8)); pos += adLen;

            vs.setComType(data[pos++] & 0xFF);
            vs.setPosConfidence(data[pos++] & 0xFF);
            vs.setTimeSync(data[pos++] & 0xFF);
            vs.setGnssType(data[pos++] & 0xFF);

            vs.setUserdefinedDataLength(data[pos++] & 0xFF);
            int userLen = vs.getUserdefinedDataLength();
            if (userLen > 0 && userLen != 255 && pos + userLen <= data.length) {
                vs.setUserdefinedData(bytesToHex(data, pos, userLen));
            } else {
                vs.setUserdefinedData(null);
            }
        } catch (Exception e) {
            logger.error("車両準静的データ解析失敗", e);
        }

        return vs;
    }

    /**
     * 準静的パラメータ応答をパッケージ化して送信する
     */
    private void sendStaticResponse(ChannelHandlerContext ctx, String vehicleId) {
        try {
            // 応答データセグメントを構築
            byte[] vehicleIdBytes = vehicleId.getBytes(StandardCharsets.UTF_8);
            byte[] seqBytes = ByteConverter.longToBigEndian(10001L, 8); // サンプルシーケンス
            byte res = 0; // 0=確認
            ByteBuffer dataBuf = ByteBuffer.allocate(8 + 8 + 1);
            dataBuf.put(vehicleIdBytes, 0, 8);
            dataBuf.put(seqBytes);
            dataBuf.put(res);

            // ヘッダを構築
            ProtocolParser.ProtocolHeader header = createResponseHeader(
                    ProtocolConstants.CLOUD2VEH_INH_RES,
                    dataBuf.capacity()
            );

            byte[] headerBytes = ProtocolParser.buildHeader(header);

            // 送信
            ByteBuf out = Unpooled.buffer(headerBytes.length + dataBuf.capacity());
            out.writeBytes(headerBytes);
            out.writeBytes(dataBuf.array());
            ctx.writeAndFlush(out);

            logger.info("準静的パラメータ応答送信: {}", vehicleId);
        } catch (Exception e) {
            logger.error("準静的パラメータ応答送信失敗", e);
        }
    }

    /**
     * ハートビート応答をパッケージ化して送信する
     */
    private void sendHeartbeatResponse(ChannelHandlerContext ctx, String vehicleId) {
        try {
            byte[] vehicleIdBytes = vehicleId.getBytes(StandardCharsets.UTF_8);
            ByteBuffer dataBuf = ByteBuffer.allocate(0);
            dataBuf.put(vehicleIdBytes, 0, 0);

            // ヘッダを構築
            ProtocolParser.ProtocolHeader header = createResponseHeader(
                    ProtocolConstants.HEARTBEAT_RES,
                    0
            );

            byte[] headerBytes = ProtocolParser.buildHeader(header);

            ByteBuf out = Unpooled.buffer(headerBytes.length + 0);
            out.writeBytes(headerBytes);
            out.writeBytes(dataBuf.array());
            ctx.writeAndFlush(out);

            logger.info("ハートビート応答送信: {}", vehicleId);
        } catch (Exception e) {
            logger.error("ハートビート応答送信失敗", e);
        }
    }

    private ProtocolParser.ProtocolHeader createResponseHeader(int dataType, int dataLength) {
        return new ProtocolParser.ProtocolHeader(
                ProtocolConstants.FLAG,
                dataLength,
                dataType,
                ProtocolConstants.VERSION,
                System.currentTimeMillis(),
                1,  // 優先度を1に設定
                0   // 暗号化方式を0に設定
        );
    }

    private String bytesToHex(byte[] bytes, int offset, int len) {
        if (bytes == null || offset < 0 || len <= 0 || offset + len > bytes.length) {
            return "";
        }

        StringBuilder sb = new StringBuilder();
        for (int i = offset; i < offset + len; i++) {
            sb.append(String.format("%02X", bytes[i]));
        }
        return sb.toString();
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
        logger.error("チャネル異常、接続を閉じます", cause);
        ctx.close();
    }
}