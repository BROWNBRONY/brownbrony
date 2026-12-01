package com.web.vehiclecloud.controller;

import com.web.vehiclecloud.entity.VehicleStatic;
import com.web.vehiclecloud.service.VehicleStaticService;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;

import java.util.Collections;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * StaticDataControllerの単体テストクラス
 * ログにHTTPステータス200 OKを明示的に出力
 */
@WebMvcTest(StaticDataController.class)
public class StaticDataControllerTest {

    private static final Logger log = LoggerFactory.getLogger(StaticDataControllerTest.class);

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private VehicleStaticService vehicleStaticService;

    /**
     * 準静的データ一覧ページの正常表示テスト
     */
    @Test
    public void testStaticDataPage() throws Exception {
        // サービスメソッドのモック設定
        when(vehicleStaticService.getAllStaticData())
                .thenReturn(Collections.singletonList(new VehicleStatic()));

        log.info("=== TEST: 静的データページ表示テスト ===");
        log.info("INPUT: GET /static-data");

        // リクエスト実行
        ResultActions result = mockMvc.perform(get("/static-data"));

        // 先にレスポンスを取得してログに出力
        MvcResult mvcResult = result.andReturn();
        int statusCode = mvcResult.getResponse().getStatus();
        String statusText = (statusCode == 200) ? "200 OK" : "Error";

        log.info("OUTPUT: HTTP Status={} ({})", statusCode, statusText);
        log.info("OUTPUT: ViewName={}", mvcResult.getModelAndView().getViewName());

        // その後でアサーションを実行
        result.andExpect(status().isOk())
                .andExpect(view().name("static-data"))
                .andExpect(model().attributeExists("staticList"));
    }
}