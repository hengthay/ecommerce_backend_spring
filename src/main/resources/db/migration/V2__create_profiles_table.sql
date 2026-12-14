create table profiles (
    id bigint auto_increment primary key,
    full_name varchar(255) not null,
    phone_number varchar(50) null,
    email varchar(100) null,
    avatar_url text null,
    user_id bigint not null,
    is_active boolean not null default true,
    created_at timestamp not null default current_timestamp,
    updated_at timestamp not null default current_timestamp on update current_timestamp,
    constraint profiles_users_id_fk
            foreign key (user_id) references users(id) on delete cascade
)