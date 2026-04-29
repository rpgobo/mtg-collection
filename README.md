# ⬡ Arcane Vault — MTG Collection Manager

Software para cadastro e organização de coleção de cartas de Magic: The Gathering.

## Arquitetura

Projeto implementado com **Clean Architecture** em camadas bem definidas:

```
src/main/kotlin/com/mtg/
├── domain/                         ← Núcleo, sem dependências externas
│   ├── model/
│   │   ├── Card.kt                 ← Entidade principal
│   │   └── Rarity.kt              ← Enum de raridade
│   └── repository/
│       └── CardRepository.kt      ← Interface do repositório (porta)
│
├── application/                    ← Casos de uso (regras de negócio)
│   ├── CollectionExceptions.kt    ← Exceções de domínio
│   └── usecase/
│       ├── AddCardUseCase.kt      ← Adicionar carta
│       ├── RemoveCardUseCase.kt   ← Remover carta
│       ├── TagCardUseCase.kt      ← Gerenciar tags
│       └── GetCardsUseCase.kt     ← Buscar/filtrar cartas
│
└── infrastructure/                 ← Detalhes técnicos (adapters)
    ├── repository/
    │   └── InMemoryCardRepository.kt ← Implementação em memória
    └── web/
        ├── dto/Dtos.kt             ← Objetos de transferência de dados
        └── routes/CardRoutes.kt   ← Rotas HTTP (Ktor)
```

## Funcionalidades

- ✅ **Adicionar cartas** com nome, custo de mana, tipo, raridade, quantidade, edição, notas e tags
- ✅ **Remover cartas** da coleção
- ✅ **Taguear cartas** — adicionar, remover e filtrar por tags
- ✅ **Buscar** cartas por nome
- ✅ **Filtrar** por tag
- ✅ **Estatísticas** da coleção (total de cartas, quantidade, tags)
- ✅ Interface visual com tema arcano/MTG

## Pré-requisitos

- **JDK 17+**
- **Gradle 8+** (ou use o wrapper incluído)

## Como executar

```bash
# Rodar em modo desenvolvimento
./gradlew run

# Gerar JAR executável
./gradlew buildFatJar

# Executar o JAR
java -jar build/libs/mtg-collection.jar
```

Acesse: **http://localhost:8080**

## API REST

| Método | Endpoint                        | Descrição              |
|--------|---------------------------------|------------------------|
| GET    | `/api/cards`                    | Listar todas as cartas |
| GET    | `/api/cards?tag=xyz`            | Filtrar por tag        |
| GET    | `/api/cards?name=bolt`          | Buscar por nome        |
| POST   | `/api/cards`                    | Adicionar carta        |
| DELETE | `/api/cards/{id}`               | Remover carta          |
| POST   | `/api/cards/{id}/tags`          | Adicionar tag          |
| PUT    | `/api/cards/{id}/tags`          | Substituir todas tags  |
| DELETE | `/api/cards/{id}/tags/{tag}`    | Remover tag específica |
| GET    | `/api/cards/tags/all`           | Listar todas as tags   |

### Exemplo de payload para adicionar carta

```json
{
  "name": "Lightning Bolt",
  "manaCost": "{R}",
  "type": "Instant",
  "rarity": "COMMON",
  "quantity": 4,
  "edition": "Alpha",
  "tags": ["deck-red", "staple", "burn"]
}
```

## Princípios aplicados

- **Clean Architecture**: separação clara entre Domain, Application e Infrastructure
- **Clean Code**: métodos pequenos, nomes expressivos, responsabilidade única
- **Imutabilidade**: entidade `Card` usa `data class` com `copy()`
- **Thread-safety**: `ConcurrentHashMap` para operações concorrentes
- **Tratamento de erros**: exceções de domínio com respostas HTTP semânticas
- **Validação**: na entidade e nos casos de uso
