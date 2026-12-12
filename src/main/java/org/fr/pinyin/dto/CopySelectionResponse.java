package org.fr.pinyin.dto;

import java.util.List;

/** How many copies can be marked, at once and by series or author. */
public record CopySelectionResponse(
        int total, List<SelectionGroupResponse> series, List<SelectionGroupResponse> authors) {
}
