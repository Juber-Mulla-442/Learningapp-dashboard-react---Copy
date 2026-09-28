-- Create table users (
    id bigint not null auto_increment,
    username varchar(255) not null,
    password varchar(255) not null,
    email varchar(255) not null,
    created_at timestamp default current_timestamp,
    updated_at timestamp default current_timestamp on update current_timestamp,
    primary key (id)
);

-- Create table courses (
    id bigint not null auto_increment,
    title varchar(255) not null,
    description text,
    created_at timestamp default current_timestamp,
    updated_at timestamp default current_timestamp on update current_timestamp,
    primary key (id)
);

-- Create table lessons (
    id bigint not null auto_increment,
    course_id bigint not null,
    title varchar(255) not null,
    content text,
    created_at timestamp default current_timestamp,
    updated_at timestamp default current_timestamp on update current_timestamp,
    primary key (id),
    foreign key (course_id) references courses(id) on delete cascade
);

-- Create table progress (
    id bigint not null auto_increment,
    user_id bigint not null,
    course_id bigint not null,
    lesson_id bigint not null,
    completed boolean default false,
    created_at timestamp default current_timestamp,
    updated_at timestamp default current_timestamp on update current_timestamp,
    primary key (id),
    foreign key (user_id) references users(id) on delete cascade,
    foreign key (course_id) references courses(id) on delete cascade,
    foreign key (lesson_id) references lessons(id) on delete cascade
);