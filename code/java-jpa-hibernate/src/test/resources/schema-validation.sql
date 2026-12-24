create sequence author_seq start with 1 increment by 25;
create sequence book_seq start with 1 increment by 25;

create table author (
    id bigint not null primary key,
    name varchar(255)
);

create table book (
    id bigint not null primary key,
    isbn varchar(255) not null,
    published_on date not null,
    title varchar(255) not null,
    version bigint not null,
    author_id bigint not null,
    constraint uk_book_isbn unique (isbn),
    constraint fk_book_author foreign key (author_id) references author (id)
);
