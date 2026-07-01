-- Oracle XE 用户初始化（以 SYSTEM 用户登录后执行）
-- 若使用经典 orcl 实例，SID 改为 orcl 即可

ALTER SESSION SET CONTAINER = XEPDB1;

-- 创建 scott 用户（项目默认账号）
CREATE USER scott IDENTIFIED BY tiger
  DEFAULT TABLESPACE users
  TEMPORARY TABLESPACE temp
  QUOTA UNLIMITED ON users;

GRANT CONNECT, RESOURCE TO scott;
GRANT CREATE VIEW, CREATE SYNONYM TO scott;

-- 切换到 scott 执行 init_all.sql 建表
