package org.fr.pinyin.client;

import org.fr.pinyin.domain.BookReading;
import org.fr.pinyin.domain.CoverImage;
import org.fr.pinyin.exception.AiKeyRejectedException;
import org.fr.pinyin.exception.ImageNotReadException;
import org.fr.pinyin.exception.ImageReadingUnavailableException;

/** Reads the data of a book from its photo. */
public interface BookImageReader {

    /**
     * @param apiKey the key of the user, who is the one billed
     * @throws AiKeyRejectedException            when the service does not accept the key
     * @throws ImageNotReadException             when no book can be read in the photo
     * @throws ImageReadingUnavailableException  when the service cannot be consulted
     */
    BookReading read(CoverImage photo, String apiKey);
}
