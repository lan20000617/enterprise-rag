package com.enterprise.rag.service.embedding;

import com.enterprise.rag.service.chat.ChatService;
import com.enterprise.rag.service.rag.RagChatService;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class OllamaChatServiceTest {

    @Autowired
    private ChatService chatService;
    @Autowired
    private  RagChatService ragChatService;
    @Autowired
    private  PasswordEncoder passwordEncoder;



    @Test
    void embedShouldReturn1024DimensionalVector() {


        System.out.println(passwordEncoder.encode("123456"));

    }
    @Test
    void chatTest() {
        List<String> stringList = new ArrayList<>();
        List<String> responseResult = new ArrayList<>();
        stringList.add("工作满5年有几天年假？");

        for (int i = 0; i < stringList.size(); i++) {
            String response = ragChatService.chat(9L, stringList.get(i));
            responseResult.add(response);
        }
        System.out.println(responseResult);
    }
}
