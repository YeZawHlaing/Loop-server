package com.server.loop.utils.component;

import lombok.Data;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class TelegramSessionStore {

    public enum Step {
        IDLE,
        AWAITING_PROFILE_NAME,
        AWAITING_PROFILE_CITY,
        COMPLETED_PROFILE
    }

    @Data
    public static class SessionState {
        private Long userId;
        private Long telegramUserId;
        private Step step = Step.IDLE;
        private String draftDisplayName;
        private String draftCity;
    }

    private final Map<Long, SessionState> sessions = new ConcurrentHashMap<>();

    public SessionState getOrCreate(Long telegramUserId) {
        return sessions.computeIfAbsent(telegramUserId, id -> {
            SessionState state = new SessionState();
            state.setTelegramUserId(id);
            return state;
        });
    }

    public void clear(Long telegramUserId) {
        sessions.remove(telegramUserId);
    }
}
