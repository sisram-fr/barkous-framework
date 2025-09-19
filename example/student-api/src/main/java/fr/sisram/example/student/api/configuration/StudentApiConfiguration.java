package fr.sisram.example.student.api.configuration;

import fr.sisram.example.student.core.StudentCoreConfiguration;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@Import({StudentCoreConfiguration.class})
public class StudentApiConfiguration {}
