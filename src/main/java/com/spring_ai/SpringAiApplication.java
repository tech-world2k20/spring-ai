package com.spring_ai;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.time.ZoneId;
import java.util.TimeZone;

@SpringBootApplication
public class SpringAiApplication {

	public static void main(String[] args) {
        TimeZone.setDefault(TimeZone.getTimeZone(ZoneId.of("Asia/Kolkata")));
        System.out.println("JVM timezone :: " +  TimeZone.getDefault().getID());
		SpringApplication.run(SpringAiApplication.class, args);
	}

}
