package dev.jferperez.duel_server.model;

import dev.jferperez.duel_server.responses.ApiException;
import dev.jferperez.duel_server.responses.MatchResponse;
import org.springframework.http.HttpStatus;
import lombok.Getter;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.UUID;

public class LiveMatch {
    @Getter
    private final String id = UUID.randomUUID().toString();
    @Getter
    private final String code;
    private final LinkedHashMap<Long, String> players = new LinkedHashMap<>();
    private MatchStatus status;
    private final int maxPlayers;
    private int version;
    private long hostId;

    /**
     * Instantiates match information based on host.
     * @param code
     * @param maxPlayers
     * @param host
     */
    public LiveMatch(String code, int maxPlayers, User host) {
        this.code = code;
        this.maxPlayers = maxPlayers;
        this.players.put(host.getId(), host.getDisplayName());
        this.version = 1;
        this.status = MatchStatus.LOBBY;
        this.hostId = host.getId();
    }

    /**
     * Adds a user to the players list
     * @param user
     * @return
     */
    public synchronized boolean join(User user) {
        if (players.containsKey(user.getId())) {
            return false;
        }

        requireLobby();

        if (players.size() >= this.maxPlayers) {
            throw conflict("Match is full");
        }

        players.put(user.getId(), user.getDisplayName());
        version++;
        return true;
    }

    /**
     * Removes a user from the players list
     * @param user
     * @return
     */
    public synchronized boolean leave(User user) {
        requireLobby();

        if (players.remove(user.getId()) == null) {
            return false;
        }
        if (players.isEmpty()) {
            status = MatchStatus.ABANDONED;
        }
        else if (user.getId().equals(hostId)) {
            hostId = players.keySet().iterator().next();
        }

        version++;
        return true;
    }

    /**
     * Sets the match status as "IN_PROGRESS"
     * @param user
     */
    public synchronized void start(User user) {
        if (!user.getId().equals(hostId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Only the host can start");
        }

        requireLobby();
        if (players.size() < 2) {
            throw conflict("Need at least 2 players to start a match");
        }

        status = MatchStatus.IN_PROGRESS;
        version++;
    }

    /**
     * Returns a snapshot of match info for all players
     * @return
     */
    public synchronized MatchResponse snapshot() {
        return new MatchResponse(id, code, status, players.get(hostId), maxPlayers,
                List.copyOf(players.values()), version);
    }

    /**
     * Checks if match is currently set to LOBBY match status, else throws.
     */
    private synchronized void requireLobby() {
        if (!status.equals(MatchStatus.LOBBY)) {
            throw conflict("Match is no longer in the lobby");
        }
    }

    private static ApiException conflict(String message) {
        return new ApiException(HttpStatus.CONFLICT, message);
    }
}
