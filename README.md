# 🚑 MedVoll


MedVoll é um sistema de gestão de consultas para uma clínica médica fictícia, permitindo o gerenciamento de médicos, pacientes e agendamentos.
## 🎯 Objetivo

Facilitar a administração de uma clínica médica com funcionalidades que suportam desde o cadastro de médicos e pacientes até o agendamento e cancelamento de consultas.
## 🛠️ Funcionalidades
- CRUD de Médicos
- CRUD de Pacientes
- Agendamento de Consultas
- Cancelamento de Consultas


## 🚀 Tecnologias e Práticas utilizadas

- Java 25
- Spring Boot 4.2 e Spring MVC
- Spring Security com JWT
- MySQL, Docker e GitHub Actions
- Jakarta Persistence, Flyway e Lombok
- Validações com Jakarta Bean Validation

## 📦 Instalação e execução

1. Clonar o repositório
    ```bash
    git clone https://github.com/dreackdown/medvoll.git
    cd medvoll
    ```
2. Criar o arquivo `.env` e preencher os valores (requer Docker):
    ```bash
    cp .env.example .env
    ```

3. Subir o banco de dados e executar a aplicação (requer JDK 25):
    ```bash
    docker compose up -d medvoll-mysql
    ./mvnw spring-boot:run
    ```
   A aplicação estará acessível em <http://localhost:8080> e a documentação em <http://localhost:8080/swagger-ui.html>.

## Contato

Para qualquer dúvida ou sugestão, entre em contato:

- Email: <devhugofaria@gmail.com>
- LinkedIn: [Hugo Faria Lima](https://www.linkedin.com/in/hugofarialima)