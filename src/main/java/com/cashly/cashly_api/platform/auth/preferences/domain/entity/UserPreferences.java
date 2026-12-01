package com.cashly.cashly_api.platform.auth.preferences.domain.entity;

import java.util.Set;

import com.cashly.cashly_api.platform.auth.preferences.domain.valueobjects.SupportedLanguage;
public record UserPreferences(String themeMode, String colorMode,
        boolean shortcutsEnabled, boolean showShortcutHints, String modalSize,
        String language) {
    public UserPreferences(String themeMode, String colorMode,
            boolean shortcutsEnabled, boolean showShortcutHints, String language) {
        this(themeMode, colorMode, shortcutsEnabled, showShortcutHints, "large", language);
    }
    public UserPreferences(String themeMode, String colorMode,
            boolean shortcutsEnabled, boolean showShortcutHints) {
        this(themeMode, colorMode, shortcutsEnabled, showShortcutHints, "large", "es");
    }
    public UserPreferences {
        language = SupportedLanguage.require(language);
        if (themeMode == null
                || !Set.of("system", "light", "dark").contains(themeMode)) {
            throw new IllegalArgumentException("Unsupported theme mode");
        }
        if (colorMode == null
                || !Set.of("minimal", "informative").contains(colorMode)) {
            throw new IllegalArgumentException("Unsupported color mode");
        }
        if (modalSize == null
                || !Set.of("large", "small").contains(modalSize)) {
            throw new IllegalArgumentException("Unsupported modal size");
        }
    }
    public UserPreferences withLanguage(String language) {
        return new UserPreferences(themeMode, colorMode, shortcutsEnabled,
                showShortcutHints, modalSize, language);
    }
    public static UserPreferences defaults() {
        return new UserPreferences("system", "minimal", false, true, "large", "es");
    }
}
