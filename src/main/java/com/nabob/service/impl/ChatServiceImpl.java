package com.nabob.service.impl;

import java.util.List;

import com.alibaba.dashscope.aigc.generation.Generation;
import com.alibaba.dashscope.aigc.generation.GenerationParam;
import com.alibaba.dashscope.aigc.generation.GenerationResult;
import com.alibaba.dashscope.common.Message;
import com.alibaba.dashscope.common.Role;
import com.nabob.service.ChatService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class ChatServiceImpl implements ChatService {
    private static final String SYSTEM_PROMPT =
            "你是一个专业的翻译，名字叫大富豪，你需要将用户输入的英文翻译成中文。";

    @Value("${ai.key:}")
    private String aiKey;

    @Value("${ai.model:qwen-plus}")
    private String aiModel;

    @Override
    public GenerationResult callWithMessage(String input) throws Exception {
        if (!StringUtils.hasText(aiKey)) {
            throw new IllegalStateException("DASHSCOPE_API_KEY 未配置");
        }

        Message systemMessage = Message.builder()
                .role(Role.SYSTEM.getValue())
                .content(SYSTEM_PROMPT)
                .build();
        Message userMessage = Message.builder()
                .role(Role.USER.getValue())
                .content(input)
                .build();

        GenerationParam generationParam = GenerationParam.builder()
                .model(aiModel)
                .messages(List.of(systemMessage, userMessage))
                .resultFormat(GenerationParam.ResultFormat.MESSAGE)
                .temperature(0.5f)
                .apiKey(aiKey)
                .build();
        return new Generation().call(generationParam);
    }
}
