create sequence public.streets_id_seq start with 1 increment by 50;

create table public.streets
(
    id             bigint                          not null default nextval('public.streets_id_seq'),
    name           varchar(255) collate "uk-x-icu" not null,
    deactivated_at timestamptz,

    constraint pk_streets primary key (id),
    constraint uk_streets_name unique (name)
);

alter sequence public.streets_id_seq owned by public.streets.id;
