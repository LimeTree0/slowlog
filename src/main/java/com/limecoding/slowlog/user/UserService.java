package com.limecoding.slowlog.user;

import com.limecoding.slowlog.auth.dto.LoginRequestDto;
import com.limecoding.slowlog.exception.BusinessException;
import com.limecoding.slowlog.exception.ErrorCode;
import com.limecoding.slowlog.user.dto.JoinUserRequestDto;
import com.limecoding.slowlog.user.dto.UserDto;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Transactional
@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private static final String UK_USERS_EMAIL = "uk_users_email";

    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }


    public UserDto join(JoinUserRequestDto requestDto) {
        // 1) 입력 검증: DB를 쓰지 않으니 가장 먼저 검증
        RawPassword rawPassword = new RawPassword(requestDto.password());

        // 2) DB 조회
        if (userRepository.existsByEmail(requestDto.email())) {
            throw new BusinessException(
                    ErrorCode.USER_EMAIL_EXISTS,
                    "이미 존재하는 이메일입니다.");
        }

        // 3) 해싱: 가장 비싼 연산
        EncodedPassword encodedPassword = rawPassword.encode(passwordEncoder);

        User join = User.join(
                requestDto.email(),
                encodedPassword,
                requestDto.nickname()
        );

        try {
            User saved = userRepository.saveAndFlush(join);
            return UserDto.from(saved);
        } catch (DataIntegrityViolationException e) {
            if (isViolationOf(e, UK_USERS_EMAIL)) {
                throw new BusinessException(
                        ErrorCode.USER_EMAIL_EXISTS,
                        "이미 존재하는 이메일입니다.");
            }
            throw e;
        }
    }

    public UserDto login(LoginRequestDto requestDto) {
        User loginUser = userRepository.findByEmail(requestDto.email())
                .orElseThrow(() ->
                        new BusinessException(
                                ErrorCode.USER_LOGIN_FAILED,
                                "로그인에 실패하였습니다.")
                );
        boolean matches = loginUser
                .getPassword()
                .matches(requestDto.password(), passwordEncoder);

        if (!matches) {
            throw new BusinessException(
                    ErrorCode.USER_LOGIN_FAILED,
                    "로그인에 실패하였습니다.");
        }

        return UserDto.from(loginUser);
    }

    public UserDto findUserById(Long id) {
        User loginUser = userRepository.findById(id)
                .orElseThrow(() ->
                        new BusinessException(
                                ErrorCode.USER_LOGIN_FAILED,
                                "로그인에 실패하였습니다.")
                );

        return UserDto.from(loginUser);
    }

    private boolean isViolationOf(DataIntegrityViolationException e, String constraintName) {
        return e.getCause() instanceof ConstraintViolationException cve   // org.hibernate.exception
                && constraintName.equalsIgnoreCase(cve.getConstraintName());
    }
}
