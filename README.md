# Sistema de Pizzaria - Pizzaria Mensageria

## Sobre o projeto

O Sistema de Pizzaria - Pizzaria Mensageria é uma aplicação full stack desenvolvida com o objetivo de simular o fluxo de pedidos de uma pizzaria, desde a criação até o processamento e atualização de status.

O principal foco do projeto foi o estudo e aplicação de ferramentas de mensageria, especialmente **Apache Kafka** e **RabbitMQ**, explorando comunicação assíncrona entre serviços.

A aplicação conta com um frontend desenvolvido em Angular, um backend em Spring Boot e utiliza MongoDB como banco de dados.

Durante o desenvolvimento, foram explorados conceitos importantes como:

- Comunicação assíncrona com mensageria (Kafka e RabbitMQ)
- Processamento de eventos
- Integração entre serviços
- Criação de APIs REST com Spring Boot
- Consumo de APIs com Angular
- Gerenciamento de estado no frontend
- Boas práticas de arquitetura para aplicações distribuídas

O objetivo do projeto é demonstrar, de forma prática, como sistemas modernos utilizam filas e eventos para garantir escalabilidade, desacoplamento e resiliência.

## Tecnologias utilizadas

- **Node.js** – Backend da aplicação
- **Angular** – Frontend da aplicação
- **TypeScript** - Utilizando backend (Node.js) e no frontend (Angular)
- **MySQL** – Banco de dados relacional
- **Cloudinary** – Armazenamento e upload de arquivos
- **JWT** – Autenticação e segurança de endpoints

- **Java + Spring Boot** – Backend da aplicação
- **Angular + TypeScript** – Frontend da aplicação
- **MongoDB** – Banco de dados NoSQL
- **Apache Kafka** – Streaming de eventos
- **RabbitMQ** – Mensageria baseada em filas

## Requisitos

Antes de iniciar o projeto, é necessário ter instalado:

- Java (JDK 17 ou superior)
- Node.js
- Angular CLI

### Kafka e RabbitMQ via Docker

O projeto utiliza Apache Kafka e RabbitMQ, porém não é necessário instalá-los manualmente na máquina.

No backend, já existe um arquivo docker-compose.yml configurado para subir esses serviços automaticamente via containers.

Para utilizar essa abordagem, é necessário ter instalado:

- Docker Desktop

### Subindo Kafka e RabbitMQ com Docker

Acesse a pasta do backend e execute:

```bash
docker-compose up -d
```

Isso irá subir os containers com:

- Apache Kafka
- RabbitMQ

Após isso, os serviços já estarão prontos para uso pela aplicação.

Caso prefira, você também pode instalar o Kafka e o RabbitMQ manualmente na sua máquina, mas o uso do Docker é recomendado por ser mais simples e rápido.

## Configurando o banco de dados (MongoDB)

O projeto utiliza o MongoDB Atlas (nuvem) como banco de dados, portanto não é necessário instalar o MongoDB localmente.

Para executar o projeto, é necessário ter uma conta no MongoDB Atlas e uma cluster configurado.

Após a criação do cluster, basta configurar a connection string no backend.

### Configuração da variável de ambiente

No backend, crie um arquivo .env baseado no arquivo de exemplo .envExemplo disponível no projeto e adicione a seguinte variável:

```
MONGODB_URI=mongodb+srv://<user>:<password>@<cluster>.mongodb.net/Pizzaria_Mensageria?retryWrites=true&w=majority
```

### Observações

O banco de dados será criado automaticamente ao iniciar a aplicação
As collections também são criadas dinamicamente conforme uso
Certifique-se de liberar o acesso do IP no MongoDB Atlas (ou usar 0.0.0.0/0 para desenvolvimento)

## Instalação do projeto - Backend

Siga os passos abaixo para executar o backend localmente.

1. Clonar o repositório

```bash
git clone https://github.com/luizrd84/SpringBoot-API-Pizzaria-Mensageria-Backend.git
```

2. Acessar a pasta do projeto

```bash
cd pizzaria-backend
```

3. Instalar dependências

```bash
./mvnw clean install
```

4. Configurar as variáveis de ambiente

- Criar um arquivo chamado .env, usando como exemplo o arquivo .envExemplo.
- Informar senhas para o banco de dados.

5. Rodar a aplicação

```bash
./mvnw spring-boot:run
```

6. O backend ficará disponível em:

```
http://localhost:8080
```

## Instalação do projeto - Frontend

Siga os passos abaixo para executar o projeto localmente.

1. Clonar o repositório

```bash
git clone https://github.com/luizrd84/Angular-API-Pizzaria-Mensageria-Frontend.git
```

2. Acessar a pasta do projeto

```bash
cd pizzaria-frontend
```

3. Instalar dependências

```bash
npm install
```

4. Rodar a aplicação

```bash
ng serve --open
```

5. O frontend ficará disponível em:

```
http://localhost:4200
```

- Certifique-se de que o **backend esteja rodando** antes de iniciar o frontend.

## Demonstração do projeto

- A aplicação ainda está em desenvolvimento e será disponibilizada assim que sua versão inicial estiver concluída.

## Funcionalidades da aplicação

O projeto está em evolução, com o backend já possuindo diversas funcionalidades implementadas, enquanto o frontend ainda está em desenvolvimento.

### Funcionalidades disponíveis no sistema

- Listagem de pizzas disponíveis
- Listagem de bebidas disponíveis
- Realização de pedidos completos, incluindo:
    - Seleção de pizzas e sabores
    - Escolha de bebidas
    - Opção entre entrega ou retirada
    - Informações do cliente
    - Processamento do pedido e pagamento

### Funcionalidades implementadas no backend

- Cadastro de produtos
- Cadastro de sabores
- Cadastro de usuários
- Autenticação de usuários
- Dashboard de pedidos em andamento
- Atualização de status dos pedidos:
    - Recebido
    - Em preparo
    - Saiu para entrega
    - Finalizado
- Processamento de eventos via mensageria
- Notificações para o sistema da pizzaria
- Notificações para usuários

### Funcionalidades em desenvolvimento (frontend)

- Persistência de dados do pedido no navegador (cookies/local storage) para acompanhamento de status
- Integração em tempo real com o backend

### Funcionalidades futuras / melhorias planejadas

- Integração em tempo real com WebSocket para atualização instantânea de pedidos
- Dashboard em tempo real para a pizzaria
- Melhor visualização do fluxo de pedidos
- Implementação de retry e dead-letter queue (DLQ) no Kafka/RabbitMQ
- Histórico de pedidos por usuário
- Sistema de avaliações de pedidos e produtos
- Melhoria na experiência de checkout
- Notificações em tempo real para clientes (pedido aceito, em preparo, etc.)
- Implementação de dashboard em tempo real para monitoramento de eventos e filas (Kafka e RabbitMQ), permitindo visualizar o fluxo completo de processamento assíncrono dos pedidos, desde sua criação até a finalização

## Autor

- Desenvolvido por Luiz Ricardo Dias.
