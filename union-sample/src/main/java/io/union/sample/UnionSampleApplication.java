package io.union.sample;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Union Framework 데모 애플리케이션.
 * 실행 후 http://localhost:8080 에서 회원 가입 → 로그인 → 회원 조회 흐름을 시연할 수 있다.
 */
@SpringBootApplication
public class UnionSampleApplication {
    public static void main(String[] args) {
        SpringApplication.run(UnionSampleApplication.class, args);
    }
}
