# Códigos para copiar y pegar

Este archivo contiene los códigos principales del proyecto. Si se usa el ZIP, no es necesario copiar manualmente archivo por archivo.

## `Dockerfile`

```
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -q -DskipTests dependency:go-offline
COPY src ./src
RUN mvn -q -DskipTests package

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/saberpro-liquid-glass-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

## `pom.xml`

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.3.5</version>
        <relativePath/>
    </parent>

    <groupId>com.example</groupId>
    <artifactId>saberpro-liquid-glass</artifactId>
    <version>0.0.1-SNAPSHOT</version>
    <name>saberpro-liquid-glass</name>
    <description>Sistema web para gestión y seguimiento de resultados Saber Pro</description>

    <properties>
        <java.version>17</java.version>
    </properties>

    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-thymeleaf</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-jpa</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-security</artifactId>
        </dependency>
        <dependency>
            <groupId>com.h2database</groupId>
            <artifactId>h2</artifactId>
            <scope>runtime</scope>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-devtools</artifactId>
            <scope>runtime</scope>
            <optional>true</optional>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
            </plugin>
        </plugins>
    </build>
</project>
```

## `render.yaml`

```yaml
services:
  - type: web
    name: saberpro-liquid-glass
    env: docker
    plan: free
    autoDeploy: true
    envVars:
      - key: PORT
        value: 8080
```

## `src/main/java/com/example/saberpro/SaberProApplication.java`

```java
package com.example.saberpro;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class SaberProApplication {
    public static void main(String[] args) {
        SpringApplication.run(SaberProApplication.class, args);
    }
}
```

## `src/main/java/com/example/saberpro/config/DataInitializer.java`

```java
package com.example.saberpro.config;

import com.example.saberpro.model.*;
import com.example.saberpro.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {
    private final FacultadRepository facultadRepository;
    private final DirectorRepository directorRepository;
    private final DocenteRepository docenteRepository;
    private final EstudianteRepository estudianteRepository;
    private final ResultadoSaberProRepository resultadoRepository;
    private final BeneficioRepository beneficioRepository;

    public DataInitializer(FacultadRepository facultadRepository,
                           DirectorRepository directorRepository,
                           DocenteRepository docenteRepository,
                           EstudianteRepository estudianteRepository,
                           ResultadoSaberProRepository resultadoRepository,
                           BeneficioRepository beneficioRepository) {
        this.facultadRepository = facultadRepository;
        this.directorRepository = directorRepository;
        this.docenteRepository = docenteRepository;
        this.estudianteRepository = estudianteRepository;
        this.resultadoRepository = resultadoRepository;
        this.beneficioRepository = beneficioRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        Facultad tecnologia = facultadRepository.save(new Facultad(
                "Facultad de Ciencias Socioeconómicas y Empresariales",
                "Tecnología en Desarrollo de Sistemas Informáticos",
                "Dirección de Tecnología", "Diurna"));
        Facultad ingenieria = facultadRepository.save(new Facultad(
                "Facultad de Ingenierías",
                "Ingeniería de Sistemas",
                "Dirección de Ingeniería", "Nocturna"));

        directorRepository.save(new Director("1099000001", "Dra. Laura Méndez", "laura.mendez@uts.edu.co", "3001112233", tecnologia));
        directorRepository.save(new Director("1099000002", "Ing. Camilo Torres", "camilo.torres@uts.edu.co", "3002223344", ingenieria));

        docenteRepository.save(new Docente("1099000003", "Prof. Daniela Ríos", "daniela.rios@uts.edu.co", "3003334455", "Competencias genéricas", tecnologia));
        docenteRepository.save(new Docente("1099000004", "Prof. Julián Gómez", "julian.gomez@uts.edu.co", "3004445566", "Competencias específicas", ingenieria));

        beneficioRepository.save(new Beneficio(
                "Reconocimiento Saber Pro Tecnología",
                "Tecnología",
                150,
                "Reconocimiento académico para estudiantes de tecnología con puntaje global igual o superior a 150 puntos.",
                true));
        beneficioRepository.save(new Beneficio(
                "Reconocimiento Saber Pro Ingeniería",
                "Ingeniería",
                160,
                "Reconocimiento académico para estudiantes de ingeniería con puntaje global igual o superior a 160 puntos.",
                true));
        beneficioRepository.save(new Beneficio(
                "Mención de excelencia institucional",
                "Todas",
                180,
                "Mención especial para resultados sobresalientes en el examen Saber Pro.",
                true));

        cargarResultadosDesdeCsv(tecnologia, ingenieria);
    }

    private void cargarResultadosDesdeCsv(Facultad tecnologia, Facultad ingenieria) throws Exception {
        ClassPathResource resource = new ClassPathResource("data/saberpro_resultados.csv");
        List<String[]> registros = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            boolean primera = true;
            while ((line = reader.readLine()) != null) {
                if (primera) {
                    primera = false;
                    continue;
                }
                registros.add(line.split(";", -1));
            }
        }

        int consecutivo = 1;
        for (String[] r : registros) {
            Facultad facultad = consecutivo % 2 == 0 ? ingenieria : tecnologia;
            Estudiante estudiante = new Estudiante();
            estudiante.setTipoDocumento(valor(r, 0, "CC"));
            estudiante.setNumeroDocumento(valor(r, 1, String.valueOf(1000000000 + consecutivo)));
            estudiante.setPrimerApellido(valor(r, 2, "APELLIDO" + consecutivo));
            estudiante.setSegundoApellido(valor(r, 3, ""));
            estudiante.setPrimerNombre(valor(r, 4, "Estudiante"));
            estudiante.setSegundoNombre(valor(r, 5, String.valueOf(consecutivo)));
            estudiante.setCorreo(valor(r, 6, estudiante.getPrimerApellido().toLowerCase() + consecutivo + "@saberpro.edu.co"));
            estudiante.setTelefono(valor(r, 7, "300000" + String.format("%04d", consecutivo)));
            estudiante.setNumeroRegistro(valor(r, 8, "SIN-REGISTRO"));
            estudiante.setFacultad(facultad);
            estudiante.setPrograma(facultad.getPrograma());
            estudiante.setAprobadoSaberPro(consecutivo % 3 != 0);
            estudiante = estudianteRepository.save(estudiante);

            ResultadoSaberPro resultado = new ResultadoSaberPro();
            resultado.setEstudiante(estudiante);
            resultado.setNumeroRegistro(estudiante.getNumeroRegistro());
            resultado.setFechaRegistro(LocalDate.of(2026, 6, 1));

            String puntaje = valor(r, 9, "");
            if ("ANULADO".equalsIgnoreCase(puntaje)) {
                resultado.setEstado("ANULADO");
                resultado.setNivelGlobal("Sin nivel");
            } else {
                resultado.setEstado("PRESENTADO");
                resultado.setPuntajeGlobal(entero(puntaje));
                resultado.setNivelGlobal(valor(r, 10, "Sin nivel"));
            }

            resultado.setComunicacionEscrita(entero(valor(r, 11, "")));
            resultado.setNivelComunicacion(valor(r, 12, ""));
            resultado.setRazonamientoCuantitativo(entero(valor(r, 13, "")));
            resultado.setNivelRazonamiento(valor(r, 14, ""));
            resultado.setLecturaCritica(entero(valor(r, 15, "")));
            resultado.setNivelLectura(valor(r, 16, ""));
            resultado.setCompetenciasCiudadanas(entero(valor(r, 17, "")));
            resultado.setNivelCompetencias(valor(r, 18, ""));
            resultado.setIngles(entero(valor(r, 19, "")));
            resultado.setNivelIngles(valor(r, 20, ""));
            resultado.setFormulacionProyectos(entero(valor(r, 21, "")));
            resultado.setNivelFormulacion(valor(r, 22, ""));
            resultado.setPensamientoCientifico(entero(valor(r, 23, "")));
            resultado.setNivelPensamiento(valor(r, 24, ""));
            resultado.setDisenoSoftware(entero(valor(r, 25, "")));
            resultado.setNivelDiseno(valor(r, 26, ""));
            resultado.setNivelInglesMarco(valor(r, 27, ""));
            resultadoRepository.save(resultado);
            consecutivo++;
        }
    }

    private String valor(String[] arreglo, int indice, String porDefecto) {
        if (indice >= arreglo.length || arreglo[indice] == null || arreglo[indice].trim().isEmpty()) return porDefecto;
        return arreglo[indice].trim();
    }

    private Integer entero(String valor) {
        try {
            if (valor == null || valor.trim().isEmpty()) return null;
            return Integer.parseInt(valor.trim());
        } catch (NumberFormatException ex) {
            return null;
        }
    }
}
```

## `src/main/java/com/example/saberpro/config/GlobalModelAdvice.java`

```java
package com.example.saberpro.config;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class GlobalModelAdvice {
    @ModelAttribute("rolActual")
    public String rolActual(Authentication authentication) {
        if (authentication == null) return "INVITADO";
        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .findFirst()
                .orElse("INVITADO")
                .replace("ROLE_", "");
    }

    @ModelAttribute("usuarioActual")
    public String usuarioActual(Authentication authentication) {
        return authentication == null ? "" : authentication.getName();
    }
}
```

## `src/main/java/com/example/saberpro/config/SecurityConfig.java`

```java
package com.example.saberpro.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/css/**", "/js/**", "/images/**", "/login", "/h2-console/**").permitAll()
                .requestMatchers("/admin/**").hasRole("ADMINISTRADOR")
                .requestMatchers("/coordinacion/**").hasAnyRole("COORDINACION", "ADMINISTRADOR")
                .requestMatchers("/docente/**").hasAnyRole("DOCENTE", "COORDINACION", "ADMINISTRADOR")
                .requestMatchers("/estudiante/**").hasAnyRole("ESTUDIANTE", "COORDINACION", "ADMINISTRADOR")
                .requestMatchers("/beneficios/**").authenticated()
                .anyRequest().authenticated()
            )
            .formLogin(login -> login
                .loginPage("/login")
                .defaultSuccessUrl("/dashboard", true)
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
                .permitAll()
            )
            .csrf(csrf -> csrf.ignoringRequestMatchers("/h2-console/**"))
            .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()));

        return http.build();
    }

    @Bean
    public UserDetailsService userDetailsService(PasswordEncoder encoder) {
        return new InMemoryUserDetailsManager(
            User.withUsername("admin").password(encoder.encode("admin123")).roles("ADMINISTRADOR").build(),
            User.withUsername("coordinacion").password(encoder.encode("coord123")).roles("COORDINACION").build(),
            User.withUsername("docente").password(encoder.encode("docente123")).roles("DOCENTE").build(),
            User.withUsername("estudiante").password(encoder.encode("estudiante123")).roles("ESTUDIANTE").build()
        );
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
```

## `src/main/java/com/example/saberpro/controller/AuthController.java`

```java
package com.example.saberpro.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AuthController {
    @GetMapping("/login")
    public String login() {
        return "login";
    }
}
```

## `src/main/java/com/example/saberpro/controller/BeneficioController.java`

```java
package com.example.saberpro.controller;

import com.example.saberpro.model.Beneficio;
import com.example.saberpro.repository.BeneficioRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class BeneficioController {
    private final BeneficioRepository beneficioRepository;

    public BeneficioController(BeneficioRepository beneficioRepository) {
        this.beneficioRepository = beneficioRepository;
    }

    @GetMapping("/admin/beneficios")
    public String listar(Model model) {
        model.addAttribute("beneficios", beneficioRepository.findAll());
        return "admin/beneficios";
    }

    @GetMapping("/admin/beneficios/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("beneficio", new Beneficio());
        return "admin/beneficio-form";
    }

    @GetMapping("/admin/beneficios/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("beneficio", beneficioRepository.findById(id).orElse(new Beneficio()));
        return "admin/beneficio-form";
    }

    @PostMapping("/admin/beneficios/guardar")
    public String guardar(@ModelAttribute Beneficio beneficio) {
        beneficioRepository.save(beneficio);
        return "redirect:/admin/beneficios";
    }

    @GetMapping("/admin/beneficios/eliminar/{id}")
    public String eliminar(@PathVariable Long id) {
        beneficioRepository.deleteById(id);
        return "redirect:/admin/beneficios";
    }

    @GetMapping("/beneficios/resolucion")
    public String resolucion(Model model) {
        model.addAttribute("beneficios", beneficioRepository.findByActivoTrue());
        return "beneficios/resolucion";
    }
}
```

## `src/main/java/com/example/saberpro/controller/DashboardController.java`

```java
package com.example.saberpro.controller;

import com.example.saberpro.repository.*;
import com.example.saberpro.service.ResultadoService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {
    private final FacultadRepository facultadRepository;
    private final DirectorRepository directorRepository;
    private final DocenteRepository docenteRepository;
    private final EstudianteRepository estudianteRepository;
    private final ResultadoService resultadoService;

    public DashboardController(FacultadRepository facultadRepository,
                               DirectorRepository directorRepository,
                               DocenteRepository docenteRepository,
                               EstudianteRepository estudianteRepository,
                               ResultadoService resultadoService) {
        this.facultadRepository = facultadRepository;
        this.directorRepository = directorRepository;
        this.docenteRepository = docenteRepository;
        this.estudianteRepository = estudianteRepository;
        this.resultadoService = resultadoService;
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/dashboard";
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {
        model.addAttribute("totalFacultades", facultadRepository.count());
        model.addAttribute("totalDirectores", directorRepository.count());
        model.addAttribute("totalDocentes", docenteRepository.count());
        model.addAttribute("totalEstudiantes", estudianteRepository.count());
        model.addAttribute("promedio", Math.round(resultadoService.promedioGlobal() * 10.0) / 10.0);
        model.addAttribute("presentados", resultadoService.presentados());
        model.addAttribute("anulados", resultadoService.anulados());
        model.addAttribute("conBeneficio", resultadoService.estudiantesConBeneficio());
        model.addAttribute("mejor", resultadoService.mejorResultado().orElse(null));

        if (authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMINISTRADOR"))) {
            return "dashboard/admin";
        }
        if (authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_COORDINACION"))) {
            return "dashboard/coordinacion";
        }
        if (authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_DOCENTE"))) {
            return "dashboard/docente";
        }
        return "dashboard/estudiante";
    }
}
```

## `src/main/java/com/example/saberpro/controller/DirectorController.java`

```java
package com.example.saberpro.controller;

import com.example.saberpro.model.Director;
import com.example.saberpro.repository.DirectorRepository;
import com.example.saberpro.repository.FacultadRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/directores")
public class DirectorController {
    private final DirectorRepository directorRepository;
    private final FacultadRepository facultadRepository;

    public DirectorController(DirectorRepository directorRepository, FacultadRepository facultadRepository) {
        this.directorRepository = directorRepository;
        this.facultadRepository = facultadRepository;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("directores", directorRepository.findAll());
        return "admin/directores";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("director", new Director());
        model.addAttribute("facultades", facultadRepository.findAll());
        return "admin/director-form";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("director", directorRepository.findById(id).orElse(new Director()));
        model.addAttribute("facultades", facultadRepository.findAll());
        return "admin/director-form";
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute Director director, @RequestParam Long facultadId) {
        director.setFacultad(facultadRepository.findById(facultadId).orElse(null));
        directorRepository.save(director);
        return "redirect:/admin/directores";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id) {
        directorRepository.deleteById(id);
        return "redirect:/admin/directores";
    }
}
```

## `src/main/java/com/example/saberpro/controller/DocenteAdminController.java`

```java
package com.example.saberpro.controller;

import com.example.saberpro.model.Docente;
import com.example.saberpro.repository.DocenteRepository;
import com.example.saberpro.repository.FacultadRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/docentes")
public class DocenteAdminController {
    private final DocenteRepository docenteRepository;
    private final FacultadRepository facultadRepository;

    public DocenteAdminController(DocenteRepository docenteRepository, FacultadRepository facultadRepository) {
        this.docenteRepository = docenteRepository;
        this.facultadRepository = facultadRepository;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("docentes", docenteRepository.findAll());
        return "admin/docentes";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("docente", new Docente());
        model.addAttribute("facultades", facultadRepository.findAll());
        return "admin/docente-form";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("docente", docenteRepository.findById(id).orElse(new Docente()));
        model.addAttribute("facultades", facultadRepository.findAll());
        return "admin/docente-form";
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute Docente docente, @RequestParam Long facultadId) {
        docente.setFacultad(facultadRepository.findById(facultadId).orElse(null));
        docenteRepository.save(docente);
        return "redirect:/admin/docentes";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id) {
        docenteRepository.deleteById(id);
        return "redirect:/admin/docentes";
    }
}
```

## `src/main/java/com/example/saberpro/controller/EstudianteController.java`

```java
package com.example.saberpro.controller;

import com.example.saberpro.model.Estudiante;
import com.example.saberpro.repository.EstudianteRepository;
import com.example.saberpro.repository.FacultadRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/coordinacion/estudiantes")
public class EstudianteController {
    private final EstudianteRepository estudianteRepository;
    private final FacultadRepository facultadRepository;
    private final com.example.saberpro.repository.ResultadoSaberProRepository resultadoRepository;

    public EstudianteController(EstudianteRepository estudianteRepository, FacultadRepository facultadRepository, com.example.saberpro.repository.ResultadoSaberProRepository resultadoRepository) {
        this.estudianteRepository = estudianteRepository;
        this.facultadRepository = facultadRepository;
        this.resultadoRepository = resultadoRepository;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("estudiantes", estudianteRepository.findAll());
        return "coordinacion/estudiantes";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("estudiante", new Estudiante());
        model.addAttribute("facultades", facultadRepository.findAll());
        return "coordinacion/estudiante-form";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("estudiante", estudianteRepository.findById(id).orElse(new Estudiante()));
        model.addAttribute("facultades", facultadRepository.findAll());
        return "coordinacion/estudiante-form";
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute Estudiante estudiante, @RequestParam Long facultadId) {
        estudiante.setFacultad(facultadRepository.findById(facultadId).orElse(null));
        if (estudiante.getFacultad() != null && (estudiante.getPrograma() == null || estudiante.getPrograma().isBlank())) {
            estudiante.setPrograma(estudiante.getFacultad().getPrograma());
        }
        estudianteRepository.save(estudiante);
        return "redirect:/coordinacion/estudiantes";
    }

    @GetMapping("/aprobar/{id}")
    public String aprobar(@PathVariable Long id) {
        estudianteRepository.findById(id).ifPresent(estudiante -> {
            estudiante.setAprobadoSaberPro(true);
            estudianteRepository.save(estudiante);
        });
        return "redirect:/coordinacion/estudiantes";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id) {
        resultadoRepository.findByEstudianteId(id).ifPresent(resultadoRepository::delete);
        estudianteRepository.deleteById(id);
        return "redirect:/coordinacion/estudiantes";
    }
}
```

## `src/main/java/com/example/saberpro/controller/EstudiantePortalController.java`

```java
package com.example.saberpro.controller;

import com.example.saberpro.model.Estudiante;
import com.example.saberpro.model.ResultadoSaberPro;
import com.example.saberpro.repository.EstudianteRepository;
import com.example.saberpro.repository.ResultadoSaberProRepository;
import com.example.saberpro.service.ResultadoService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Controller
@RequestMapping("/estudiante")
public class EstudiantePortalController {
    private final EstudianteRepository estudianteRepository;
    private final ResultadoSaberProRepository resultadoRepository;
    private final ResultadoService resultadoService;

    public EstudiantePortalController(EstudianteRepository estudianteRepository,
                                      ResultadoSaberProRepository resultadoRepository,
                                      ResultadoService resultadoService) {
        this.estudianteRepository = estudianteRepository;
        this.resultadoRepository = resultadoRepository;
        this.resultadoService = resultadoService;
    }

    @GetMapping("/datos")
    public String datos(Model model) {
        model.addAttribute("estudiante", estudianteDemo());
        return "estudiante/datos";
    }

    @GetMapping("/resultado")
    public String ultimoResultado(Model model) {
        ResultadoSaberPro resultado = resultadoRepository.findByEstudianteId(estudianteDemo().getId()).orElse(null);
        model.addAttribute("resultado", resultado);
        model.addAttribute("beneficios", resultadoService.beneficiosPara(resultado));
        return "estudiante/resultado";
    }

    @GetMapping("/resultados")
    public String todosResultados(Model model) {
        model.addAttribute("resultados", resultadoRepository.findByEstudianteId(estudianteDemo().getId()).stream().toList());
        return "estudiante/resultados";
    }

    @GetMapping("/beneficios")
    public String beneficios(Model model) {
        ResultadoSaberPro resultado = resultadoRepository.findByEstudianteId(estudianteDemo().getId()).orElse(null);
        model.addAttribute("resultado", resultado);
        model.addAttribute("beneficios", resultadoService.beneficiosPara(resultado));
        return "estudiante/beneficios";
    }

    @GetMapping("/pago")
    public String pago(Model model) {
        model.addAttribute("estudiante", estudianteDemo());
        return "estudiante/pago";
    }

    @PostMapping("/pago")
    public String cargarPago(@RequestParam("archivo") MultipartFile archivo) {
        Estudiante estudiante = estudianteDemo();
        if (!archivo.isEmpty()) {
            estudiante.setComprobantePago(archivo.getOriginalFilename());
            estudianteRepository.save(estudiante);
        }
        return "redirect:/estudiante/pago?ok";
    }

    private Estudiante estudianteDemo() {
        return estudianteRepository.findByNumeroDocumento("1000000001")
                .orElseGet(() -> estudianteRepository.findAll().stream().findFirst().orElse(new Estudiante()));
    }
}
```

## `src/main/java/com/example/saberpro/controller/FacultadController.java`

```java
package com.example.saberpro.controller;

import com.example.saberpro.model.Facultad;
import com.example.saberpro.repository.FacultadRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/facultades")
public class FacultadController {
    private final FacultadRepository facultadRepository;

    public FacultadController(FacultadRepository facultadRepository) {
        this.facultadRepository = facultadRepository;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("facultades", facultadRepository.findAll());
        return "admin/facultades";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("facultad", new Facultad());
        return "admin/facultad-form";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("facultad", facultadRepository.findById(id).orElse(new Facultad()));
        return "admin/facultad-form";
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute Facultad facultad) {
        facultadRepository.save(facultad);
        return "redirect:/admin/facultades";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id) {
        try { facultadRepository.deleteById(id); } catch (Exception ignored) {}
        return "redirect:/admin/facultades";
    }
}
```

## `src/main/java/com/example/saberpro/controller/ReporteController.java`

```java
package com.example.saberpro.controller;

import com.example.saberpro.model.ResultadoSaberPro;
import com.example.saberpro.repository.FacultadRepository;
import com.example.saberpro.repository.ResultadoSaberProRepository;
import com.example.saberpro.service.ResultadoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class ReporteController {
    private final ResultadoSaberProRepository resultadoRepository;
    private final FacultadRepository facultadRepository;
    private final ResultadoService resultadoService;

    public ReporteController(ResultadoSaberProRepository resultadoRepository,
                             FacultadRepository facultadRepository,
                             ResultadoService resultadoService) {
        this.resultadoRepository = resultadoRepository;
        this.facultadRepository = facultadRepository;
        this.resultadoService = resultadoService;
    }

    @GetMapping("/coordinacion/informes/general")
    public String informeGeneral(Model model) {
        cargarModeloGeneral(model, resultadoService.todosOrdenados());
        return "informes/general";
    }

    @GetMapping("/coordinacion/informes/detalle/{id}")
    public String detalleCoordinacion(@PathVariable Long id, Model model) {
        ResultadoSaberPro resultado = resultadoRepository.findById(id).orElse(null);
        model.addAttribute("resultado", resultado);
        model.addAttribute("beneficios", resultadoService.beneficiosPara(resultado));
        return "informes/detalle";
    }

    @GetMapping("/coordinacion/informes/beneficios")
    public String beneficiosCoordinacion(Model model) {
        cargarModeloBeneficios(model, resultadoService.todosOrdenados());
        return "informes/beneficios";
    }

    @GetMapping("/docente/reportes")
    public String reportesDocente(@RequestParam(required = false) Long facultadId,
                                  @RequestParam(required = false) String cedula,
                                  Model model) {
        List<ResultadoSaberPro> resultados = facultadId != null
                ? resultadoService.filtrarPorFacultad(facultadId)
                : resultadoService.filtrarPorCedula(cedula);
        model.addAttribute("facultades", facultadRepository.findAll());
        model.addAttribute("facultadId", facultadId);
        model.addAttribute("cedula", cedula);
        cargarModeloGeneral(model, resultados);
        return "docente/reportes";
    }

    @GetMapping("/docente/resultados/{id}")
    public String detalleDocente(@PathVariable Long id, Model model) {
        ResultadoSaberPro resultado = resultadoRepository.findById(id).orElse(null);
        model.addAttribute("resultado", resultado);
        model.addAttribute("beneficios", resultadoService.beneficiosPara(resultado));
        return "informes/detalle";
    }

    @GetMapping("/docente/informes/beneficios")
    public String beneficiosDocente(Model model) {
        cargarModeloBeneficios(model, resultadoService.todosOrdenados());
        return "informes/beneficios";
    }

    private void cargarModeloGeneral(Model model, List<ResultadoSaberPro> resultados) {
        model.addAttribute("resultados", resultados);
        model.addAttribute("promedio", Math.round(resultados.stream()
                .filter(ResultadoSaberPro::presentado)
                .mapToInt(ResultadoSaberPro::getPuntajeGlobal)
                .average()
                .orElse(0) * 10.0) / 10.0);
        model.addAttribute("presentados", resultados.stream().filter(ResultadoSaberPro::presentado).count());
        model.addAttribute("anulados", resultados.stream().filter(r -> "ANULADO".equalsIgnoreCase(r.getEstado())).count());
        model.addAttribute("conBeneficio", resultados.stream().filter(r -> !resultadoService.beneficiosPara(r).isEmpty()).count());
    }

    private void cargarModeloBeneficios(Model model, List<ResultadoSaberPro> resultados) {
        model.addAttribute("resultados", resultados);
        model.addAttribute("resultadoService", resultadoService);
    }
}
```

## `src/main/java/com/example/saberpro/model/Beneficio.java`

```java
package com.example.saberpro.model;

import jakarta.persistence.*;

@Entity
public class Beneficio {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombre;
    private String tipoPrograma;
    private Integer puntajeMinimo;
    @Column(length = 1200)
    private String descripcion;
    private boolean activo;

    public Beneficio() {}

    public Beneficio(String nombre, String tipoPrograma, Integer puntajeMinimo, String descripcion, boolean activo) {
        this.nombre = nombre;
        this.tipoPrograma = tipoPrograma;
        this.puntajeMinimo = puntajeMinimo;
        this.descripcion = descripcion;
        this.activo = activo;
    }

    public boolean aplicaPara(ResultadoSaberPro resultado) {
        if (!activo || resultado == null || !resultado.presentado() || resultado.getEstudiante() == null) return false;
        String programa = resultado.getEstudiante().getPrograma() == null ? "" : resultado.getEstudiante().getPrograma().toLowerCase();
        String tipo = tipoPrograma == null ? "todas" : tipoPrograma.toLowerCase();
        boolean coincidePrograma = tipo.contains("todas") || programa.contains(tipo) || tipo.contains("tecnología") && programa.contains("tecnolog") || tipo.contains("ingeniería") && programa.contains("ingenier");
        return coincidePrograma && resultado.getPuntajeGlobal() >= puntajeMinimo;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getTipoPrograma() { return tipoPrograma; }
    public void setTipoPrograma(String tipoPrograma) { this.tipoPrograma = tipoPrograma; }
    public Integer getPuntajeMinimo() { return puntajeMinimo; }
    public void setPuntajeMinimo(Integer puntajeMinimo) { this.puntajeMinimo = puntajeMinimo; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
}
```

## `src/main/java/com/example/saberpro/model/Director.java`

```java
package com.example.saberpro.model;

import jakarta.persistence.*;

@Entity
public class Director {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String cedula;
    private String nombre;
    private String correo;
    private String telefono;

    @ManyToOne
    private Facultad facultad;

    public Director() {}

    public Director(String cedula, String nombre, String correo, String telefono, Facultad facultad) {
        this.cedula = cedula;
        this.nombre = nombre;
        this.correo = correo;
        this.telefono = telefono;
        this.facultad = facultad;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCedula() { return cedula; }
    public void setCedula(String cedula) { this.cedula = cedula; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public Facultad getFacultad() { return facultad; }
    public void setFacultad(Facultad facultad) { this.facultad = facultad; }
}
```

## `src/main/java/com/example/saberpro/model/Docente.java`

```java
package com.example.saberpro.model;

import jakarta.persistence.*;

@Entity
public class Docente {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String cedula;
    private String nombre;
    private String correo;
    private String telefono;
    private String area;

    @ManyToOne
    private Facultad facultad;

    public Docente() {}

    public Docente(String cedula, String nombre, String correo, String telefono, String area, Facultad facultad) {
        this.cedula = cedula;
        this.nombre = nombre;
        this.correo = correo;
        this.telefono = telefono;
        this.area = area;
        this.facultad = facultad;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCedula() { return cedula; }
    public void setCedula(String cedula) { this.cedula = cedula; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public String getArea() { return area; }
    public void setArea(String area) { this.area = area; }
    public Facultad getFacultad() { return facultad; }
    public void setFacultad(Facultad facultad) { this.facultad = facultad; }
}
```

## `src/main/java/com/example/saberpro/model/Estudiante.java`

```java
package com.example.saberpro.model;

import jakarta.persistence.*;

@Entity
public class Estudiante {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String tipoDocumento;
    private String numeroDocumento;
    private String primerApellido;
    private String segundoApellido;
    private String primerNombre;
    private String segundoNombre;
    private String correo;
    private String telefono;
    private String numeroRegistro;
    private String programa;
    private boolean aprobadoSaberPro;
    private String comprobantePago;

    @ManyToOne
    private Facultad facultad;

    public Estudiante() {}

    public String nombreCompleto() {
        return (primerNombre + " " + segundoNombre + " " + primerApellido + " " + segundoApellido).replaceAll("\\s+", " ").trim();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTipoDocumento() { return tipoDocumento; }
    public void setTipoDocumento(String tipoDocumento) { this.tipoDocumento = tipoDocumento; }
    public String getNumeroDocumento() { return numeroDocumento; }
    public void setNumeroDocumento(String numeroDocumento) { this.numeroDocumento = numeroDocumento; }
    public String getPrimerApellido() { return primerApellido; }
    public void setPrimerApellido(String primerApellido) { this.primerApellido = primerApellido; }
    public String getSegundoApellido() { return segundoApellido; }
    public void setSegundoApellido(String segundoApellido) { this.segundoApellido = segundoApellido; }
    public String getPrimerNombre() { return primerNombre; }
    public void setPrimerNombre(String primerNombre) { this.primerNombre = primerNombre; }
    public String getSegundoNombre() { return segundoNombre; }
    public void setSegundoNombre(String segundoNombre) { this.segundoNombre = segundoNombre; }
    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public String getNumeroRegistro() { return numeroRegistro; }
    public void setNumeroRegistro(String numeroRegistro) { this.numeroRegistro = numeroRegistro; }
    public String getPrograma() { return programa; }
    public void setPrograma(String programa) { this.programa = programa; }
    public boolean isAprobadoSaberPro() { return aprobadoSaberPro; }
    public void setAprobadoSaberPro(boolean aprobadoSaberPro) { this.aprobadoSaberPro = aprobadoSaberPro; }
    public String getComprobantePago() { return comprobantePago; }
    public void setComprobantePago(String comprobantePago) { this.comprobantePago = comprobantePago; }
    public Facultad getFacultad() { return facultad; }
    public void setFacultad(Facultad facultad) { this.facultad = facultad; }
}
```

## `src/main/java/com/example/saberpro/model/Facultad.java`

```java
package com.example.saberpro.model;

import jakarta.persistence.*;

@Entity
public class Facultad {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombre;
    private String programa;
    private String decanatura;
    private String jornada;

    public Facultad() {}

    public Facultad(String nombre, String programa, String decanatura, String jornada) {
        this.nombre = nombre;
        this.programa = programa;
        this.decanatura = decanatura;
        this.jornada = jornada;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getPrograma() { return programa; }
    public void setPrograma(String programa) { this.programa = programa; }
    public String getDecanatura() { return decanatura; }
    public void setDecanatura(String decanatura) { this.decanatura = decanatura; }
    public String getJornada() { return jornada; }
    public void setJornada(String jornada) { this.jornada = jornada; }
}
```

## `src/main/java/com/example/saberpro/model/ResultadoSaberPro.java`

```java
package com.example.saberpro.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
public class ResultadoSaberPro {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    private Estudiante estudiante;

    private String numeroRegistro;
    private Integer puntajeGlobal;
    private String nivelGlobal;
    private String estado;
    private Integer comunicacionEscrita;
    private String nivelComunicacion;
    private Integer razonamientoCuantitativo;
    private String nivelRazonamiento;
    private Integer lecturaCritica;
    private String nivelLectura;
    private Integer competenciasCiudadanas;
    private String nivelCompetencias;
    private Integer ingles;
    private String nivelIngles;
    private Integer formulacionProyectos;
    private String nivelFormulacion;
    private Integer pensamientoCientifico;
    private String nivelPensamiento;
    private Integer disenoSoftware;
    private String nivelDiseno;
    private String nivelInglesMarco;
    private LocalDate fechaRegistro;

    public ResultadoSaberPro() {}

    public boolean presentado() {
        return "PRESENTADO".equalsIgnoreCase(estado) && puntajeGlobal != null;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Estudiante getEstudiante() { return estudiante; }
    public void setEstudiante(Estudiante estudiante) { this.estudiante = estudiante; }
    public String getNumeroRegistro() { return numeroRegistro; }
    public void setNumeroRegistro(String numeroRegistro) { this.numeroRegistro = numeroRegistro; }
    public Integer getPuntajeGlobal() { return puntajeGlobal; }
    public void setPuntajeGlobal(Integer puntajeGlobal) { this.puntajeGlobal = puntajeGlobal; }
    public String getNivelGlobal() { return nivelGlobal; }
    public void setNivelGlobal(String nivelGlobal) { this.nivelGlobal = nivelGlobal; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public Integer getComunicacionEscrita() { return comunicacionEscrita; }
    public void setComunicacionEscrita(Integer comunicacionEscrita) { this.comunicacionEscrita = comunicacionEscrita; }
    public String getNivelComunicacion() { return nivelComunicacion; }
    public void setNivelComunicacion(String nivelComunicacion) { this.nivelComunicacion = nivelComunicacion; }
    public Integer getRazonamientoCuantitativo() { return razonamientoCuantitativo; }
    public void setRazonamientoCuantitativo(Integer razonamientoCuantitativo) { this.razonamientoCuantitativo = razonamientoCuantitativo; }
    public String getNivelRazonamiento() { return nivelRazonamiento; }
    public void setNivelRazonamiento(String nivelRazonamiento) { this.nivelRazonamiento = nivelRazonamiento; }
    public Integer getLecturaCritica() { return lecturaCritica; }
    public void setLecturaCritica(Integer lecturaCritica) { this.lecturaCritica = lecturaCritica; }
    public String getNivelLectura() { return nivelLectura; }
    public void setNivelLectura(String nivelLectura) { this.nivelLectura = nivelLectura; }
    public Integer getCompetenciasCiudadanas() { return competenciasCiudadanas; }
    public void setCompetenciasCiudadanas(Integer competenciasCiudadanas) { this.competenciasCiudadanas = competenciasCiudadanas; }
    public String getNivelCompetencias() { return nivelCompetencias; }
    public void setNivelCompetencias(String nivelCompetencias) { this.nivelCompetencias = nivelCompetencias; }
    public Integer getIngles() { return ingles; }
    public void setIngles(Integer ingles) { this.ingles = ingles; }
    public String getNivelIngles() { return nivelIngles; }
    public void setNivelIngles(String nivelIngles) { this.nivelIngles = nivelIngles; }
    public Integer getFormulacionProyectos() { return formulacionProyectos; }
    public void setFormulacionProyectos(Integer formulacionProyectos) { this.formulacionProyectos = formulacionProyectos; }
    public String getNivelFormulacion() { return nivelFormulacion; }
    public void setNivelFormulacion(String nivelFormulacion) { this.nivelFormulacion = nivelFormulacion; }
    public Integer getPensamientoCientifico() { return pensamientoCientifico; }
    public void setPensamientoCientifico(Integer pensamientoCientifico) { this.pensamientoCientifico = pensamientoCientifico; }
    public String getNivelPensamiento() { return nivelPensamiento; }
    public void setNivelPensamiento(String nivelPensamiento) { this.nivelPensamiento = nivelPensamiento; }
    public Integer getDisenoSoftware() { return disenoSoftware; }
    public void setDisenoSoftware(Integer disenoSoftware) { this.disenoSoftware = disenoSoftware; }
    public String getNivelDiseno() { return nivelDiseno; }
    public void setNivelDiseno(String nivelDiseno) { this.nivelDiseno = nivelDiseno; }
    public String getNivelInglesMarco() { return nivelInglesMarco; }
    public void setNivelInglesMarco(String nivelInglesMarco) { this.nivelInglesMarco = nivelInglesMarco; }
    public LocalDate getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(LocalDate fechaRegistro) { this.fechaRegistro = fechaRegistro; }
}
```

## `src/main/java/com/example/saberpro/repository/BeneficioRepository.java`

```java
package com.example.saberpro.repository;

import com.example.saberpro.model.Beneficio;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BeneficioRepository extends JpaRepository<Beneficio, Long> {
    List<Beneficio> findByActivoTrue();
}
```

## `src/main/java/com/example/saberpro/repository/DirectorRepository.java`

```java
package com.example.saberpro.repository;

import com.example.saberpro.model.Director;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DirectorRepository extends JpaRepository<Director, Long> {}
```

## `src/main/java/com/example/saberpro/repository/DocenteRepository.java`

```java
package com.example.saberpro.repository;

import com.example.saberpro.model.Docente;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DocenteRepository extends JpaRepository<Docente, Long> {}
```

## `src/main/java/com/example/saberpro/repository/EstudianteRepository.java`

```java
package com.example.saberpro.repository;

import com.example.saberpro.model.Estudiante;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface EstudianteRepository extends JpaRepository<Estudiante, Long> {
    Optional<Estudiante> findByNumeroDocumento(String numeroDocumento);
}
```

## `src/main/java/com/example/saberpro/repository/FacultadRepository.java`

```java
package com.example.saberpro.repository;

import com.example.saberpro.model.Facultad;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FacultadRepository extends JpaRepository<Facultad, Long> {}
```

## `src/main/java/com/example/saberpro/repository/ResultadoSaberProRepository.java`

```java
package com.example.saberpro.repository;

import com.example.saberpro.model.ResultadoSaberPro;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ResultadoSaberProRepository extends JpaRepository<ResultadoSaberPro, Long> {
    Optional<ResultadoSaberPro> findByEstudianteId(Long estudianteId);
}
```

## `src/main/java/com/example/saberpro/service/ResultadoService.java`

```java
package com.example.saberpro.service;

import com.example.saberpro.model.Beneficio;
import com.example.saberpro.model.ResultadoSaberPro;
import com.example.saberpro.repository.BeneficioRepository;
import com.example.saberpro.repository.ResultadoSaberProRepository;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ResultadoService {
    private final ResultadoSaberProRepository resultadoRepository;
    private final BeneficioRepository beneficioRepository;

    public ResultadoService(ResultadoSaberProRepository resultadoRepository, BeneficioRepository beneficioRepository) {
        this.resultadoRepository = resultadoRepository;
        this.beneficioRepository = beneficioRepository;
    }

    public List<ResultadoSaberPro> todosOrdenados() {
        return resultadoRepository.findAll().stream()
                .sorted(Comparator.comparing(r -> r.getPuntajeGlobal() == null ? -1 : r.getPuntajeGlobal(), Comparator.reverseOrder()))
                .collect(Collectors.toList());
    }

    public double promedioGlobal() {
        return resultadoRepository.findAll().stream()
                .filter(ResultadoSaberPro::presentado)
                .mapToInt(ResultadoSaberPro::getPuntajeGlobal)
                .average()
                .orElse(0);
    }

    public long presentados() {
        return resultadoRepository.findAll().stream().filter(ResultadoSaberPro::presentado).count();
    }

    public long anulados() {
        return resultadoRepository.findAll().stream().filter(r -> "ANULADO".equalsIgnoreCase(r.getEstado())).count();
    }

    public Optional<ResultadoSaberPro> mejorResultado() {
        return resultadoRepository.findAll().stream()
                .filter(ResultadoSaberPro::presentado)
                .max(Comparator.comparing(ResultadoSaberPro::getPuntajeGlobal));
    }

    public List<ResultadoSaberPro> filtrarPorFacultad(Long facultadId) {
        return resultadoRepository.findAll().stream()
                .filter(r -> r.getEstudiante() != null && r.getEstudiante().getFacultad() != null)
                .filter(r -> facultadId == null || r.getEstudiante().getFacultad().getId().equals(facultadId))
                .collect(Collectors.toList());
    }

    public List<ResultadoSaberPro> filtrarPorCedula(String cedula) {
        String filtro = cedula == null ? "" : cedula.trim().toLowerCase();
        return resultadoRepository.findAll().stream()
                .filter(r -> r.getEstudiante() != null)
                .filter(r -> filtro.isEmpty() || r.getEstudiante().getNumeroDocumento().toLowerCase().contains(filtro))
                .collect(Collectors.toList());
    }

    public List<Beneficio> beneficiosPara(ResultadoSaberPro resultado) {
        return beneficioRepository.findByActivoTrue().stream()
                .filter(b -> b.aplicaPara(resultado))
                .collect(Collectors.toList());
    }

    public long estudiantesConBeneficio() {
        return resultadoRepository.findAll().stream()
                .filter(r -> !beneficiosPara(r).isEmpty())
                .count();
    }
}
```

## `src/main/resources/application.properties`

```properties
spring.application.name=saberpro-liquid-glass
server.port=${PORT:8080}

spring.datasource.url=jdbc:h2:mem:saberprodb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE
spring.datasource.driverClassName=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=

spring.jpa.hibernate.ddl-auto=create-drop
spring.jpa.show-sql=false
spring.jpa.properties.hibernate.format_sql=true
spring.h2.console.enabled=true
spring.h2.console.path=/h2-console

spring.thymeleaf.cache=false
spring.servlet.multipart.max-file-size=5MB
spring.servlet.multipart.max-request-size=5MB
```

## `src/main/resources/static/css/styles.css`

```css
:root {
    --bg-1: #07111f;
    --bg-2: #10233f;
    --glass: rgba(255, 255, 255, 0.13);
    --glass-strong: rgba(255, 255, 255, 0.20);
    --border: rgba(255, 255, 255, 0.32);
    --text: #f8fbff;
    --muted: #b9c7df;
    --accent: #78e1ff;
    --accent-2: #b58cff;
    --success: #80ffd0;
    --danger: #ff8aa8;
    --warning: #ffe08a;
    --shadow: 0 24px 80px rgba(0, 0, 0, 0.35);
}

* { box-sizing: border-box; }

body {
    min-height: 100vh;
    margin: 0;
    font-family: Inter, ui-sans-serif, system-ui, -apple-system, BlinkMacSystemFont, "Segoe UI", sans-serif;
    color: var(--text);
    background:
        radial-gradient(circle at var(--mouse-x, 12%) var(--mouse-y, 18%), rgba(120, 225, 255, 0.24), transparent 22rem),
        radial-gradient(circle at 85% 10%, rgba(181, 140, 255, 0.34), transparent 26rem),
        radial-gradient(circle at 15% 92%, rgba(128, 255, 208, 0.14), transparent 24rem),
        linear-gradient(135deg, var(--bg-1), var(--bg-2) 48%, #190f37);
    overflow-x: hidden;
}

body::before {
    content: "";
    position: fixed;
    inset: 0;
    pointer-events: none;
    background-image: linear-gradient(rgba(255,255,255,.04) 1px, transparent 1px), linear-gradient(90deg, rgba(255,255,255,.04) 1px, transparent 1px);
    background-size: 46px 46px;
    mask-image: linear-gradient(to bottom, rgba(0,0,0,.65), transparent);
}

a { color: inherit; text-decoration: none; }

.login-body {
    display: grid;
    place-items: center;
    padding: 24px;
}

.login-shell {
    width: min(1020px, 100%);
    display: grid;
    grid-template-columns: 1.1fr .9fr;
    gap: 24px;
    align-items: stretch;
}

.hero-panel, .login-panel, .glass-panel, .glass-card {
    border: 1px solid var(--border);
    background: linear-gradient(135deg, rgba(255,255,255,.18), rgba(255,255,255,.07));
    backdrop-filter: blur(24px) saturate(1.4);
    -webkit-backdrop-filter: blur(24px) saturate(1.4);
    box-shadow: var(--shadow), inset 0 1px 0 rgba(255,255,255,.26);
}

.hero-panel, .login-panel {
    border-radius: 34px;
    padding: 34px;
    min-height: 530px;
}

.hero-panel {
    position: relative;
    overflow: hidden;
}

.hero-panel::after {
    content: "";
    position: absolute;
    inset: -35%;
    background: conic-gradient(from 180deg, transparent, rgba(120,225,255,.18), transparent, rgba(181,140,255,.18), transparent);
    animation: spin 18s linear infinite;
}

.hero-content { position: relative; z-index: 1; }

.kicker {
    display: inline-flex;
    gap: 8px;
    align-items: center;
    padding: 8px 12px;
    border-radius: 999px;
    background: rgba(255,255,255,.13);
    border: 1px solid rgba(255,255,255,.24);
    color: var(--accent);
    font-weight: 700;
    letter-spacing: .04em;
    text-transform: uppercase;
    font-size: 12px;
}

h1 { font-size: clamp(38px, 6vw, 76px); line-height: .94; margin: 28px 0 16px; }
h2 { margin: 0; }
p { color: var(--muted); line-height: 1.65; }

.hero-grid {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 14px;
    margin-top: 34px;
}

.mini-card {
    padding: 16px;
    border-radius: 22px;
    background: rgba(255,255,255,.12);
    border: 1px solid rgba(255,255,255,.18);
}

.login-panel {
    display: flex;
    flex-direction: column;
    justify-content: center;
}

.form-group { margin-bottom: 16px; }
label { display: block; color: var(--muted); margin-bottom: 8px; font-size: 14px; }
input, select, textarea {
    width: 100%;
    border: 1px solid rgba(255,255,255,.23);
    background: rgba(255,255,255,.11);
    color: var(--text);
    border-radius: 16px;
    padding: 13px 14px;
    outline: none;
    transition: .2s ease;
}
input:focus, select:focus, textarea:focus { border-color: var(--accent); box-shadow: 0 0 0 4px rgba(120,225,255,.16); }
option { color: #10233f; }
textarea { min-height: 120px; resize: vertical; }

.btn, button {
    border: 0;
    border-radius: 16px;
    padding: 12px 16px;
    color: #06111e;
    background: linear-gradient(135deg, var(--accent), var(--accent-2));
    font-weight: 800;
    cursor: pointer;
    box-shadow: 0 14px 30px rgba(120,225,255,.24);
    transition: transform .16s ease, filter .16s ease;
}
.btn:hover, button:hover { transform: translateY(-2px); filter: brightness(1.08); }
.btn.secondary { background: rgba(255,255,255,.14); color: var(--text); border: 1px solid rgba(255,255,255,.25); box-shadow: none; }
.btn.danger { background: linear-gradient(135deg, var(--danger), #ffc1cf); }
.btn.success { background: linear-gradient(135deg, var(--success), #baffee); }

.app-shell {
    display: grid;
    grid-template-columns: 292px 1fr;
    min-height: 100vh;
    gap: 24px;
    padding: 24px;
}

.sidebar {
    position: sticky;
    top: 24px;
    height: calc(100vh - 48px);
    border-radius: 30px;
    padding: 20px;
    overflow-y: auto;
}

.brand {
    display: flex;
    align-items: center;
    gap: 12px;
    margin-bottom: 24px;
}
.brand-orb {
    width: 54px;
    height: 54px;
    border-radius: 18px;
    display: grid;
    place-items: center;
    color: #06111e;
    font-weight: 1000;
    background: linear-gradient(135deg, var(--accent), var(--success));
    box-shadow: 0 16px 38px rgba(120,225,255,.28);
}
.brand span { color: var(--muted); font-size: 13px; }

.sidebar a, .logout-form button {
    display: flex;
    width: 100%;
    align-items: center;
    gap: 10px;
    margin: 7px 0;
    padding: 11px 12px;
    border-radius: 16px;
    color: var(--muted);
    background: transparent;
    box-shadow: none;
    font-weight: 700;
    text-align: left;
}
.sidebar a:hover, .sidebar a.active, .logout-form button:hover {
    color: var(--text);
    background: rgba(255,255,255,.15);
}
.menu-group p {
    margin: 18px 0 8px;
    font-size: 12px;
    font-weight: 900;
    letter-spacing: .08em;
    text-transform: uppercase;
    color: rgba(255,255,255,.55);
}

.content { min-width: 0; }
.topbar {
    display: flex;
    justify-content: space-between;
    gap: 16px;
    align-items: center;
    margin-bottom: 22px;
}
.topbar h1 { font-size: clamp(30px, 4vw, 52px); margin: 0; }
.user-pill {
    padding: 12px 16px;
    border-radius: 999px;
    border: 1px solid rgba(255,255,255,.2);
    background: rgba(255,255,255,.11);
    color: var(--muted);
}

.kpi-grid, .card-grid {
    display: grid;
    grid-template-columns: repeat(4, minmax(0, 1fr));
    gap: 16px;
    margin-bottom: 20px;
}
.card-grid { grid-template-columns: repeat(3, minmax(0, 1fr)); }
.glass-card {
    border-radius: 26px;
    padding: 22px;
    position: relative;
    overflow: hidden;
}
.glass-card::before {
    content: "";
    position: absolute;
    top: 0;
    left: 14%;
    right: 14%;
    height: 1px;
    background: linear-gradient(90deg, transparent, rgba(255,255,255,.75), transparent);
}
.kpi-value { display: block; font-size: 34px; font-weight: 1000; margin-top: 8px; }
.kpi-label { color: var(--muted); }

.table-card { border-radius: 26px; overflow: hidden; }
.table-tools { display: flex; gap: 12px; justify-content: space-between; align-items: center; margin-bottom: 16px; }
.table-wrap { overflow-x: auto; }
table { width: 100%; border-collapse: collapse; min-width: 850px; }
th, td { padding: 14px 12px; border-bottom: 1px solid rgba(255,255,255,.11); text-align: left; }
th { color: rgba(255,255,255,.74); font-size: 12px; text-transform: uppercase; letter-spacing: .06em; }
td { color: rgba(255,255,255,.92); }
tr:hover td { background: rgba(255,255,255,.055); }
.actions { display: flex; gap: 8px; flex-wrap: wrap; }
.actions .btn { padding: 8px 10px; border-radius: 12px; font-size: 12px; }

.badge {
    display: inline-flex;
    padding: 7px 10px;
    border-radius: 999px;
    font-size: 12px;
    font-weight: 900;
    border: 1px solid rgba(255,255,255,.2);
    background: rgba(255,255,255,.12);
}
.badge.success { color: var(--success); }
.badge.warning { color: var(--warning); }
.badge.danger { color: var(--danger); }

.form-grid {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 16px;
}
.form-grid .full { grid-column: 1 / -1; }

.detail-grid {
    display: grid;
    grid-template-columns: repeat(3, minmax(0, 1fr));
    gap: 14px;
}
.metric {
    border-radius: 20px;
    padding: 16px;
    background: rgba(255,255,255,.10);
    border: 1px solid rgba(255,255,255,.15);
}
.metric strong { display: block; font-size: 24px; margin-bottom: 4px; }
.metric span { color: var(--muted); }

.alert {
    padding: 14px 16px;
    border-radius: 18px;
    background: rgba(128,255,208,.12);
    border: 1px solid rgba(128,255,208,.24);
    color: var(--success);
    margin-bottom: 14px;
}

@keyframes spin { to { transform: rotate(360deg); } }

@media (max-width: 1100px) {
    .app-shell { grid-template-columns: 1fr; }
    .sidebar { position: relative; top: 0; height: auto; }
    .kpi-grid, .card-grid { grid-template-columns: repeat(2, minmax(0, 1fr)); }
    .login-shell { grid-template-columns: 1fr; }
}

@media (max-width: 680px) {
    .app-shell { padding: 12px; }
    .form-grid, .detail-grid, .kpi-grid, .card-grid { grid-template-columns: 1fr; }
    .topbar { flex-direction: column; align-items: flex-start; }
}
```

## `src/main/resources/static/js/app.js`

```javascript
document.addEventListener('mousemove', (event) => {
  document.documentElement.style.setProperty('--mouse-x', event.clientX + 'px');
  document.documentElement.style.setProperty('--mouse-y', event.clientY + 'px');
});
```

## `src/main/resources/templates/admin/beneficio-form.html`

```html
<!DOCTYPE html><html lang="es" xmlns:th="http://www.thymeleaf.org"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1.0"><title>Formulario Beneficio</title><link rel="stylesheet" th:href="@{/css/styles.css}"></head><body><div class="app-shell"><div th:replace="~{fragments/sidebar :: menu('beneficios', ${rolActual})}"></div><main class="content"><header class="topbar"><div><span class="kicker">Beneficios</span><h1 th:text="${beneficio.id == null ? 'Nuevo beneficio' : 'Editar beneficio'}"></h1></div><a class="btn secondary" th:href="@{/admin/beneficios}">Volver</a></header><section class="glass-card"><form th:action="@{/admin/beneficios/guardar}" th:object="${beneficio}" method="post" class="form-grid"><input type="hidden" th:field="*{id}"><div class="form-group"><label>Nombre</label><input th:field="*{nombre}" required></div><div class="form-group"><label>Tipo programa</label><select th:field="*{tipoPrograma}"><option value="Tecnología">Tecnología</option><option value="Ingeniería">Ingeniería</option><option value="Todas">Todas</option></select></div><div class="form-group"><label>Puntaje mínimo</label><input type="number" th:field="*{puntajeMinimo}" required></div><div class="form-group"><label>Activo</label><select th:field="*{activo}"><option value="true">Activo</option><option value="false">Inactivo</option></select></div><div class="form-group full"><label>Descripción</label><textarea th:field="*{descripcion}" required></textarea></div><div class="full"><button type="submit">Guardar beneficio</button></div></form></section></main></div><script th:src="@{/js/app.js}"></script></body></html>
```

## `src/main/resources/templates/admin/beneficios.html`

```html
<!DOCTYPE html><html lang="es" xmlns:th="http://www.thymeleaf.org"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1.0"><title>Beneficios</title><link rel="stylesheet" th:href="@{/css/styles.css}"></head><body><div class="app-shell"><div th:replace="~{fragments/sidebar :: menu('beneficios', ${rolActual})}"></div><main class="content"><header class="topbar"><div><span class="kicker">Administrador</span><h1>CRUD Beneficios</h1><p>Resolución de beneficios Tecnología e Ingeniería.</p></div><a class="btn" th:href="@{/admin/beneficios/nuevo}">+ Nuevo beneficio</a></header><section class="glass-card table-card"><div class="table-wrap"><table><thead><tr><th>Nombre</th><th>Programa</th><th>Puntaje mínimo</th><th>Activo</th><th>Descripción</th><th>Acciones</th></tr></thead><tbody><tr th:each="b : ${beneficios}"><td th:text="${b.nombre}"></td><td th:text="${b.tipoPrograma}"></td><td th:text="${b.puntajeMinimo}"></td><td><span class="badge" th:classappend="${b.activo ? 'success' : 'danger'}" th:text="${b.activo ? 'Activo' : 'Inactivo'}"></span></td><td th:text="${b.descripcion}"></td><td><div class="actions"><a class="btn secondary" th:href="@{/admin/beneficios/editar/{id}(id=${b.id})}">Editar</a><a class="btn danger" th:href="@{/admin/beneficios/eliminar/{id}(id=${b.id})}">Eliminar</a></div></td></tr></tbody></table></div></section></main></div><script th:src="@{/js/app.js}"></script></body></html>
```

## `src/main/resources/templates/admin/director-form.html`

```html
<!DOCTYPE html><html lang="es" xmlns:th="http://www.thymeleaf.org"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1.0"><title>Formulario Director</title><link rel="stylesheet" th:href="@{/css/styles.css}"></head><body><div class="app-shell"><div th:replace="~{fragments/sidebar :: menu('directores', ${rolActual})}"></div><main class="content"><header class="topbar"><div><span class="kicker">Directores</span><h1 th:text="${director.id == null ? 'Nuevo director' : 'Editar director'}"></h1></div><a class="btn secondary" th:href="@{/admin/directores}">Volver</a></header><section class="glass-card"><form th:action="@{/admin/directores/guardar}" th:object="${director}" method="post" class="form-grid"><input type="hidden" th:field="*{id}"><div class="form-group"><label>Cédula</label><input th:field="*{cedula}" required></div><div class="form-group"><label>Nombre</label><input th:field="*{nombre}" required></div><div class="form-group"><label>Correo</label><input type="email" th:field="*{correo}" required></div><div class="form-group"><label>Teléfono</label><input th:field="*{telefono}" required></div><div class="form-group full"><label>Facultad</label><select name="facultadId" required><option th:each="f : ${facultades}" th:value="${f.id}" th:selected="${director.facultad != null and director.facultad.id == f.id}" th:text="${f.nombre + ' · ' + f.programa}"></option></select></div><div class="full"><button type="submit">Guardar director</button></div></form></section></main></div><script th:src="@{/js/app.js}"></script></body></html>
```

## `src/main/resources/templates/admin/directores.html`

```html
<!DOCTYPE html><html lang="es" xmlns:th="http://www.thymeleaf.org"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1.0"><title>Directores</title><link rel="stylesheet" th:href="@{/css/styles.css}"></head><body><div class="app-shell"><div th:replace="~{fragments/sidebar :: menu('directores', ${rolActual})}"></div><main class="content"><header class="topbar"><div><span class="kicker">Administrador</span><h1>CRUD Directores</h1><p>Gestión de directores por facultad.</p></div><a class="btn" th:href="@{/admin/directores/nuevo}">+ Nuevo director</a></header><section class="glass-card table-card"><div class="table-wrap"><table><thead><tr><th>Cédula</th><th>Nombre</th><th>Correo</th><th>Teléfono</th><th>Facultad</th><th>Acciones</th></tr></thead><tbody><tr th:each="d : ${directores}"><td th:text="${d.cedula}"></td><td th:text="${d.nombre}"></td><td th:text="${d.correo}"></td><td th:text="${d.telefono}"></td><td th:text="${d.facultad != null ? d.facultad.nombre : 'Sin facultad'}"></td><td><div class="actions"><a class="btn secondary" th:href="@{/admin/directores/editar/{id}(id=${d.id})}">Editar</a><a class="btn danger" th:href="@{/admin/directores/eliminar/{id}(id=${d.id})}">Eliminar</a></div></td></tr></tbody></table></div></section></main></div><script th:src="@{/js/app.js}"></script></body></html>
```

## `src/main/resources/templates/admin/docente-form.html`

```html
<!DOCTYPE html><html lang="es" xmlns:th="http://www.thymeleaf.org"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1.0"><title>Formulario Docente</title><link rel="stylesheet" th:href="@{/css/styles.css}"></head><body><div class="app-shell"><div th:replace="~{fragments/sidebar :: menu('docentes', ${rolActual})}"></div><main class="content"><header class="topbar"><div><span class="kicker">Docentes</span><h1 th:text="${docente.id == null ? 'Nuevo docente' : 'Editar docente'}"></h1></div><a class="btn secondary" th:href="@{/admin/docentes}">Volver</a></header><section class="glass-card"><form th:action="@{/admin/docentes/guardar}" th:object="${docente}" method="post" class="form-grid"><input type="hidden" th:field="*{id}"><div class="form-group"><label>Cédula</label><input th:field="*{cedula}" required></div><div class="form-group"><label>Nombre</label><input th:field="*{nombre}" required></div><div class="form-group"><label>Correo</label><input type="email" th:field="*{correo}" required></div><div class="form-group"><label>Teléfono</label><input th:field="*{telefono}" required></div><div class="form-group"><label>Área</label><input th:field="*{area}" required></div><div class="form-group"><label>Facultad</label><select name="facultadId" required><option th:each="f : ${facultades}" th:value="${f.id}" th:selected="${docente.facultad != null and docente.facultad.id == f.id}" th:text="${f.nombre + ' · ' + f.programa}"></option></select></div><div class="full"><button type="submit">Guardar docente</button></div></form></section></main></div><script th:src="@{/js/app.js}"></script></body></html>
```

## `src/main/resources/templates/admin/docentes.html`

```html
<!DOCTYPE html><html lang="es" xmlns:th="http://www.thymeleaf.org"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1.0"><title>Docentes</title><link rel="stylesheet" th:href="@{/css/styles.css}"></head><body><div class="app-shell"><div th:replace="~{fragments/sidebar :: menu('docentes', ${rolActual})}"></div><main class="content"><header class="topbar"><div><span class="kicker">Administrador</span><h1>CRUD Docentes</h1><p>Gestión de docentes y áreas académicas.</p></div><a class="btn" th:href="@{/admin/docentes/nuevo}">+ Nuevo docente</a></header><section class="glass-card table-card"><div class="table-wrap"><table><thead><tr><th>Cédula</th><th>Nombre</th><th>Correo</th><th>Área</th><th>Facultad</th><th>Acciones</th></tr></thead><tbody><tr th:each="d : ${docentes}"><td th:text="${d.cedula}"></td><td th:text="${d.nombre}"></td><td th:text="${d.correo}"></td><td th:text="${d.area}"></td><td th:text="${d.facultad != null ? d.facultad.nombre : 'Sin facultad'}"></td><td><div class="actions"><a class="btn secondary" th:href="@{/admin/docentes/editar/{id}(id=${d.id})}">Editar</a><a class="btn danger" th:href="@{/admin/docentes/eliminar/{id}(id=${d.id})}">Eliminar</a></div></td></tr></tbody></table></div></section></main></div><script th:src="@{/js/app.js}"></script></body></html>
```

## `src/main/resources/templates/admin/facultad-form.html`

```html
<!DOCTYPE html><html lang="es" xmlns:th="http://www.thymeleaf.org"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1.0"><title>Formulario Facultad</title><link rel="stylesheet" th:href="@{/css/styles.css}"></head><body><div class="app-shell"><div th:replace="~{fragments/sidebar :: menu('facultades', ${rolActual})}"></div><main class="content"><header class="topbar"><div><span class="kicker">Facultades</span><h1 th:text="${facultad.id == null ? 'Nueva facultad' : 'Editar facultad'}"></h1></div><a class="btn secondary" th:href="@{/admin/facultades}">Volver</a></header><section class="glass-card"><form th:action="@{/admin/facultades/guardar}" th:object="${facultad}" method="post" class="form-grid"><input type="hidden" th:field="*{id}"><div class="form-group"><label>Nombre</label><input th:field="*{nombre}" required></div><div class="form-group"><label>Programa</label><input th:field="*{programa}" required></div><div class="form-group"><label>Decanatura</label><input th:field="*{decanatura}" required></div><div class="form-group"><label>Jornada</label><input th:field="*{jornada}" required></div><div class="full"><button type="submit">Guardar facultad</button></div></form></section></main></div><script th:src="@{/js/app.js}"></script></body></html>
```

## `src/main/resources/templates/admin/facultades.html`

```html
<!DOCTYPE html><html lang="es" xmlns:th="http://www.thymeleaf.org"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1.0"><title>Facultades</title><link rel="stylesheet" th:href="@{/css/styles.css}"></head><body><div class="app-shell"><div th:replace="~{fragments/sidebar :: menu('facultades', ${rolActual})}"></div><main class="content"><header class="topbar"><div><span class="kicker">Administrador</span><h1>CRUD Facultades</h1><p>Gestión de facultades y programas Saber Pro.</p></div><a class="btn" th:href="@{/admin/facultades/nuevo}">+ Nueva facultad</a></header><section class="glass-card table-card"><div class="table-wrap"><table><thead><tr><th>ID</th><th>Nombre</th><th>Programa</th><th>Decanatura</th><th>Jornada</th><th>Acciones</th></tr></thead><tbody><tr th:each="f : ${facultades}"><td th:text="${f.id}"></td><td th:text="${f.nombre}"></td><td th:text="${f.programa}"></td><td th:text="${f.decanatura}"></td><td th:text="${f.jornada}"></td><td><div class="actions"><a class="btn secondary" th:href="@{/admin/facultades/editar/{id}(id=${f.id})}">Editar</a><a class="btn danger" th:href="@{/admin/facultades/eliminar/{id}(id=${f.id})}">Eliminar</a></div></td></tr></tbody></table></div></section></main></div><script th:src="@{/js/app.js}"></script></body></html>
```

## `src/main/resources/templates/beneficios/resolucion.html`

```html
<!DOCTYPE html><html lang="es" xmlns:th="http://www.thymeleaf.org"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1.0"><title>Resolución Beneficios</title><link rel="stylesheet" th:href="@{/css/styles.css}"></head><body><div class="app-shell"><div th:replace="~{fragments/sidebar :: menu('resolucion', ${rolActual})}"></div><main class="content"><header class="topbar"><div><span class="kicker">Resolución</span><h1>Beneficios Tecnología e Ingeniería</h1><p>Documento interno para definir reconocimientos académicos por resultados Saber Pro.</p></div></header><section class="glass-card"><h2>Resolución institucional de beneficios académicos</h2><p>La institución reconoce el desempeño sobresaliente de los estudiantes que presentan el examen Saber Pro. Los beneficios se asignan de acuerdo con el programa académico, el puntaje global obtenido y el estado presentado del resultado.</p><div class="card-grid"><div class="glass-card" th:each="b : ${beneficios}"><h2 th:text="${b.nombre}"></h2><p th:text="${b.descripcion}"></p><span class="badge success" th:text="${b.tipoPrograma + ' · mínimo ' + b.puntajeMinimo}"></span></div></div><h2 style="margin-top:24px;">Criterios generales</h2><p>1. El resultado debe estar en estado PRESENTADO. 2. El puntaje global debe ser igual o superior al puntaje mínimo del beneficio. 3. El beneficio debe estar activo en el sistema. 4. Coordinación puede consultar el informe de beneficios para validar estudiantes candidatos.</p></section></main></div><script th:src="@{/js/app.js}"></script></body></html>
```

## `src/main/resources/templates/coordinacion/estudiante-form.html`

```html
<!DOCTYPE html><html lang="es" xmlns:th="http://www.thymeleaf.org"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1.0"><title>Formulario Estudiante</title><link rel="stylesheet" th:href="@{/css/styles.css}"></head><body><div class="app-shell"><div th:replace="~{fragments/sidebar :: menu('estudiantes', ${rolActual})}"></div><main class="content"><header class="topbar"><div><span class="kicker">Alumnos</span><h1 th:text="${estudiante.id == null ? 'Nuevo alumno' : 'Editar alumno'}"></h1></div><a class="btn secondary" th:href="@{/coordinacion/estudiantes}">Volver</a></header><section class="glass-card"><form th:action="@{/coordinacion/estudiantes/guardar}" th:object="${estudiante}" method="post" class="form-grid"><input type="hidden" th:field="*{id}"><div class="form-group"><label>Tipo documento</label><select th:field="*{tipoDocumento}"><option value="CC">CC</option><option value="TI">TI</option><option value="CE">CE</option></select></div><div class="form-group"><label>Número documento</label><input th:field="*{numeroDocumento}" required></div><div class="form-group"><label>Primer nombre</label><input th:field="*{primerNombre}" required></div><div class="form-group"><label>Segundo nombre</label><input th:field="*{segundoNombre}"></div><div class="form-group"><label>Primer apellido</label><input th:field="*{primerApellido}" required></div><div class="form-group"><label>Segundo apellido</label><input th:field="*{segundoApellido}"></div><div class="form-group"><label>Correo</label><input type="email" th:field="*{correo}" required></div><div class="form-group"><label>Teléfono</label><input th:field="*{telefono}" required></div><div class="form-group"><label>Número de registro</label><input th:field="*{numeroRegistro}" required></div><div class="form-group"><label>Programa</label><input th:field="*{programa}" placeholder="Si queda vacío toma el programa de la facultad"></div><div class="form-group"><label>Facultad</label><select name="facultadId" required><option th:each="f : ${facultades}" th:value="${f.id}" th:selected="${estudiante.facultad != null and estudiante.facultad.id == f.id}" th:text="${f.nombre + ' · ' + f.programa}"></option></select></div><div class="form-group"><label>Estado aprobación</label><select th:field="*{aprobadoSaberPro}"><option value="true">Aprobado</option><option value="false">Pendiente</option></select></div><div class="full"><button type="submit">Guardar alumno</button></div></form></section></main></div><script th:src="@{/js/app.js}"></script></body></html>
```

## `src/main/resources/templates/coordinacion/estudiantes.html`

```html
<!DOCTYPE html><html lang="es" xmlns:th="http://www.thymeleaf.org"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1.0"><title>Estudiantes</title><link rel="stylesheet" th:href="@{/css/styles.css}"></head><body><div class="app-shell"><div th:replace="~{fragments/sidebar :: menu('estudiantes', ${rolActual})}"></div><main class="content"><header class="topbar"><div><span class="kicker">Coordinación</span><h1>CRUD Alumnos</h1><p>Gestión total y única de alumnos Saber Pro.</p></div><a class="btn" th:href="@{/coordinacion/estudiantes/nuevo}">+ Nuevo alumno</a></header><section class="glass-card table-card"><div class="table-wrap"><table><thead><tr><th>Documento</th><th>Nombre</th><th>Registro</th><th>Programa</th><th>Aprobado</th><th>Pago</th><th>Acciones</th></tr></thead><tbody><tr th:each="e : ${estudiantes}"><td th:text="${e.tipoDocumento + ' ' + e.numeroDocumento}"></td><td th:text="${e.nombreCompleto()}"></td><td th:text="${e.numeroRegistro}"></td><td th:text="${e.programa}"></td><td><span class="badge" th:classappend="${e.aprobadoSaberPro ? 'success' : 'warning'}" th:text="${e.aprobadoSaberPro ? 'Aprobado' : 'Pendiente'}"></span></td><td th:text="${e.comprobantePago != null ? e.comprobantePago : 'Sin pago'}"></td><td><div class="actions"><a class="btn secondary" th:href="@{/coordinacion/estudiantes/editar/{id}(id=${e.id})}">Editar</a><a class="btn success" th:href="@{/coordinacion/estudiantes/aprobar/{id}(id=${e.id})}">Aprobar</a><a class="btn danger" th:href="@{/coordinacion/estudiantes/eliminar/{id}(id=${e.id})}">Eliminar</a></div></td></tr></tbody></table></div></section></main></div><script th:src="@{/js/app.js}"></script></body></html>
```

## `src/main/resources/templates/dashboard/admin.html`

```html
<!DOCTYPE html>
<html lang="es" xmlns:th="http://www.thymeleaf.org">
<head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1.0"><title>Dashboard Administrador</title><link rel="stylesheet" th:href="@{/css/styles.css}"></head>
<body>
<div class="app-shell">
    <div th:replace="~{fragments/sidebar :: menu('dashboard', ${rolActual})}"></div>
    <main class="content">
        <header class="topbar"><div><span class="kicker">Administrador</span><h1>Dashboard general</h1><p>Control principal de facultades, directores, docentes, beneficios y resultados Saber Pro.</p></div><div class="user-pill" th:text="${usuarioActual + ' · ' + rolActual}"></div></header>
        <section class="kpi-grid">
            <div class="glass-card"><span class="kpi-label">Facultades</span><strong class="kpi-value" th:text="${totalFacultades}">0</strong></div>
            <div class="glass-card"><span class="kpi-label">Directores</span><strong class="kpi-value" th:text="${totalDirectores}">0</strong></div>
            <div class="glass-card"><span class="kpi-label">Docentes</span><strong class="kpi-value" th:text="${totalDocentes}">0</strong></div>
            <div class="glass-card"><span class="kpi-label">Estudiantes</span><strong class="kpi-value" th:text="${totalEstudiantes}">0</strong></div>
        </section>
        <section class="kpi-grid">
            <div class="glass-card"><span class="kpi-label">Promedio global</span><strong class="kpi-value" th:text="${promedio}">0</strong></div>
            <div class="glass-card"><span class="kpi-label">Presentados</span><strong class="kpi-value" th:text="${presentados}">0</strong></div>
            <div class="glass-card"><span class="kpi-label">Anulados</span><strong class="kpi-value" th:text="${anulados}">0</strong></div>
            <div class="glass-card"><span class="kpi-label">Con beneficio</span><strong class="kpi-value" th:text="${conBeneficio}">0</strong></div>
        </section>
        <section class="card-grid">
            <a class="glass-card" th:href="@{/admin/facultades}"><h2>Facultades</h2><p>Crear, editar y consultar programas académicos.</p></a>
            <a class="glass-card" th:href="@{/admin/directores}"><h2>Directores</h2><p>Administración de directores por facultad.</p></a>
            <a class="glass-card" th:href="@{/admin/docentes}"><h2>Docentes</h2><p>Administración de docentes y áreas.</p></a>
            <a class="glass-card" th:href="@{/admin/beneficios}"><h2>Beneficios</h2><p>Parámetros de resolución y puntajes mínimos.</p></a>
            <a class="glass-card" th:href="@{/coordinacion/informes/general}"><h2>Informe general</h2><p>Tabla de resultados totales y únicos.</p></a>
            <a class="glass-card" th:href="@{/beneficios/resolucion}"><h2>Resolución</h2><p>Beneficios Tecnología e Ingeniería.</p></a>
        </section>
    </main>
</div>
<script th:src="@{/js/app.js}"></script>
</body>
</html>
```

## `src/main/resources/templates/dashboard/coordinacion.html`

```html
<!DOCTYPE html>
<html lang="es" xmlns:th="http://www.thymeleaf.org">
<head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1.0"><title>Dashboard Coordinación</title><link rel="stylesheet" th:href="@{/css/styles.css}"></head>
<body><div class="app-shell"><div th:replace="~{fragments/sidebar :: menu('dashboard', ${rolActual})}"></div><main class="content">
<header class="topbar"><div><span class="kicker">Coordinación</span><h1>Seguimiento Saber Pro</h1><p>Gestión de alumnos, aprobación para examen, informes generales y beneficios.</p></div><div class="user-pill" th:text="${usuarioActual + ' · ' + rolActual}"></div></header>
<section class="kpi-grid"><div class="glass-card"><span class="kpi-label">Estudiantes</span><strong class="kpi-value" th:text="${totalEstudiantes}">0</strong></div><div class="glass-card"><span class="kpi-label">Promedio</span><strong class="kpi-value" th:text="${promedio}">0</strong></div><div class="glass-card"><span class="kpi-label">Presentados</span><strong class="kpi-value" th:text="${presentados}">0</strong></div><div class="glass-card"><span class="kpi-label">Con beneficio</span><strong class="kpi-value" th:text="${conBeneficio}">0</strong></div></section>
<section class="card-grid"><a class="glass-card" th:href="@{/coordinacion/estudiantes}"><h2>CRUD alumnos</h2><p>Registrar, editar, aprobar y consultar alumnos.</p></a><a class="glass-card" th:href="@{/coordinacion/informes/general}"><h2>Informe total y único</h2><p>Resultados completos del examen.</p></a><a class="glass-card" th:href="@{/coordinacion/informes/beneficios}"><h2>Informe beneficios</h2><p>Alumnos que aplican a reconocimientos.</p></a><a class="glass-card" th:href="@{/beneficios/resolucion}"><h2>Resolución</h2><p>Consulta la resolución de beneficios académicos.</p></a></section>
</main></div><script th:src="@{/js/app.js}"></script></body></html>
```

## `src/main/resources/templates/dashboard/docente.html`

```html
<!DOCTYPE html>
<html lang="es" xmlns:th="http://www.thymeleaf.org">
<head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1.0"><title>Dashboard Docente</title><link rel="stylesheet" th:href="@{/css/styles.css}"></head>
<body><div class="app-shell"><div th:replace="~{fragments/sidebar :: menu('dashboard', ${rolActual})}"></div><main class="content">
<header class="topbar"><div><span class="kicker">Docente</span><h1>Consulta académica</h1><p>Consulta resultados por facultad, por cédula, informes y beneficios.</p></div><div class="user-pill" th:text="${usuarioActual + ' · ' + rolActual}"></div></header>
<section class="kpi-grid"><div class="glass-card"><span class="kpi-label">Promedio global</span><strong class="kpi-value" th:text="${promedio}">0</strong></div><div class="glass-card"><span class="kpi-label">Presentados</span><strong class="kpi-value" th:text="${presentados}">0</strong></div><div class="glass-card"><span class="kpi-label">Anulados</span><strong class="kpi-value" th:text="${anulados}">0</strong></div><div class="glass-card"><span class="kpi-label">Beneficios</span><strong class="kpi-value" th:text="${conBeneficio}">0</strong></div></section>
<section class="card-grid"><a class="glass-card" th:href="@{/docente/reportes}"><h2>Buscar resultados</h2><p>Filtros por facultad o cédula.</p></a><a class="glass-card" th:href="@{/docente/informes/beneficios}"><h2>Informe beneficios</h2><p>Estudiantes destacados por resolución.</p></a><a class="glass-card" th:href="@{/beneficios/resolucion}"><h2>Resolución</h2><p>Beneficios Tecnología e Ingeniería.</p></a></section>
</main></div><script th:src="@{/js/app.js}"></script></body></html>
```

## `src/main/resources/templates/dashboard/estudiante.html`

```html
<!DOCTYPE html>
<html lang="es" xmlns:th="http://www.thymeleaf.org">
<head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1.0"><title>Dashboard Estudiante</title><link rel="stylesheet" th:href="@{/css/styles.css}"></head>
<body><div class="app-shell"><div th:replace="~{fragments/sidebar :: menu('dashboard', ${rolActual})}"></div><main class="content">
<header class="topbar"><div><span class="kicker">Estudiante</span><h1>Mi Saber Pro</h1><p>Consulta tus datos, carga el comprobante de pago, revisa resultados y beneficios.</p></div><div class="user-pill" th:text="${usuarioActual + ' · ' + rolActual}"></div></header>
<section class="kpi-grid"><div class="glass-card"><span class="kpi-label">Promedio institucional</span><strong class="kpi-value" th:text="${promedio}">0</strong></div><div class="glass-card"><span class="kpi-label">Presentados</span><strong class="kpi-value" th:text="${presentados}">0</strong></div><div class="glass-card"><span class="kpi-label">Con beneficio</span><strong class="kpi-value" th:text="${conBeneficio}">0</strong></div><div class="glass-card"><span class="kpi-label">Mejor puntaje</span><strong class="kpi-value" th:text="${mejor != null ? mejor.puntajeGlobal : 0}">0</strong></div></section>
<section class="card-grid"><a class="glass-card" th:href="@{/estudiante/datos}"><h2>Datos personales</h2><p>Identificación y datos registrados.</p></a><a class="glass-card" th:href="@{/estudiante/pago}"><h2>Cargue pago</h2><p>Sube el soporte de pago Saber Pro.</p></a><a class="glass-card" th:href="@{/estudiante/resultado}"><h2>Último resultado</h2><p>Detalle individual del resultado.</p></a><a class="glass-card" th:href="@{/estudiante/beneficios}"><h2>Beneficios</h2><p>Revisa si aplicas a reconocimiento académico.</p></a></section>
</main></div><script th:src="@{/js/app.js}"></script></body></html>
```

## `src/main/resources/templates/docente/reportes.html`

```html
<!DOCTYPE html><html lang="es" xmlns:th="http://www.thymeleaf.org"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1.0"><title>Reportes Docente</title><link rel="stylesheet" th:href="@{/css/styles.css}"></head><body><div class="app-shell"><div th:replace="~{fragments/sidebar :: menu('reportes-docente', ${rolActual})}"></div><main class="content"><header class="topbar"><div><span class="kicker">Docente</span><h1>Consulta por facultad o cédula</h1><p>Filtra los resultados Saber Pro para seguimiento académico.</p></div></header><section class="glass-card" style="margin-bottom:18px;"><form th:action="@{/docente/reportes}" method="get" class="form-grid"><div class="form-group"><label>Facultad</label><select name="facultadId"><option value="">Todas</option><option th:each="f : ${facultades}" th:value="${f.id}" th:selected="${facultadId != null and facultadId == f.id}" th:text="${f.nombre + ' · ' + f.programa}"></option></select></div><div class="form-group"><label>Cédula</label><input name="cedula" th:value="${cedula}" placeholder="Ej: 1000000001"></div><div class="full"><button type="submit">Buscar resultados</button></div></form></section><section class="kpi-grid"><div class="glass-card"><span class="kpi-label">Promedio filtro</span><strong class="kpi-value" th:text="${promedio}">0</strong></div><div class="glass-card"><span class="kpi-label">Presentados</span><strong class="kpi-value" th:text="${presentados}">0</strong></div><div class="glass-card"><span class="kpi-label">Anulados</span><strong class="kpi-value" th:text="${anulados}">0</strong></div><div class="glass-card"><span class="kpi-label">Beneficios</span><strong class="kpi-value" th:text="${conBeneficio}">0</strong></div></section><section class="glass-card table-card"><div class="table-wrap"><table><thead><tr><th>Estudiante</th><th>Documento</th><th>Facultad</th><th>Registro</th><th>Puntaje</th><th>Nivel</th><th>Detalle</th></tr></thead><tbody><tr th:each="r : ${resultados}"><td th:text="${r.estudiante.nombreCompleto()}"></td><td th:text="${r.estudiante.numeroDocumento}"></td><td th:text="${r.estudiante.facultad.nombre}"></td><td th:text="${r.numeroRegistro}"></td><td th:text="${r.puntajeGlobal != null ? r.puntajeGlobal : 'ANULADO'}"></td><td th:text="${r.nivelGlobal}"></td><td><a class="btn secondary" th:href="@{/docente/resultados/{id}(id=${r.id})}">Ver detalle</a></td></tr></tbody></table></div></section></main></div><script th:src="@{/js/app.js}"></script></body></html>
```

## `src/main/resources/templates/estudiante/beneficios.html`

```html
<!DOCTYPE html><html lang="es" xmlns:th="http://www.thymeleaf.org"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1.0"><title>Beneficios Estudiante</title><link rel="stylesheet" th:href="@{/css/styles.css}"></head><body><div class="app-shell"><div th:replace="~{fragments/sidebar :: menu('beneficios-estudiante', ${rolActual})}"></div><main class="content"><header class="topbar"><div><span class="kicker">Estudiante</span><h1>Beneficios Académicos</h1><p>Reconocimientos disponibles según tu puntaje Saber Pro.</p></div></header><section class="glass-card"><h2 th:text="${resultado != null ? 'Puntaje global: ' + resultado.puntajeGlobal : 'Sin resultado'}"></h2><p th:if="${#lists.isEmpty(beneficios)}">Con los criterios actuales no hay beneficios aplicables para este resultado.</p><div class="card-grid"><div class="glass-card" th:each="b : ${beneficios}"><h2 th:text="${b.nombre}"></h2><p th:text="${b.descripcion}"></p><span class="badge success" th:text="${'Puntaje mínimo: ' + b.puntajeMinimo}"></span></div></div></section></main></div><script th:src="@{/js/app.js}"></script></body></html>
```

## `src/main/resources/templates/estudiante/datos.html`

```html
<!DOCTYPE html><html lang="es" xmlns:th="http://www.thymeleaf.org"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1.0"><title>Datos Personales</title><link rel="stylesheet" th:href="@{/css/styles.css}"></head><body><div class="app-shell"><div th:replace="~{fragments/sidebar :: menu('datos', ${rolActual})}"></div><main class="content"><header class="topbar"><div><span class="kicker">Estudiante</span><h1>Datos personales</h1><p>Identificación registrada para el proceso Saber Pro.</p></div></header><section class="glass-card"><div class="detail-grid"><div class="metric"><strong th:text="${estudiante.tipoDocumento + ' ' + estudiante.numeroDocumento}"></strong><span>Documento</span></div><div class="metric"><strong th:text="${estudiante.nombreCompleto()}"></strong><span>Nombre completo</span></div><div class="metric"><strong th:text="${estudiante.numeroRegistro}"></strong><span>Número de registro</span></div><div class="metric"><strong th:text="${estudiante.correo}"></strong><span>Correo</span></div><div class="metric"><strong th:text="${estudiante.telefono}"></strong><span>Teléfono</span></div><div class="metric"><strong th:text="${estudiante.programa}"></strong><span>Programa</span></div><div class="metric"><strong th:text="${estudiante.aprobadoSaberPro ? 'Aprobado' : 'Pendiente'}"></strong><span>Estado Saber Pro</span></div><div class="metric"><strong th:text="${estudiante.comprobantePago != null ? estudiante.comprobantePago : 'Sin soporte'}"></strong><span>Comprobante de pago</span></div></div></section></main></div><script th:src="@{/js/app.js}"></script></body></html>
```

## `src/main/resources/templates/estudiante/pago.html`

```html
<!DOCTYPE html><html lang="es" xmlns:th="http://www.thymeleaf.org"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1.0"><title>Cargue Pago</title><link rel="stylesheet" th:href="@{/css/styles.css}"></head><body><div class="app-shell"><div th:replace="~{fragments/sidebar :: menu('pago', ${rolActual})}"></div><main class="content"><header class="topbar"><div><span class="kicker">Estudiante</span><h1>Cargue Pago Saber Pro</h1><p>Sube el comprobante de pago para que Coordinación pueda validarlo.</p></div></header><section class="glass-card"><div th:if="${param.ok}" class="alert">Comprobante cargado correctamente.</div><p>Comprobante actual: <strong th:text="${estudiante.comprobantePago != null ? estudiante.comprobantePago : 'Sin cargar'}"></strong></p><form th:action="@{/estudiante/pago}" method="post" enctype="multipart/form-data" class="form-grid"><div class="form-group full"><label>Archivo PDF o imagen</label><input type="file" name="archivo" accept=".pdf,.jpg,.jpeg,.png" required></div><div class="full"><button type="submit">Cargar comprobante</button></div></form></section></main></div><script th:src="@{/js/app.js}"></script></body></html>
```

## `src/main/resources/templates/estudiante/resultado.html`

```html
<!DOCTYPE html><html lang="es" xmlns:th="http://www.thymeleaf.org"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1.0"><title>Último Resultado</title><link rel="stylesheet" th:href="@{/css/styles.css}"></head><body><div class="app-shell"><div th:replace="~{fragments/sidebar :: menu('resultado', ${rolActual})}"></div><main class="content"><header class="topbar"><div><span class="kicker">Estudiante</span><h1>Último Resultado</h1><p>Resultado individual del examen Saber Pro.</p></div></header><section class="glass-card" th:if="${resultado != null}"><div class="kpi-grid"><div><span class="kpi-label">Registro</span><strong class="kpi-value" th:text="${resultado.numeroRegistro}"></strong></div><div><span class="kpi-label">Puntaje global</span><strong class="kpi-value" th:text="${resultado.puntajeGlobal}"></strong></div><div><span class="kpi-label">Nivel global</span><strong class="kpi-value" th:text="${resultado.nivelGlobal}"></strong></div><div><span class="kpi-label">Inglés</span><strong class="kpi-value" th:text="${resultado.nivelInglesMarco}"></strong></div></div><div class="detail-grid"><div class="metric"><strong th:text="${resultado.comunicacionEscrita}"></strong><span>Comunicación escrita</span></div><div class="metric"><strong th:text="${resultado.razonamientoCuantitativo}"></strong><span>Razonamiento cuantitativo</span></div><div class="metric"><strong th:text="${resultado.lecturaCritica}"></strong><span>Lectura crítica</span></div><div class="metric"><strong th:text="${resultado.competenciasCiudadanas}"></strong><span>Competencias ciudadanas</span></div><div class="metric"><strong th:text="${resultado.formulacionProyectos}"></strong><span>Formulación de proyectos</span></div><div class="metric"><strong th:text="${resultado.disenoSoftware}"></strong><span>Diseño de software</span></div></div><h2 style="margin-top:24px;">Beneficios</h2><p th:if="${#lists.isEmpty(beneficios)}">Aún no tienes beneficios aplicables.</p><div class="card-grid"><div class="glass-card" th:each="b : ${beneficios}"><h2 th:text="${b.nombre}"></h2><p th:text="${b.descripcion}"></p></div></div></section></main></div><script th:src="@{/js/app.js}"></script></body></html>
```

## `src/main/resources/templates/estudiante/resultados.html`

```html
<!DOCTYPE html><html lang="es" xmlns:th="http://www.thymeleaf.org"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1.0"><title>Todos los Resultados</title><link rel="stylesheet" th:href="@{/css/styles.css}"></head><body><div class="app-shell"><div th:replace="~{fragments/sidebar :: menu('resultados', ${rolActual})}"></div><main class="content"><header class="topbar"><div><span class="kicker">Estudiante</span><h1>Todos los resultados</h1><p>Historial de resultados asociados al estudiante.</p></div></header><section class="glass-card table-card"><div class="table-wrap"><table><thead><tr><th>Registro</th><th>Fecha</th><th>Puntaje</th><th>Nivel</th><th>Estado</th><th>Inglés</th><th>Diseño Software</th></tr></thead><tbody><tr th:each="r : ${resultados}"><td th:text="${r.numeroRegistro}"></td><td th:text="${r.fechaRegistro}"></td><td th:text="${r.puntajeGlobal}"></td><td th:text="${r.nivelGlobal}"></td><td><span class="badge success" th:text="${r.estado}"></span></td><td th:text="${r.ingles + ' · ' + r.nivelInglesMarco}"></td><td th:text="${r.disenoSoftware}"></td></tr></tbody></table></div></section></main></div><script th:src="@{/js/app.js}"></script></body></html>
```

## `src/main/resources/templates/fragments/sidebar.html`

```html
<div th:fragment="menu(activo, rol)" class="sidebar glass-panel">
    <div class="brand">
        <div class="brand-orb">SP</div>
        <div>
            <h2>Saber Pro</h2>
            <span>Liquid Glass</span>
        </div>
    </div>

    <a th:classappend="${activo == 'dashboard'} ? 'active'" th:href="@{/dashboard}">🏠 Dashboard</a>

    <div th:if="${rol == 'ADMINISTRADOR'}" class="menu-group">
        <p>Administrador</p>
        <a th:classappend="${activo == 'facultades'} ? 'active'" th:href="@{/admin/facultades}">🏛 Facultades</a>
        <a th:classappend="${activo == 'directores'} ? 'active'" th:href="@{/admin/directores}">🧑‍💼 Directores</a>
        <a th:classappend="${activo == 'docentes'} ? 'active'" th:href="@{/admin/docentes}">👨‍🏫 Docentes</a>
        <a th:classappend="${activo == 'beneficios'} ? 'active'" th:href="@{/admin/beneficios}">🎓 Beneficios</a>
    </div>

    <div th:if="${rol == 'COORDINACION' or rol == 'ADMINISTRADOR'}" class="menu-group">
        <p>Coordinación</p>
        <a th:classappend="${activo == 'estudiantes'} ? 'active'" th:href="@{/coordinacion/estudiantes}">👥 Alumnos</a>
        <a th:classappend="${activo == 'informe'} ? 'active'" th:href="@{/coordinacion/informes/general}">📊 Informe general</a>
        <a th:classappend="${activo == 'beneficios-informe'} ? 'active'" th:href="@{/coordinacion/informes/beneficios}">🏅 Informe beneficios</a>
    </div>

    <div th:if="${rol == 'DOCENTE' or rol == 'COORDINACION' or rol == 'ADMINISTRADOR'}" class="menu-group">
        <p>Docente</p>
        <a th:classappend="${activo == 'reportes-docente'} ? 'active'" th:href="@{/docente/reportes}">🔎 Por facultad / cédula</a>
        <a th:classappend="${activo == 'beneficios-docente'} ? 'active'" th:href="@{/docente/informes/beneficios}">📘 Beneficios</a>
    </div>

    <div th:if="${rol == 'ESTUDIANTE'}" class="menu-group">
        <p>Estudiante</p>
        <a th:classappend="${activo == 'datos'} ? 'active'" th:href="@{/estudiante/datos}">🪪 Datos personales</a>
        <a th:classappend="${activo == 'pago'} ? 'active'" th:href="@{/estudiante/pago}">📎 Cargue pago</a>
        <a th:classappend="${activo == 'resultado'} ? 'active'" th:href="@{/estudiante/resultado}">⭐ Último resultado</a>
        <a th:classappend="${activo == 'resultados'} ? 'active'" th:href="@{/estudiante/resultados}">📚 Todos los resultados</a>
        <a th:classappend="${activo == 'beneficios-estudiante'} ? 'active'" th:href="@{/estudiante/beneficios}">🏅 Beneficios</a>
    </div>

    <a th:classappend="${activo == 'resolucion'} ? 'active'" th:href="@{/beneficios/resolucion}">📜 Resolución beneficios</a>

    <form th:action="@{/logout}" method="post" class="logout-form">
        <button type="submit">Cerrar sesión</button>
    </form>
</div>
```

## `src/main/resources/templates/informes/beneficios.html`

```html
<!DOCTYPE html><html lang="es" xmlns:th="http://www.thymeleaf.org"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1.0"><title>Informe Beneficios</title><link rel="stylesheet" th:href="@{/css/styles.css}"></head><body><div class="app-shell"><div th:replace="~{fragments/sidebar :: menu('beneficios-informe', ${rolActual})}"></div><main class="content"><header class="topbar"><div><span class="kicker">Beneficios</span><h1>Informe de beneficios académicos</h1><p>Alumnos que aplican a reconocimientos de Tecnología e Ingeniería.</p></div></header><section class="glass-card table-card"><div class="table-wrap"><table><thead><tr><th>Estudiante</th><th>Documento</th><th>Programa</th><th>Puntaje</th><th>Nivel</th><th>Beneficios</th></tr></thead><tbody><tr th:each="r : ${resultados}" th:if="${!#lists.isEmpty(resultadoService.beneficiosPara(r))}"><td th:text="${r.estudiante.nombreCompleto()}"></td><td th:text="${r.estudiante.numeroDocumento}"></td><td th:text="${r.estudiante.programa}"></td><td th:text="${r.puntajeGlobal}"></td><td th:text="${r.nivelGlobal}"></td><td><span class="badge success" th:each="b : ${resultadoService.beneficiosPara(r)}" th:text="${b.nombre}" style="margin:2px;"></span></td></tr></tbody></table></div></section></main></div><script th:src="@{/js/app.js}"></script></body></html>
```

## `src/main/resources/templates/informes/detalle.html`

```html
<!DOCTYPE html><html lang="es" xmlns:th="http://www.thymeleaf.org"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1.0"><title>Informe Detallado</title><link rel="stylesheet" th:href="@{/css/styles.css}"></head><body><div class="app-shell"><div th:replace="~{fragments/sidebar :: menu('informe', ${rolActual})}"></div><main class="content"><header class="topbar"><div><span class="kicker">Detalle</span><h1 th:text="${resultado != null ? resultado.estudiante.nombreCompleto() : 'Resultado no encontrado'}"></h1><p>Resultado detallado del examen Saber Pro.</p></div><a class="btn secondary" href="javascript:history.back()">Volver</a></header><section class="glass-card" th:if="${resultado != null}"><div class="kpi-grid"><div><span class="kpi-label">Registro</span><strong class="kpi-value" th:text="${resultado.numeroRegistro}"></strong></div><div><span class="kpi-label">Puntaje global</span><strong class="kpi-value" th:text="${resultado.puntajeGlobal != null ? resultado.puntajeGlobal : 'ANULADO'}"></strong></div><div><span class="kpi-label">Nivel global</span><strong class="kpi-value" th:text="${resultado.nivelGlobal}"></strong></div><div><span class="kpi-label">Estado</span><strong class="kpi-value" th:text="${resultado.estado}"></strong></div></div><div class="detail-grid"><div class="metric"><strong th:text="${resultado.comunicacionEscrita != null ? resultado.comunicacionEscrita : 'N/A'}"></strong><span th:text="${'Comunicación escrita · ' + resultado.nivelComunicacion}"></span></div><div class="metric"><strong th:text="${resultado.razonamientoCuantitativo != null ? resultado.razonamientoCuantitativo : 'N/A'}"></strong><span th:text="${'Razonamiento cuantitativo · ' + resultado.nivelRazonamiento}"></span></div><div class="metric"><strong th:text="${resultado.lecturaCritica != null ? resultado.lecturaCritica : 'N/A'}"></strong><span th:text="${'Lectura crítica · ' + resultado.nivelLectura}"></span></div><div class="metric"><strong th:text="${resultado.competenciasCiudadanas != null ? resultado.competenciasCiudadanas : 'N/A'}"></strong><span th:text="${'Competencias ciudadanas · ' + resultado.nivelCompetencias}"></span></div><div class="metric"><strong th:text="${resultado.ingles != null ? resultado.ingles : 'N/A'}"></strong><span th:text="${'Inglés · ' + resultado.nivelInglesMarco}"></span></div><div class="metric"><strong th:text="${resultado.disenoSoftware != null ? resultado.disenoSoftware : 'N/A'}"></strong><span th:text="${'Diseño de software · ' + resultado.nivelDiseno}"></span></div><div class="metric"><strong th:text="${resultado.formulacionProyectos != null ? resultado.formulacionProyectos : 'N/A'}"></strong><span th:text="${'Formulación de proyectos · ' + resultado.nivelFormulacion}"></span></div><div class="metric"><strong th:text="${resultado.pensamientoCientifico != null ? resultado.pensamientoCientifico : 'N/A'}"></strong><span th:text="${'Pensamiento científico · ' + resultado.nivelPensamiento}"></span></div></div><h2 style="margin-top:24px;">Beneficios aplicables</h2><p th:if="${#lists.isEmpty(beneficios)}">No aplica a beneficios académicos con los criterios actuales.</p><div class="card-grid"><div class="glass-card" th:each="b : ${beneficios}"><h2 th:text="${b.nombre}"></h2><p th:text="${b.descripcion}"></p><span class="badge success" th:text="${'Mínimo ' + b.puntajeMinimo}"></span></div></div></section></main></div><script th:src="@{/js/app.js}"></script></body></html>
```

## `src/main/resources/templates/informes/general.html`

```html
<!DOCTYPE html><html lang="es" xmlns:th="http://www.thymeleaf.org"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1.0"><title>Informe General</title><link rel="stylesheet" th:href="@{/css/styles.css}"></head><body><div class="app-shell"><div th:replace="~{fragments/sidebar :: menu('informe', ${rolActual})}"></div><main class="content"><header class="topbar"><div><span class="kicker">Informe</span><h1>Alumnos resultados total y único</h1><p>Informe general de resultados Saber Pro importado desde el formato Excel.</p></div></header><section class="kpi-grid"><div class="glass-card"><span class="kpi-label">Promedio</span><strong class="kpi-value" th:text="${promedio}">0</strong></div><div class="glass-card"><span class="kpi-label">Presentados</span><strong class="kpi-value" th:text="${presentados}">0</strong></div><div class="glass-card"><span class="kpi-label">Anulados</span><strong class="kpi-value" th:text="${anulados}">0</strong></div><div class="glass-card"><span class="kpi-label">Con beneficio</span><strong class="kpi-value" th:text="${conBeneficio}">0</strong></div></section><section class="glass-card table-card"><div class="table-wrap"><table><thead><tr><th>Estudiante</th><th>Documento</th><th>Registro</th><th>Puntaje</th><th>Nivel</th><th>Inglés</th><th>Diseño Software</th><th>Estado</th><th>Detalle</th></tr></thead><tbody><tr th:each="r : ${resultados}"><td th:text="${r.estudiante.nombreCompleto()}"></td><td th:text="${r.estudiante.numeroDocumento}"></td><td th:text="${r.numeroRegistro}"></td><td th:text="${r.puntajeGlobal != null ? r.puntajeGlobal : 'ANULADO'}"></td><td th:text="${r.nivelGlobal}"></td><td th:text="${r.ingles != null ? r.ingles + ' · ' + r.nivelInglesMarco : 'N/A'}"></td><td th:text="${r.disenoSoftware != null ? r.disenoSoftware : 'N/A'}"></td><td><span class="badge" th:classappend="${r.presentado() ? 'success' : 'danger'}" th:text="${r.estado}"></span></td><td><a class="btn secondary" th:href="@{/coordinacion/informes/detalle/{id}(id=${r.id})}">Ver</a></td></tr></tbody></table></div></section></main></div><script th:src="@{/js/app.js}"></script></body></html>
```

## `src/main/resources/templates/login.html`

```html
<!DOCTYPE html>
<html lang="es" xmlns:th="http://www.thymeleaf.org">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Login | Saber Pro</title>
    <link rel="stylesheet" th:href="@{/css/styles.css}">
</head>
<body class="login-body">
<div class="login-shell">
    <section class="hero-panel">
        <div class="hero-content">
            <span class="kicker">Parcial Java · Tercer Corte</span>
            <h1>Gestión Saber Pro con roles y dashboard</h1>
            <p>Sistema web para seguimiento de alumnos, resultados, aprobaciones, informes y beneficios académicos de Tecnología e Ingeniería.</p>
            <div class="hero-grid">
                <div class="mini-card"><strong>Administrador</strong><p>CRUD de directores, docentes, facultades y beneficios.</p></div>
                <div class="mini-card"><strong>Coordinación</strong><p>Gestiona alumnos, aprueba Saber Pro e informes.</p></div>
                <div class="mini-card"><strong>Docente</strong><p>Consulta por facultad, cédula, resultados y beneficios.</p></div>
                <div class="mini-card"><strong>Estudiante</strong><p>Datos personales, pago, resultados y beneficios.</p></div>
            </div>
        </div>
    </section>

    <section class="login-panel">
        <span class="kicker">Acceso seguro</span>
        <h2 style="margin-top: 16px; font-size: 34px;">Iniciar sesión</h2>
        <p>Usa cualquiera de las credenciales de prueba del sistema.</p>
        <div th:if="${param.error}" class="alert" style="color: var(--danger); border-color: rgba(255,138,168,.28); background: rgba(255,138,168,.11);">Usuario o contraseña incorrectos.</div>
        <div th:if="${param.logout}" class="alert">Sesión cerrada correctamente.</div>
        <form th:action="@{/login}" method="post">
            <div class="form-group">
                <label>Usuario</label>
                <input type="text" name="username" placeholder="admin" required autofocus>
            </div>
            <div class="form-group">
                <label>Contraseña</label>
                <input type="password" name="password" placeholder="admin123" required>
            </div>
            <button type="submit" style="width:100%; margin-top: 10px;">Entrar al sistema</button>
        </form>
        <p style="margin-top:18px; font-size:13px;">admin/admin123 · coordinacion/coord123 · docente/docente123 · estudiante/estudiante123</p>
    </section>
</div>
<script th:src="@{/js/app.js}"></script>
</body>
</html>
```

