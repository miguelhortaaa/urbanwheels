# Instruções de Execução do Projeto UrbanWheels

## Pré-requisitos
- Java 17 ou superior
- Maven
- Docker e Docker Compose (para executar com PostgreSQL)
- JavaFX SDK (para a aplicação desktop)

## Opção 1: Executar com Docker (Recomendado)

### Terminal 1 - Backend e Base de Dados
```bash
# Na raiz do projeto
docker-compose up --build
```

Isso irá:
- Iniciar o PostgreSQL na porta 5432
- Iniciar a aplicação Spring Boot na porta 8080
- Carregar automaticamente os schemas do weatherwise (schema.sql e data.sql)

### Terminal 2 - Aplicação JavaFX
```bash
# Na pasta JavaFX
cd JavaFX
mvn clean javafx:run
```

## Opção 2: Executar Manualmente (Sem Docker)

### 1. Configurar PostgreSQL
- Criar base de dados: `postgres` ou `testdb`
- Configurar credenciais em `application-dev.properties` ou criar um perfil local

### 2. Carregar Schemas do WeatherWise
Execute os seguintes scripts SQL na base de dados:
```bash
# Conectar ao PostgreSQL
psql -U user -d postgres

# Executar os scripts
\i src/main/resources/weatherwise/schema.sql
\i src/main/resources/weatherwise/data.sql
```

Ou use um cliente SQL (pgAdmin, DBeaver, etc.) para executar:
- `src/main/resources/weatherwise/schema.sql`
- `src/main/resources/weatherwise/data.sql`

### 3. Executar Backend
```bash
# Na raiz do projeto
mvn clean spring-boot:run
```

Ou com perfil específico:
```bash
mvn clean spring-boot:run -Dspring-boot.run.profiles=docker
```

### 4. Executar JavaFX
```bash
# Na pasta JavaFX
cd JavaFX
mvn clean javafx:run
```

## Verificar se o WeatherWise está funcionando

### 1. Testar endpoint de previsão
Abra no navegador ou use curl:
```
http://localhost:8080/api/weatherwise/previsao?latitude=10.0&longitude=10.0
```

Deve retornar uma previsão JSON com temperatura e condição.

### 2. Testar endpoint de teste
```
http://localhost:8080/api/weatherwise/test
```

Deve retornar uma mensagem confirmando que o weatherwise está funcionando.

### 3. Verificar dados na base de dados
Conecte-se ao PostgreSQL e verifique:
```sql
SELECT * FROM Localidade;
SELECT * FROM Previsao LIMIT 5;
```

Deve ver 5 localidades (Lisboa, Porto, Coimbra, Faro, Évora) com coordenadas:
- Lisboa: 10.000000, 10.000000
- Porto: 20.000000, 20.000000
- Coimbra: 30.000000, 30.000000
- Faro: 40.000000, 40.000000
- Évora: 50.000000, 50.000000

## Criar Estações no Thymeleaf

1. Aceda a: `http://localhost:8080/web/estacoes/new`
2. Preencha o formulário com:
   - Nome: qualquer nome
   - Latitude: **10.000000** (com 6 casas decimais)
   - Longitude: **10.000000** (com 6 casas decimais)
   - Capacidade Máxima: qualquer número

**IMPORTANTE**: Use coordenadas que correspondam aos dados do weatherwise:
- 10.000000, 10.000000 (Lisboa)
- 20.000000, 20.000000 (Porto)
- 30.000000, 30.000000 (Coimbra)
- 40.000000, 40.000000 (Faro)
- 50.000000, 50.000000 (Évora)

## Troubleshooting

### Previsão não aparece no JavaFX
1. Verifique se o backend está a correr: `http://localhost:8080/api/weatherwise/test`
2. Verifique os logs do backend para erros
3. Verifique se as coordenadas da estação correspondem às do weatherwise
4. Teste o endpoint diretamente: `http://localhost:8080/api/weatherwise/previsao?latitude=10.0&longitude=10.0`

### Erro "Localidade não encontrada"
- Verifique se os dados do weatherwise foram carregados na base de dados
- Verifique se as coordenadas da estação correspondem (com tolerância de 0.0001)
- Use o endpoint de teste para verificar

### Base de dados não tem dados do weatherwise
- Execute manualmente os scripts SQL se não estiver usando Docker
- Verifique se `spring.sql.init.mode=always` está configurado no `application-docker.properties`
- Verifique os logs do Spring Boot ao iniciar para ver se os scripts foram executados

