package com.web.vehiclecloud;

import com.web.vehiclecloud.tcp.server.TcpServer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

/**
 * 車両クラウドプラットフォームのメインアプリケーションクラス
 * Spring Bootフレームワークを使用して開発されており、
 * アプリケーションの起動と基本設定を担当する。
 */
@SpringBootApplication
public class VehicleCloudApplication {

    /**
     * アプリケーションのエントリポイント  Spring Bootアプリケーションを起動する。
     * このメソッドは組み込みサーバ（Tomcat等）を起動し、
     * アプリケーションのコンフィギュレーションとコンポーネントをロードする。
     *
     * @param args コマンドライン引数（アプリケーション起動時の設定情報を渡すために使用）
     */
    public static void main(String[] args) {
        SpringApplication.run(VehicleCloudApplication.class, args);
    }

}