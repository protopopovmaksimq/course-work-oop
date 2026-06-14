package ua.opnu.labwork2.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI restaurantBookingOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Система управління бронюваннями ресторанів")
                        .version("1.0.0")
                        .description("""
                                REST API для управління бронюваннями столів у ресторанах.

                                Система надає можливість:
                                • Керувати мережею ресторанів (створення, перегляд, редагування, видалення).
                                • Управляти столами кожного ресторану та їх типами.
                                • Реєструвати клієнтів та зберігати їх контактну інформацію.
                                • Здійснювати бронювання столів із зазначенням дати, часу та кількості гостей.
                                • Відстежувати статус бронювань у реальному часі.
                                • Отримувати аналітику по ресторанах, клієнтах та бронюваннях.

                                Технологічний стек: Java 17, Spring Boot 3, Spring Data JPA,
                                PostgreSQL, Lombok, Jakarta Validation, SpringDoc OpenAPI 3.
                                """)
                        .contact(new Contact()
                                .name("Кафедра Інформаційних Систем \n Студент Групи АІ-242 Протопопов Максим Андрійович")
                                .email("protomax040@gmail.com")));
    }
}