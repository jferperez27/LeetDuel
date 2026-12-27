package dev.jferperez.duel_server.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record CreateMatchDto(@NotNull @Min(2) @Max(8) Integer maxPlayers) {
}
