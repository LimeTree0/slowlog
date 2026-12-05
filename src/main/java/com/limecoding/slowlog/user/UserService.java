package com.limecoding.slowlog.user;

import com.limecoding.slowlog.exception.BusinessException;
import com.limecoding.slowlog.exception.ErrorCode;
import com.limecoding.slowlog.user.dto.JoinUserRequestDto;
import com.limecoding.slowlog.user.dto.UserDto;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Transactional
@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }


    public UserDto join(JoinUserRequestDto requestDto) {
        if (userRepository.existsByEmail(requestDto.email())) {
            throw new BusinessException(
                    ErrorCode.USER_EMAIL_EXISTS,
                    "이미 존재하는 이메일입니다.");
        }

        String encodedPassword = passwordEncoder.encode(requestDto.password());

        User join = User.join(
                requestDto.email(),
                encodedPassword,
                requestDto.nickname()
        );

        User save = userRepository.save(join);

        return UserDto.from(save);
    }
}
