package dev.jferperez.duel_server.service;


import dev.jferperez.duel_server.model.LiveMatch;
import dev.jferperez.duel_server.model.MatchStatus;
import dev.jferperez.duel_server.model.User;
import dev.jferperez.duel_server.responses.ApiException;
import dev.jferperez.duel_server.responses.MatchResponse;
import dev.jferperez.duel_server.responses.MatchEvent;
import org.springframework.http.HttpStatus;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class MatchService {
    private static final String CODE_CHARS = "ABCDEFGHJKMNPQRSTUVWXYZ23456789";
    private static final SecureRandom RANDOM = new SecureRandom();
    private final ConcurrentHashMap<String, LiveMatch> byId = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, LiveMatch> byCode = new ConcurrentHashMap<>();
    private final SimpMessagingTemplate messagingTemplate;

    public MatchService(SimpMessagingTemplate template) {
        messagingTemplate = template;
    }

    /**
     * Creates a match
     * @param host
     * @param maxPlayers
     * @return
     */
    public MatchResponse create(User host, int maxPlayers) {
        LiveMatch match;
        do {
            match = new LiveMatch(newCode(), maxPlayers, host);
        } while (byCode.putIfAbsent(match.getCode(), match) != null); //retry while code is taken

        byId.put(match.getId(), match);
        return match.snapshot();
    }

    /**
     * Transmits match event updates
     * @param match
     * @param type
     * @return
     */
    private MatchResponse publish(LiveMatch match, MatchEvent.Type type) {
        MatchResponse state = match.snapshot();
        if (type != null) {
            messagingTemplate.convertAndSend("/topic/match/" + state.id(), new MatchEvent(type, state));
        }
        return state;
    }

    /**
     * Player joining logic
     * @param user
     * @param matchId
     * @return
     */
    public MatchResponse join(User user, String matchId) {
        LiveMatch match = findById(matchId);
        boolean joined = match.join(user);
        return publish(match, joined ? MatchEvent.Type.PLAYER_JOINED : null);
    }

    /**
     * Player leaving logic
     * @param user
     * @param matchId
     * @return
     */
    public MatchResponse leave(User user, String matchId) {
        LiveMatch match = findById(matchId);
        boolean left = match.leave(user);
        MatchResponse state = publish(match, left ? MatchEvent.Type.PLAYER_LEFT : null);

        if (state.status() == MatchStatus.ABANDONED) {
            byId.remove(match.getId());
            byCode.remove(match.getCode());
        }
        return state;
    }

    /**
     * Starting match logic
     * @param user
     * @param matchId
     * @return
     */
    public MatchResponse start(User user, String matchId) {
        LiveMatch match = findById(matchId);
        match.start(user);
        return publish(match, MatchEvent.Type.MATCH_STARTED);
    }

    /**
     * Searches for match by code, error handles, return snapshot.
     * @param code
     * @return
     */
    public MatchResponse findByCode(String code) {
        LiveMatch match = byCode.get(code.toUpperCase(Locale.ROOT));
        if (match == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Match not found");
        }
        return match.snapshot();
    }

    /**
     * Searches for match by matchId, error handles.
     * @param matchId
     * @return
     */
    private LiveMatch findById(String matchId) {
        LiveMatch match = byId.get(matchId);
        if (match == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Match not found");
        }
        return match;
    }

    /**
     * Creates code for match.
     * @return
     */
    private String newCode() {
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < 6; i ++) {
            code.append(CODE_CHARS.charAt(RANDOM.nextInt(CODE_CHARS.length())));
        }
        return code.toString();
    }
}
