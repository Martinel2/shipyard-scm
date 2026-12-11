package com.dbtest.scm;

import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import javax.sql.DataSource;
import java.sql.Connection;

@Slf4j
@SpringBootApplication
public class ScmApplication {

    public static void main(String[] args) {
        SpringApplication.run(ScmApplication.class, args);
        log.info("애플리케이션이 시작되었습니다. (http://localhost:8080)");
    }

    @PreDestroy
    public void onExit() {
        log.info("애플리케이션을 종료합니다.");
    }

    // DB 접속 테스트 (앱 켜질 때 실행됨)
    @Bean
    public CommandLineRunner checkDbConnection(DataSource dataSource) {
        return args -> {
            try (Connection conn = dataSource.getConnection()) {
                log.info("DB 접속 성공. URL: {}", conn.getMetaData().getURL());
            } catch (Exception e) {
                log.error("DB 접속 실패! 설정을 확인하세요.", e);
            }
        };
    }
}
