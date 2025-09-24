package com.financas.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.EventListener;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.SQLException;

@Configuration
@Slf4j
public class DatabaseConfig {

    private final DataSource dataSource;

    public DatabaseConfig(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void checkDatabaseConnection() {
        try (Connection connection = dataSource.getConnection()) {
            DatabaseMetaData metaData = connection.getMetaData();

            log.info("🗄️ ========== INFORMAÇÕES DO BANCO ==========");
            log.info("📊 Database: {}", metaData.getDatabaseProductName());
            log.info("📈 Version: {}", metaData.getDatabaseProductVersion());
            log.info("🌐 URL: {}", metaData.getURL());
            log.info("👤 User: {}", metaData.getUserName());
            log.info("📁 Catalog: {}", connection.getCatalog());
            log.info("🔐 Schema: {}", connection.getSchema());
            log.info("✅ Conexão com banco estabelecida com sucesso!");
            log.info("==========================================");

        } catch (SQLException e) {
            log.error("❌ Erro ao conectar com o banco de dados: {}", e.getMessage());
            throw new RuntimeException("Falha na conexão com banco de dados", e);
        }
    }
}