package com.web.vehiclecloud.controller;

import com.web.vehiclecloud.entity.VehicleStatic;
import com.web.vehiclecloud.service.VehicleStaticService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

/**
 * 車両の準静的パラメータデータを表示するコントローラクラス。
 * このコントローラは、HTTPリクエストを処理し、データベースから取得した準静的パラメータを
 * ビューに渡して表示する役割を担う。
 */
@Controller
public class StaticDataController {

    private final VehicleStaticService vehicleStaticService;

    /**
     * コンストラクタ（constructor）を介したサービスクラスの依存性注入
     *
     * @param vehicleStaticService 準静的パラメータのビジネスロジックを提供するサービス
     */
    @Autowired
    public StaticDataController(VehicleStaticService vehicleStaticService) {
        this.vehicleStaticService = vehicleStaticService;
    }

    /**
     * 準静的パラメータ一覧ページを表示する
     *
     * @param model ビューにデータを渡すためのModelオブジェクト
     * @return ビュー名 "static-data"
     */
    @GetMapping("/static-data")
    public String showStaticDataPage(Model model) {
        // 全ての準静的パラメータデータをサービス層から取得
        List<VehicleStatic> staticList = vehicleStaticService.getAllStaticData();
        // 取得したデータをModelに設定してビューに渡す
        model.addAttribute("staticList", staticList);
        // ビュー名を返す
        return "static-data";
    }
}