package com.web.vehiclecloud.controller;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.web.vehiclecloud.entity.CustomData;
import com.web.vehiclecloud.service.CustomDataService;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;

import java.util.Collections;

/**
 * CustomDataControllerの単体テストクラス
 * ログにHTTPステータスを正しく記載
 */
@WebMvcTest(CustomDataController.class)
public class CustomDataControllerTest {

    private static final Logger log = LoggerFactory.getLogger(CustomDataControllerTest.class);

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CustomDataService customDataService;

    /**
     * カスタムデータページの正常表示テスト
     */
    @Test
    public void testCustomDataPage() throws Exception {
        // サービス層モック設定
        when(customDataService.getCustomDataByVehicleIdAndDirection(null, 0)).thenReturn(Collections.emptyList());
        when(customDataService.getCustomDataByVehicleIdAndDirection(null, 1)).thenReturn(Collections.emptyList());

        log.info("=== TEST: ページ表示テスト ===");
        log.info("INPUT: GET /custom-data");

        // リクエスト実行
        ResultActions result = mockMvc.perform(get("/custom-data"));

        // 先にレスポンスを取得してログに出力
        MvcResult mvcResult = result.andReturn();
        int statusCode = mvcResult.getResponse().getStatus();
        String statusText = getStatusText(statusCode); // ステータスコードに対応するテキストを取得

        log.info("OUTPUT: HTTP Status={} ({})", statusCode, statusText);
        log.info("OUTPUT: ViewName={}", mvcResult.getModelAndView().getViewName());

        // その後でアサーションを実行
        result.andExpect(status().isOk())
                .andExpect(view().name("custom-data"))
                .andExpect(model().attributeExists("upList", "downList"));

        verify(customDataService, times(2)).getCustomDataByVehicleIdAndDirection(any(), anyInt());
    }

    /**
     * カスタムデータ送信の正常処理テスト
     */
    @Test
    public void testSendCustomData() throws Exception {
        // サービス層モック設定
        when(customDataService.getCustomDataByVehicleIdAndDirection(null, 0)).thenReturn(Collections.emptyList());
        when(customDataService.getCustomDataByVehicleIdAndDirection(null, 1)).thenReturn(Collections.emptyList());
        when(customDataService.saveCustomData(any(CustomData.class))).thenReturn(1);

        log.info("=== TEST: データ送信テスト ===");
        log.info("INPUT: POST /send-custom-data");
        log.info("  PARAMS: vehicleId=V0000001, dataContent=TESTDATA");

        // リクエスト実行
        ResultActions result = mockMvc.perform(post("/send-custom-data")
                .param("vehicleId", "V0000001")
                .param("dataContent", "TESTDATA")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED));

        // 先にレスポンスを取得してログに出力
        MvcResult mvcResult = result.andReturn();
        int statusCode = mvcResult.getResponse().getStatus();
        String statusText = getStatusText(statusCode);

        log.info("OUTPUT: HTTP Status={} ({})", statusCode, statusText);
        log.info("OUTPUT: RedirectURL={}", mvcResult.getResponse().getRedirectedUrl());

        // その後でアサーションを実行
        result.andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/custom-data"));

        verify(customDataService, times(1)).saveCustomData(any(CustomData.class));
    }

    // ステータスコードに対応するテキストを返すヘルパーメソッド
    private String getStatusText(int statusCode) {
        switch (statusCode) {
            case 200: return "200 OK";
            case 302: return "302 Found";
            case 400: return "400 Bad Request";
            case 404: return "404 Not Found";
            case 500: return "500 Internal Server Error";
            default: return String.valueOf(statusCode);
        }
    }
}