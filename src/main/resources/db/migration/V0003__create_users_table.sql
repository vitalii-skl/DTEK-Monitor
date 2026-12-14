create sequence public.users_id_seq start with 1 increment by 1;

create table public.users
(
    id             bigint       not null default nextval('public.users_id_seq'),
    email          varchar(100) not null,
    password_hash  varchar(255) not null,
    role           varchar(32)  not null default 'USER',
    name           varchar(100),
    created_at     timestamptz  not null default now(),
    updated_at     timestamptz  not null default now(),
    deactivated_at timestamptz,

    constraint pk_users primary key (id)
);

alter sequence public.users_id_seq owned by public.users.id;

create unique index uk_users_email on public.users (lower(email));
