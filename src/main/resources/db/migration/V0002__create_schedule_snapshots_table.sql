create sequence public.schedule_snapshots_id_seq start with 1 increment by 1;

create table public.schedule_snapshots
(
    id           bigint      not null default nextval('public.schedule_snapshots_id_seq'),
    created_at   timestamptz not null default clock_timestamp(),
    published_at timestamptz not null,
    days         jsonb       not null,

    constraint pk_schedule_snapshots primary key (id),
    constraint uk_schedule_snapshots_published_at unique (published_at)
);

alter sequence public.schedule_snapshots_id_seq owned by public.schedule_snapshots.id;
