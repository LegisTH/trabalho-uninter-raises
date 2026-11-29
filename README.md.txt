# Rede de Restaurantes

## 1. Descrição do Projeto

O projeto Rede de Restaurantes consiste no desenvolvimento de uma API REST para gerenciamento de uma rede de restaurantes.

A aplicação permite gerenciar unidades, produtos, categorias, cardápios, pedidos, estoque, usuários, permissões, pagamentos, promoções e programa de fidelidade.

A API foi desenvolvida em Java utilizando o framework Spring Boot, com persistência de dados em PostgreSQL e autenticação baseada em tokens JWT.

## 2. Tecnologias Utilizadas

- Java 21
- Spring Boot 4.2.0
- Maven
- PostgreSQL
- Spring Data JPA
- Spring Security
- Springdoc OpenAPI / Swagger
- JWT (JSON Web Token)
- Lombok
- Jackson

## 3. Dependências

As principais dependências utilizadas no projeto são:

| Dependência          | Finalidade                                   |

| Spring Boot Data JPA | Persistência e acesso aos dados do banco. |
| Spring Boot Security | Autenticação e autorização dos usuários. |
| Spring Boot Validation | Validação dos dados recebidos pela API. |
| Spring Boot WebMVC   | Desenvolvimento dos endpoints REST. |
| Springdoc OpenAPI UI | Documentação e testes dos endpoints pelo Swagger. |
| Spring Boot Jackson2 | Serialização e desserialização de dados JSON. |
| JJWT                 | Geração e validação de tokens JWT. |
| PostgreSQL Driver    | Conexão com o banco PostgreSQL. |
| Lombok               | Redução de código repetitivo nas classes Java. |

O projeto também utiliza dependências de teste do Spring Boot para os módulos JPA, Security, Validation e WebMVC.

## 4. Pré-requisitos

Para executar o projeto, é necessário ter instalado:

- JDK 21 ou superior.
- PostgreSQL.
- Visual Studio Code ou outra IDE compatível com Java.

O projeto possui Maven Wrapper, portanto não é necessário instalar o Maven separadamente.

## 5. Configuração do Banco de Dados

Antes de executar a aplicação, é necessário criar o banco de dados PostgreSQL.

Acesse o PostgreSQL e execute:

sql
CREATE DATABASE rede_restaurantes;


A configuração padrão de conexão utilizada pela aplicação é:

- Host: localhost
- Porta: 5432
- Banco de dados: rede_restaurantes
- Usuário: postgres

A senha deve ser configurada por meio da variável de ambiente `DB_PASSWORD`.

O Hibernate está configurado com `ddl-auto=update`, permitindo atualizar a estrutura das tabelas de acordo com as entidades da aplicação.

## 6. Configuração das Variáveis de Ambiente

A aplicação utiliza variáveis de ambiente para proteger informações sensíveis.

As seguintes variáveis devem ser configuradas:

| Variável | Descrição |

| DB_PASSWORD  | Senha do usuário PostgreSQL. |
| JWT_SECRET   |  Chave secreta utilizada na geração e validação dos tokens JWT. |

A chave JWT deve ser uma sequência segura com pelo menos 32 bytes.

No Windows PowerShell, configure as variáveis antes de iniciar a aplicação:


$env:DB_PASSWORD="SUA_SENHA_DO_POSTGRES"
$env:JWT_SECRET="SUA_CHAVE_SECRETA_JWT"


### 6.1. Configuração da chave JWT

A aplicação utiliza uma chave secreta para gerar e validar os tokens JWT. Essa chave deve ser configurada antes de iniciar a API.

No Windows PowerShell, execute os comandos abaixo para gerar automaticamente uma chave aleatória em Base64:

$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$bytes = New-Object byte[] 32
$rng.GetBytes($bytes)
$env:JWT_SECRET = [Convert]::ToBase64String($bytes)
$rng.Dispose()

O comando gera uma chave aleatória de 32 bytes e a configura na variável de ambiente `JWT_SECRET`.

### 6.2. Configuração da conexão com PostgreSQL

Configure também a senha do usuário PostgreSQL:


$env:DB_PASSWORD="SUA_SENHA_DO_POSTGRES"


Substitua o valor ilustrativo pela senha configurada no PostgreSQL.

**Importante:** as variáveis configuradas dessa maneira permanecem disponíveis somente durante a sessão atual do PowerShell. Caso abra outro terminal ou reinicie o computador, será necessário configurá-las novamente.

Não compartilhe nem publique os valores dessas variáveis.

## 7. Como Executar a API

Após instalar os pré-requisitos, configurar o banco de dados e definir as variáveis de ambiente, abra o terminal na pasta raiz do projeto.

Execute:

.\mvnw.cmd spring-boot:run

O Maven Wrapper fará o gerenciamento das dependências e iniciará a aplicação.

Quando a inicialização for concluída, a API estará disponível em:


http://localhost:8081


Para interromper a execução, utilize `Ctrl + C` no terminal.

## 8. Documentação da API – Swagger

O projeto utiliza Springdoc OpenAPI para disponibilizar a documentação interativa dos endpoints.

Com a aplicação em execução, acesse:

[http://localhost:8081/swagger-ui/index.html](http://localhost:8081/swagger-ui/index.html)

Pela interface Swagger é possível consultar os endpoints, visualizar os parâmetros, enviar requisições e verificar as respostas da API.

Os endpoints protegidos exigem autenticação por token JWT. Após realizar o login, o token pode ser informado pelo botão **Authorize** disponível no Swagger.

## 9. Autenticação e Segurança

A API utiliza Spring Security para controle de autenticação e autorização.

A autenticação é realizada por meio de tokens JWT, gerados após o envio de credenciais válidas pelo endpoint de login.

O acesso aos recursos é controlado conforme as permissões e os papéis associados aos usuários.

## 10. Estrutura Geral do Projeto

O projeto segue a organização em pacotes, separando as responsabilidades da aplicação:

- `config`: configurações gerais, segurança e documentação.
- `controller`: endpoints REST da API.
- `dto`: objetos utilizados na transferência de dados.
- `entity`: entidades persistidas no banco de dados.
- `repository`: interfaces de acesso e persistência dos dados.
- `service`: regras de negócio e processamento das operações.

## 11. Execução dos Testes

Para executar os testes automatizados configurados no projeto, utilize:


.\mvnw.cmd test

O Maven Wrapper executará os testes disponíveis no projeto e apresentará os resultados no terminal.