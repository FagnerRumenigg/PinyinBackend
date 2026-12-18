package org.fr.pinyin.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;

/** A color the user changed, in one scheme. */
@Entity
@Table(name = "appearance_color")
@IdClass(AppearanceColorId.class)
public class AppearanceColorEntity {

    @Id
    private String scheme;

    @Id
    private String token;

    private String color;

    protected AppearanceColorEntity() {
    }

    public AppearanceColorEntity(String scheme, String token, String color) {
        this.scheme = scheme;
        this.token = token;
        this.color = color;
    }

    public String getScheme() {
        return scheme;
    }

    public String getToken() {
        return token;
    }

    public String getColor() {
        return color;
    }
}
