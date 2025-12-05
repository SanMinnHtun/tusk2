package com.KTU.KTUVotingapp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class KtuVotingappApplication {

	public static void main(String[] args) {
		SpringApplication.run(KtuVotingappApplication.class, args);
	}

}
