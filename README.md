# Lab 4 - Parte 2: Armazenamento Local e Back-ends no Android

App de notas em Kotlin + Jetpack Compose que usa:

| Tecnologia | Para quê | Onde está |
|---|---|---|
| **Room** | Base de dados local (cache das notas) | `data/local/` |
| **DataStore** | Definição "Tema escuro" | `data/settings/` |
| **Ficheiros** | Exportar/ler `notas.txt` na memória interna | `data/files/` |
| **Supabase** | Back-end na nuvem (tabela `notes`) | `data/remote/` |

## Como correr

1. Abrir o projeto no Android Studio.
2. (Opcional) Configurar o Supabase:
   - Criar um projeto em [supabase.com](https://supabase.com).
   - No **SQL Editor**, correr [`supabase/notes_table.sql`](supabase/notes_table.sql).
   - Juntar ao ficheiro `local.properties` (não vai para o git):
     ```properties
     SUPABASE_URL=https://<id-do-projeto>.supabase.co
     SUPABASE_KEY=<chave publishable/anon>
     ```
3. Correr a app (`Run`). Sem Supabase, as notas ficam só no Room.

## Estrutura

```
app/src/main/java/com/example/lab4_parte2/
├── MainActivity.kt              # Aplica o tema guardado e mostra o ecrã
├── data/
│   ├── NoteRepository.kt        # Decide entre Room (cache) e Supabase
│   ├── local/                   # Room: Note, NoteDao, NoteDatabase
│   ├── remote/                  # Supabase: cliente e SupabaseNoteDataSource
│   ├── settings/                # DataStore: SettingsRepository
│   └── files/                   # NoteFileManager (notas.txt)
└── ui/
    ├── notes/                   # NoteScreen, NoteItem, NoteViewModel
    └── settings/                # SettingSwitch, SettingsViewModel
```
