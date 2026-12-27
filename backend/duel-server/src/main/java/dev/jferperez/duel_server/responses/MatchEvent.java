package dev.jferperez.duel_server.responses;

public record MatchEvent(Type type, MatchResponse match) {

    public enum Type { PLAYER_JOINED, PLAYER_LEFT, MATCH_STARTED }
}
