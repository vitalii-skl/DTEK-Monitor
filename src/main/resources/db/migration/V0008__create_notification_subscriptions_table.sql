create sequence public.notification_subscriptions_id_seq start with 1 increment by 1;

create table public.notification_subscriptions
(
    id                           bigint      not null default nextval('public.notification_subscriptions_id_seq'),
    user_address_id              bigint      not null,
    user_notification_channel_id bigint      not null,
    enabled                      boolean     not null default true,
    label                        varchar(255),
    created_at                   timestamptz not null default now(),
    updated_at                   timestamptz not null default now(),

    constraint pk_notification_subscriptions primary key (id),
    constraint fk_notification_subscriptions_address foreign key (user_address_id) references public.user_addresses (id) on delete cascade,
    constraint fk_notification_subscriptions_channel foreign key (user_notification_channel_id) references public.user_notification_channels (id) on delete cascade,
    constraint uk_notification_subscriptions_address_channel unique (user_address_id, user_notification_channel_id)
);

alter sequence public.notification_subscriptions_id_seq owned by public.notification_subscriptions.id;

create index idx_notification_subscriptions_channel_id on public.notification_subscriptions (user_notification_channel_id);
