package com.web.vehiclecloud.tcp.server;

import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.*;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;

/**
 * TCPサーバ起動クラス（クラウド側シミュレーション）
 * Nettyフレームワークを使用したTCPサーバを実装し、指定ポートの監視、クライアント接続の受信、
 * クライアントから送信されたデータの処理を担当する。
 * Springの@ComponentアノテーションによりSpringコンテナで管理される。
 */
@Component
public class TcpServer {

    /** 設定ファイルから読み取るサーバポート（デフォルト8081） */
    @Value("${netty.server-port:8081}")
    private int port;

    /** クライアント接続要求を処理するイベントループグループ */
    private EventLoopGroup bossGroup;
    /** 接続済みクライアントの通信処理を担当するイベントループグループ */
    private EventLoopGroup workerGroup;
    /** サーバチャネル（クライアント接続を監視する） */
    private Channel serverChannel;

    /**
     * Springコンテナ初期化後に自動呼び出され、TCPサーバを起動する。
     *
     * @throws Exception ネットワーク設定失敗時
     */
    @PostConstruct
    public void start() throws Exception {
        // イベントループグループの初期化
        bossGroup = new NioEventLoopGroup();
        workerGroup = new NioEventLoopGroup();

        // サーバ起動用の設定
        ServerBootstrap b = new ServerBootstrap();
        b.group(bossGroup, workerGroup)
                .channel(NioServerSocketChannel.class)
                .childHandler(new ChannelInitializer<SocketChannel>() {
                    @Override
                    protected void initChannel(SocketChannel ch) {
                        // クライアントチャネルの処理パイプラインにハンドラを追加
                        ch.pipeline().addLast(new ServerHandler());
                    }
                })
                .option(ChannelOption.SO_BACKLOG, 128)    // 接続待ちキューサイズ設定
                .childOption(ChannelOption.SO_KEEPALIVE, true); // キープアライブ機能有効化

        // ポートバインドと起動処理
        ChannelFuture f = b.bind(port).sync();
        serverChannel = f.channel();
        System.out.println("TCPサーバを起動し、ポート" + port + "で待機中");
    }

    /**
     * Springコンテナ破棄前に自動呼び出され、TCPサーバを停止する。
     *
     * @throws Exception リソース解放失敗時
     */
    @PreDestroy
    public void stop() throws Exception {
        // リソースの順次解放
        if (serverChannel != null) {
            serverChannel.close();
        }
        if (bossGroup != null) {
            bossGroup.shutdownGracefully();
        }
        if (workerGroup != null) {
            workerGroup.shutdownGracefully();
        }
        System.out.println("TCPサーバを停止しました");
    }
}