create sequence public.notification_deliveries_id_seq start with 1 increment by 1;

create table public.notification_deliveries
(
    id              bigint       not null default nextval('public.notification_deliveries_id_seq'),
    subscription_id bigint       not null,
    event_type      varchar(32)  not null,
    dedup_key       varchar(128) not null,
    payload         jsonb        not null,
    status          varchar(16)  not null default 'PENDING',
    attempt_count   integer      not null default 0,
    next_retry_at   timestamptz  not null default now(),
    expires_at      timestamptz,
    last_error      text,
    sent_at         timestamptz,
    created_at      timestamptz  not null default now(),
    updated_at      timestamptz  not null default now(),

    constraint pk_notification_deliveries primary key (id),
    constraint fk_notification_deliveries_subscription foreign key (subscription_id) references public.notification_subscriptions (id) on delete cascade,
    constraint uk_notification_deliveries_dedup unique (subscription_id, event_type, dedup_key)
);

alter sequence public.notification_deliveries_id_seq owned by public.notification_deliveries.id;

create index idx_notification_deliveries_due on public.notification_deliveries (next_retry_at) where status in ('PENDING', 'FAILED');
