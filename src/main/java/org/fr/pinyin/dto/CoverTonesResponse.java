package org.fr.pinyin.dto;

import java.util.List;

/** The whole palette and the tones new books are drawn from. */
public record CoverTonesResponse(List<String> available, List<String> selected) {
}
