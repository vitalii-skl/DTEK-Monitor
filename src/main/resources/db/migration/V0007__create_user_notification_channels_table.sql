create sequence public.user_notification_channels_id_seq start with 1 increment by 1;

create table public.user_notification_channels
(
    id              bigint       not null default nextval('public.user_notification_channels_id_seq'),
    user_id         bigint       not null,
    channel_id      bigint       not null,
    destination_key varchar(255) not null,
    label           varchar(64),
    config          jsonb        not null,
    enabled         boolean      not null default true,
    created_at      timestamptz  not null default now(),
    updated_at      timestamptz  not null default now(),

    constraint pk_user_notification_channels primary key (id),
    constraint fk_user_notification_channels_user foreign key (user_id) references public.users (id) on delete cascade,
    constraint fk_user_notification_channels_channel foreign key (channel_id) references public.notification_channels (id),
    constraint uk_user_notification_channels_user_destination unique (user_id, channel_id, destination_key)
);

alter sequence public.user_notification_channels_id_seq owned by public.user_notification_channels.id;

create index idx_user_notification_channels_user_id on public.user_notification_channels (user_id, created_at);
