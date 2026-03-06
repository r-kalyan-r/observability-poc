package com.obs.poc.ui;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

@Controller
public class WebController {
  private static final Logger log = LoggerFactory.getLogger(WebController.class);

  private final RestTemplate rest = new RestTemplate();

  @Value("${app.authServiceUrl}")
  private String authUrl;

  @GetMapping("/")
  public String loginPage(Model model) {
    model.addAttribute("message", "");
    return "login";
  }

  @PostMapping("/login")
  public String doLogin(@RequestParam String username,
                        @RequestParam String password,
                        Model model) {

    // NEVER log password
    log.info("ui_login_submit username={}", username);

    try {
      Map<String, String> req = Map.of("username", username, "password", password);
      @SuppressWarnings("unchecked")
      Map<String, Object> resp = rest.postForObject(authUrl + "/api/login", req, Map.class);

      boolean ok = resp != null && Boolean.TRUE.equals(resp.get("ok"));
      model.addAttribute("message", ok ? "Login successful ✅" : "Login failed ❌");

    } catch (Exception ex) {
      log.error("ui_login_error username={} err={}", username, ex.toString());
      model.addAttribute("message", "Auth service unreachable ❌");
    }

    return "login";
  }
}
