SET FOREIGN_KEY_CHECKS = 0;
truncate table subscription;
truncate table account;
truncate table product;
truncate table users;
SET FOREIGN_KEY_CHECKS = 1;

SET time_zone = 'Asia/Seoul';

insert into users (id, email, password, nickname, role)
values (1, 'hanaro', '$2a$10$/KMSgBPLJDFxxttmgj.9uudo.115zpIEeVXXJmcY6a/9uWhO.Oxz2', 'admin', 'ROLE_ADMIN'),
       (2, 'test@example.com', '$2a$10$AaWn4KWatasv1R8I0xMDweJzzJoQZG6CNsWcxk/6Jl7KButTVvGwW', 'Sung', 'ROLE_USER'),
       (3, 'aaa@example.com', '$2a$10$YP8s3JdTfrxwSSBKY6oAzOXScn7/9ktskIVye6lo2ywfRBk9tqGXW', 'twice', 'ROLE_USER');

insert into account (id, account_number, balance, user_id)
values (1, '123-4567-8901', 3000000, 2),
       (2, '234-5678-9012', 1500000, 3),
       (3, '345-6789-0123', 500000, 3);

insert into product (
    id,
    name,
    product_type,
    deposit_amount,
    payment_cycle,
    period,
    maturity_interest_rate,
    cancel_interest_rate,
    image_url
)
values (1, '하나 정기예금 6개월', 'DEPOSIT', 1000000, null, 6, 3.2, 1.0, '/upload/sample/deposit-6m.png'),
       (2, '하나 정기예금 12개월', 'DEPOSIT', 3000000, null, 12, 3.8, 1.2, '/upload/sample/deposit-12m.png'),
       (3, '하나 자유적금 월납', 'SAVING', 300000, 'MONTH', 12, 4.1, 1.4, '/upload/sample/saving-month.png'),
       (4, '하나 자유적금 주납', 'SAVING', 100000, 'WEEK', 6, 3.6, 1.1, '/upload/sample/saving-week.png');

insert into subscription (
    id,
    status,
    principal_amount,
    accumulated_interest,
    start_date,
    maturity_date,
    cancel_date,
    user_id,
    product_id,
    account_id
)
values (1, 'ACTIVE', 1000000, 0.0, '2026-01-15', '2026-07-15', null, 2, 1, 1),
       (2, 'CANCELLED', 300000, 7200.0, '2025-10-01', '2026-10-01', '2026-02-01', 3, 3, 2);

