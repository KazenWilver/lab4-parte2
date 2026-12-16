# Memorando

*Aplicações Móveis, 2026/2027*

**De:** Willfredy Vieira Dias
**Nº de Matrícula:** _(preencher)_

**Assunto:** Laboratório 4 - Parte 2: Armazenamento Local e Back-ends no Android
**Data:** 16/12/2026

---

## 1. Introdução

Neste laboratório desenvolveu-se uma aplicação de notas em Kotlin com Jetpack Compose para
experimentar as várias formas de guardar dados no Android:

- **Room**, para uma base de dados SQLite local com as notas;
- **DataStore (Preferences)**, para guardar definições do utilizador (tema escuro);
- **Ficheiros**, para exportar as notas para um ficheiro de texto e lê-lo de volta;
- **Supabase**, como back-end na nuvem (PostgreSQL acessível por REST).

O objetivo final (Parte 5 do enunciado) é usar o Room como *cache* local: a app mostra sempre
os dados do Room, para funcionar sem rede, e sincroniza com o Supabase quando há ligação.

Restrições e observações:

- As bibliotecas AndroidX atuais (`core-ktx 1.19.1`, `lifecycle 2.11.1`) exigem `compileSdk 37`,
  pelo que o projeto gerado pelo Android Studio teve de ser atualizado.
- A URL e a chave do Supabase não estão no código: são lidas de `local.properties`
  (ficheiro ignorado pelo git) e passadas à app através do `BuildConfig`.
- A política de acesso à tabela `notes` é pública (só para desenvolvimento, como no enunciado).

## 2. Experiências Realizadas

### 2.1. Configuração do projeto (Gradle)

Foram adicionados ao `gradle/libs.versions.toml` e ao `app/build.gradle.kts` os plugins
**KSP** (gera o código do Room) e **Kotlin Serialization** (converte as notas em JSON para o
Supabase), e as dependências:

```kotlin
// Room: base de dados local
implementation(libs.androidx.room.runtime)
implementation(libs.androidx.room.ktx)
ksp(libs.androidx.room.compiler)
// DataStore: definicoes do utilizador
implementation(libs.androidx.datastore.preferences)
// Supabase: back-end na nuvem
implementation(libs.supabase.postgrest)
implementation(libs.ktor.client.android)
```

As chaves do Supabase são lidas de `local.properties` e transformadas em constantes:

```kotlin
buildConfigField("String", "SUPABASE_URL", "\"${localProperty("SUPABASE_URL")}\"")
buildConfigField("String", "SUPABASE_KEY", "\"${localProperty("SUPABASE_KEY")}\"")
```

No `AndroidManifest.xml` foi adicionada a permissão `android.permission.INTERNET`.
A compilação faz-se com `./gradlew :app:assembleDebug` (ou *Run* no Android Studio).

### 2.2. Exercício 1: Room

O Room é uma camada sobre o SQLite que gera o código SQL a partir de anotações:

- **`@Entity`** (`Note`): define a tabela `notes` (id, title, content, timestamp).
- **`@Dao`** (`NoteDao`): define as consultas. `getAllNotes()` devolve um `Flow`, por isso o
  ecrã atualiza-se sozinho sempre que a tabela muda.
- **`@Database`** (`NoteDatabase`): cria a base de dados `note_database` uma única vez
  (padrão *Singleton*).

```kotlin
@Query("SELECT * FROM notes ORDER BY timestamp DESC")
fun getAllNotes(): Flow<List<Note>>
```

![Figura 1](capturas/02-notas-room.png)

*Figura 1: Notas criadas e guardadas no Room.*

### 2.3. DataStore

O DataStore Preferences guarda pares chave-valor de forma assíncrona (substitui as
`SharedPreferences`). O `SettingsRepository` guarda a chave `dark_theme`:

```kotlin
val isDarkTheme: Flow<Boolean> = dataStore.data.map { it[DARK_THEME_KEY] ?: false }
suspend fun setDarkTheme(enabled: Boolean) { dataStore.edit { it[DARK_THEME_KEY] = enabled } }
```

A `MainActivity` lê este valor e aplica-o ao tema. Testou-se ligar o tema escuro, fechar a app
à força e voltar a abri-la: o tema manteve-se (Figura 2). O valor fica no ficheiro
`files/datastore/settings.preferences_pb`.

![Figura 2](capturas/04-tema-escuro-datastore.png)

*Figura 2: Tema escuro mantido depois de reiniciar a app (DataStore).*

### 2.4. Ficheiros

O `NoteFileManager` escreve as notas em `notas.txt` na memória interna da app (`filesDir`),
que não precisa de permissões e é apagada quando a app é desinstalada. A escrita e a leitura
correm em `Dispatchers.IO` para não bloquear o ecrã.

```kotlin
suspend fun exportNotes(notes: List<Note>): String = withContext(Dispatchers.IO) {
    exportFile.writeText(notes.joinToString("\n\n") { toText(it) })
    exportFile.absolutePath
}
```

![Figura 3](capturas/03-ficheiro.png)

*Figura 3: Notas exportadas para /data/user/0/com.example.lab4_parte2/files/notas.txt e lidas de volta.*

### 2.5. Exercício 2: Supabase

1. **Parte 1:** criou-se o projeto `lab4-notas` (plano Free, região Frankfurt), a tabela
   `notes` (id int4 PK, title text, content text, timestamp int8) e a política
   "Insert notes" com acesso público, através do SQL Editor (script em
   `supabase/notes_table.sql`). Nos projetos novos, as tabelas não ficam visíveis na API
   automaticamente, por isso foi preciso acrescentar
   `grant select, insert, update, delete on public.notes to anon, authenticated;`.
2. **Parte 2:** adicionou-se o SDK `supabase-kt` (módulo Postgrest) e o cliente
   (`SupabaseProvider`).
3. **Parte 3:** o `SupabaseNoteDataSource` faz `select`, `upsert` e `delete` na tabela.
   A classe `Note` recebeu `@Serializable` para ser convertida em JSON.
4. **Parte 4:** o `NoteViewModel` passou a guardar e apagar notas também na nuvem.
5. **Parte 5:** o `NoteRepository` usa o Room como cache (ver secção 3.2).

```kotlin
suspend fun getAllNotes(): List<Note> = notesTable.select().decodeList<Note>()
suspend fun delete(note: Note) { notesTable.delete { filter { eq("id", note.id) } } }
```

Sem chaves configuradas, a app continua a funcionar só com o Room e mostra
"Supabase não configurado: dados guardados só no Room".

Com as chaves configuradas, ao abrir a app as duas notas que só existiam no Room foram
enviadas para o Supabase ("Notas sincronizadas com o Supabase"). Depois criou-se a nota
"Supabase", que ficou guardada nos dois sítios com o mesmo `id` (Figuras 4 e 5).

![Figura 4](capturas/05-app-sincronizada.png)

*Figura 4: Nota guardada no Room e no Supabase.*

![Figura 5](capturas/06-supabase-tabela.png)

*Figura 5: Tabela `notes` no Table Editor do Supabase com as notas enviadas pela app.*

## 3. Desafios

A app tem um único ecrã com o formulário, as ações e a lista de notas. O código segue a
arquitetura recomendada pela Google (**UI → ViewModel → Repository → fontes de dados**).

### 3.1. Desenho da interface móvel

```
+-----------------------------------+
| As minhas notas                   |
| Tema escuro               [ o ]   |  <- DataStore
| +-------------------------------+ |
| | Título                        | |
| +-------------------------------+ |
| | Conteúdo                      | |
| +-------------------------------+ |
| [        Guardar nota          ]  |  <- Room + Supabase
| (   Sincronizar com Supabase   )  |
| ( Exportar ficheiro )( Ler fich.) |  <- Ficheiros
| mensagem de estado                |
| +-------------------------------+ |
| | Título                    [🗑] | |
| | Conteúdo                      | |  <- Lista (LazyColumn)
| | 16/12/2026 22:00              | |
| +-------------------------------+ |
+-----------------------------------+
```

*Figura 6: Wireframe da atividade principal.*

O utilizador escreve título e conteúdo e carrega em **Guardar nota**. A nota aparece logo na
lista (lida do Room) e é enviada para o Supabase. **Sincronizar** traz as notas da nuvem.
Os botões de ficheiro exportam a lista para `notas.txt` e mostram o seu conteúdo num cartão.
O interruptor muda o tema e guarda a escolha.

### 3.2. Detalhes de implementação

| Camada | Classes | Responsabilidade |
|---|---|---|
| UI (Compose) | `NoteScreen`, `NoteItem`, `SettingSwitch` | Mostrar o estado e enviar ações |
| ViewModel | `NoteViewModel`, `SettingsViewModel` | Guardar o estado do ecrã em `StateFlow` |
| Repository | `NoteRepository`, `SettingsRepository`, `NoteFileManager` | Decidir de onde vêm os dados |
| Fontes de dados | `NoteDao` (Room), `SupabaseNoteDataSource`, DataStore, `File` | Ler e gravar |

*Tabela 1: Camadas da aplicação.*

**Room como cache (Parte 5).** O ecrã lê sempre o `Flow` do Room. Ao guardar, a nota é
primeiro inserida no Room (que gera o `id`) e depois enviada com `upsert` para o Supabase com
o mesmo `id`. Ao abrir a app, `syncFromCloud()` copia as notas da nuvem para o Room e envia as
que só existem localmente (criadas sem rede).

```kotlin
suspend fun insert(note: Note): SyncResult {
    val generatedId = noteDao.insertNote(note).toInt()
    return runOnCloud { remoteDataSource.upsert(note.copy(id = generatedId)) }
}
```

O resultado de cada operação na nuvem é um `SyncResult` (`Success`, `NotConfigured` ou
`Failure`), que o ViewModel transforma na mensagem de estado. Assim uma falha de rede nunca
impede o utilizador de guardar notas.

Limitação conhecida: uma nota apagada sem rede continua no Supabase e volta a aparecer na
próxima sincronização.

## 4. Referências Bibliográficas

1. J. Costa, *APLM - Laboratório 4*, GitHub. https://github.com/joaojdacosta/APLM/blob/main/aplm-lab4/README.md
2. Android Developers, *Save data in a local database using Room*. https://developer.android.com/training/data-storage/room
3. Android Developers, *DataStore*. https://developer.android.com/topic/libraries/architecture/datastore
4. Android Developers, *Access app-specific files*. https://developer.android.com/training/data-storage/app-specific
5. Android Developers, *Guide to app architecture*. https://developer.android.com/topic/architecture
6. Supabase, *Use Supabase with Android Kotlin*. https://supabase.com/docs/guides/getting-started/quickstarts/kotlin
7. Supabase, *Kotlin Client Library*. https://supabase.com/docs/reference/kotlin/introduction

## 5. Repositório GitHub

https://github.com/KazenWilver/lab4-parte2

_(Enviar o convite de colaborador ao utilizador **joaojdacosta**.)_
