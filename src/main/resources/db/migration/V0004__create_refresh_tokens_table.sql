create sequence public.refresh_tokens_id_seq start with 1 increment by 1;

create table public.refresh_tokens
(
    id         bigint      not null primary key default nextval('public.refresh_tokens_id_seq'),
    user_id    bigint      not null references public.users (id) on delete cascade,
    token_hash varchar(64) not null,
    expires_at timestamptz not null,
    revoked_at timestamptz,
    created_at timestamptz not null             default now(),

    constraint uk_refresh_tokens_token_hash unique (token_hash)
);

create index idx_refresh_tokens_user_id on public.refresh_tokens (user_id);
create index idx_refresh_tokens_expires_at on public.refresh_tokens (expires_at);
