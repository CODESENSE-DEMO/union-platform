package io.union.sample.auth;

import io.union.sample.member.Member;
import io.union.sample.member.MemberRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

/** 시연용 기본 계정을 넣는다. admin@union.io / admin1234 (ADMIN), user@union.io / user1234 (USER) */
@Configuration
public class DemoDataInitializer {

    private static final Logger log = LoggerFactory.getLogger(DemoDataInitializer.class);

    @Bean
    ApplicationRunner demoData(MemberRepository repo, PasswordEncoder encoder) {
        return args -> {
            if (repo.count() > 0) return;
            repo.save(new Member("admin@union.io", "관리자", encoder.encode("admin1234"), "ADMIN"));
            repo.save(new Member("user@union.io", "일반사용자", encoder.encode("user1234"), "USER"));
            log.info("데모 계정 생성: admin@union.io/admin1234, user@union.io/user1234");
        };
    }
}
