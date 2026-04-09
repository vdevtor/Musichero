# MusicHero

Aplicativo Android nativo para estudo de teoria musical com quizzes interativos, filtros personalizados e base local de conte�do.

## Objetivo do MVP

Entregar uma base profissional, limpa e escal�vel para estudo recorrente de teoria musical, priorizando:

- arquitetura previs�vel
- baixo acoplamento
- poucas bibliotecas externas
- boa testabilidade
- crescimento incremental sem reescrever o projeto

## Stack final

- Linguagem: Kotlin
- UI: Jetpack Compose
- Arquitetura: MVVM com separa��o clara entre `domain`, `data` e `feature`
- DI: Koin
- Persist�ncia de prefer�ncias: DataStore Preferences
- Conte�do dos quizzes: arquivos JSON locais em `assets/quizzes`
- Navega��o: Navigation Compose
- Serializa��o: Kotlinx Serialization

## Decis�es t�cnicas principais

### 1. Estrutura h�brida: camadas + feature

Em vez de jogar tudo em pacotes gen�ricos como `viewmodel`, `repository` e `components`, a base foi organizada assim:

```text
app/src/main/java/com/vdevitor/musichero
??? app
??? core
?   ??? common
?   ??? designsystem
?   ??? extensions
?   ??? navigation
?   ??? ui/components
??? data
?   ??? local
?   ??? mapper
?   ??? model
?   ??? repository
??? di
??? domain
?   ??? model
?   ??? repository
?   ??? usecase
??? feature
    ??? home
    ??? quiz
```

Motivo:

- `core` concentra infraestrutura reutiliz�vel e design system
- `domain` cont�m regra de neg�cio pura
- `data` resolve origem e persist�ncia dos dados
- `feature` isola UI, estado e comportamento por tela

Essa organiza��o � mais sustent�vel do que um pacote global de `viewmodels` ou `components`, porque o projeto cresce por contexto de uso, n�o por tipo de arquivo solto.

### 2. Um m�dulo Gradle por enquanto

O projeto est� em um �nico m�dulo `:app`.

Motivo:

- para o MVP, multi-module precoce tende a aumentar complexidade
- ainda n�o h� volume suficiente para justificar custo de build, APIs internas e manuten��o de v�rios m�dulos
- a separa��o l�gica j� foi preparada para permitir modulariza��o futura sem reescrever tudo

Quando modularizar:

- quando `feature/home` e `feature/quiz` crescerem
- quando houver banco local mais complexo
- quando quiser acelerar builds grandes ou isolar times

Pr�xima evolu��o natural:

- `:core:designsystem`
- `:core:model`
- `:core:data`
- `:feature:home`
- `:feature:quiz`

### 3. DataStore sim, Room n�o por enquanto

DataStore foi escolhido para persistir filtros e prefer�ncias por ser:

- simples
- seguro para escrita ass�ncrona
- suficiente para estado leve
- mais apropriado do que SharedPreferences em projeto moderno

Room n�o foi adotado no MVP.

Motivo:

- o banco de quest�es � est�tico e local
- n�o existe CRUD do usu�rio
- n�o h� consultas relacionais complexas
- n�o existe progresso avan�ado com hist�rico rico

Room passa a fazer sentido quando voc� precisar de:

- hist�rico detalhado por quest�o
- revis�o espa�ada
- estat�sticas por tema e dificuldade
- favoritos
- sess�es salvas
- busca avan�ada
- conte�do atualizado incrementalmente

### 4. JSON em `assets/quizzes` em vez de um arquivo �nico gigante

A base local foi modelada com um arquivo por t�pico:

```text
app/src/main/assets/quizzes/
??? accidentals.json
??? chord_formation.json
??? general_theory.json
??? harmonic_field.json
??? intervals.json
??? major_minor_chords.json
??? natural_notes.json
??? ninth_chords.json
??? scales.json
??? seventh_chords.json
??? tonalities.json
```

Motivo:

- facilita revis�o de conte�do
- reduz conflitos em Git
- permite crescer por tema
- evita arquivo monol�tico dif�cil de manter

## Fluxo de dados

O fluxo principal do app � unidirecional:

1. `AssetQuizDataSource` l� os JSONs locais
2. `OfflineQuizRepository` carrega e faz cache do cat�logo
3. `DataStoreUserPreferencesRepository` persiste filtros selecionados
4. `HomeViewModel` combina cat�logo + prefer�ncias
5. `QuizViewModel` cria uma sess�o com base nos filtros persistidos
6. Compose renderiza a UI a partir de `HomeUiState` e `QuizUiState`

Esse desenho favorece:

- previsibilidade
- facilidade de teste
- sobreviv�ncia a recomposi��o
- manuten��o mais tranquila

## Passo a passo da funda��o do projeto

### Etapa 1. Criar o projeto base

Criar um projeto Compose vazio com:

- `minSdk = 26`
- `compileSdk = 36`
- Java/Kotlin target em `17`

Motivo:

- reduz carga de compatibilidade legada
- mant�m stack moderna
- simplifica manuten��o futura

### Etapa 2. Configurar cat�logo de vers�es

Centralizar depend�ncias em `gradle/libs.versions.toml`.

Benef�cios:

- vers�es consistentes
- upgrade mais seguro
- build mais limpo

### Etapa 3. Adicionar somente depend�ncias justificadas

Depend�ncias adotadas:

- Compose BOM e Material 3: UI moderna
- Navigation Compose: navega��o entre telas
- Lifecycle Runtime Compose: coleta de estado com lifecycle awareness
- Lifecycle ViewModel KTX: `viewModelScope`
- DataStore Preferences: persist�ncia leve
- Koin: DI simples, leg�vel e suficiente para o projeto
- Kotlinx Serialization: parsing tipado dos JSONs

Depend�ncias evitadas por ora:

- Room
- Retrofit
- Coil
- frameworks de estado extras
- bibliotecas de navega��o alternativas

### Etapa 4. Criar o dom�nio

O dom�nio concentra:

- `QuizQuestion`
- `QuizTopic`
- `QuizFilters`
- `StudyPreferences`
- interfaces de reposit�rio
- use cases principais

Regra importante:

- o dom�nio n�o conhece Compose
- o dom�nio n�o conhece Android View
- o dom�nio concentra a l�gica de filtro e sess�o

### Etapa 5. Criar a camada `data`

Responsabilidades:

- ler conte�do local em `assets`
- mapear DTO para modelos de dom�nio
- fazer cache simples do cat�logo
- persistir filtros no DataStore

### Etapa 6. Criar `feature/home`

A tela inicial resolve:

- vis�o geral do banco de quest�es
- filtros por tema, dificuldade, tipo, tonalidade, categoria e grupo
- persist�ncia desses filtros
- acesso ao in�cio da sess�o

### Etapa 7. Criar `feature/quiz`

A sess�o atual resolve:

- carregar quest�es j� filtradas
- embaralhar a sess�o
- responder uma pergunta por vez
- exibir feedback e explica��o
- finalizar com resultado simples

### Etapa 8. Criar `core/designsystem`

O projeto saiu do tema padr�o do template e passou a ter:

- paleta pr�pria
- tipografia consistente
- componentes reutiliz�veis

Isso reduz espalhamento de estilos e facilita consist�ncia visual.

### Etapa 9. Preparar o versionamento

Itens j� contemplados:

- `.gitignore` ajustado para Android/Gradle/IDE
- assets e estrutura pensados para revis�o em PR
- conte�dos divididos por arquivo para reduzir conflitos

Fluxo recomendado de Git:

1. `git init -b main`
2. `git add .`
3. `git commit -m "chore: bootstrap MusicHero MVP architecture"`
4. criar branches curtas por feature

Padr�o sugerido:

- `feature/quiz-results`
- `feature/revision-history`
- `refactor/domain-filters`
- `chore/update-question-bank`

## Modelagem atual do quiz

Cada quest�o cont�m:

- `id`
- `topicId`
- `prompt`
- `supportingText`
- `difficulty`
- `contentType`
- `tonality`
- `chordCategory`
- `studyGroups`
- `options`
- `correctOptionId`
- `explanation`

Isso foi pensado para suportar:

- filtros compostos
- feedback imediato
- crescimento de conte�do

## Como adicionar um novo t�pico de quiz

1. Criar um novo JSON em `app/src/main/assets/quizzes`
2. Seguir o mesmo contrato dos arquivos atuais
3. Garantir que `difficulty` e `contentType` usem valores suportados
4. Rodar build/teste

Exemplo de estrutura:

```json
{
  "topic": {
    "id": "triads",
    "title": "Tr�ades",
    "description": "Constru��o e reconhecimento de tr�ades."
  },
  "questions": [
    {
      "id": "triads_001",
      "prompt": "Qual tr�ade � formada por D�, Mi e Sol?",
      "difficulty": "BEGINNER",
      "contentType": "CHORD_CONSTRUCTION",
      "chordCategory": "Tr�ade",
      "studyGroups": ["Harmonia"],
      "options": [
        { "id": "A", "text": "D� maior" },
        { "id": "B", "text": "D� menor" },
        { "id": "C", "text": "Sol maior" },
        { "id": "D", "text": "L� menor" }
      ],
      "correctOptionId": "A",
      "explanation": "D�, Mi e Sol formam a tr�ade maior de D�."
    }
  ]
}
```

## Boas pr�ticas Compose adotadas

- estado exposto via `StateFlow`
- coleta com `collectAsStateWithLifecycle`
- ViewModel como state holder
- UI sem conhecer detalhes da persist�ncia
- componentes reutiliz�veis em `core/ui/components`
- `LazyColumn` para listas
- renderiza��o orientada por estado

## O que ficou de fora de prop�sito

Itens deliberadamente adiados para n�o poluir o MVP:

- autentica��o
- backend
- analytics
- gamifica��o complexa
- progresso detalhado
- sincroniza��o remota
- banco relacional local

## Pr�ximas evolu��es recomendadas

### Curto prazo

- salvar �ltima sess�o e estat�stica simples
- criar tela de resultados por t�pico
- melhorar cobertura de testes de dom�nio e ViewModel
- externalizar mais strings para i18n

### M�dio prazo

- adicionar favoritos e revis�o de erros
- persistir hist�rico simples com Room
- introduzir m�dulo separado para `feature/quiz`
- importar lotes maiores de conte�do musical

### Longo prazo

- revis�o espa�ada
- metas de estudo
- trilhas progressivas por assunto
- �udio para treino de intervalos e acordes

## Crit�rio arquitetural resumido

A prioridade deste projeto n�o � mostrar "arquitetura bonita no papel". � criar uma base que:

- seja agrad�vel de manter
- permita crescer sem retrabalho desnecess�rio
- continue simples no MVP
- esteja pronta para ganhar robustez quando o produto realmente pedir

Esse � o ponto de equil�brio mais profissional para o est�gio atual do MusicHero.
