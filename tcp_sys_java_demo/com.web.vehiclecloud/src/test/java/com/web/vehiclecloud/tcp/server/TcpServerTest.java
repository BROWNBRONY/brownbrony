package com.web.vehiclecloud.tcp.server;

import org.junit.jupiter.api.*;

import java.lang.reflect.Field;
import java.net.Socket;

/**
 * TcpServerの接続フロー単体テスト
 * start/stopの基本フローのみを検証し、業務データの処理は含まない
 */
class TcpServerTest {

    @Test
    void testTcpServerStartStop() throws Exception {
        // テスト対象のTcpServerインスタンスを生成
        TcpServer server = new TcpServer();

        // 反射APIを使用してポート番号を8082に設定（Clientとのポート衝突を避ける）
        Field portField = TcpServer.class.getDeclaredField("port");
        portField.setAccessible(true);
        portField.set(server, 8082);

        // サーバーを起動し、例外が発生しないことを検証
        Assertions.assertDoesNotThrow(server::start, "サーバー起動に失敗");

        // Socket接続でポートが正常にリッスンしていることを確認
        try (Socket socket = new Socket("localhost", 8082)) {
            Assertions.assertTrue(socket.isConnected(), "サーバーがリッスンしていません");
        }

        // サーバーを停止し、例外が発生しないことを検証
        Assertions.assertDoesNotThrow(server::stop, "サーバー停止に失敗");
    }
}