create table if not exists books (
    id bigint auto_increment primary key,
    title varchar(255) not null,
    stock int not null,
    constraint stock_nonnegative check (stock >= 0)
);
