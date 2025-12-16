package com.example.guandan_review;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@SpringBootApplication
@MapperScan("com.example.guandan_review.mapper")
@EnableTransactionManagement
public class GuandanReviewApplication {

	public static void main(String[] args) {
		SpringApplication.run(GuandanReviewApplication.class, args);
	}

}
