package com.demo.project

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.jdbc.core.simple.JdbcClient
import javax.sql.DataSource

@Configuration
open class JdbcConfig {

    @Bean
    open fun jdbcClient(dataSource: DataSource): JdbcClient {
        // JdbcClient.create(dataSource) is the recommended factory method
        return JdbcClient.create(dataSource)
    }
}