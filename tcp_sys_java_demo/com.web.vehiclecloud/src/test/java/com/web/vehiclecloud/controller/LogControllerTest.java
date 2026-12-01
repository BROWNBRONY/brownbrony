package com.web.vehiclecloud.controller;

import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * LogControllerの単体テストクラス
 * ログにHTTPステータス200 OKを明示的に出力
 */
@WebMvcTest(LogController.class)
public class LogControllerTest {

    private static final Logger log = LoggerFactory.getLogger(LogControllerTest.class);

    @Autowired
    private MockMvc mockMvc;

    /**
     * ログページの正常表示テスト
     */
    @Test
    public void testLogPage() throws Exception {
        log.info("=== TEST: ログページ表示テスト ===");
        log.info("INPUT: GET /log-page");

        // リクエスト実行
        ResultActions result = mockMvc.perform(get("/log-page"));

        // 先にレスポンスを取得してログに出力
        MvcResult mvcResult = result.andReturn();
        int statusCode = mvcResult.getResponse().getStatus();
        String statusText = (statusCode == 200) ? "200 OK" : "Error";

        log.info("OUTPUT: HTTP Status={} ({})", statusCode, statusText);
        log.info("OUTPUT: ViewName={}", mvcResult.getModelAndView().getViewName());

        // その後でアサーションを実行
        result.andExpect(status().isOk())
                .andExpect(view().name("system-log"))
                .andExpect(model().attributeExists("logLines"));
    }
}