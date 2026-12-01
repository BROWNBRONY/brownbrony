package com.web.vehiclecloud.controller;

import com.web.vehiclecloud.entity.CustomData;
import com.web.vehiclecloud.service.CustomDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;

/**
 * カスタムデータ表示及び送信コントローラ
 * このコントローラはカスタムデータ関連のHTTPリクエストを処理し、
 * カスタムデータの表示ページと下りデータ送信機能を提供する。
 */
@Controller
public class CustomDataController {

    // CustomDataServiceのインスタンスを注入
    private final CustomDataService customDataService;

    /**
     * コンストラクタによる依存性注入
     *
     * @param customDataService カスタムデータサービスインスタンス
     */
    @Autowired
    public CustomDataController(CustomDataService customDataService) {
        this.customDataService = customDataService;
    }

    /**
     * GET /custom-data リクエストを処理し、カスタムデータページを表示する
     *
     * @param model ビューにデータを渡すためのModelオブジェクト
     * @return ビュー名 "custom-data"
     */
    @GetMapping("/custom-data")
    public String customDataPage(Model model) {
        // 上りデータ（方向0）一覧を取得
        List<CustomData> upList = customDataService.getCustomDataByVehicleIdAndDirection("", 0);
        // 下りデータ（方向1）一覧を取得
        List<CustomData> downList = customDataService.getCustomDataByVehicleIdAndDirection("", 1);

        // モデルにデータを設定
        model.addAttribute("upList", upList);
        model.addAttribute("downList", downList);

        return "custom-data";
    }

    /**
     * POST /send-custom-data リクエストを処理し、カスタム下りデータを送信する
     *
     * @param vehicleId 車両ID
     * @param dataContent 送信データ内容
     * @param model ビューにデータを渡すためのModelオブジェクト
     * @param redirectAttributes リダイレクト時の一時データを保持するオブジェクト
     * @return リダイレクト先URL
     */
    @PostMapping("/send-custom-data")
    public String sendCustomData(
            @RequestParam("vehicleId") String vehicleId,
            @RequestParam("dataContent") String dataContent,
            Model model,
            RedirectAttributes redirectAttributes) {

        // 下りデータオブジェクトを生成
        CustomData customData = new CustomData();
        customData.setVehicleId(vehicleId);
        customData.setDirection(1); // 1: 下りデータ
        customData.setDataLen(dataContent.getBytes(StandardCharsets.UTF_8).length);
        customData.setData(dataContent);
        customData.setCreateTime(LocalDateTime.now());

        // データを保存
        customDataService.saveCustomData(customData);

        // データ一覧を再取得
        List<CustomData> upList = customDataService.getCustomDataByVehicleIdAndDirection("", 0);
        List<CustomData> downList = customDataService.getCustomDataByVehicleIdAndDirection("", 1);

        // コンソール出力（デバッグ用）
        System.out.println("上りデータ件数: " + upList.size());
        System.out.println("下りデータ件数: " + downList.size());

        // モデルにデータを設定
        model.addAttribute("upList", upList);
        model.addAttribute("downList", downList);
        model.addAttribute("msg", "下りデータを送信しました！");

        // リダイレクト時のフラッシュメッセージを設定
        redirectAttributes.addFlashAttribute("successMsg", "データ送信に成功しました！");

        return "redirect:/custom-data";
    }
}