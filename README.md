# Testes de Serviços — ETA 2026

![Java](https://img.shields.io/badge/Java-25-orange) ![Gradle](https://img.shields.io/badge/Gradle-9.3.0-02303A) ![REST%20Assured](https://img.shields.io/badge/REST%20Assured-6.3.0-43853D) ![JUnit](https://img.shields.io/badge/JUnit-6.1.1-25A162)

Projeto de automação de testes de serviços REST desenvolvido para os exercícios de ETA 2026. Utiliza a API [ServeRest](https://serverest.dev/) como aplicação sob teste e uma estrutura reutilizável para adicionar novos cenários de integração.

## Objetivos

- Validar regras de negócio, códigos HTTP e atributos das respostas.
- Centralizar a comunicação HTTP, a autenticação e a configuração dos ambientes.
- Gerar massa de dados dinamicamente e manter os cenários independentes, sem dependência da ordem de execução.
- Automatizar a preparação e a limpeza dos registros criados durante os testes.

## Tecnologias

| Tecnologia | Versão | Finalidade |
| --- | --- | --- |
| Java | 25 | Linguagem e records para os modelos |
| Gradle Wrapper | 9.3.0 | Build, dependências e execução |
| REST Assured | 6.3.0 | Requisições HTTP e asserções |
| JUnit Jupiter | 6.1.1 (BOM JUnit) | Ciclo de vida, testes e tags |
| Jackson | 2.23.0 (BOM) | Serialização JSON |
| Java Faker | 1.0.2 | Geração de massa de dados |
| Hamcrest | Via dependências do REST Assured | Matchers para asserções |

O projeto também declara a dependência `json-schema-validator` do REST Assured, disponível para futuras validações de contrato.

## Estrutura do projeto

```text
.
├── gradle/wrapper/
├── src/test/
│   ├── java/com/automation/
│   │   ├── clients/             # Operações e validações das APIs
│   │   ├── core/
│   │   │   ├── auth/            # AuthStrategy
│   │   │   ├── config/          # ApiConfig
│   │   │   └── http/            # RequestFactory
│   │   ├── data/                # Factories de usuários e produtos
│   │   ├── models/
│   │   │   ├── request/         # DTOs de entrada
│   │   │   └── response/        # DTOs de resposta
│   │   ├── tests/integracao/    # Cenários de integração
│   │   └── utils/              # Endpoints e ApiMessage
│   └── resources/environments/
│       ├── hml.properties
│       └── local.properties
├── build.gradle
├── gradle.properties
├── settings.gradle
├── gradlew
└── gradlew.bat
```

### Arquitetura

```mermaid
flowchart TD
    T[Testes JUnit] --> C[API Clients]
    T --> D[Data Factories]
    C --> R[RequestFactory]
    C --> U[Endpoints e mensagens]
    C --> M[DTOs de request e response]
    D --> M
    R --> A[ApiConfig]
    R --> S[AuthStrategy]
    R --> API[API REST]
    C --> S
```

| Componente | Responsabilidade |
| --- | --- |
| `ApiConfig` | Carrega e valida URL e timeouts do ambiente. |
| `RequestFactory` | Cria especificações HTTP, configura timeouts e oculta o cabeçalho Authorization nos logs configurados. |
| `AuthStrategy` | Estratégias sem autenticação e Bearer, com normalização do token. |
| API Clients | Encapsulam requisições e verificam status, mensagens e atributos conforme o cenário esperado. |
| Data Factories | Geram usuários e produtos para os testes; os nomes de produtos incluem UUID. |
| Models | Representam dados de entrada e saída por meio de records Java. |
| `Endpoints` e `ApiMessage` | Centralizam rotas e mensagens esperadas. |

## Pré-requisitos e instalação

- JDK 25 disponível no ambiente (`JAVA_HOME` configurado, se necessário).
- Git e acesso à internet para baixar dependências e acessar a API remota.
- IntelliJ IDEA é opcional; o projeto também pode ser executado pelo terminal.

Não é necessário instalar o Gradle globalmente.

```bash
git clone https://github.com/dcbarros/testes_servicos_eta_2026.git
cd testes_servicos_eta_2026
java -version
chmod +x gradlew
./gradlew --version
```

No Windows, utilize `gradlew.bat` (ou `.\gradlew.bat` no PowerShell) no lugar de `./gradlew`.

## Configuração dos ambientes

Os arquivos estão em [`src/test/resources/environments`](src/test/resources/environments).

| Ambiente | URL padrão | Conexão | Leitura |
| --- | --- | ---: | ---: |
| `hml` (padrão) | `https://serverest.dev` | 5.000 ms | 15.000 ms |
| `local` | `http://localhost:3000` | 5.000 ms | 10.000 ms |

Para o ambiente local, uma instância do ServeRest deve estar em execução separadamente.

O ambiente é selecionado, em ordem de precedência, pela propriedade JVM `env`, pela variável `API_ENV` ou pelo valor padrão `hml`. A URL pode ser sobrescrita pela propriedade `api.baseUrl` ou pela variável `API_BASE_URL`, nessa ordem, antes do valor do arquivo `.properties`.

```bash
# Ambiente padrão
./gradlew apiTest

# Instância local
./gradlew -Denv=local apiTest

# Sobrescrever a URL
./gradlew -Denv=local -Dapi.baseUrl=http://localhost:3000 apiTest

# Alternativa com variáveis de ambiente (Linux/macOS)
API_ENV=local API_BASE_URL=http://localhost:3000 ./gradlew apiTest
```

## Executando os testes

| Comando | Finalidade |
| --- | --- |
| `./gradlew apiTest` | Executa os testes com a tag `api`. |
| `./gradlew clean apiTest` | Limpa os artefatos de build e executa os testes de API. |
| `./gradlew test` | Executa os testes sem a tag `api`. |

Para executar apenas a classe do exercício atual:

```bash
./gradlew apiTest --tests "com.automation.tests.integracao.ExecicioCasa"
```

Para executar apenas um cenário:

```bash
./gradlew apiTest --tests "com.automation.tests.integracao.ExecicioCasa.shouldNotDeleteUserWithCart"
```

A tarefa `apiTest` não reutiliza resultados do cache e não é considerada atualizada entre execuções, pois os testes interagem com uma API externa.

## Cenários implementados

**Exercício 02** — classe [`ExecicioCasa`](src/test/java/com/automation/tests/integracao/ExecicioCasa.java), com as tags `api`, `exercicio-02` e `api-integration` (esta última nos métodos).

| Cenário | Operação principal | Resultado esperado |
| --- | --- | --- |
| A — Impedir exclusão de usuário com carrinho | `DELETE /usuarios/{id}` | HTTP 400, mensagem de impedimento e ID do carrinho associado. |
| B — Permitir exclusão após concluir compra | `DELETE /carrinhos/concluir-compra` e `DELETE /usuarios/{id}` | HTTP 200 e mensagem de exclusão bem-sucedida nas duas operações. |

Cada cenário cria seu próprio usuário, produto e carrinho. O cenário B não depende do usuário criado pelo cenário A nem de uma ordem de execução específica. Essa é uma decisão de isolamento da suíte.

### Ciclo de vida e limpeza

```mermaid
flowchart TD
    A[BeforeAll: criar e autenticar administrador de suporte] --> B[BeforeEach: criar e autenticar usuário]
    B --> C[Criar produto e carrinho]
    C --> D[Executar cenário]
    D --> E[AfterEach: cancelar carrinho se necessário]
    E --> F[Excluir produto com administrador de suporte]
    F --> G[Excluir usuário se necessário]
    G --> H{Mais testes?}
    H -->|Sim| B
    H -->|Não| I[AfterAll: excluir administrador]
```

Os IDs dos usuários são armazenados antes da autenticação. A limpeza usa verificações de nulidade e `Assertions.assertAll()` para tentar as operações restantes quando uma delas falhar. Isso reduz dados residuais, mas não garante recuperação de registros cujo ID não tenha sido recebido ou armazenado.

> Execute apenas em ambientes autorizados de teste: os cenários realizam operações de criação e exclusão de registros.

## Relatórios

Após executar `apiTest`, o Gradle gera relatórios em:

| Formato | Caminho |
| --- | --- |
| HTML | `build/reports/tests/apiTest/index.html` |
| XML (JUnit) | `build/test-results/apiTest/` |

No Linux, abra o relatório HTML com:

```bash
xdg-open build/reports/tests/apiTest/index.html
```

Os relatórios mostram os cenários aprovados, reprovados e ignorados, além de detalhes de falhas. A pasta `build/` é gerada localmente e não precisa ser versionada.

## Adicionando novos testes

1. Adicione ou reutilize os modelos em `models/request` e `models/response`.
2. Centralize as rotas e mensagens esperadas em `Endpoints` e `ApiMessage`.
3. Implemente as operações e validações necessárias no client correspondente.
4. Prepare os dados por meio das factories e do setup do JUnit.
5. Crie os cenários em `tests/integracao`, com `@Tag("api")`, `@Test` e um `@DisplayName` descritivo.
6. Registre os IDs dos recursos assim que disponíveis e faça a limpeza em ordem compatível com suas dependências.
7. Execute `./gradlew apiTest` e confira os relatórios.

Evite depender da execução de outro teste, compartilhar credenciais reais ou capturar falhas de asserção para continuar como se a validação tivesse passado.

## Referências

- [ServeRest — documentação da API](https://serverest.dev/swagger?lang=pt-BR)
- [REST Assured](https://rest-assured.io/)
- [JUnit](https://junit.org/)
- [Gradle](https://docs.gradle.org/)

## Autor

Davison Cavalcante Barros — [@dcbarros](https://github.com/dcbarros).
