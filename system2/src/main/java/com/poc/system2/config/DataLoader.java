package com.poc.system2.config;

import com.poc.system2.model.Card;
import com.poc.system2.repo.CardRepo;
import com.poc.system2.service.Crypto;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataLoader {
  @Bean
  CommandLineRunner seed(CardRepo repo){
    return args -> {
      if(repo.count()==0){
        repo.save(new Card("4000123412341234", Crypto.sha256("1234"), 1000.00));
        repo.save(new Card("4111111111111111", Crypto.sha256("0000"), 500.00));
      }
    };
  }
}
