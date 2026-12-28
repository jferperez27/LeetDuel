package dev.jferperez.duel_server.controller;

import dev.jferperez.duel_server.dto.CreateMatchDto;
import dev.jferperez.duel_server.model.User;
import dev.jferperez.duel_server.responses.MatchResponse;
import dev.jferperez.duel_server.service.MatchService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/matches")
public class MatchController {
    private final MatchService matchService;
    public MatchController(MatchService matchService) {
        this.matchService = matchService;
    }

    @PostMapping()
    @ResponseStatus(HttpStatus.CREATED)
    public MatchResponse createMatch(@AuthenticationPrincipal User host,
                                                     @Valid @RequestBody CreateMatchDto dto) {
        return matchService.create(host, dto.maxPlayers());
    }

    @GetMapping("/by-code/{code}")
    public MatchResponse findMatchByCode(@PathVariable String code) {
        return matchService.findByCode(code);
    }

    @PostMapping("/{id}/join")
    public MatchResponse joinMatch(@AuthenticationPrincipal User user,
                                                   @PathVariable String id) {
        return matchService.join(user, id);
    }

    @PostMapping("/{id}/leave")
    public MatchResponse leaveMatch(@AuthenticationPrincipal User user,
                                                    @PathVariable String id) {
        return matchService.leave(user, id);
    }

    @PostMapping("/{id}/start")
    public MatchResponse startMatch(@AuthenticationPrincipal User user,
                                                    @PathVariable String id) {
        return matchService.start(user, id);
    }
}
