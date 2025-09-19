package fr.sisram.example.student.core;

import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@Configuration
@ComponentScan
@EntityScan(basePackages = {"fr.sisram.example.student.core.model.domain"})
@EnableJpaRepositories(basePackages = {"fr.sisram.example.student.core.repository"})
public class StudentCoreConfiguration {}
