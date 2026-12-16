package org.fr.pinyin.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "custom_tone")
public class CustomToneEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String color;

    protected CustomToneEntity() {
    }

    public CustomToneEntity(String color) {
        this.color = color;
    }

    public Integer getId() {
        return id;
    }

    public String getColor() {
        return color;
    }
}
