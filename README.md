# EcommerceOrder

Projeto de estudo com três microsserviços em Spring Boot que processam um pedido de e-commerce de forma assíncrona, por filas do ActiveMQ.

```mermaid
flowchart LR
    C[Cliente] -->|POST /pedidos/novo| P[Pedidos]
    P -->|new-orders| E[Estoque]
    E -->|orders-confirmed| G[Pagamentos]
    G -->|payment-confirmed| F[(fila)]
```

| Serviço | Porta | O que faz |
|---|---|---|
| **Pedidos** | 8080 | Recebe o pedido por HTTP e publica em `new-orders` |
| **Estoque** | 8081 | Confirma pedidos de até 50 unidades e publica em `orders-confirmed` |
| **Pagamentos** | 8082 | Processa o pagamento e publica em `payment-confirmed` |

As regras de estoque e pagamento são simuladas: o foco do projeto é a comunicação entre os serviços.

## Tecnologias

Java 17, Spring Boot 3.3, ActiveMQ (JMS), Docker Compose, JUnit 5 e Mockito.

## Como rodar

```bash
docker compose up --build
```

Com os serviços no ar, envie um pedido:

```bash
curl -X POST http://localhost:8080/pedidos/novo \
  -H "Content-Type: application/json" \
  -d '{"id": 1, "description": "Teclado", "quantity": 10}'
```

Acompanhe com `docker compose logs -f estoque-service pagamentos-service`:

```
Pedido 1 confirmado.
Pagamento do pedido 1 realizado com sucesso.
```

Com `"quantity": 80`, o Estoque recusa o pedido e ele não chega a Pagamentos.

## Testes

```bash
cd Pedidos   # ou Estoque, ou Pagamentos
./mvnw test
```

Os testes de integração sobem um ActiveMQ embutido, então não é preciso ter o Docker rodando.

## Decisão de projeto: mensagens em JSON

Cada serviço tem a sua própria classe `Order`. As mensagens trafegam em JSON com um tipo lógico (`"_type": "order"`), e não como objeto Java serializado. Assim nenhum serviço depende das classes dos outros. A configuração está em `JmsConfig`, em cada serviço.
