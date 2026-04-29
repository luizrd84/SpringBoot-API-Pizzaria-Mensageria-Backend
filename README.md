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
-
- Gerenciamento de estado no frontend
- Boas práticas de arquitetura para aplicações distribuídas

O objetivo do projeto é demonstrar, de forma prática, como sistemas modernos utilizam filas e eventos para garantir escalabilidade, desacoplamento e resiliência.

## Tecnologias utilizadas

- **Angular + TypeScript** – Frontend da aplicação
- **Java + Spring Boot** – Backend da aplicação
- **MongoDB** – Banco de dados NoSQL
- **Apache Kafka** – Streaming de eventos
- **RabbitMQ** – Mensageria baseada em filas

## Requisitos

Antes de iniciar o projeto, é necessário ter instalado:

- Java (JDK 17 ou superior)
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

No backend, crie um arquivo .env baseado no arquivo de exemplo .envExemplo disponível no projeto e adicione a seguinte variável, alterando os campos user, password e cluster conforme a sua conta no MongoDB Atlas:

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

4. Rodar a aplicação

```bash
./mvnw spring-boot:run
```

5. O backend ficará disponível em:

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

O projeto está em evolução, com grande parte das funcionalidades já implementadas. Abaixo o resumo das funcionalidades desenvolvidas e a serem desenvolvidas.

### Funcionalidades disponíveis no sistema

#### Página Inicial (Pedidos)

- Visualização de pizzas e bebidas disponíveis
- Carrinho de compras integrado
- Montagem completa do pedido:
- Seleção de pizzas e sabores
- Inclusão de bebidas
- Escolha do tipo de pedido:
  - Entrega ou retirada
  - Cálculo de frete (quando aplicável)
  - Seleção da forma de pagamento
  - Finalização do pedido

#### Acompanhamento de Pedidos (Cliente)

- Consulta de status dos pedidos realizados
- Persistência dos pedidos no navegador (LocalStorage/Cookies)
- Atualização automática do status dos pedidos

#### Notificações em Tempo Real

- Recebimento de notificações via WebSocket
- Atualizações em tempo real sobre o status do pedido:
  - Pedido aceito
  - Em ppeparo
  - Saiu para entrega
  - Finalizado
  - Integração com pedidos armazenados no navegador

#### Dashboard da Pizzaria

- Visualização de pedidos em tempo real
- Gerenciamento completo do fluxo de pedidos:
  - Aceitar pedido
  - Cancelar pedido
  - Marcar como em preparo
  - Marcar como pronto
  - Enviar para entrega
  - Finalizar pedido
- Resumo dos pedidos do dia
- Melhor visualização operacional do fluxo de trabalho

#### Controle de Estoque

- Cadastro de produtos (pizzas, bebidas, etc.)
- Cadastro de sabores
- Definição e atualização de quantidades em estoque
- Gerenciamento de preços dos produtos

#### Integrações e Arquitetura

- Comunicação com backend via API
- Integração com WebSocket para tempo real
- Processamento de eventos via mensageria
- Sincronização de dados entre cliente e servidor

### Funcionalidades em desenvolvimento

- Notificações internas para a pizzaria (novos pedidos)
- Alertas de estoque (baixo nível / reposição)
- Melhorias no dashboard (indicadores e métricas)
- Controle de acesso às funcionalidades administrativas

### Funcionalidades futuras / melhorias planejadas

- Implementação de retry e dead-letter queue (DLQ) no Kafka/RabbitMQ
- Implementação de dashboard em tempo real para monitoramento de eventos e filas (Kafka e RabbitMQ), permitindo visualizar o fluxo completo de processamento assíncrono dos pedidos, desde sua criação até a finalização

## Autor

- Desenvolvido por Luiz Ricardo Dias.
