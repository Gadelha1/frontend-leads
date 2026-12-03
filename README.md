# Gerenciador de Leads Imobiliários

## Nome do projeto

Gerenciador de Leads Imobiliários (frontend-leads)

## Tema escolhido

Gestão imobiliária: captação e acompanhamento de leads, cadastro/gestão de imóveis e suporte a operação de agências, filiais, equipes e sensores.

## Descrição do problema resolvido

A aplicação centraliza serviços internos de uma imobiliária: recebe leads de portais, permite distribuição/acompanhamento do atendimento, cadastro e gestão de imóveis, e organização por agência/filial/equipe. O frontend multiplataforma consome a API do backend para oferecer a mesma interface em Android, Desktop e Web.

## Lista de entidades implementadas

- PropertySensor
- SensorMetric
- Property
- Lead
- RealStateAgency
- BranchOffice
- Team
- Activity
- Role
- User

## Tecnologias utilizadas

- Kotlin 2.4.10
- Kotlin Multiplatform (Android, Desktop JVM e Web/Wasm)
- Compose Multiplatform 1.11.1
- Compose Material 3 1.11.0-alpha07
- Android Gradle Plugin 9.1.0 (compileSdk 36 / minSdk 24 / targetSdk 37)
- Ktor Client 3.5.1 (OkHttp no Android, CIO no Desktop, JS no Web)
- Koin 4.2.2 (injeção de dependências)
- Kotlinx Serialization 1.11.0
- Kotlinx Coroutines 1.11.0
- AndroidX Lifecycle 2.11.0 (ViewModel + Compose)
- AndroidX Navigation 2.9.2
- Gradle Wrapper 9.7.1

## Instruções para execução

Pré-requisitos:

- JDK 17+
- Gradle Wrapper (`./gradlew`, já no projeto)
- Android SDK para alvo Android
- Navegador para alvo Web
- Backend rodando antes do frontend

Base URL da API (definida por plataforma no código):

- Desktop/Web: `http://localhost:8080` (`shared/src/desktopMain/.../Platform.desktop.kt`, `shared/src/wasmJsMain/.../Platform.wasmJs.kt`)
- Android emulador: `http://10.0.2.2:8080` (`shared/src/androidMain/.../Platform.android.kt`)

Comandos:

```bash
# Desktop
./gradlew :desktopApp:run

# Web (dev server com hot reload, porta 3500)
./gradlew :webApp:wasmJsBrowserDevelopmentRun

# Android (APK debug)
./gradlew :androidApp:assembleDebug

# Testes do código compartilhado
./gradlew :shared:allTests
```

## Variáveis de ambiente necessárias

O frontend não usa arquivo `.env` nem variáveis de ambiente para URL da API no estado atual. A base URL está fixa por plataforma nos arquivos `Platform.*.kt`.

Para execução Android local, configure o SDK por ambiente/arquivo local padrão do Android:

- `ANDROID_HOME` ou `local.properties` com `sdk.dir=...` (não versionar `local.properties` com caminho local sensível).

## Exemplos de usuários/senhas para teste

Usuários seedados pelo backend (`src/main/resources/db/migration/V017__seed_system_agency_and_admins.sql`, documentados no README do backend):

| Perfil | E-mail | Senha |
| --- | --- | --- |
| FULL_ADMIN | `admin@semesperanca.com.br` | `admin123` |

Observação: o backend também seedá `mrRobo@gmail.com` como `FULL_ADMIN`; a senha desse usuário não está documentada no backend. Para perfis Gerente/Corretor/Responsável, usar usuários criados no ambiente/backend.

## Divisão de responsabilidades por integrante

| Integrante | Responsabilidades / entidades |
| --- | --- |
| Allan Chagas | PropertySensor, SensorMetric |
| Gabriel Alves | Property, Lead |
| Lucas Ferreira | RealStateAgency, BranchOffice |
| Rafael Mateus | Team, Activity |
| Ygor Lopes | Role, User |

## Organização do código

Código compartilhado em `shared/src/commonMain/kotlin`, pacote `br.com.semesperanca.frontendleads`:

```text
data/          DTOs, cliente HTTP (Ktor), repositórios e armazenamento local
domain/        contratos de repositório
di/            injeção de dependências (Koin)
presentation/  telas e ViewModels, componentes de UI e navegação
theme/         tema do Compose
```

Módulos por plataforma:

```text
shared/       código e UI compartilhada (commonMain + androidMain + desktopMain + wasmJsMain)
androidApp/   entrypoint Android (MainActivity)
desktopApp/   entrypoint Desktop (janela Compose)
webApp/       entrypoint Web (Wasm + host HTML)
```

## Repositório

<https://github.com/RudeBoyOne/frontend-leads>
