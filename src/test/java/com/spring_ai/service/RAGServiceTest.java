package com.spring_ai.service;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.ZoneId;
import java.util.TimeZone;

@SpringBootTest
class RAGServiceTest {

    @BeforeAll
    public static void setTimeZone(){
        TimeZone.setDefault(TimeZone.getTimeZone(ZoneId.of("Asia/Kolkata")));
    }


    @Autowired private RAGService ragService;


    @Test
    public void testIngestDataToVectorStore() {
        ragService.ingestDataToVectorStore();
    }


    @Test
    public void testAskAi() {
        String result = ragService.askAI("how to connect to my discord account?");
        System.out.println(result);
    }

    @Test
    public void testAskAiWithAdvisor() {
        String result = ragService.askAIWithAdvisor("""
                 hello my nmae is Atul. i am a singer
                """, "atul");
        System.out.println(result);
    }

}