package com.web.vehiclecloud.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.io.BufferedReader;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;

/**
 * ログページコントローラ
 * このコントローラはシステムログページ関連のHTTPリクエストを処理し、システムログの表示を担当する。
 */
@Controller
public class LogController {

    /**
     * GET /log-page リクエストを処理し、システムログページを表示する
     *
     * @param model ビューにデータを渡すためのModelオブジェクト
     * @return ビュー名 "system-log"（Springが設定に基づいて対応するビューファイルを検索）
     */
    @GetMapping("/log-page")
    public String logPage(Model model) {
        // ログ行を格納するリストを作成
        List<String> logLines = new ArrayList<>();
        try (
                // ログファイルから内容を読み取るためのBufferedReaderを作成
                // ログファイルパス："logs/application.log"
                BufferedReader reader = new BufferedReader(new FileReader("logs/application.log"))
        ) {
            String line;
            // ログファイルを逐行読み取り
            while ((line = reader.readLine()) != null) {
                // 読み取ったログ行をlogLinesリストに追加
                logLines.add(line);
            }
        } catch (Exception e) {
            // ログファイル読み取り中に例外が発生した場合、エラーメッセージをリストに追加
            logLines.add("ログファイルの読み取りに失敗: " + e.getMessage());
        }
        // ログ行リストをモデルに設定（ビューで使用可能にする）
        model.addAttribute("logLines", logLines);
        // ビュー名を返却（Springがビューファイルを検索してレンダリング）
        return "system-log";
    }
}