-- ===================================================
-- 🍴 餐厅管理系统 - MySQL 初始化模拟数据脚本
-- 可直接在 Navicat / DBeaver / DataGrip / MySQL Workbench 中执行
-- ===================================================

-- 1. 创建并切换数据库
CREATE DATABASE IF NOT EXISTS `studyboot` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `studyboot`;

-- 2. 清理历史数据（可选）
SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS `dishes`;
DROP TABLE IF EXISTS `category`;
SET FOREIGN_KEY_CHECKS = 1;

-- 3. 创建分类表 (category)
CREATE TABLE `category` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '分类主键ID',
  `name` VARCHAR(255) NOT NULL COMMENT '分类名称',
  `type` INT NOT NULL COMMENT '分类类型：1-菜品分类，2-套餐分类',
  `sort` INT NOT NULL DEFAULT 0 COMMENT '展示排序',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜品分类表';

-- 4. 创建菜品表 (dishes)
CREATE TABLE `dishes` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '菜品主键ID',
  `name` VARCHAR(255) NOT NULL COMMENT '菜品名称',
  `price` DOUBLE NOT NULL COMMENT '对外售价',
  `cost_price` DOUBLE DEFAULT NULL COMMENT '内部进货成本',
  `description` VARCHAR(500) DEFAULT NULL COMMENT '菜品描述',
  `kitchen_note` VARCHAR(255) DEFAULT NULL COMMENT '后厨备忘说明',
  `category_id` BIGINT NOT NULL COMMENT '所属分类ID',
  PRIMARY KEY (`id`),
  KEY `idx_category_id` (`category_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜品明细表';

-- 5. 插入模拟分类数据
INSERT INTO `category` (`id`, `name`, `type`, `sort`, `create_time`, `update_time`) VALUES
(1, '川湘热炒', 1, 1, NOW(), NOW()),
(2, '精选粤菜', 1, 2, NOW(), NOW()),
(3, '养生靓汤', 1, 3, NOW(), NOW()),
(4, '主食点心', 1, 4, NOW(), NOW()),
(5, '特色饮品', 1, 5, NOW(), NOW()),
(6, '超值套餐', 2, 6, NOW(), NOW());

-- 6. 插入丰富菜品数据
INSERT INTO `dishes` (`id`, `name`, `price`, `cost_price`, `description`, `kitchen_note`, `category_id`) VALUES
-- 川湘热炒 (category_id = 1)
(1, '宫保鸡丁', 32.0, 13.5, '经典川菜，香辣带甜，酥脆花生与嫩滑鸡丁的绝妙融合', '花生出锅前放，保持香脆', 1),
(2, '麻婆豆腐', 22.0, 6.0, '麻辣鲜香，豆腐嫩滑如脂，牛肉末酥香可口', '出锅撒汉源顶级大红袍花椒粉', 1),
(3, '水煮牛肉', 58.0, 26.0, '牛肉片鲜嫩滑口，红油麻辣浓郁，底部垫有清脆豆芽', '蒜末、辣椒面淋九成热油激香', 1),
(4, '辣椒炒肉', 38.0, 16.0, '经典湘菜头牌，农家土猪肉配本地薄皮螺丝椒', '必须用纯正熟猪油大火爆炒出锅气', 1),
(5, '香辣辣子鸡', 45.0, 18.0, '在辣椒堆里找鸡肉，外酥里嫩，麻辣干香越嚼越香', '鸡丁炸至金黄微焦，火候要把控好', 1),

-- 精选粤菜 (category_id = 2)
(6, '广式明炉烧鸭', 48.0, 20.0, '皮脆肉嫩，油脂甘香，蘸上酸甜酸梅酱风味绝佳', '传统挂炉现烤，出炉30分钟内食用最佳', 2),
(7, '白切清远鸡', 56.0, 24.0, '皮爽肉滑，肉质紧实，原汁原味配沙姜蒜蓉酱', '三提三浸文火慢浸熟，出锅立刻浸冰水过冷', 2),
(8, '蜜汁黑叉烧', 42.0, 18.0, '精选梅头肉，肥瘦相间，外层裹满麦芽糖浓郁焦香', '出炉前刷二次麦芽糖回炉上色', 2),
(9, '顺德拆鱼羹', 36.0, 14.0, '鲜活草鱼拆骨留肉，汤清味浓，加入胜瓜丝与木耳丝', '鱼骨慢火煎香熬乳白浓汤，手工去刺', 2),

-- 养生靓汤 (category_id = 3)
(10, '茶树菇炖老鸭汤', 38.0, 15.0, '深山茶树菇搭配农家麻鸭，清热润燥，汤醇鲜美', '隔水慢炖2小时，少盐保持甘甜', 3),
(11, '西红柿鸡蛋汤', 18.0, 5.5, '现切熟透番茄爆炒出沙，蛋花如丝般细腻，酸甜开胃', '出锅淋少许纯芝麻香油与新鲜葱花', 3),
(12, '花胶乌鸡滋补汤', 68.0, 32.0, '深海黄花鱼胶搭配滋补乌鸡，胶质满满，浓稠顺滑', '花胶需提前低温泡发12小时，小火慢煨', 3),

-- 主食点心 (category_id = 4)
(13, '扬州金牌炒饭', 26.0, 8.0, '粒粒金黄包裹蛋液，手剥青虾仁、金华火腿与鲜青豆', '隔夜丝苗米饭，大火铁锅颠炒至米粒跳动', 4),
(14, '江南手工小笼包', 22.0, 7.5, '薄皮大馅十八个褶，一口爆出鲜浓肉汁', '现包现蒸，蒸箱定时整整8分钟出锅', 4),
(15, '招牌红烧牛肉面', 28.0, 11.0, '大块牛腩慢炖酥烂，搭配特制劲道手擀面与牛骨高汤', '牛骨汤底熬足6小时，加少许香菜与油泼辣子', 4),
(16, '爆浆黄金流沙包', 18.0, 6.0, '松软面皮包裹咸蛋黄奶黄流心馅，咸甜交织', '必须趁热掰开食用，防止馅料凝固', 4),

-- 特色饮品 (category_id = 5)
(17, '冰镇手熬杨梅汁', 12.0, 3.5, '仙居东魁杨梅慢火熬煮，酸甜解腻，佐餐解辣首选', '天然果肉熬制，无添加冰镇锁鲜', 5),
(18, '手打暴打柠檬茶', 15.0, 4.0, '精选广东香水柠檬大力手捶出香，搭配特级鸭屎香单丛茶底', '柠檬去籽手工捶打出香气，少糖少冰', 5),
(19, '招牌杨枝甘露', 20.0, 6.5, '新鲜熟芒果泥、浓郁椰浆、西柚果粒与Q弹西米', '冷藏出品，顶部铺满现切大块台农芒果丁', 5),

-- 超值套餐 (category_id = 6)
(20, '川味双人经典套餐', 88.0, 35.0, '包含：宫保鸡丁 + 麻婆豆腐 + 西红柿鸡蛋汤 + 2份五常米饭', '后厨优先排单，三道菜同时出餐', 6),
(21, '粤式单人尊享午餐', 45.0, 18.0, '包含：广式明炉烧鸭饭 + 茶树菇老火靓汤 + 冰镇柠檬茶', '配独家烧鸭酸梅酱与特调生抽淋汁', 6);

-- ===================================================
-- 常用 MySQL 学习练习 SQL 语句
-- ===================================================
-- 1. 多表联查 (JOIN)：查看每个菜品及其所属的分类名称
-- SELECT d.id, d.name AS 菜品名, d.price AS 售价, c.name AS 分类
-- FROM dishes d
-- LEFT JOIN category c ON d.category_id = c.id;

-- 2. 分组统计 (GROUP BY)：统计每个分类下有多少道菜品，以及平均售价
-- SELECT c.name AS 分类, COUNT(d.id) AS 菜品数量, ROUND(AVG(d.price), 2) AS 平均售价
-- FROM category c
-- LEFT JOIN dishes d ON c.id = d.category_id
-- GROUP BY c.id, c.name;

-- 3. 计算单品毛利润 (售价 - 成本)：
-- SELECT name AS 菜品, price AS 售价, cost_price AS 成本, (price - cost_price) AS 单品利润
-- FROM dishes
-- ORDER BY 单品利润 DESC;
