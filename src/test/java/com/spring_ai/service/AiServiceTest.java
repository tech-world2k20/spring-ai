package com.spring_ai.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class AiServiceTest {


    @Autowired private AiService aiService;

    @Test
    public void testGetJoke(){
        long start = System.currentTimeMillis();
        var joke = aiService.getJoke("dog");

        System.out.println( joke);
        System.out.println((System.currentTimeMillis() - start)/1000);
    }
}