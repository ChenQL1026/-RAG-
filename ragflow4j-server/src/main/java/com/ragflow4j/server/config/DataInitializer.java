package com.ragflow4j.server.config;

import com.ragflow4j.server.entity.User;
import com.ragflow4j.server.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * 启动时初始化基础数据。
 * <p>
 * 目前只做一件事：若用户表为空，则插入一个初始管理员账号，方便本地开发时
 * 直接用其 ownerId/createdBy 走通「建知识库 → 传文档」的完整流程。
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository userRepository;

    public DataInitializer(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }
        User admin = User.builder()
                .username("admin")
                .password("admin123")
                .email("admin@ragflow4j.com")
                .fullName("系统管理员")
                .role(User.UserRole.ADMIN)
                .status(User.UserStatus.ACTIVE)
                .build();
        userRepository.save(admin);
        log.info("已创建初始管理员账号：admin / admin123");
    }
}
