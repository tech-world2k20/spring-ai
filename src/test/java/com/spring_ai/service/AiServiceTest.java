package com.spring_ai.service;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.ZoneId;
import java.util.TimeZone;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class AiServiceTest {

    @BeforeAll
    public static void setTimeZone(){
        TimeZone.setDefault(TimeZone.getTimeZone(ZoneId.of("Asia/Kolkata")));
    }


    @Autowired private AiService aiService;

    @Test
    public void testGetJoke(){
        long start = System.currentTimeMillis();
        var joke = aiService.getJoke("dog");

        System.out.println( joke);
        System.out.println((System.currentTimeMillis() - start)/1000);
    }

    @Test
    public void testEmbedText() {
        var embed = aiService.getEmbedding("This is a big text here");
        System.out.println(embed.length);
        for(float e: embed) {
            System.out.print(e+" ");
        }
    }

    @Test
    public void testIngestDataToVectorStore() {
        aiService.ingestDataToVectorStore("This is a sample text");
    }


    @Test
    public void testSimilaritySearch() {
        var res = aiService.similaritySearch("movies of different genre");
        for(var doc: res) {
            System.out.println(doc);
        }

    }

}