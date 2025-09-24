package com.financas.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import io.swagger.v3.oas.models.tags.Tag;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("🏦 Sistema de Controle de Finanças")
                        .version("1.0.0")
                        .description("""
                                # 📊 API para Gerenciamento de Finanças Pessoais
                                
                                Este sistema permite o controle completo de suas finanças, incluindo:
                                
                                ## 🎯 Principais Funcionalidades:
                                - **Categorias**: Organize receitas e despesas
                                - **Cartões de Crédito**: Gerencie limites, vencimentos e gastos
                                - **Contas Fixas**: Controle contas recorrentes (luz, água, internet, etc.)
                                - **Lançamentos**: Registre todas as movimentações financeiras
                                
                                ## 🔥 Endpoints Especiais:
                                - 📅 **Buscar por mês**: Veja todos os lançamentos de um período
                                - 💰 **Dívida total**: Calcule quanto você deve em cada mês
                                - ✅ **Pagos do mês**: Liste tudo que foi quitado
                                - 📊 **Resumo mensal**: Análise completa com estatísticas
                                - ⚠️ **Alertas**: Contas vencendo hoje ou já vencidas
                                
                                ## 🗄️ Tecnologias:
                                - **Backend**: Java 17 + Spring Boot 3.2.1
                                - **Banco**: PostgreSQL (finan-db)
                                - **Documentação**: OpenAPI 3.0 + Swagger UI
                                - **Validação**: Bean Validation + validações customizadas
                                """)
                        .contact(new Contact()
                                .name("Equipe de Desenvolvimento - Sistema Financeiro")
                                .email("contato@financas.com")
                                .url("https://github.com/financas/controle-financas"))
                        .license(new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT")))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:8080/api")
                                .description("Servidor de Desenvolvimento"),
                        new Server()
                                .url("https://api.financas.com")
                                .description("Servidor de Produção")))
                .tags(List.of(
                        new Tag()
                                .name("Categorias")
                                .description("🏷️ Gestão de categorias de receitas e despesas"),
                        new Tag()
                                .name("Cartões de Crédito")
                                .description("💳 Gerenciamento de cartões de crédito"),
                        new Tag()
                                .name("Contas Fixas")
                                .description("🏠 Controle de contas fixas mensais"),
                        new Tag()
                                .name("Lançamentos")
                                .description("📈 Registro e controle de movimentações financeiras")
                ));
    }
}