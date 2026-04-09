
# MusicHero

Aplicativo Android nativo para estudo de teoria musical com quizzes interativos, filtros personalizados e base local de conteúdo.

## Objetivo do MVP

Entregar uma base profissional, limpa e escalável para estudo recorrente de teoria musical, priorizando:

* Arquitetura previsível
* Baixo acoplamento
* Poucas bibliotecas externas
* Boa testabilidade
* Crescimento incremental sem reescrever o projeto

## Stack final

* **Linguagem:** Kotlin
* **UI:** Jetpack Compose
* **Arquitetura:** MVVM com separação clara entre `domain`, `data` e `feature`
* **DI:** Koin
* **Persistência de preferências:** DataStore Preferences
* **Conteúdo dos quizzes:** arquivos JSON locais em `assets/quizzes`
* **Navegação:** Navigation Compose
* **Serialização:** Kotlinx Serialization

---

## Decisões técnicas principais

### 1. Estrutura híbrida: camadas + feature

Em vez de jogar tudo em pacotes genéricos como `viewmodel`, `repository` e `components`, a base foi organizada assim:

```text
app/src/main/java/com/vdevitor/musichero
├── app
├── core
│   ├── common
│   ├── designsystem
│   ├── extensions
│   ├── navigation
│   └── ui/components
├── data
│   ├── local
│   ├── mapper
│   ├── model
│   └── repository
├── di
├── domain
│   ├── model
│   ├── repository
│   └── usecase
└── feature
    ├── home
    └── quiz
```

**Motivo:**
* `core` concentra infraestrutura reutilizável e design system.
* `domain` contém regra de negócio pura.
* `data` resolve origem e persistência dos dados.
* `feature` isola UI, estado e comportamento por tela.

Essa organização é mais sustentável do que um pacote global de ViewModels ou Components, porque o projeto cresce por contexto de uso, não por tipo de arquivo solto.

### 2. Um módulo Gradle por enquanto

O projeto está em um único módulo `:app`.

**Motivo:**
* Para o MVP, multi-module precoce tende a aumentar complexidade.
* Ainda não há volume suficiente para justificar custo de build e manutenção de vários módulos.
* A separação lógica já foi preparada para permitir modularização futura sem reescrever tudo.

### 3. DataStore sim, Room não por enquanto

DataStore foi escolhido para persistir filtros e preferências por ser:
* Simples e seguro para escrita assíncrona.
* Suficiente para estado leve.
* Mais apropriado do que SharedPreferences em projetos modernos.

Room não foi adotado no MVP pois o banco de questões é estático, não há CRUD do usuário nem consultas relacionais complexas no momento.

### 4. JSON em `assets/quizzes` em vez de um arquivo único gigante

A base local foi modelada com um arquivo por tópico:
* `accidentals.json`, `scales.json`, `harmonic_field.json`, etc.

**Motivo:** Facilita a revisão de conteúdo, reduz conflitos em Git e evita arquivos monolíticos.

---

## Fluxo de dados

O fluxo principal do app é unidirecional:

1.  `AssetQuizDataSource` lê os JSONs locais.
2.  `OfflineQuizRepository` carrega e faz cache do catálogo.
3.  `DataStoreUserPreferencesRepository` persiste filtros selecionados.
4.  `HomeViewModel` combina catálogo + preferências.
5.  `QuizViewModel` cria uma sessão com base nos filtros persistidos.
6.  Compose renderiza a UI a partir de `HomeUiState` e `QuizUiState`.

---

## Passo a passo da fundação do projeto

### Etapa 1. Criar o projeto base
Criar um projeto Compose vazio com `minSdk = 26`, `compileSdk = 36` e Java/Kotlin target em `17`.

### Etapa 2. Configurar catálogo de versões
Centralizar dependências em `gradle/libs.versions.toml` para garantir versões consistentes e upgrades seguros.

### Etapa 3. Adicionar somente dependências justificadas
* **Adotadas:** Compose BOM, Navigation, Koin, DataStore, Kotlinx Serialization.
* **Evitadas:** Room, Retrofit, Coil (por enquanto).

### Etapa 4. Criar o domínio
Concentra modelos (`QuizQuestion`), interfaces de repositório e Use Cases. O domínio não conhece Android ou Compose.

### Etapa 5. Criar a camada data
Responsável por ler os assets, mapear DTOs para modelos de domínio e gerenciar a persistência no DataStore.

### Etapa 6. Criar feature/home
Tela inicial para visão geral do banco de questões e gerenciamento de filtros (tema, dificuldade, tonalidade).

### Etapa 7. Criar feature/quiz
Gerencia a sessão atual: carregar questões filtradas, embaralhar, validar respostas e exibir feedback.

### Etapa 8. Criar core/designsystem
Definição de paleta de cores própria, tipografia e componentes reutilizáveis para garantir consistência visual.

---

## Como adicionar um novo tópico de quiz

1.  Criar um novo JSON em `app/src/main/assets/quizzes`.
2.  Seguir o contrato de estrutura (exemplo abaixo).
3.  Garantir que `difficulty` e `contentType` usem valores suportados.

**Exemplo de estrutura:**
```json
{
  "topic": {
    "id": "triads",
    "title": "Tríades",
    "description": "Construção e reconhecimento de tríades."
  },
  "questions": [
    {
      "id": "triads_001",
      "prompt": "Qual tríade é formada por Dó, Mi e Sol?",
      "difficulty": "BEGINNER",
      "contentType": "CHORD_CONSTRUCTION",
      "chordCategory": "Tríade",
      "studyGroups": ["Harmonia"],
      "options": [
        { "id": "A", "text": "Dó maior" },
        { "id": "B", "text": "Dó menor" },
        { "id": "C", "text": "Sol maior" },
        { "id": "D", "text": "Lá menor" }
      ],
      "correctOptionId": "A",
      "explanation": "Dó, Mi e Sol formam a tríade maior de Dó."
    }
  ]
}
```

---

## Próximas evoluções recomendadas

* **Curto prazo:** Salvar estatísticas simples e criar tela de resultados por tópico.
* **Médio prazo:** Adicionar favoritos, revisão de erros e persistência com Room.
* **Longo prazo:** Revisão espaçada (Spaced Repetition) e áudio para treino auditivo.

## Critério arquitetural resumido

A prioridade é criar uma base que seja **agradável de manter**, permita crescer sem retrabalho desnecessário e esteja pronta para ganhar robustez quando o produto exigir.
