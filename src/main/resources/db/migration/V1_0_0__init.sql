create table chats
(
    id         bigserial primary key,
    type       varchar not null,
    name       varchar,
    created_by bigint  not null,
    created_at timestamp with time zone default timezone('utc'::text, CURRENT_TIMESTAMP)
);

create table chat_members
(
    id         bigserial primary key,
    chat_id    bigint references chats (id) not null,
    user_id    bigint                       not null,
    joined_at  timestamp with time zone default timezone('utc'::text, CURRENT_TIMESTAMP),
    is_deleted boolean                  default false,
    UNIQUE (chat_id, user_id)
);

create table messages
(
    id           bigserial primary key,
    chat_id      bigint references chats (id) not null,
    sender_id    bigint                       not null,
    receiver_id  bigint                       not null,
    message_text text,
    created_at   timestamp with time zone default timezone('utc'::text, CURRENT_TIMESTAMP)
);

create table message_status
(
    id         bigserial primary key,
    message_id bigint references messages (id) not null,
    user_id    bigint                          not null,
    is_read    boolean default false,
    is_visible boolean default true, -- Tracks whether the chatMessageEvent is visible to a specific user
    unique (message_id, user_id)
);
