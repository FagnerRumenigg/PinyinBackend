package org.fr.pinyin;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import org.fr.pinyin.domain.Copy;
import org.fr.pinyin.domain.Edition;
import org.fr.pinyin.domain.EditionDetails;
import org.fr.pinyin.domain.Isbn;
import org.fr.pinyin.domain.Volume;
import org.fr.pinyin.domain.Work;
import org.fr.pinyin.domain.WorkType;

public final class CopyFixtures {

    private static final Instant CREATED_AT = Instant.parse("2026-12-07T12:00:00Z");
    private static final String COLOR = "#214E32";

    private CopyFixtures() {
    }

    public static Copy withOnlyATitle() {
        return new Copy(new Edition(new Work("Duna"), COLOR), CREATED_AT);
    }

    public static Copy withAllInformation() {
        Work work = new Work("Uzumaki");
        work.classifyAs(WorkType.MANGA);
        work.creditTo(List.of("Junji Ito", "Outro autor"));
        Edition edition = new Edition(work, COLOR);
        edition.describe(new EditionDetails(
                "Devir", "Português", "Capa dura", new Isbn("9788595084742"), "Uzumaki", Volume.single()));
        edition.useCover("capas/uzumaki.jpg", "#1F4260");
        Copy copy = new Copy(edition, CREATED_AT);
        copy.recordAcquisition(LocalDate.of(2026, 11, 20));
        copy.annotate("Presente");
        return copy;
    }
}
