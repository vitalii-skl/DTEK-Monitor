create sequence public.user_addresses_id_seq start with 1 increment by 1;

create table public.user_addresses
(
    id               bigint      not null default nextval('public.user_addresses_id_seq'),
    user_id          bigint      not null,
    street_id        bigint      not null,
    building         varchar(32) not null,
    groups           text[]      not null,
    label            varchar(64),
    enabled          boolean     not null default true,
    main             boolean     not null default false,
    groups_synced_at timestamptz not null,
    created_at       timestamptz not null,
    updated_at       timestamptz not null,

    constraint pk_user_addresses primary key (id),
    constraint fk_user_addresses_user foreign key (user_id) references public.users (id) on delete cascade,
    constraint fk_user_addresses_street foreign key (street_id) references public.streets (id),
    constraint uk_user_addresses_user_street_building unique (user_id, street_id, building),
    constraint chk_user_addresses_groups_not_empty check (cardinality(groups) > 0)
);

alter sequence public.user_addresses_id_seq owned by public.user_addresses.id;

create index idx_user_addresses_user_id_created_at on public.user_addresses (user_id, created_at);

create index idx_user_addresses_groups on public.user_addresses using gin (groups) where enabled = true;

create unique index uk_user_addresses_main_per_user on public.user_addresses (user_id) where main = true;
