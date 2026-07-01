-- 商超管理系统 - 完整建表脚本（按依赖顺序执行）
-- 使用 scott 用户连接 Oracle 后执行

-- 1. 营业员表
CREATE TABLE salesman
(
       sid        NUMBER(10) PRIMARY KEY,
       sname      VARCHAR2(10) NOT NULL UNIQUE,
       spassword  VARCHAR(20) NOT NULL
);

CREATE SEQUENCE salesman_seq
       START WITH     1
       INCREMENT BY   1
       MINVALUE       1
       MAXVALUE     100000
       NOCYCLE
       CACHE        10;

CREATE TRIGGER salesman_trigger
       BEFORE INSERT ON salesman
       FOR EACH ROW
       BEGIN
           SELECT salesman_seq.nextval INTO :new.sid FROM dual;
       END;
/

-- 2. 商品表
CREATE TABLE GOODS
(
       gid     NUMBER(10) primary key,
       gname   VARCHAR2(20) NOT NULL UNIQUE,
       gprice  NUMBER(18,2) NOT NULL,
       gnum    NUMBER(11) NOT NULL
);

CREATE SEQUENCE goods_seq
       START WITH    1
       INCREMENT  BY 1
       MINVALUE      1
       MAXVALUE   100000
       NOCYCLE
       CACHE 10;

CREATE TRIGGER goods_trigger
       BEFORE INSERT ON goods
       FOR EACH ROW
       BEGIN
           SELECT goods_seq.nextval INTO :new.gid FROM dual;
       END;
/

-- 3. 销售记录表
CREATE TABLE gsales
(
       gsid  NUMBER(10) PRIMARY KEY,
       gid   NUMBER(10) REFERENCES goods(gid)   NOT NULL,
       sid   NUMBER(10) REFERENCES salesman(sid) NOT NULL,
       sdate DATE DEFAULT SYSDATE NOT NULL,
       snum  NUMBER(11) NOT NULL
);

CREATE SEQUENCE gsales_seq
       START WITH      1
       INCREMENT BY    1
       MINVALUE        1
       MAXVALUE     100000
       NOCYCLE
       CACHE           10;

CREATE TRIGGER gsales_trigger
       BEFORE INSERT ON gsales
       FOR EACH ROW
       BEGIN
           SELECT gsales_seq.nextval into :new.gsid FROM dual;
       END;
/

-- 4. 测试数据（可选）
INSERT INTO salesman (sname, spassword) VALUES ('admin', '123456');
INSERT INTO salesman (sname, spassword) VALUES ('zhangsan', '123456');
INSERT INTO goods (gname, gprice, gnum) VALUES ('苹果', 5.50, 100);
INSERT INTO goods (gname, gprice, gnum) VALUES ('牛奶', 8.00, 50);
INSERT INTO goods (gname, gprice, gnum) VALUES ('面包', 12.00, 30);
INSERT INTO goods (gname, gprice, gnum) VALUES ('矿泉水', 2.00, 200);
INSERT INTO goods (gname, gprice, gnum) VALUES ('方便面', 4.50, 80);
INSERT INTO goods (gname, gprice, gnum) VALUES ('鸡蛋', 6.00, 60);
INSERT INTO goods (gname, gprice, gnum) VALUES ('大米', 25.00, 40);
INSERT INTO goods (gname, gprice, gnum) VALUES ('卫生纸', 15.00, 50);
INSERT INTO goods (gname, gprice, gnum) VALUES ('可乐', 3.50, 100);
INSERT INTO goods (gname, gprice, gnum) VALUES ('香蕉', 4.00, 80);
INSERT INTO goods (gname, gprice, gnum) VALUES ('酸奶', 5.00, 55);
INSERT INTO goods (gname, gprice, gnum) VALUES ('薯片', 7.00, 65);
INSERT INTO goods (gname, gprice, gnum) VALUES ('火腿肠', 6.50, 70);
INSERT INTO goods (gname, gprice, gnum) VALUES ('食用油', 45.00, 25);
INSERT INTO goods (gname, gprice, gnum) VALUES ('牙膏', 12.00, 45);
INSERT INTO goods (gname, gprice, gnum) VALUES ('洗发水', 35.00, 30);
INSERT INTO goods (gname, gprice, gnum) VALUES ('纸巾', 8.00, 60);
INSERT INTO goods (gname, gprice, gnum) VALUES ('酱油', 9.00, 40);
INSERT INTO goods (gname, gprice, gnum) VALUES ('橙子', 6.00, 70);
INSERT INTO goods (gname, gprice, gnum) VALUES ('土豆', 3.00, 90);
INSERT INTO goods (gname, gprice, gnum) VALUES ('洗洁精', 18.00, 35);
INSERT INTO goods (gname, gprice, gnum) VALUES ('雪碧', 3.50, 100);
INSERT INTO goods (gname, gprice, gnum) VALUES ('巧克力', 15.00, 40);
COMMIT;
