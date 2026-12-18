package org.fr.pinyin.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** The choice of the user for the look of the application; there is never more than one. */
@Entity
@Table(name = "appearance")
public class AppearanceEntity {

    public static final int ONLY_ID = 1;

    @Id
    private Integer id = ONLY_ID;

    private String look;

    private String theme;

    private String buttonStyle;

    private String titleFont;

    private String bodyFont;

    /** The names of the animations turned off, separated by a space. */
    private String stillAnimations;

    protected AppearanceEntity() {
    }

    public AppearanceEntity(String look, String theme, String buttonStyle, String titleFont, String bodyFont,
            String stillAnimations) {
        this.look = look;
        this.theme = theme;
        this.buttonStyle = buttonStyle;
        this.titleFont = titleFont;
        this.bodyFont = bodyFont;
        this.stillAnimations = stillAnimations;
    }

    public String getLook() {
        return look;
    }

    public String getTheme() {
        return theme;
    }

    public String getButtonStyle() {
        return buttonStyle;
    }

    public String getTitleFont() {
        return titleFont;
    }

    public String getBodyFont() {
        return bodyFont;
    }

    public String getStillAnimations() {
        return stillAnimations;
    }
}
