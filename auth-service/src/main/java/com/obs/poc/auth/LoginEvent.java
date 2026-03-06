package com.obs.poc.auth;

import java.time.Instant;

public record LoginEvent(String username, boolean success, String reason, Instant ts) {}