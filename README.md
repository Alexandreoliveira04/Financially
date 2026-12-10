# Financially

App Android nativo de controle financeiro pessoal, feito em **Jetpack Compose**. Mostra os lançamentos (receitas e despesas), o saldo real (considerando só o que já foi pago), permite cadastrar novos lançamentos, marcar como pago, excluir e acompanhar compras parceladas. Os dados ficam salvos no aparelho em um arquivo JSON.

## Funcionalidades

- **Lista** de lançamentos (`LazyColumn`) com filtro Todos / Receitas / Despesas e totais de entradas, saídas e saldo
- Marcar um lançamento como pago com um toque, com os totais atualizados na hora
- **Detalhe** do lançamento: conta, data, situação, observação, parcelamento com barra de progresso, alternar situação e excluir (com confirmação)
- **Novo lançamento**: formulário com validação, categorias e contas em `LazyRow`, parcelamento e observação opcionais
- Opção **Restaurar dados de exemplo** no menu (⋮) da tela inicial
- Feedback para cada estado das operações assíncronas: carregando, erro (com "Tentar novamente"), lista vazia, salvando/excluindo e sucesso

## Pré-requisitos

- Android Studio recente, com suporte a AGP 9.3 (o projeto usa Gradle 9.5, baixado automaticamente pelo wrapper)
- Android SDK Platform 37.1 (instale pelo SDK Manager)
- JDK 17 ou superior (o JBR que vem com o Android Studio já atende)
- Emulador ou aparelho com Android 8.0+ (API 26)
- Internet na primeira sincronização, para o Gradle baixar as dependências

Não é preciso chave de API, senha nem nenhum arquivo de configuração extra (`secrets.properties` **não** é usado).

## Como compilar e executar

**Pelo Android Studio**

1. Clone o repositório:
   ```bash
   git clone https://github.com/Alexandreoliveira04/Financially.git
   ```
2. No Android Studio, abra a pasta do projeto (`File > Open`).
3. Aguarde o Gradle sincronizar (o `local.properties` com o caminho do SDK é criado automaticamente).
4. Selecione um emulador ou aparelho e clique em **Run ▶** (configuração `app`).

**Pela linha de comando**

```bash
./gradlew assembleDebug          # Windows: gradlew.bat assembleDebug
./gradlew installDebug           # instala no emulador/aparelho conectado
```

Na primeira execução o app carrega os lançamentos de exemplo de `app/src/main/assets/lancamentos_exemplo.json` e, a partir daí, passa a usar o arquivo salvo no armazenamento interno do app.

### Como ver o estado de erro

O erro aparece quando o arquivo salvo não pode ser lido. Para simular, com o app instalado em modo debug:

```bash
adb shell "run-as com.financially sh -c 'echo corrompido > files/lancamentos.json'"
```

Feche e abra o app: a tela de erro aparece com "Tentar novamente" e "Restaurar dados de exemplo".

## Arquitetura

Uma única `Activity` (`MainActivity`) que chama `setContent` e entrega a navegação ao **Navigation 3**. Cada tela segue o padrão **UI (Compose) → ViewModel → Repositório**:

```
Composable  --ações-->  ViewModel  --suspend-->  LancamentoRepository  --IO-->  lancamentos.json
     ^                      |                            |
     +---- StateFlow<UiState> <--- combine(...) <--- StateFlow<List<Lancamento>?>
```

- **Navigation 3**: as telas são chaves `@Serializable` (`RotaLista`, `RotaDetalhe(id)`, `RotaNovoLancamento`) numa pilha criada com `rememberNavBackStack`. Navegar = `pilha.add(...)`, voltar = `pilha.removeLastOrNull()`. O `NavDisplay` usa os decorators de estado salvo e de `ViewModelStore`, então cada tela tem seus próprios ViewModels, descartados quando ela sai da pilha.
- **ViewModel**: cada tela tem o seu (`ListaViewModel`, `DetalheViewModel`, `NovoLancamentoViewModel`). O estado é exposto como `StateFlow` de uma `sealed interface` (`Carregando`, `Erro`, `Sucesso`...) e lido na UI com `collectAsStateWithLifecycle()`. Mensagens de uso único (snackbar, voltar após salvar) vão por um `Channel`.
- **Coroutines**: o repositório faz leitura e escrita do arquivo com funções `suspend` em `Dispatchers.IO`, protegidas por um `Mutex`. Os ViewModels chamam essas funções em `viewModelScope.launch`. Há uma pequena latência artificial (`delay`) para que os estados de carregamento sejam visíveis.
- **kotlinx.serialization**: `Lancamento` e `ArquivoLancamentos` são `@Serializable`; datas usam um `KSerializer` próprio (`LocalDateSerializer`, formato ISO). O mesmo plugin serializa as chaves de navegação.
- **Valores opcionais**: `observacao: String?`, `parcelaAtual: Int?` e `totalParcelas: Int?` no modelo; conversão segura de texto com `toIntOrNull()`/`converterValor()`; ids de categoria/conta desconhecidos resolvidos com `?:` para um valor padrão; erros de formulário como `Int?`.
- **Dados sensíveis**: o app não usa chaves nem senhas. Os logs registram apenas o tipo da exceção (ex.: `SerializationException`), nunca a mensagem, porque ela pode conter trechos do JSON com dados financeiros do usuário.

## Estrutura do projeto

```
app/src/main/java/com/financially/
├── MainActivity.kt                 # Única Activity: setContent + tema + navegação
├── FinanciallyApp.kt               # Application: cria o repositório (DI manual)
├── navegacao/
│   ├── Rotas.kt                    # Chaves de navegação (@Serializable NavKey)
│   └── FinanciallyNavegacao.kt     # NavDisplay, back stack e entryProvider
├── data/
│   ├── Lancamento.kt               # Modelos @Serializable
│   ├── LocalDateSerializer.kt      # KSerializer para LocalDate
│   ├── Catalogo.kt                 # Categorias e contas disponíveis
│   └── LancamentoRepository.kt     # Leitura/escrita do JSON com coroutines
├── ui/
│   ├── theme/Tema.kt               # Cores, fontes e MaterialTheme
│   ├── componentes/Componentes.kt  # Cabeçalho, estados de carregando/erro, ícone de categoria...
│   ├── lista/                      # Tela 1: ListaScreen + ListaViewModel
│   ├── detalhe/                    # Tela 2: DetalheScreen + DetalheViewModel
│   └── novo/                       # Tela 3: NovoLancamentoScreen + NovoLancamentoViewModel
└── util/
    ├── Formatadores.kt             # Moeda (pt-BR), data e conversão de valor digitado
    └── Erros.kt                    # Exceção -> mensagem amigável

app/src/main/assets/lancamentos_exemplo.json   # Dados iniciais
app/src/main/res/                              # Strings, ícones, fontes (sem layouts XML)
```

## Tecnologias

- Kotlin 2.2 (Kotlin integrado do AGP 9) e Jetpack Compose (Material 3)
- Navigation 3 (`navigation3-runtime`, `navigation3-ui`) e `lifecycle-viewmodel-navigation3`
- Lifecycle ViewModel + `collectAsStateWithLifecycle`
- Kotlin Coroutines e Flow
- kotlinx.serialization (JSON)

## Referências

- Ícones de categoria por [Icons8](https://icons8.com.br/)
- Fontes Outfit e JetBrains Mono, do [Google Fonts](https://fonts.google.com/)
