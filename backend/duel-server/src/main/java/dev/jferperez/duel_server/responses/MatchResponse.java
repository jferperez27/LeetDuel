package dev.jferperez.duel_server.responses;

import dev.jferperez.duel_server.model.MatchStatus;

import java.util.List;

/**
 * Match information broadcast
 * @param id
 * @param code
 * @param status
 * @param host
 * @param maxPlayers
 * @param players
 * @param version - version ensures most up-to-date broadcast since broadcasts can arrive out of order.
 */
public record MatchResponse(String id, String code, MatchStatus status, String host,
                            int maxPlayers, List<String> players, int version) {
}
