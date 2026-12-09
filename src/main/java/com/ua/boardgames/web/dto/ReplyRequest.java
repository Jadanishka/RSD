package com.ua.boardgames.web.dto;

import jakarta.validation.constraints.NotBlank;

public record ReplyRequest(@NotBlank String playerName, @NotBlank String text) {}
