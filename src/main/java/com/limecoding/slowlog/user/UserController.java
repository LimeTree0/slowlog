package com.limecoding.slowlog.user;

import com.limecoding.slowlog.user.dto.JoinUserRequestDto;
import com.limecoding.slowlog.user.dto.UserDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RequestMapping("/api/users")
@RestController
public class UserController {

    private final UserService userService;

    private UserController(
            UserService userService) {
        this.userService = userService;
    }


    @PostMapping
    public ResponseEntity<Void> join(
            @RequestBody JoinUserRequestDto requestDto
    ) {
        UserDto join = userService.join(requestDto);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(join.id())
                .toUri();

        return ResponseEntity.created(location).build();
    }
}
