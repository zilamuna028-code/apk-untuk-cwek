-- My Period Diary - Supabase PostgreSQL Schema & Row Level Security (RLS)
-- Jalankan skrip ini di Supabase Dashboard -> SQL Editor

create extension if not exists pgcrypto;

create table if not exists public.period_entries (
    id uuid primary key default gen_random_uuid(),
    user_id uuid not null references auth.users (id) on delete cascade,
    start_date date not null,
    end_date date,
    notes text not null default '',
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now(),
    constraint period_entries_date_order check (end_date is null or end_date >= start_date),
    constraint period_entries_unique_start unique (user_id, start_date),
    constraint period_entries_notes_length check (char_length(notes) <= 1000)
);

create index if not exists idx_period_entries_user_start
    on public.period_entries (user_id, start_date desc);

-- Trigger otomatis untuk memperbarui kolom updated_at
create or replace function public.handle_updated_at()
returns trigger
language plpgsql
as $$
begin
    new.updated_at = now();
    return new;
end;
$$;

drop trigger if exists set_period_entries_updated_at on public.period_entries;
create trigger set_period_entries_updated_at
    before update on public.period_entries
    for each row
    execute function public.handle_updated_at();

-- Aktifkan Row Level Security (RLS) agar data pribadi tiap pengguna terisolasi
alter table public.period_entries enable row level security;

drop policy if exists "Users can view own period entries" on public.period_entries;
create policy "Users can view own period entries"
    on public.period_entries
    for select
    using (auth.uid() = user_id);

drop policy if exists "Users can insert own period entries" on public.period_entries;
create policy "Users can insert own period entries"
    on public.period_entries
    for insert
    with check (auth.uid() = user_id);

drop policy if exists "Users can update own period entries" on public.period_entries;
create policy "Users can update own period entries"
    on public.period_entries
    for update
    using (auth.uid() = user_id)
    with check (auth.uid() = user_id);

drop policy if exists "Users can delete own period entries" on public.period_entries;
create policy "Users can delete own period entries"
    on public.period_entries
    for delete
    using (auth.uid() = user_id);
