# Sistema de Delivery de Comida

## Visão Geral

Sistema de delivery de comida desenvolvido com **Spring Boot 3** e **Java 17**, estruturado em **4 microserviços** e demonstrando a aplicação prática de **9 padrões de projeto**.

## Microserviços

| Serviço | Porta | Descrição |
|---------|-------|-----------|
| `order-service` | 8080 | Gerenciamento de pedidos e chamada ao pricing-service quando há cupom |
| `payment-service` | 8081 | Processamento de pagamentos |
| `pricing-service` | 8083 | Cálculo do valor final com regras de cupom |
| `notification-service` | 8082 | Envio de notificações (EMAIL, SMS, PUSH) |

## Padrões de Projeto Implementados

### order-service

| Padrão | Onde | Descrição |
|--------|------|-----------|
| **Factory (sem switch)** | `factory/` | `OrderFactoryRegistry` usa um `Map<OrderType, OrderFactory>` populado via injeção de dependência do Spring. Para adicionar um novo tipo, basta criar uma nova classe `@Component` que implemente `OrderFactory`. |
| **Decorator (dinâmico)** | `decorator/` | `DecoratorRegistry` aplica extras (embalagem presente, porção extra, molho especial) dinamicamente sobre os itens do pedido usando um mapa de funções. |
| **Observer** | `observer/` | Utiliza `ApplicationEventPublisher` do Spring. Listeners (`NotificacaoListener`, `AuditoriaListener`) reagem a eventos de pedido criado, atualizado e cancelado. O `NotificacaoListener` despacha a notificação ao `notification-service` (via Adapter). |
| **Chain of Responsibility** | `chain/` | Cadeia de validação: `ItensValidator → EnderecoValidator`. Cada elo valida uma regra e passa ao próximo. |
| **Adapter** | `adapter/` | `PaymentAdapter` adapta a chamada REST ao `payment-service` (contrato `PaymentGateway`). `PricingAdapter` adapta a chamada REST ao `pricing-service` (contrato `PricingGateway`). `NotificationAdapter` adapta a chamada REST ao `notification-service` (contrato `NotificationGateway`). |
| **Facade** | `facade/` | `OrderFacade` orquestra o fluxo de criação (`criarPedido`) e pagamento (`pagarPedido`), escondendo a complexidade do controller. Agora, quando o pedido possui cupom, a facade consulta o pricing-service antes de enviar o valor ao pagamento. |

### payment-service

| Padrão | Onde | Descrição |
|--------|------|-----------|
| **Strategy (sem switch)** | `strategy/` | `PaymentStrategyRegistry` seleciona dinamicamente a estratégia de pagamento (PIX, Cartão de Crédito, Cartão de Débito, Dinheiro) via mapa — sem switch/case. |
| **Observer** | `observer/` | Publica eventos de pagamento aprovado/recusado. Listeners de auditoria e notificação reagem a cada resultado; o `NotificacaoListener` despacha a notificação ao `notification-service` (via Adapter). |
| **Adapter** | `adapter/` | `NotificationAdapter` adapta a chamada REST ao `notification-service` para o contrato `NotificationGateway` interno. |

### notification-service

| Padrão | Onde | Descrição |
|--------|------|-----------|
| **Template Method** 🆕 | `channel/` | `AbstractNotificationChannel` define o esqueleto `final enviar()` (validar → formatar → entregar → registrar). Cada canal (`EmailChannel`, `SmsChannel`, `PushChannel`) preenche apenas os passos que variam, sem poder alterar a estrutura do algoritmo. |
| **Builder** 🆕 | `model/` | `Notification` é construída de forma fluente via `Notification.builder()...build()`, evitando construtores telescópicos para o objeto com muitos atributos. |
| **Strategy + Registry (sem switch)** | `channel/` | `ChannelRegistry` indexa os canais por `Map<NotificationChannel, NotificationSender>` populado por injeção de `List` — para adicionar um canal basta criar um `@Component`. Espelha o `PaymentStrategyRegistry`. |
| **Observer** | `observer/` | Spring Events: publica `NOTIFICACAO_ENVIADA` / `NOTIFICACAO_FALHOU`. `AuditoriaListener` audita e `MetricasListener` acumula contadores — dois observers independentes. |
| **Facade** | `facade/` | `NotificationFacade` orquestra Builder → Strategy/Registry → Template Method → Observer, escondendo a complexidade do controller. |

## Arquitetura e Fluxo

```
PASSO 1 — Criar Pedido
────────────────────────────────────────────────────────────────────
Cliente  →  POST /api/pedidos
               ↓
         OrderController
               ↓
         OrderFacade.criarPedido()
               ├── Chain of Responsibility  → valida itens e endereço
               ├── Factory Registry        → cria pedido (DELIVERY ou RETIRADA)
               ├── Decorator Registry      → aplica extras nos itens
               ├── Se houver cupom         → PricingAdapter → pricing-service
               │                             → valor final é recalculado antes do pagamento
               └── Observer               → publica evento PEDIDO_CRIADO
                        └── NotificacaoListener → Adapter → notification-service [EMAIL]
               ↓
         Retorna pedido com status PENDENTE

PASSO 2 — Pagar Pedido
────────────────────────────────────────────────────────────────────
Cliente  →  POST /api/pedidos/{id}/pagar
               ↓
         OrderFacade.pagarPedido()
               ├── Adapter  →  chama payment-service via REST com o valor já ajustado
               │                    ↓
               │              PaymentController → PaymentService
               │                    ├── Strategy Registry → seleciona estratégia
               │                    │   (PIX / Cartão Crédito / Débito / Dinheiro)
               │                    └── Observer → publica evento PAGAMENTO_APROVADO
               │                             └── NotificacaoListener → Adapter → notification-service [EMAIL]
               │                    ↓
               │              Retorna resultado do pagamento
               └── Observer  →  publica evento PEDIDO_ATUALIZADO
                        └── NotificacaoListener → Adapter → notification-service [SMS]
               ↓
         Retorna pedido com status PAGO

pricing-service — Cálculo de valor com cupom
────────────────────────────────────────────────────────────────────
POST /api/pricing/calcular
               ↓
         PricingService.calcular()
               ├── verifica cupom
               ├── aplica regra de desconto ou isenção
               └── retorna valor final

notification-service — Envio (toda notificação recebida via REST)
────────────────────────────────────────────────────────────────────
POST /api/notificacoes
               ↓
         NotificationFacade.enviar()
               ├── Builder            → constrói a Notification
               ├── Strategy/Registry  → seleciona o canal (EMAIL / SMS / PUSH)
               ├── Template Method    → validar → formatar → entregar → registrar
               └── Observer           → publica NOTIFICACAO_ENVIADA / NOTIFICACAO_FALHOU
               ↓
         Retorna notificação com status ENVIADA (ou FALHOU)
```

## Pré-requisitos

- Java 17+
- Maven 3.8+
- Docker e Docker Compose

## Como Executar

### Opção 1: Docker (recomendado)

```bash
docker-compose up --build
```

Sobe os quatro serviços automaticamente.

### Opção 2: Maven (desenvolvimento)

```bash
# Terminal 1 — notification-service (folha da cadeia, sobe primeiro)
cd notification-service
mvn spring-boot:run

# Terminal 2 — payment-service
cd payment-service
mvn spring-boot:run

# Terminal 3 — pricing-service
cd pricing-service
mvn spring-boot:run

# Terminal 4 — order-service
cd order-service
mvn spring-boot:run
```

## Documentação da API (Swagger)

| Serviço | URL |
|---------|-----|
| order-service | http://localhost:8080/swagger-ui.html |
| payment-service | http://localhost:8081/swagger-ui.html |
| pricing-service | http://localhost:8083/swagger-ui.html |
| notification-service | http://localhost:8082/swagger-ui.html |

## Endpoints

### order-service — `/api/pedidos`

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| `POST` | `/api/pedidos` | Criar pedido (status: PENDENTE). O campo `cupom` é opcional e, quando informado, dispara a chamada ao pricing-service antes do pagamento. |
| `POST` | `/api/pedidos/{id}/pagar` | Pagar pedido (chama payment-service com o valor já ajustado, quando aplicável). |
| `GET` | `/api/pedidos` | Listar pedidos |
| `GET` | `/api/pedidos/{id}` | Buscar pedido por ID |
| `PATCH` | `/api/pedidos/{id}/status` | Atualizar status |
| `DELETE` | `/api/pedidos/{id}` | Cancelar pedido |
| `GET` | `/api/pedidos/extras` | Listar extras disponíveis (Decorators) |

### payment-service — `/api/pagamentos`

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| `POST` | `/api/pagamentos` | Processar pagamento (Strategy) |
| `GET` | `/api/pagamentos` | Listar pagamentos |
| `GET` | `/api/pagamentos/{transacaoId}` | Buscar por transação |
| `GET` | `/api/pagamentos/formas` | Listar formas disponíveis (Strategies) |

### pricing-service — `/api/pricing`

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| `POST` | `/api/pricing/calcular` | Calcular valor final com base no cupom |

### notification-service — `/api/notificacoes`

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| `POST` | `/api/notificacoes` | Enviar notificação (Builder + Strategy + Template Method) |
| `GET` | `/api/notificacoes` | Listar notificações processadas |
| `GET` | `/api/notificacoes/{id}` | Buscar notificação por ID |
| `GET` | `/api/notificacoes/canais` | Listar canais disponíveis (Strategies) |

> Normalmente o `notification-service` é chamado **automaticamente** pelos outros serviços (via Observer + Adapter) ao criar/atualizar/cancelar pedidos e ao processar pagamentos.

## Canais de Notificação (Strategy + Template Method)

| Canal | Formatação aplicada |
|-------|---------------------|
| `EMAIL` | Assunto + saudação + corpo + assinatura |
| `SMS` | Texto truncado para 160 caracteres |
| `PUSH` | Título + corpo curto (`título | mensagem`) |

## Status do Pedido

```
PENDENTE → PAGO → EM_PREPARO → SAIU_PARA_ENTREGA → ENTREGUE
                                                  ↘ CANCELADO
```

## Extras Disponíveis (Decorators)

| Extra | Efeito no Preço |
|-------|----------------|
| `EMBALAGEM_PRESENTE` | +R$ 5,00 |
| `PORCAO_EXTRA` | +50% do preço |
| `MOLHO_ESPECIAL` | +R$ 3,50 |

## Formas de Pagamento (Strategies)

| Forma | Taxa | Observação |
|-------|------|------------|
| `PIX` | Sem taxa | Aprovação instantânea |
| `CARTAO_CREDITO` | +2,99% | Cobrado sobre o total |
| `CARTAO_DEBITO` | +1,5% | Débito imediato |
| `DINHEIRO` | Sem taxa | Cobrado na entrega |

## Executar Testes

```bash
# order-service
cd order-service
mvn test

# payment-service
cd payment-service
mvn test

# pricing-service
cd pricing-service
mvn test

# notification-service
cd notification-service
mvn test
```

Os testes usam **JUnit 5** (unitários), **Mockito** (mocks de dependências) e **MockMvc** (testes de controller via `@WebMvcTest`, simulando requisições HTTP sem subir o servidor). Em ambientes com Java mais recente que o suportado oficialmente pelo Mockito da versão do Spring Boot, o `maven-surefire-plugin` já está configurado com `-Dnet.bytebuddy.experimental=true` para evitar erro de instrumentação de bytecode — não é necessário nenhum passo manual.

## Estrutura do Projeto

```
order-service/  (raiz)
├── order-service/
│   ├── src/main/java/com/delivery/orderservice/
│   │   ├── controller/     ← REST API
│   │   ├── model/          ← Entidades
│   │   ├── dto/            ← Objetos de transferência
│   │   ├── factory/        ← Padrão Factory (sem switch)
│   │   ├── decorator/      ← Padrão Decorator (dinâmico)
│   │   ├── observer/       ← Padrão Observer (Spring Events)
│   │   ├── chain/          ← Padrão Chain of Responsibility
│   │   ├── adapter/        ← Padrão Adapter (chama payment-service e notification-service)
│   │   ├── facade/         ← Padrão Facade
│   │   ├── exception/      ← Tratamento global de exceções
│   │   ├── service/        ← Lógica de negócio
│   │   └── config/         ← Configurações Spring
│   ├── src/test/java/      ← Testes unitários (JUnit 5) — 46 testes
│   ├── Dockerfile
│   └── pom.xml
├── payment-service/
│   ├── src/main/java/com/delivery/paymentservice/
│   │   ├── controller/     ← REST API
│   │   ├── dto/            ← Objetos de transferência
│   │   ├── strategy/       ← Padrão Strategy (sem switch)
│   │   ├── observer/       ← Padrão Observer (Spring Events)
│   │   ├── adapter/        ← Padrão Adapter (chama notification-service)
│   │   ├── exception/      ← Tratamento global de exceções
│   │   ├── service/        ← Lógica de negócio
│   │   └── config/         ← Configurações Spring
│   ├── src/test/java/      ← Testes unitários (JUnit 5)
│   ├── Dockerfile
│   └── pom.xml
├── pricing-service/
│   ├── src/main/java/com/delivery/pricingservice/
│   │   ├── controller/     ← REST API
│   │   ├── dto/            ← Objetos de transferência
│   │   ├── service/        ← Cálculo do valor final com cupom
│   │   └── exception/      ← Tratamento global de exceções
│   ├── src/test/java/      ← Testes unitários (JUnit 5)
│   ├── Dockerfile
│   └── pom.xml
├── notification-service/
│   ├── src/main/java/com/delivery/notificationservice/
│   │   ├── controller/     ← REST API
│   │   ├── model/          ← Entidades (Notification com Padrão Builder)
│   │   ├── dto/            ← Objetos de transferência
│   │   ├── channel/        ← Padrões Template Method + Strategy/Registry (canais)
│   │   ├── observer/       ← Padrão Observer (Spring Events)
│   │   ├── facade/         ← Padrão Facade
│   │   ├── exception/      ← Tratamento global de exceções
│   │   └── service/        ← Lógica de negócio
│   ├── src/test/java/      ← Testes unitários (JUnit 5)
│   ├── Dockerfile
│   └── pom.xml
├── postman_collection.json ← Collection com os requests em ordem de execução
├── docker-compose.yml
├── .gitignore
└── README.md
```

## Grupo

- Allan Chang
- Renzo Panza
- Ricardo Grosman
- Davi Grossi
