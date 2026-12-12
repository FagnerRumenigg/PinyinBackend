package org.fr.pinyin.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "cover_tone")
public class CoverToneEntity {

    @Id
    private String color;

    protected CoverToneEntity() {
    }

    public CoverToneEntity(String color) {
        this.color = color;
    }

    public String getColor() {
        return color;
    }
}
