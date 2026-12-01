package com.web.vehiclecloud.tcp.client;

import io.netty.bootstrap.Bootstrap;
import io.netty.channel.*;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.DependsOn;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;

/**
 * TCPクライアント起動クラス（車載端末シミュレーション）
 * このクラスはNettyフレームワークを使用してTCPクライアントを作成し、サーバとの通信を行う。
 * Springフレームワークの依存性注入とライフサイクル管理を利用して、クライアントの自動起動と優雅な終了を実現する。
 */
@Component
@DependsOn("tcpServer") // tcpClientがtcpServer Beanに依存するよう強制設定（tcpServerが起動した後にtcpClientを起動）
public class TcpClient {

    // 設定ファイルからサーバポートを読み取り、デフォルト値は8081
    @Value("${netty.server-port:8081}")
    private int port;

    // 設定ファイルからクライアントのローカルポートを読み取り、デフォルト値は8082
    @Value("${netty.client-port:8082}")
    private int localPort;

    // I/O操作を処理するイベントループグループ
    private EventLoopGroup group;
    // クライアントのチャネル（サーバとの通信に使用）
    private Channel clientChannel;

    /**
     * SpringコンテナがこのBeanを初期化した後に自動的に呼び出され、TCPクライアントを起動する。
     *
     * @throws Exception 起動中に異常が発生した場合
     */
    @PostConstruct
    public void start() throws Exception {
        // I/O操作を処理するNioEventLoopGroupインスタンスを作成
        group = new NioEventLoopGroup();
        // クライアントの設定と起動を行うBootstrapインスタンスを作成
        Bootstrap b = new Bootstrap();
        // EventLoopGroupを設定
        b.group(group)
                // チャネルのタイプとしてNioSocketChannelを指定
                .channel(NioSocketChannel.class)
                // チャネルオプションを設定（TCPのKeep-Alive機能を有効化）
                .option(ChannelOption.SO_KEEPALIVE, true)
                // チャネルの初期化処理を行うChannelInitializerを追加
                .handler(new ChannelInitializer<SocketChannel>() {
                    @Override
                    protected void initChannel(SocketChannel ch) {
                        // チャネルのパイプラインにClientHandlerインスタンスを追加
                        ch.pipeline().addLast(new ClientHandler());
                    }
                });
        // 指定されたサーバアドレスとポートに接続し、接続完了を同期的に待機
        ChannelFuture f = b.connect("localhost", port).sync();
        // 接続成功後のチャネルインスタンスを取得
        clientChannel = f.channel();
        // クライアントの起動と接続成功を通知
        System.out.println("TCPクライアントを起動し、ポート" + port + "に接続しました");
    }

    /**
     * SpringコンテナがこのBeanを破棄する前に自動的に呼び出され、TCPクライアントを停止する。
     *
     * @throws Exception 停止中に異常が発生した場合
     */
    @PreDestroy
    public void stop() throws Exception {
        // クライアントチャネルが存在する場合、チャネルをクローズ
        if (clientChannel != null) {
            clientChannel.close();
        }
        // イベントループグループが存在する場合、優雅にシャットダウン
        if (group != null) {
            group.shutdownGracefully();
        }
        // クライアントの停止を通知
        System.out.println("TCPクライアントを停止しました。");
    }
}