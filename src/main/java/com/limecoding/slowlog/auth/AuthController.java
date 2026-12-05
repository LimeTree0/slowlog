package com.limecoding.slowlog.auth;

import com.limecoding.slowlog.auth.dto.LoginRequestDto;
import com.limecoding.slowlog.auth.dto.LoginResponseDto;
import com.limecoding.slowlog.exception.BusinessException;
import com.limecoding.slowlog.exception.ErrorCode;
import com.limecoding.slowlog.user.UserService;
import com.limecoding.slowlog.user.dto.UserDto;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RequestMapping("/api/auth")
@RestController
public class AuthController {

    private final UserService userService;

    public AuthController(
            UserService userService
    ) {
        this.userService = userService;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(
            @RequestBody LoginRequestDto request,
            HttpServletRequest httpRequest) {
        UserDto login = userService.login(request);
        // 3. 세션에 로그인 정보 저장
        HttpSession session = httpRequest.getSession();
        httpRequest.changeSessionId();
        session.setAttribute(SessionConst.LOGIN_USER_ID, login.id());

        return ResponseEntity.ok(new LoginResponseDto(login.id(), login.nickname()));
    }

    @GetMapping("/me")
    public ResponseEntity<UserDto> me(HttpServletRequest request) {
        HttpSession session = request.getSession(false);

        if (session == null) {
            throw new BusinessException(ErrorCode.USER_LOGIN_REQUIRED);
        }

        Object attribute = session.getAttribute(SessionConst.LOGIN_USER_ID);

        if (attribute == null) {
            session.invalidate();
            throw new BusinessException(ErrorCode.USER_LOGIN_REQUIRED);
        }

        Long id = (Long) attribute;

        UserDto userById = userService.findUserById(id);

        return ResponseEntity.ok(userById);
    }
}
