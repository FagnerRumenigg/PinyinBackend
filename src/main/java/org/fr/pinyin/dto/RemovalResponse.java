package org.fr.pinyin.dto;

import java.time.LocalDate;
import org.fr.pinyin.domain.RemovalReason;

public record RemovalResponse(LocalDate removedOn, RemovalReason reason, String note) {
}
