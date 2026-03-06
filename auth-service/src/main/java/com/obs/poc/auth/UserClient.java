package com.obs.poc.auth;

import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class UserClient {
  private final RestTemplate rest = new RestTemplate();

  @Value("${app.userServiceUrl}")
  private String userUrl;

  @SuppressWarnings("unchecked")
  public boolean validate(String username, String password) {
    Map<String, String> req = Map.of("username", username, "password", password);
    Map<String, Object> resp = rest.postForObject(userUrl + "/api/users/validate", req, Map.class);
    return resp != null && Boolean.TRUE.equals(resp.get("ok"));
  }
}