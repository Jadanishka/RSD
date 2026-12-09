package com.ua.boardgames.web.dto;

import jakarta.validation.constraints.*;

public record ReviewRequest(@NotBlank String playerName, @NotNull @Min(1) @Max(5) Integer rating,
                            @NotBlank String text) {}
