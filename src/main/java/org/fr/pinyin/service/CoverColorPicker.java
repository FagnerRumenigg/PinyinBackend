package org.fr.pinyin.service;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import org.springframework.stereotype.Component;

/** Draws the color of the default cover, once, when the copy is registered. */
@Component
public class CoverColorPicker {

    static final List<String> COLORS =
            List.of("#214E32", "#7A2E2E", "#1F4260", "#5A3A6E", "#6B4A1F", "#2F5D5A");

    public String pick() {
        return COLORS.get(ThreadLocalRandom.current().nextInt(COLORS.size()));
    }
}
