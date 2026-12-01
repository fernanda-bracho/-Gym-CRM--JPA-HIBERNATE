package com.gymcrm;

import com.gymcrm.config.AppConfig;
import com.gymcrm.view.ConsoleView;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class GymCrmApplication {

    public static void main(String[] args) {
        try (AnnotationConfigApplicationContext context =
                     new AnnotationConfigApplicationContext(AppConfig.class)) {
            context.getBean(ConsoleView.class).run();
        }
    }
}