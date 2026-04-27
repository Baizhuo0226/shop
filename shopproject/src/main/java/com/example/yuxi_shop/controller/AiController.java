package com.example.yuxi_shop.controller;

import com.example.yuxi_shop.service.GetAiResponseService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.io.IOException;

@Controller
@RequestMapping("/shop")
@RequiredArgsConstructor
public class AiController {
    private final GetAiResponseService getAiResponseService;
    @GetMapping("/chat")
    public String chatPage() {
        return "ai";
    }
    @GetMapping("/ai")
    @ResponseBody
    public String ai(@RequestParam("prompt") String prompt) throws IOException, InterruptedException {
        String aiResponse = getAiResponseService.getAiResponse(prompt);
        if (aiResponse != null) {
            return aiResponse;
        }
        return "出现错误";
    }
}
