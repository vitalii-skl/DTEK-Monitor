create sequence public.street_id_seq start with 1 increment by 50;

create table public.streets
(
    id             bigint       not null,
    name           varchar(255) not null,
    deactivated_at timestamptz,

    constraint pk_streets primary key (id),
    constraint uk_streets_name unique (name)
);

alter sequence public.street_id_seq owned by streets.id;
