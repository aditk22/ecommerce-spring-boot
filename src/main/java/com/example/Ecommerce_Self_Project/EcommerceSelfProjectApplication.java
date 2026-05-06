package com.example.Ecommerce_Self_Project;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
//// component scan picks up @Component, @Service, @Controller etc.
//@ComponentScan(basePackages = {
//        "com.example.Ecommerce_Self_Project",
//        "com/example/Ecommerce_Self_Project",
//        "com/example/Ecommerce_Self_Project",
//        "com/example/Ecommerce_Self_Project",
//        "com/example/Ecommerce_Self_Project",
//        "com/example/Ecommerce_Self_Project",
//        "com/example/Ecommerce_Self_Project",
//        "security",
//        "com/example/Ecommerce_Self_Project"
//})
//// make sure Spring Data JPA scans your repository interfaces
//@EnableJpaRepositories(basePackages = {
//        "com/example/Ecommerce_Self_Project",
//        "com.example.Ecommerce_Self_Project.repository"
//})
//// make sure JPA scans your @Entity classes
//@EntityScan(basePackages = {
//        "com/example/Ecommerce_Self_Project",
//        "com.example.Ecommerce_Self_Project.model"
//})
public class EcommerceSelfProjectApplication {

    public static void main(String[] args) {
        SpringApplication.run(EcommerceSelfProjectApplication.class, args);
    }

}
