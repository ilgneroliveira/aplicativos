# Plano de Atualização para Android 15 (API 35)

Este plano descreve as etapas necessárias para atualizar o aplicativo "Minhas Primeiras Palavras" para segmentar o Android 15, garantindo a conformidade com as políticas do Google Play e tratando a nova obrigatoriedade do modo "edge-to-edge".

## User Review Required

> [!IMPORTANT]
> A partir do Android 15, o modo **edge-to-edge** é obrigatório. O conteúdo do app será desenhado atrás das barras de sistema (status e navegação). Precisaremos adicionar "paddings" ou "margins" manuais em elementos fixos no topo ou na base da tela para evitar que fiquem escondidos ou difíceis de clicar.

## Proposed Changes

### [Componente] Configurações de Build

Atualização das versões de SDK e dependências para suporte pleno à API 35.

#### [MODIFY] [app/build.gradle.kts](file:///C:/Users/a/AndroidStudioProjects/MinhasPrimeirasPalavras/app/build.gradle.kts)
- Alterar `compileSdk` para 35.
- Alterar `targetSdk` para 35.
- Atualizar dependências principais:
    - `androidx.core:core-ktx` para `1.15.0` ou superior.
    - `androidx.appcompat:appcompat` para `1.7.0` ou superior.
    - `com.google.android.material:material` para `1.12.0` ou superior.
    - `androidx.activity:activity-ktx` para `1.9.0` ou superior (para `enableEdgeToEdge`).

---

### [Componente] UI e Layout (Edge-to-Edge)

Implementação do suporte a tela cheia e tratamento de Insets para evitar sobreposição com barras de sistema.

#### [NEW] [EdgeToEdgeUtils.kt](file:///C:/Users/a/AndroidStudioProjects/MinhasPrimeirasPalavras/app/src/main/java/com/ilgnergames/minhasprimeiraspalavras/util/EdgeToEdgeUtils.kt)
- Criar uma função utilitária para aplicar `enableEdgeToEdge()` e configurar os `WindowInsetsListener` de forma centralizada.

#### [MODIFY] [MainActivity.kt](file:///C:/Users/a/AndroidStudioProjects/MinhasPrimeirasPalavras/app/src/main/java/com/ilgnergames/minhasprimeiraspalavras/MainActivity.kt)
- Chamar a configuração de edge-to-edge no `onCreate`.

#### [MODIFY] [MenuActivity.kt](file:///C:/Users/a/AndroidStudioProjects/MinhasPrimeirasPalavras/app/src/main/java/com/ilgnergames/minhasprimeiraspalavras/MenuActivity.kt)
- Aplicar insets no container de anúncios (base) e nos botões de música/política (topo).

#### [MODIFY] [ShowActivity.kt](file:///C:/Users/a/AndroidStudioProjects/MinhasPrimeirasPalavras/app/src/main/java/com/ilgnergames/minhasprimeiraspalavras/ShowActivity.kt)
- Aplicar insets no container de anúncios (base).

---

### [Componente] Outros Ajustes de Comportamento do Android 15

#### [MODIFY] [AndroidManifest.xml](file:///C:/Users/a/AndroidStudioProjects/MinhasPrimeirasPalavras/app/src/main/AndroidManifest.xml)
- Verificar se há serviços em primeiro plano (foreground services) que precisem de novos tipos declarados (embora pareça ser um app de mídia simples, é bom conferir).

## Verification Plan

### Automated Tests
- Executar `gradlew assembleDebug` para garantir que o build está funcionando com a API 35.

### Manual Verification
- Testar em um emulador com Android 15 (API 35).
- Verificar se o conteúdo no topo (ícone de música, botão de política) não está sob a barra de status.
- Verificar se os anúncios na base não estão sob a barra de navegação por gestos.
- Validar o fluxo de navegação entre as telas.
