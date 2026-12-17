package com.pandafood.infrastructure.gemini;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class GeminiAiClient {

    public String generateRecommendation(String prompt, String contextData) {
        log.info("Calling Google Gemini AI API for PandaFood recommendation");
        // Tích hợp Google Gemini REST API / SDK
        return "Gợi ý từ Panda AI dựa trên ngữ cảnh sinh viên";
    }
}
