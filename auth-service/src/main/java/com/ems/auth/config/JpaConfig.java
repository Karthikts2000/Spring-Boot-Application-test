package com.ems.auth.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Enables JPA auditing (populates {@code @CreatedDate}/{@code @LastModifiedDate}
 * on entities).
 *
 * <p>Kept in a dedicated {@code @Configuration} — separate from the main
 * application class — so that web-layer slice tests ({@code @WebMvcTest}), which
 * do not bootstrap JPA, are not forced to initialize the (empty) JPA metamodel.</p>
 */
@Configuration
@EnableJpaAuditing
public class JpaConfig {
}
