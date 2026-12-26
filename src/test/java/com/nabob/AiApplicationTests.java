package com.nabob;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import com.alibaba.dashscope.aigc.generation.GenerationOutput;
import com.alibaba.dashscope.aigc.generation.GenerationResult;
import com.nabob.service.ChatService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;
import org.springframework.util.StringUtils;

@SpringBootTest
class AiApplicationTests {
    @Autowired
    private ChatService chatService;

    @Autowired
    private Environment environment;

    @Test
    void chatServiceBeanLoads() {
        assertThat(chatService).isNotNull();
    }

    @Test
    void testAI() throws Exception {
        assumeTrue(
                StringUtils.hasText(environment.getProperty("ai.key")),
                "需要有效的 DashScope API Key");

        GenerationResult result =
                chatService.callWithMessage("你是谁，帮我写个冒泡排序");
        GenerationOutput output = result.getOutput();

        assertThat(output).isNotNull();
        assertThat(output.getChoices()).isNotEmpty();
        assertThat(output.getChoices().get(0).getMessage().getContent())
                .isNotBlank();
    }
}
