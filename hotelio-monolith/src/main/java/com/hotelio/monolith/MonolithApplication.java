package com.hotelio.monolith;

import com.hotelio.monolith.service.BookingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;

@SpringBootApplication(scanBasePackages = {"com.hotelio", "com.hotelio.monolith"})
public class MonolithApplication {
  private static final Logger LOGGER = LoggerFactory.getLogger(MonolithApplication.class);

  public static void main(String[] args) {
    SpringApplication.run(MonolithApplication.class, args);
  }

  @Bean
  public CommandLineRunner logBeans(ApplicationContext ctx) {
    return args -> {
      String[] beans = ctx.getBeanNamesForType(BookingService.class);
      LOGGER.info("➡️  BookingService beans:");
      for (String name : beans) {
        LOGGER.info("    - {}: {}", name, ctx.getBean(name).getClass());
      }
    };
  }

}
