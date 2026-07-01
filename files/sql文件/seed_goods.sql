-- 常用商品初始数据（可重复执行：已存在的商品名会自动跳过）
-- 使用 scott 用户连接 Oracle 后执行

INSERT INTO goods (gname, gprice, gnum)
SELECT '矿泉水', 2.00, 200 FROM dual WHERE NOT EXISTS (SELECT 1 FROM goods WHERE gname = '矿泉水');

INSERT INTO goods (gname, gprice, gnum)
SELECT '方便面', 4.50, 80 FROM dual WHERE NOT EXISTS (SELECT 1 FROM goods WHERE gname = '方便面');

INSERT INTO goods (gname, gprice, gnum)
SELECT '鸡蛋', 6.00, 60 FROM dual WHERE NOT EXISTS (SELECT 1 FROM goods WHERE gname = '鸡蛋');

INSERT INTO goods (gname, gprice, gnum)
SELECT '大米', 25.00, 40 FROM dual WHERE NOT EXISTS (SELECT 1 FROM goods WHERE gname = '大米');

INSERT INTO goods (gname, gprice, gnum)
SELECT '卫生纸', 15.00, 50 FROM dual WHERE NOT EXISTS (SELECT 1 FROM goods WHERE gname = '卫生纸');

INSERT INTO goods (gname, gprice, gnum)
SELECT '可乐', 3.50, 100 FROM dual WHERE NOT EXISTS (SELECT 1 FROM goods WHERE gname = '可乐');

INSERT INTO goods (gname, gprice, gnum)
SELECT '香蕉', 4.00, 80 FROM dual WHERE NOT EXISTS (SELECT 1 FROM goods WHERE gname = '香蕉');

INSERT INTO goods (gname, gprice, gnum)
SELECT '酸奶', 5.00, 55 FROM dual WHERE NOT EXISTS (SELECT 1 FROM goods WHERE gname = '酸奶');

INSERT INTO goods (gname, gprice, gnum)
SELECT '薯片', 7.00, 65 FROM dual WHERE NOT EXISTS (SELECT 1 FROM goods WHERE gname = '薯片');

INSERT INTO goods (gname, gprice, gnum)
SELECT '火腿肠', 6.50, 70 FROM dual WHERE NOT EXISTS (SELECT 1 FROM goods WHERE gname = '火腿肠');

INSERT INTO goods (gname, gprice, gnum)
SELECT '食用油', 45.00, 25 FROM dual WHERE NOT EXISTS (SELECT 1 FROM goods WHERE gname = '食用油');

INSERT INTO goods (gname, gprice, gnum)
SELECT '牙膏', 12.00, 45 FROM dual WHERE NOT EXISTS (SELECT 1 FROM goods WHERE gname = '牙膏');

INSERT INTO goods (gname, gprice, gnum)
SELECT '洗发水', 35.00, 30 FROM dual WHERE NOT EXISTS (SELECT 1 FROM goods WHERE gname = '洗发水');

INSERT INTO goods (gname, gprice, gnum)
SELECT '纸巾', 8.00, 60 FROM dual WHERE NOT EXISTS (SELECT 1 FROM goods WHERE gname = '纸巾');

INSERT INTO goods (gname, gprice, gnum)
SELECT '酱油', 9.00, 40 FROM dual WHERE NOT EXISTS (SELECT 1 FROM goods WHERE gname = '酱油');

INSERT INTO goods (gname, gprice, gnum)
SELECT '橙子', 6.00, 70 FROM dual WHERE NOT EXISTS (SELECT 1 FROM goods WHERE gname = '橙子');

INSERT INTO goods (gname, gprice, gnum)
SELECT '土豆', 3.00, 90 FROM dual WHERE NOT EXISTS (SELECT 1 FROM goods WHERE gname = '土豆');

INSERT INTO goods (gname, gprice, gnum)
SELECT '洗洁精', 18.00, 35 FROM dual WHERE NOT EXISTS (SELECT 1 FROM goods WHERE gname = '洗洁精');

INSERT INTO goods (gname, gprice, gnum)
SELECT '雪碧', 3.50, 100 FROM dual WHERE NOT EXISTS (SELECT 1 FROM goods WHERE gname = '雪碧');

INSERT INTO goods (gname, gprice, gnum)
SELECT '巧克力', 15.00, 40 FROM dual WHERE NOT EXISTS (SELECT 1 FROM goods WHERE gname = '巧克力');

COMMIT;

SELECT gid, gname, gprice, gnum FROM goods ORDER BY gid;
