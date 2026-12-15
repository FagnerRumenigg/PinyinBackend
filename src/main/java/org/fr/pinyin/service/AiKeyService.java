package org.fr.pinyin.service;

import org.fr.pinyin.dto.AiKeyRequest;
import org.fr.pinyin.dto.AiKeyResponse;
import org.fr.pinyin.entity.SettingEntity;
import org.fr.pinyin.exception.AiKeyMissingException;
import org.fr.pinyin.repository.SettingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * The key of the AI service, which belongs to the user and stays only in the local database.
 * It is never returned: the screens only learn whether there is one.
 */
@Service
@Transactional
public class AiKeyService {

    private static final String NAME = "ai-key";

    private final SettingRepository settings;

    public AiKeyService(SettingRepository settings) {
        this.settings = settings;
    }

    @Transactional(readOnly = true)
    public AiKeyResponse find() {
        return new AiKeyResponse(settings.existsById(NAME));
    }

    public AiKeyResponse save(AiKeyRequest request) {
        settings.save(new SettingEntity(NAME, request.apiKey()));
        return find();
    }

    public void remove() {
        settings.deleteById(NAME);
    }

    @Transactional(readOnly = true)
    public String require() {
        return settings.findById(NAME).map(SettingEntity::getValue).orElseThrow(AiKeyMissingException::new);
    }
}
