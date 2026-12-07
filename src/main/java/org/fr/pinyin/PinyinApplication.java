package org.fr.pinyin;

import org.fr.pinyin.config.RequiredVariables;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class PinyinApplication {

    public static void main(String[] args) {
        SpringApplication application = new SpringApplication(PinyinApplication.class);
        application.addInitializers(new RequiredVariables());
        application.run(args);
    }
}
