package org.fr.pinyin.dto;

/** Someone copies were lent to. */
public record PersonSummaryResponse(String name, int loans, int openLoans) {
}
