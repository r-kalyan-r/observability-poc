package com.obs.poc.auth;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.*;

@RestController
public class AuthController {
  private static final Logger log = LoggerFactory.getLogger(AuthController.class);

  private final UserClient userClient;
  private final KafkaTemplate<String, Object> kafka;

  private final AtomicInteger extraDelayMs = new AtomicInteger(0);

  public AuthController(UserClient userClient, KafkaTemplate<String, Object> kafka) {
    this.userClient = userClient;
    this.kafka = kafka;
  }

  // Toggle to simulate latency: /api/toggles/delay?ms=2000
  @PostMapping("/api/toggles/delay")
  public Map<String, Object> setDelay(@RequestParam int ms) {
    extraDelayMs.set(Math.max(0, ms));
    log.warn("delay_toggle_set delayMs={}", extraDelayMs.get());
    return Map.of("delayMs", extraDelayMs.get());
  }

  @PostMapping("/api/login")
  public Map<String, Object> login(@RequestBody Map<String, String> body) throws Exception {
    String username = body.get("username");
    String password = body.get("password"); // never log this

    int d = extraDelayMs.get();
    if (d > 0) Thread.sleep(d);

    boolean ok;
    String reason;

    try {
      ok = userClient.validate(username, password);
      reason = ok ? "OK" : "INVALID_CREDENTIALS";
    } catch (Exception ex) {
      ok = false;
      reason = "USER_SERVICE_ERROR";
      log.error("login_error username={} reason={} err={}", username, reason, ex.toString());
    }

    // Important: logs show which user failed and why
    log.info("login_attempt username={} success={} reason={}", username, ok, reason);

    // publish audit event to Kafka
    kafka.send("auth-events", username, new LoginEvent(username, ok, reason, Instant.now()));

    return Map.of("ok", ok);
  }
}