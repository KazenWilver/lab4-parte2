-- Tabela de notas usada pela app (Lab 4 - Parte 2).
-- Correr no SQL Editor do Supabase.

create table if not exists public.notes (
    id        int4 primary key,
    title     text not null,
    content   text not null,
    timestamp int8 not null
);

alter table public.notes enable row level security;

-- Politica do enunciado: acesso total publico (apenas para desenvolvimento).
create policy "Insert notes" on public.notes
    as permissive for all
    to public
    using (true)
    with check (true);
