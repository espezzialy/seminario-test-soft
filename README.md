# Projeto Demo: Test Doubles em Android

Projeto demonstrativo dos conceitos apresentados no artigo **"Use of Test Doubles in Android Testing: An In-Depth Investigation"** (ICSE 2022).

## 📋 Visão Geral

Este projeto implementa um aplicativo Android simples de gerenciamento de usuários, demonstrando na prática os diferentes tipos de Test Doubles:
- **Dummy** - Objetos fictícios
- **Stub** - Esboços com valores fixos
- **Mock** - Objetos simulados com verificação
- **Spy** - Espiões com verificação explícita

Além disso, demonstra problemas comuns identificados no estudo:
- Unnecessary Stubs
- Mismatched Stubs
- Over-verification

## 🏗️ Arquitetura

O projeto segue princípios de Clean Architecture e MVVM:

```
app/
├── data/           # Camada de dados
│   ├── UserRepository.kt
│   ├── UserRepositoryImpl.kt
│   └── ApiService.kt
├── domain/         # Camada de domínio
│   ├── User.kt
│   └── LoadUserUseCase.kt
└── presentation/   # Camada de apresentação
    └── UserViewModel.kt
```

## 🛠️ Tecnologias Utilizadas

- **Linguagem:** Kotlin 1.9.20
- **Framework de Testes:** JUnit 4
- **Mocking Framework:** Mockito-Kotlin 5.1.0
- **Coroutines:** kotlinx-coroutines-test
- **Android Architecture Components:** ViewModel, LiveData

## 📦 Dependências

```kotlin
// Testes unitários
testImplementation("junit:junit:4.13.2")
testImplementation("org.jetbrains.kotlin:kotlin-test:1.9.20")

// Mockito-Kotlin
testImplementation("org.mockito.kotlin:mockito-kotlin:5.1.0")
testImplementation("org.mockito:mockito-core:5.1.0")
testImplementation("org.mockito:mockito-inline:5.1.0")

// Coroutines
testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.7.3")

// Architecture Components
testImplementation("androidx.arch.core:core-testing:2.2.0")
```

## 🚀 Como Executar

### Pré-requisitos
- JDK 17 ou superior
- Android Studio Hedgehog (2023.1.1) ou superior
- Gradle 8.0 ou superior

### Passos

1. **Clone ou abra o projeto:**
   ```bash
   cd projeto-demo
   ```

2. **Sincronize o Gradle:**
   - No Android Studio: File → Sync Project with Gradle Files
   - Ou via linha de comando: `./gradlew build`

3. **Execute os testes:**
   ```bash
   # Linux/Mac
   ./gradlew test
   
   # Windows
   gradlew.bat test
   ```

4. **Visualize relatório de testes:**
   ```bash
   # Linux/Mac
   open app/build/reports/tests/testDebugUnitTest/index.html
   
   # Windows
   start app/build/reports/tests/testDebugUnitTest/index.html
   ```

## 📚 Estrutura dos Testes

### Testes de Exemplos

Cada tipo de Test Double tem sua própria classe de teste:

| Arquivo | Descrição |
|---------|-----------|
| `DummyExampleTest.kt` | Demonstra uso de Dummies |
| `StubExampleTest.kt` | Demonstra uso de Stubs |
| `MockExampleTest.kt` | Demonstra uso de Mocks |
| `SpyExampleTest.kt` | Demonstra uso de Spies |
| `ProblemsExampleTest.kt` | Demonstra test smells e anti-patterns |
| `BestPracticesTest.kt` | Demonstra boas práticas |

### Testes de Componentes

Testes das classes principais do aplicativo:

| Arquivo | Descrição |
|---------|-----------|
| `UserViewModelTest.kt` | Testes do ViewModel |
| `LoadUserUseCaseTest.kt` | Testes do Use Case |
| `UserRepositoryImplTest.kt` | Testes do Repository |

## 📖 Conceitos Demonstrados

### 1. Dummy - Objeto Fictício

Objetos usados apenas para preencher parâmetros mas nunca acessados:

```kotlin
val dummyCallback: Callback = mock()
service.execute(dummyCallback) // nunca é usado
```

**Ver:** `DummyExampleTest.kt`

### 2. Stub - Esboço

Objetos que retornam valores pré-definidos:

```kotlin
val stubRepository: UserRepository = mock()
whenever(stubRepository.getUser(1))
    .thenReturn(User(1, "Maria", "maria@email.com"))
```

**Ver:** `StubExampleTest.kt`

### 3. Mock - Objeto Simulado

Objetos que verificam interações:

```kotlin
val mockAnalytics: Analytics = mock()
viewModel.login("user@email.com", "password")
verify(mockAnalytics).trackEvent("user_login")
```

**Ver:** `MockExampleTest.kt`

### 4. Spy - Espião

Objetos com verificação explícita, podem usar implementação real:

```kotlin
val spyTracker = spy<EventTracker>()
useCase.register("João", "joao@email.com")
assertTrue(spyTracker.getEvents().contains("registration_started"))
```

**Ver:** `SpyExampleTest.kt`

## ⚠️ Problemas Demonstrados

### Unnecessary Stubs

Stubs configurados mas nunca utilizados:

```kotlin
// ❌ PROBLEMA
whenever(repository.getUser(1)).thenReturn(user1)
whenever(repository.getUser(2)).thenReturn(user2) // Nunca usado!
whenever(repository.getUser(3)).thenReturn(user3) // Nunca usado!
```

**Ver:** `ProblemsExampleTest.kt` → `test_unnecessaryStubs_problem()`

### Mismatched Stubs

Stubs com argumentos que não correspondem:

```kotlin
// ❌ PROBLEMA
whenever(repository.getUser(1)).thenReturn(user)
viewModel.loadUser(2) // Argumentos não correspondem!
```

**Ver:** `ProblemsExampleTest.kt` → `test_mismatchedStubs_problem()`

### Over-Verification

Verificações excessivas e desnecessárias:

```kotlin
// ❌ PROBLEMA
verify(repository).getUser(1)
verify(repository, times(1)).getUser(1)
verify(repository, atLeastOnce()).getUser(1)
// ... muitas verificações redundantes
```

**Ver:** `ProblemsExampleTest.kt` → `test_overVerification_problem()`

## ✅ Boas Práticas Demonstradas

1. **Usar ArgumentMatchers apropriados**
   ```kotlin
   whenever(repository.saveUser(any())).thenReturn(true)
   ```

2. **Verificar ordem de execução**
   ```kotlin
   val inOrder = inOrder(view)
   inOrder.verify(view).showLoading()
   inOrder.verify(view).hideLoading()
   ```

3. **Criar Test Doubles reutilizáveis**
   ```kotlin
   object TestDoubles {
       fun createStubRepository(): UserRepository = mock { ... }
   }
   ```

4. **Habilitar Strict Stubbing**
   ```kotlin
   @MockitoSettings(strictness = Strictness.STRICT_STUBS)
   ```

**Ver:** `BestPracticesTest.kt`

## 📊 Estatísticas do Estudo (ICSE 2022)

Este projeto demonstra conceitos do estudo que analisou:
- **1.006 apps** Android (Fase 1)
- **10 apps** em profundidade (Fase 2)
- **2.365 Test Doubles**
- **784 classes** substituídas

### Principais Descobertas

- **Mockito/Mockito-Kotlin:** 33.5% dos apps
- **Distribuição de tipos:**
  - Dummy: 39.9%
  - Stub: 32.9%
  - Mock: 26.0%
  - Spy: 1.2%
- **Problemas:** Unnecessary/mismatched stubs em todos os apps

## 🎓 Material da Apresentação

Este projeto faz parte do material de apresentação do artigo, que inclui:

- `roteiro-apresentacao.md` - Roteiro completo com timing
- `conteudo-slides.md` - Conteúdo para slides
- `exemplos-kotlin.md` - Exemplos comentados
- `projeto-demo/` - Este projeto (executável)

## 📚 Referências

**Artigo Original:**
- Fazzini, M., Choi, C., Copia, J.M., Lee, G., Kakehi, Y., Gorla, A., & Orso, A. (2022). Use of Test Doubles in Android Testing: An In-Depth Investigation. In 44th International Conference on Software Engineering (ICSE '22).

**Frameworks:**
- [Mockito-Kotlin](https://github.com/mockito/mockito-kotlin)
- [Mockito](https://site.mockito.org/)
- [JUnit 4](https://junit.org/junit4/)

## 🤝 Contribuindo

Este é um projeto educacional. Sugestões de melhoria são bem-vindas!

## 📝 Licença

Este projeto é fornecido como material educacional para acompanhar a apresentação do artigo ICSE 2022.

---

**Desenvolvido para demonstração de Test Doubles em Android Testing**  
**Baseado no artigo ICSE 2022 por Fazzini et al.**
