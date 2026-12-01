package com.web.vehiclecloud.tcp.client;

import org.junit.jupiter.api.*;
import java.io.IOException;
import java.lang.reflect.Field;
import java.net.ServerSocket;

/**
 * TcpClient接続フローの単体テスト
 * start/stopフローのみをテストし、業務データは含まない
 */
class TcpClientTest {

    private static final int TEST_PORT = 8081; // テスト用ポート番号
    private static ServerSocket mockServer; // モックサーバー

    @BeforeAll
    static void setUpServer() throws IOException {
        // テスト用のモックサーバーを起動し、指定ポートで待機
        mockServer = new ServerSocket(TEST_PORT);
        System.out.println("モックサーバーがポート" + TEST_PORT + "で起動しました");

        // 非同期で接続を受け付けるスレッドを起動
        new Thread(() -> {
            try {
                System.out.println("モックサーバーが接続を待機中...");
                mockServer.accept(); // 接続を待ち受ける
                System.out.println("モックサーバーにクライアントが接続しました");
            } catch (IOException e) {
                System.err.println("モックサーバーの接続受付でエラー: " + e.getMessage());
            }
        }).start();
    }

    @AfterAll
    static void tearDownServer() throws IOException {
        // モックサーバーをクローズし、リソースを解放
        if (mockServer != null && !mockServer.isClosed()) {
            mockServer.close();
            System.out.println("モックサーバーが正常にクローズされました");
        }
    }

    @Test
    void testStartStopFlow() throws Exception {
        System.out.println("=== TcpClientのstart/stopフローテスト開始 ===");

        // テスト対象のTcpClientインスタンスを作成
        TcpClient client = new TcpClient();

        // リフレクションを使用してポート番号を設定
        Field portField = TcpClient.class.getDeclaredField("port");
        portField.setAccessible(true);
        portField.set(client, TEST_PORT);
        System.out.println("TcpClientにポート" + TEST_PORT + "を設定しました");

        // 接続開始
        client.start();
        System.out.println("TcpClientが正常に起動しました");

        // 接続終了
        client.stop();
        System.out.println("TcpClientが正常に停止しました");

        System.out.println("=== TcpClientのstart/stopフローテスト完了 ===");
    }
}