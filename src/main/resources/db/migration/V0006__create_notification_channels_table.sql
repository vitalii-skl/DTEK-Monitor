create sequence public.notification_channels_id_seq start with 1 increment by 1;

create table public.notification_channels
(
    id      bigint      not null default nextval('public.notification_channels_id_seq'),
    code    varchar(32) not null,
    name    varchar(64) not null,
    enabled boolean     not null default true,

    constraint pk_notification_channels primary key (id),
    constraint uk_notification_channels_code unique (code)
);

alter sequence public.notification_channels_id_seq owned by public.notification_channels.id;

insert into public.notification_channels (code, name)
values ('NTFY', 'ntfy'),
       ('TELEGRAM', 'Telegram');
