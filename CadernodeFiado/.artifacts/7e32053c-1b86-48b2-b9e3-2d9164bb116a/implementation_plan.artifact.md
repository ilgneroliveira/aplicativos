# Plano de Implementação: Novas Funcionalidades "Caderno de Fiado"

Este plano detalha a implementação de categorização, datas de vencimento, dashboard aprimorado, lembretes locais e pedidos de avaliação inteligentes.

## User Review Required

> [!IMPORTANT]
> A implementação da **Data de Vencimento** e **Status Automático** exigirá uma migração no banco de dados Room. As transações existentes não terão data de vencimento (nulas por padrão).
> O status "Pago" será inferido a partir de um novo campo `isPaid` na entidade `Transaction`.

## Proposed Changes

---

### 1. Data & Persistence layer

#### [MODIFY] [Transaction.kt](file:///C:/Users/a/AndroidStudioProjects/CadernodeFiado/app/src/main/java/com/ilgnergames/cadernodefiado/data/model/Transaction.kt)
- Adicionar campos: `category: String?`, `dueDate: Long?`, `isPaid: Boolean = false`.

#### [MODIFY] [CadernoDao.kt](file:///C:/Users/a/AndroidStudioProjects/CadernodeFiado/app/src/main/java/com/ilgnergames/cadernodefiado/data/CadernoDao.kt)
- Adicionar queries para buscar transações vencidas, que vencem hoje e totais por status.

#### [MODIFY] [CadernoDatabase.kt](file:///C:/Users/a/AndroidStudioProjects/CadernodeFiado/app/src/main/java/com/ilgnergames/cadernodefiado/data/CadernoDatabase.kt)
- Incrementar versão e adicionar migração (ou usar `fallbackToDestructiveMigration` para desenvolvimento rápido).

---

### 2. UI Components & Screens

#### [MODIFY] [AddEditTransactionScreen.kt](file:///C:/Users/a/AndroidStudioProjects/CadernodeFiado/app/src/main/java/com/ilgnergames/cadernodefiado/ui/screens/AddTransactionScreen.kt)
- Implementar `FilterChip` para categorias (Fiado Geral, Aluguel, Serviço, Outros).
- Implementar `DatePicker` para seleção da data de vencimento.

#### [MODIFY] [DashboardScreen.kt](file:///C:/Users/a/AndroidStudioProjects/CadernodeFiado/app/src/main/java/com/ilgnergames/cadernodefiado/ui/screens/DashboardScreen.kt)
- Atualizar card de resumo para incluir "Total Atrasado" e "Vence Hoje".
- Adicionar aba "Por Vencimento" para listar transações ordenadas pela data de vencimento e status.

#### [MODIFY] [ClientDetailScreen.kt](file:///C:/Users/a/AndroidStudioProjects/CadernodeFiado/app/src/main/java/com/ilgnergames/cadernodefiado/ui/screens/ClientDetailScreen.kt)
- Adicionar cores/ícones de status para cada item da lista (Pendente, Vence Hoje, Atrasado, Pago).

---

### 3. Business Logic & Utilities

#### [MODIFY] [CadernoViewModel.kt](file:///C:/Users/a/AndroidStudioProjects/CadernodeFiado/app/src/main/java/com/ilgnergames/cadernodefiado/viewmodel/CadernoViewModel.kt)
- Adicionar lógica para calcular totais por status e filtrar transações por vencimento.
- Integrar chamadas para agendamento de notificações.

#### [NEW] [ReminderWorker.kt](file:///C:/Users/a/AndroidStudioProjects/CadernodeFiado/app/src/main/java/com/ilgnergames/cadernodefiado/util/ReminderWorker.kt)
- Implementar `Worker` para disparar notificações locais sobre cobranças vencendo.

#### [NEW] [ReviewManager.kt](file:///C:/Users/a/AndroidStudioProjects/CadernodeFiado/app/src/main/java/com/ilgnergames/cadernodefiado/util/ReviewManager.kt)
- Utilitário para lidar com a `Google In-App Review API`.

---

### 4. Configuration

#### [MODIFY] [libs.versions.toml](file:///C:/Users/a/AndroidStudioProjects/CadernodeFiado/gradle/libs.versions.toml)
- Adicionar versões e bibliotecas: `androidx-work-runtime-ktx` e `play-review-ktx`.

#### [MODIFY] [app/build.gradle.kts](file:///C:/Users/a/AndroidStudioProjects/CadernodeFiado/app/build.gradle.kts)
- Adicionar as novas dependências.

## Verification Plan

### Automated Tests
- Testes unitários no DAO para garantir que os filtros de data de vencimento funcionam corretamente.

### Manual Verification
1. Criar transação com vencimento futuro -> Verificar status "Pendente".
2. Criar transação com vencimento hoje -> Verificar destaque amarelo/laranja e contagem no Dashboard.
3. Criar transação com vencimento passado -> Verificar destaque vermelho e contagem de atrasado.
4. Marcar conta como paga -> Verificar destaque verde e gatilho de In-App Review.
5. Simular horário da notificação -> Verificar se o alerta local é exibido.
