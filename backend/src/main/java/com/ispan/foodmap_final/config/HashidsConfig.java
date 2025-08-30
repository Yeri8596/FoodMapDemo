package com.ispan.foodmap_final.config;

import org.hashids.Hashids;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class HashidsConfig {
	
		private static String SALT = "ZSOFKDJIAJDJ1245";
		
		private Integer MIN_LENGTH = 6;
		
		@Bean
		public Hashids hashids() {
			return new Hashids(SALT, MIN_LENGTH);
		}
}
