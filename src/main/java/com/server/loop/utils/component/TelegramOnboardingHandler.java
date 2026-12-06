package com.server.loop.utils.component;

import com.server.loop.dto.responseDto.UserResponseDto;
import com.server.loop.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TelegramOnboardingHandler {

    private final UserService userService;
    private final TelegramSessionStore sessionStore;

    @Value("${telegram.default-role-id:1}")
    private Long defaultRoleId;

    public String handleStart(Long telegramUserId, String telegramUsername, String firstName) {
        UserResponseDto user = userService.getOrCreateTelegramUser(
                telegramUserId, telegramUsername, defaultRoleId);

        TelegramSessionStore.SessionState session = sessionStore.getOrCreate(telegramUserId);
        session.setUserId(user.getId());
        session.setStep(TelegramSessionStore.Step.AWAITING_PROFILE_NAME);
        session.setDraftDisplayName(null);
        session.setDraftCity(null);

        String greetingName = (firstName != null && !firstName.isBlank())
                ? firstName
                : user.getUsername();

        return """
                Welcome to *Loop*, %s!
                Your account (`@%s`) is ready—no email or password needed.

                Let's set up your *profile* first:
                What *display name / style nickname* would you like to use?
                """.formatted(escapeMarkdown(greetingName), escapeMarkdown(user.getUsername()));
    }

    public String handleTextInput(Long telegramUserId, String telegramUsername, String text) {
        String trimmed = text == null ? "" : text.trim();

        if ("/start".equalsIgnoreCase(trimmed) || trimmed.toLowerCase().startsWith("/start ")) {
            return handleStart(telegramUserId, telegramUsername, null);
        }

        TelegramSessionStore.SessionState session = sessionStore.getOrCreate(telegramUserId);
        if (session.getUserId() == null) {
            UserResponseDto user = userService.getOrCreateTelegramUser(
                    telegramUserId, telegramUsername, defaultRoleId);
            session.setUserId(user.getId());
        }

        return switch (session.getStep()) {
            case AWAITING_PROFILE_NAME -> {
                if (trimmed.isBlank() || trimmed.length() > 80) {
                    yield "Please enter a display name between 1 and 80 characters.";
                }
                session.setDraftDisplayName(trimmed);
                session.setStep(TelegramSessionStore.Step.AWAITING_PROFILE_CITY);
                yield """
                        Got it—display name: *%s*.
                        Which *city or area* are you styling for? (e.g., Yangon, Mandalay)
                        """.formatted(escapeMarkdown(trimmed));
            }
            case AWAITING_PROFILE_CITY -> {
                if (trimmed.isBlank() || trimmed.length() > 80) {
                    yield "Please enter a city or area (1–80 characters).";
                }
                session.setDraftCity(trimmed);
                session.setStep(TelegramSessionStore.Step.COMPLETED_PROFILE);

                // TODO: Call your ProfileService.createOrUpdateProfile(session.getUserId(), ...) here
                yield """
                        Profile saved!
                        • *Name:* %s
                        • *City:* %s

                        Next steps:
                        • /create\\_user\\_body\\_matrix — set your body metrics
                        • /places — browse places & vote/skip trending outfits
                        • /create\\_closet\\_outfit — upload a cloth image & pick a hashtag
                        """.formatted(
                        escapeMarkdown(session.getDraftDisplayName()),
                        escapeMarkdown(session.getDraftCity()));
            }
            default -> "Send /start to begin or restart your profile setup.";
        };
    }

    private String escapeMarkdown(String input) {
        if (input == null) {
            return "";
        }
        return input.replaceAll("([_*`\\[\\]()~>#+=|{}.!-])", "\\\\$1");
    }
}