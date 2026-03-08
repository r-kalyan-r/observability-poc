package com.obs.poc.user;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
public class UserController {
  private static final Logger log = LoggerFactory.getLogger(UserController.class);

  private final UserRepository repo;
  private final BCryptPasswordEncoder encoder;

  public UserController(UserRepository repo, BCryptPasswordEncoder encoder) {
    this.repo = repo;
    this.encoder = encoder;
  }

  @PostMapping("/api/users")
  public Map<String, Object> create(@RequestBody UserDto dto) {
    AppUser u = new AppUser();
    u.setUsername(dto.username());
    u.setPasswordHash(encoder.encode(dto.password()));
    repo.save(u);

    log.info("user_created username={}", dto.username());
    return Map.of("ok", true);
  }

  @PostMapping("/api/users/validate")
  public Map<String, Object> validate(@RequestBody UserDto dto) {
    var userOpt = repo.findByUsername(dto.username());
    boolean ok = userOpt.isPresent() && encoder.matches(dto.password(), userOpt.get().getPasswordHash());

    log.info("user_validate username={} result={}", dto.username(), ok);

    return Map.of("ok", ok);
  }
}