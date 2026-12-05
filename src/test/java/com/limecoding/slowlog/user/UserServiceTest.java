package com.limecoding.slowlog.user;

import com.limecoding.slowlog.exception.BusinessException;
import com.limecoding.slowlog.exception.ErrorCode;
import com.limecoding.slowlog.user.dto.JoinUserRequestDto;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class UserServiceTest {
    private static final int THREAD_COUNT = 10;
    private static final String SAME_EMAIL = "race@example.com";

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @AfterEach
    void tearDown() {
        userRepository.deleteAll();
    }

    @Test
    @DisplayName("같은 이메일로 동시에 가입하면 1건만 성공하고 나머지는 USER_EMAIL_EXISTS여야 한다")
    void join_sameEmail_concurrently() throws InterruptedException {
        AtomicInteger success = new AtomicInteger();
        AtomicInteger emailExists = new AtomicInteger();
        List<Throwable> unexpected = new CopyOnWriteArrayList<>();

        CountDownLatch startGate = new CountDownLatch(1);
        CountDownLatch doneGate = new CountDownLatch(THREAD_COUNT);

        try (ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT)) {
            for (int i = 0; i < THREAD_COUNT; i++) {
                int index = i;
                executor.submit(() -> {
                    try {
                        startGate.await();  // 전원이 모일 때까지 대기
                        userService.join(new JoinUserRequestDto(
                                SAME_EMAIL, "password1234", "닉" + index));
                        success.incrementAndGet();
                    } catch (BusinessException e) {
                        if (e.getErrorCode() == ErrorCode.USER_EMAIL_EXISTS) {
                            emailExists.incrementAndGet();
                        } else {
                            unexpected.add(e);
                        }
                    } catch (Throwable t) {
                        // DataIntegrityViolationException이 여기로 들어온다
                        unexpected.add(t);
                    } finally {
                        // 성공이든 실패든 반드시 내려야 한다. catch 안에 두면
                        // 성공한 스레드가 countDown을 안 해서 래치가 0이 되지 않는다
                        doneGate.countDown();
                    }
                });
            }

            startGate.countDown();  // 동시 출발
            assertThat(doneGate.await(30, TimeUnit.SECONDS))
                    .as("30초 안에 모든 스레드가 끝나야 한다")
                    .isTrue();
        }

        unexpected.forEach(t -> System.out.println("예상 못한 예외: " + t.getClass().getName()));

        // DB의 unique 제약이 막아주므로 데이터는 1건만 남는다 (통과한다)
        assertThat(userRepository.count()).isEqualTo(1);
        assertThat(success.get()).isEqualTo(1);

        // 여기서 실패한다. existsByEmail 체크를 통과한 스레드들이
        // DataIntegrityViolationException을 받고, 이게 500으로 나간다
        assertThat(unexpected).isEmpty();
        assertThat(emailExists.get()).isEqualTo(THREAD_COUNT - 1);
    }
}