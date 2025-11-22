/*
 Navicat Premium Data Transfer

 Source Server         : test_app
 Source Server Type    : MySQL
 Source Server Version : 80019 (8.0.19)
 Source Host           : localhost:3306
 Source Schema         : abao_sport_checkin

 Target Server Type    : MySQL
 Target Server Version : 80019 (8.0.19)
 File Encoding         : 65001

 Date: 20/11/2025 21:31:46
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for banner
-- ----------------------------
DROP TABLE IF EXISTS `banner`;
CREATE TABLE `banner`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `title` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '标题',
  `image` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '图片地址',
  `link` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '链接',
  `sort` int NULL DEFAULT 0 COMMENT '排序',
  `status` int NULL DEFAULT 1 COMMENT '状态：0-禁用 1-启用',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '轮播图表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of banner
-- ----------------------------
INSERT INTO `banner` VALUES (1, '第一张图', '/uploads/7cbeed2d-ff7e-4252-8d6b-c3cd37b22015.png', '/666', 2, 1, '2025-11-16 21:03:16', '2025-11-16 21:03:28');
INSERT INTO `banner` VALUES (2, '第二张图', '/uploads/498f6624-0c3d-435d-894c-6b4e819bbc3c.png', '/777', 1, 1, '2025-11-16 21:03:42', '2025-11-16 21:27:32');
INSERT INTO `banner` VALUES (3, '第三张图', '/uploads/f7389eb9-f65a-4eab-96a9-414595343b86.png', '/888', 3, 1, '2025-11-16 21:03:57', '2025-11-16 21:03:57');
INSERT INTO `banner` VALUES (4, '第四张图', '/uploads/dea4a98c-c663-4547-b3e9-201039053e93.png', '/9999', 0, 1, '2025-11-16 21:27:54', '2025-11-16 21:27:54');
INSERT INTO `banner` VALUES (5, '第五张图', '/uploads/a4936573-0bcd-4a97-993c-a3e5aa65044d.png', '/5555', 1, 1, '2025-11-16 21:28:10', '2025-11-16 21:28:10');

-- ----------------------------
-- Table structure for challenge
-- ----------------------------
DROP TABLE IF EXISTS `challenge`;
CREATE TABLE `challenge`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `initiator_id` bigint NOT NULL COMMENT '发起人ID',
  `initiator_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '发起人名称',
  `receiver_id` bigint NOT NULL COMMENT '接收人ID',
  `receiver_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '接收人名称',
  `sport_type_id` bigint NOT NULL COMMENT '运动类型ID',
  `sport_type_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '运动类型名称',
  `target_duration` int NOT NULL COMMENT '目标时长（分钟）',
  `initiator_duration` int NULL DEFAULT NULL COMMENT '发起人完成时长',
  `receiver_duration` int NULL DEFAULT NULL COMMENT '接收人完成时长',
  `status` int NULL DEFAULT 0 COMMENT '状态：0-待接受 1-进行中 2-已完成 3-已取消',
  `start_time` datetime NULL DEFAULT NULL COMMENT '开始时间',
  `end_time` datetime NULL DEFAULT NULL COMMENT '结束时间',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_initiator_id`(`initiator_id` ASC) USING BTREE,
  INDEX `idx_receiver_id`(`receiver_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '挑战表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of challenge
-- ----------------------------
INSERT INTO `challenge` VALUES (1, 3, '运动达人1', 2, '我是测试1', 1, '跑步', 30, 30, 30, 2, '2025-11-17 00:16:43', '2025-11-17 00:37:55', '2025-11-17 00:16:42');
INSERT INTO `challenge` VALUES (2, 2, '我是测试1', 3, '运动达人1', 1, '跑步', 30, NULL, NULL, 0, '2025-11-17 00:38:24', NULL, '2025-11-17 00:38:23');

-- ----------------------------
-- Table structure for community_post
-- ----------------------------
DROP TABLE IF EXISTS `community_post`;
CREATE TABLE `community_post`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '用户名',
  `nickname` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '昵称',
  `avatar` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '头像',
  `sport_record_id` bigint NULL DEFAULT NULL COMMENT '关联的运动记录ID',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '帖子内容',
  `images` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '图片列表（JSON格式）',
  `visibility` int NULL DEFAULT 0 COMMENT '可见性：0-社区可见 1-仅好友可见',
  `like_count` int NULL DEFAULT 0 COMMENT '点赞数',
  `comment_count` int NULL DEFAULT 0 COMMENT '评论数',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_create_time`(`create_time` DESC) USING BTREE,
  INDEX `idx_visibility`(`visibility` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '社区帖子表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of community_post
-- ----------------------------
INSERT INTO `community_post` VALUES (1, 2, 'user', '我是测试1', NULL, 3, '来挑战我', NULL, 0, 1, 0, '2025-11-16 23:33:15', '2025-11-16 23:38:47');
INSERT INTO `community_post` VALUES (2, 2, 'user', '我是测试1', NULL, 3, '来挑战我', NULL, 0, 1, 1, '2025-11-16 23:34:06', '2025-11-16 23:35:25');
INSERT INTO `community_post` VALUES (3, 3, 'user001', '运动达人1', NULL, 12, '你真厉害', NULL, 0, 1, 0, '2025-11-16 23:46:54', '2025-11-17 00:00:35');
INSERT INTO `community_post` VALUES (4, 3, 'user001', '运动达人1', NULL, 11, '这个是好友可见\n', NULL, 1, 0, 0, '2025-11-16 23:47:22', '2025-11-16 23:47:22');
INSERT INTO `community_post` VALUES (5, 2, 'user', '我是测试1', NULL, 17, '哈公对公会撒娇活动时间看哈的', NULL, 0, 1, 0, '2025-11-16 23:54:07', '2025-11-17 00:42:11');
INSERT INTO `community_post` VALUES (6, 2, 'user', '我是测试1', '/uploads/cc7dbc13-3633-4d55-bb76-f9dcc7ce6c89.png', 19, '666', NULL, 0, 1, 1, '2025-11-17 01:02:04', '2025-11-17 01:02:13');

-- ----------------------------
-- Table structure for friend
-- ----------------------------
DROP TABLE IF EXISTS `friend`;
CREATE TABLE `friend`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `friend_id` bigint NOT NULL COMMENT '好友ID',
  `status` int NULL DEFAULT 0 COMMENT '状态：0-待确认 1-已同意 2-已拒绝',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_friend`(`user_id` ASC, `friend_id` ASC) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_friend_id`(`friend_id` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '好友关系表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of friend
-- ----------------------------
INSERT INTO `friend` VALUES (1, 2, 3, 1, '2025-11-17 00:15:10', '2025-11-17 00:16:26');
INSERT INTO `friend` VALUES (2, 2, 4, 0, '2025-11-17 00:35:26', '2025-11-17 00:35:26');
INSERT INTO `friend` VALUES (3, 2, 5, 0, '2025-11-17 01:02:48', '2025-11-17 01:02:48');

-- ----------------------------
-- Table structure for level_rule
-- ----------------------------
DROP TABLE IF EXISTS `level_rule`;
CREATE TABLE `level_rule`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `level` int NOT NULL COMMENT '等级',
  `level_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '等级名称',
  `min_points` int NOT NULL COMMENT '最低积分',
  `max_points` int NULL DEFAULT NULL COMMENT '最高积分（NULL表示无上限）',
  `icon` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '等级图标',
  `description` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '等级描述',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `level`(`level` ASC) USING BTREE,
  INDEX `idx_min_points`(`min_points` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '等级规则表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of level_rule
-- ----------------------------
INSERT INTO `level_rule` VALUES (1, 1, '运动新手', 0, 99, 'el-icon-star-off', '刚刚开始运动，加油！', '2025-11-16 23:07:58', '2025-11-16 23:07:58');
INSERT INTO `level_rule` VALUES (2, 2, '运动达人', 100, 499, 'el-icon-star-on', '已经养成运动习惯', '2025-11-16 23:07:58', '2025-11-16 23:07:58');
INSERT INTO `level_rule` VALUES (3, 3, '运动精英', 500, 999, 'el-icon-trophy', '运动能力突出', '2025-11-16 23:07:58', '2025-11-16 23:07:58');
INSERT INTO `level_rule` VALUES (4, 4, '运动大师', 1000, 1999, 'el-icon-medal', '运动水平很高', '2025-11-16 23:07:58', '2025-11-16 23:07:58');
INSERT INTO `level_rule` VALUES (5, 5, '运动王者', 2000, 4999, 'el-icon-crown', '运动界的王者', '2025-11-16 23:07:58', '2025-11-16 23:07:58');
INSERT INTO `level_rule` VALUES (6, 6, '运动传奇', 5000, NULL, 'el-icon-trophy-solid', '运动界的传奇人物', '2025-11-16 23:07:58', '2025-11-16 23:07:58');

-- ----------------------------
-- Table structure for news
-- ----------------------------
DROP TABLE IF EXISTS `news`;
CREATE TABLE `news`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '标题',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '内容',
  `cover` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '封面',
  `views` int NULL DEFAULT 0 COMMENT '浏览量',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `status` int NULL DEFAULT 1 COMMENT '状态：0-禁用 1-启用',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 9 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '新闻表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of news
-- ----------------------------
INSERT INTO `news` VALUES (1, '幼儿 体育游戏寓“动”于乐', '暑假期间，有的家长想和孩子一起运动、强身健体。但是需要特别注意的是，幼儿不适合模仿运动员进行长时间的力量或耐力练习，主要原因如下：第一，幼儿肌肉中所含水分较多，蛋白质、糖和无机盐含量较少，肌纤维细小，肌肉收缩力弱，易疲劳，因此不宜过多进行力量练习，负重练习还会加速骨化过早完成，影响身高发育；第二，静力性力量练习中常伴有的憋气会引起胸腔和腹腔内压力加大，回心血量减少，心输出量减少，“憋气”后反射性地呼气加深，这时胸内压和腹内压突然降低，回心血量增多，使心脏负荷加大；第三，幼儿胸廓狭小，呼吸肌力较弱、呼吸表浅，但新陈代谢旺盛，对氧的需求相对较多，呼吸频率较快，且对持续时间较长的运动适应能力较低，容易疲劳。\n\n因此，应尊重幼儿身心发展的规律和学习特点，将运动游戏作为幼儿进行体育运动的重要形式。\n\n3至4岁幼儿体育游戏应以模仿性和故事性为主。此年龄阶段体育游戏情节简单、角色单一、便于模仿，集体活动中常常所有人做同一动作。典型的游戏如“猫捉老鼠”，一般由一名教师扮演“老猫”，另一名教师扮演“鼠妈妈”，所有幼儿都扮演“小老鼠”，跟随教师做游戏。\n\n4至5岁幼儿体育游戏注重目的性、规则意识和社交互动性。此年龄段幼儿具有更强的空间知觉能力，开始对游戏的目的性和结果表现出一定的兴趣，注意力逐渐集中，使得幼儿能够更自觉地遵守游戏规则。通过多重角色扮演和情节发展的游戏，丰富幼儿的想象力的同时为他们提供与同伴进行互动和追逐的机会。\n\n5至6岁幼儿体育游戏以合作和竞争的集体游戏为主。此年龄阶段体育游戏情节和角色之间的关系更为复杂，往往需要幼儿克服一定的困难后，才能达到游戏的目的，游戏需设置一定的规则。如“老狼老狼几点了”，幼儿选择“老狼”角色，进行游戏活动，游戏中反应迅速的幼儿能轻松逃掉，而动作稍慢的幼儿就会被捉。被捉到的“小羊”会被老狼送到“狼窝”，其他“小羊”则想办法去营救。', '/uploads/5e9efeab-60ea-4e02-b90e-11b0e97406fb.png', 0, '2025-11-16 21:07:24', '2025-11-16 21:10:55', 1);
INSERT INTO `news` VALUES (2, '青少年 运动帮助提升注意力', '在快节奏、高科技的现代生活中，注意力不集中成为困扰青少年的问题。老师和家长常会说，学生和孩子的注意力不够集中。那么，有没有一种简单而有效的方法来提升注意力呢？答案是肯定的，那就是运动。\n\n在运动过程中，需要集中注意力。注意力的锻炼可以迁移到日常生活和学习中。例如打篮球时，需要时刻关注球的位置、队友的动作和对手的动向等，高度的专注力可以锻炼并提高儿童的注意力水平。当儿童在学习中面临需要集中注意力的任务时，他们就能够更加专注和高效地完成这些任务。\n\n运动还能够培养儿童的自律性和毅力。在运动中，儿童需要克服困难和挑战，不断地调整自己的状态，以达到最佳表现。这种经历能够帮助他们增强自信心，养成坚持不懈的好习惯，从而在学习和生活中更加专注和自律。\n\n作为老师或者家长应该积极鼓励学生、孩子参与运动、坚持运动，让他们茁壮成长。那么，哪些运动对提升儿童的注意力最有效呢？其实，多种类型的运动都有其益处，有氧运动如跑步、游泳可以增强心肺功能，提高血液循环，从而给大脑带来更多的氧气和养分；团队运动，如足球、篮球能教会孩子们团队合作和社交技能，同时是一种很好的注意力训练。此外，瑜伽和太极拳这类需要专注和平衡的运动，也能帮助孩子们提高注意力。国际象棋等智力体育项目需要深度思考，可以训练孩子在复杂情况下保持专注和冷静。', '/uploads/6651bb36-f5fe-469d-b0c3-5852b7eb03e3.png', 2, '2025-11-16 21:07:42', '2025-11-16 22:18:38', 1);
INSERT INTO `news` VALUES (3, '成年人 健康跑量达标才有效', '根据世界卫生组织相关运动指南，成年人每周至少进行150至300分钟中等强度运动，或者75至150分钟高强度运动，或者等量的中等强度与高强度运动的组合。\n\n对于成年人来说，坚持运动的健康收益主要体现在改善肥胖状态，促进心血管健康，降低慢病风险，减少焦虑和抑郁情绪，提升睡眠质量等。如果按推荐量进行运动安排，每周健步走或慢跑5次，每次30分钟，或者每周跑步3次，每次25分钟左右就能够达到最低运动量。\n\n对于运动强度的判断，可以根据自身在运动中的感受和反应来进行简单的判断，例如中等强度运动是指运动时呼吸心跳加快、身体微微出汗，但运动时可以说话，健步走或慢跑就是典型的中等强度运动；而高等强度运动是指运动时呼吸心跳显著加快，大量出汗，运动时无法自如说话或者只能偶尔说话。从一般意义上说，跑步就是高等强度运动。\n\n以跑步为例，大家可以这样计算：每周积累75分钟跑步，这是最低水平的运动，就能带来积极的健康价值，也即每周跑步3次，每次25分钟左右，大约3至4公里，就足够有益健康。每周跑步10至12公里，月跑量40至50公里，是保持健康所需要的最低运动量。\n\n需要注意的是，初跑者应当根据身体适应情况循序渐进地增加跑量，再让自己的月跑量达到40至50公里，一定不能急于求成。同时，初跑者也要特别注意跑步前的热身和跑步后的放松，有助于身体快速恢复、预防运动损伤。', '/uploads/a1949239-f4ee-4e96-9f0d-2e87d7558c7e.png', 0, '2025-11-16 21:07:53', '2025-11-16 21:10:37', 1);
INSERT INTO `news` VALUES (4, '老年人 规律锻炼延缓肌肉力量衰退', '力量是人体肌肉在运动中克服内部和外部阻力做功的能力。18至30岁，人体肌肉成分比例和力量保持着一生最好的状态。过了这个时期，肌肉开始走下坡路，每10年可能流失3%至10%的肌肉。尤其是不经常运动的人，肌肉衰退更快，老年人力量下降，直观表现是肌肉围度下降、体积减少，微观表现是运动单位和运动神经元数量的萎缩和减少。肌肉力量的增龄性减退，导致老年人身体出现功能受限甚至失能。\n\n老年人肌肉力量衰退对健康的危害主要表现在几个方面。首先，肌肉是人体最大的能量消耗器官，肌力衰退意味着肌肉体积减少，导致人体代谢率降低和能量消耗减少，最终可能引发超重和肥胖；其次，肌肉力量衰退会降低对身体器官的保护，从而增加疼痛和受伤风险；第三，肌肉力量不足、肌肉体积的减少会使糖尿病、骨质疏松等慢性病风险增加；最后，肌肉力量不足使生活中的动作，如起身、行走等不顺畅，平衡和协调能力下降，增加跌倒风险，严重影响日常生活质量。因此，保持良好的肌肉力量对老年人的健康至关重要。\n\n除了定期健康评估和监测、摄入充足的优质蛋白和保持良好的睡眠外，规律的力量练习是延缓老年人肌肉力量衰退的重要措施。\n\n规律力量练习能在一定程度上保持老年人肌肉体积和质量。建议以腿部、胸部、背部、腰腹等大肌肉群练习为主，每周进行2至3次，每个大肌肉群至少间隔一天再进行下次锻炼，保障肌肉得到充分的恢复。老年人力量练习重在循序渐进，从极低到低强度练习，多重复次数（如10至15次/组），练习1组开始。适应一段时间后再增加强度，重复8至12次/组，练习2至3组，组间休息2至3分钟。不必追求增加练习强度，坚持运动即可。必要时寻求专业的运动康复师或健身教练，确保锻炼的安全性和有效性。\n\n需要提醒的是，除了规律的力量练习，老年人尽量保持活跃的生活方式，如散步和家务等，避免久坐，同时增加平衡性训练，如金鸡独立、“不倒翁”练习等，有助于肌肉骨骼健康，减少跌倒风险。（专业知识来源：国家体育总局体育科学研究所研究员徐建方、中国科学院心理研究所研究员魏高峡、北京体育职业学院研究员安江红、南京体育学院教授戴剑松、长沙师范学院教授陈捷）（转自8月14日《中国体育报》06版）', '/uploads/b95831c0-cfaf-43b4-8450-f4202ac91996.png', 1, '2025-11-16 21:08:04', '2025-11-17 01:01:39', 1);
INSERT INTO `news` VALUES (6, '第五条新闻', '我这个很希望美女来观看', '/uploads/94ea8533-a4ad-4c7a-926c-ef064a2b1b0f.png', 2, '2025-11-16 21:44:16', '2025-11-17 01:01:37', 1);
INSERT INTO `news` VALUES (7, '第六个', '大大撒打算', '/uploads/f9df28da-bd18-40b6-bc55-05c7e1299d6f.png', 1, '2025-11-16 21:44:27', '2025-11-17 01:01:36', 1);
INSERT INTO `news` VALUES (8, '第七个', '大萨达是大', '/uploads/fb2c65c1-24e2-4e10-a1d3-2cdadfc4c6ea.png', 7, '2025-11-16 21:44:37', '2025-11-20 21:27:55', 1);

-- ----------------------------
-- Table structure for notice
-- ----------------------------
DROP TABLE IF EXISTS `notice`;
CREATE TABLE `notice`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '标题',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '内容',
  `type` int NULL DEFAULT 0 COMMENT '类型：0-系统公告 1-活动通知',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `status` int NULL DEFAULT 1 COMMENT '状态：0-禁用 1-启用',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '公告表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of notice
-- ----------------------------
INSERT INTO `notice` VALUES (1, '第一版本重磅升级', '本系统即将发布最新的1.0.0版本 ,欢迎大家使用', 0, '2025-11-16 21:09:36', '2025-11-16 21:09:36', 1);
INSERT INTO `notice` VALUES (2, '我表弟结婚', '表弟结婚, 欢迎大家来参加婚礼', 1, '2025-11-16 21:10:00', '2025-11-16 21:10:00', 1);
INSERT INTO `notice` VALUES (3, '这个是测试数据', '这个是测试数据这个是测试数据这个是测试数据这个是测试数据这个是测试数据这个是测试数据', 0, '2025-11-16 21:10:11', '2025-11-16 21:10:11', 0);

-- ----------------------------
-- Table structure for points
-- ----------------------------
DROP TABLE IF EXISTS `points`;
CREATE TABLE `points`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '用户名',
  `points` int NULL DEFAULT 0 COMMENT '总积分',
  `level` int NULL DEFAULT 1 COMMENT '等级',
  `today_points` int NULL DEFAULT 0 COMMENT '今日积分',
  `week_points` int NULL DEFAULT 0 COMMENT '本周积分',
  `month_points` int NULL DEFAULT 0 COMMENT '本月积分',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_points`(`points` DESC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '积分排行榜表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of points
-- ----------------------------
INSERT INTO `points` VALUES (1, 2, 'user', 3140, 5, 3090, 0, 0, '2025-11-17 01:01:52');
INSERT INTO `points` VALUES (2, 3, 'user001', 290, 2, 90, 0, 0, '2025-11-17 00:37:55');
INSERT INTO `points` VALUES (3, 4, 'user002', 140, 2, 60, 0, 0, '2025-11-16 23:17:57');
INSERT INTO `points` VALUES (4, 5, 'user003', 350, 2, 30, 0, 0, '2025-11-16 23:18:14');
INSERT INTO `points` VALUES (5, 6, 'user004', 125, 2, 30, 0, 0, '2025-11-16 23:18:29');

-- ----------------------------
-- Table structure for points_record
-- ----------------------------
DROP TABLE IF EXISTS `points_record`;
CREATE TABLE `points_record`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `points` int NOT NULL COMMENT '积分变化',
  `type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '类型：sport-运动获得, challenge-挑战获得, exchange-兑换消耗',
  `description` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '描述',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 15 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '积分记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of points_record
-- ----------------------------
INSERT INTO `points_record` VALUES (1, 2, 30, 'sport', '运动打卡获得积分', '2025-11-16 21:30:45');
INSERT INTO `points_record` VALUES (2, 2, 20, 'sport', '运动打卡获得积分', '2025-11-16 22:19:21');
INSERT INTO `points_record` VALUES (3, 3, 30, 'sport', '运动打卡获得积分', '2025-11-16 22:57:44');
INSERT INTO `points_record` VALUES (4, 3, 30, 'sport', '运动打卡获得积分', '2025-11-16 22:59:25');
INSERT INTO `points_record` VALUES (5, 3, 30, 'sport', '运动打卡获得积分', '2025-11-16 23:01:17');
INSERT INTO `points_record` VALUES (6, 4, 30, 'sport', '运动打卡获得积分', '2025-11-16 23:17:44');
INSERT INTO `points_record` VALUES (7, 4, 30, 'sport', '运动打卡获得积分', '2025-11-16 23:17:57');
INSERT INTO `points_record` VALUES (8, 5, 30, 'sport', '运动打卡获得积分', '2025-11-16 23:18:14');
INSERT INTO `points_record` VALUES (9, 6, 30, 'sport', '运动打卡获得积分', '2025-11-16 23:18:29');
INSERT INTO `points_record` VALUES (10, 2, 3000, 'sport', '运动打卡获得积分', '2025-11-16 23:53:44');
INSERT INTO `points_record` VALUES (11, 3, 50, 'challenge', '挑战完成获得积分', '2025-11-17 00:37:55');
INSERT INTO `points_record` VALUES (12, 2, 50, 'challenge', '挑战完成获得积分', '2025-11-17 00:37:55');
INSERT INTO `points_record` VALUES (13, 2, 10, 'sport', '运动打卡获得积分', '2025-11-17 01:00:30');
INSERT INTO `points_record` VALUES (14, 2, 30, 'sport', '运动打卡获得积分', '2025-11-17 01:01:52');

-- ----------------------------
-- Table structure for post_comment
-- ----------------------------
DROP TABLE IF EXISTS `post_comment`;
CREATE TABLE `post_comment`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `post_id` bigint NOT NULL COMMENT '帖子ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '用户名',
  `nickname` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '昵称',
  `avatar` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '头像',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '评论内容',
  `parent_id` bigint NULL DEFAULT NULL COMMENT '父评论ID（用于回复）',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_post_id`(`post_id` ASC) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_parent_id`(`parent_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '帖子评论表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of post_comment
-- ----------------------------
INSERT INTO `post_comment` VALUES (1, 2, 2, 'user', '我是测试1', NULL, '你这么牛逼?', NULL, '2025-11-16 23:35:17');
INSERT INTO `post_comment` VALUES (2, 6, 2, 'user', '我是测试1', '/uploads/cc7dbc13-3633-4d55-bb76-f9dcc7ce6c89.png', '666', NULL, '2025-11-17 01:02:13');

-- ----------------------------
-- Table structure for post_like
-- ----------------------------
DROP TABLE IF EXISTS `post_like`;
CREATE TABLE `post_like`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `post_id` bigint NOT NULL COMMENT '帖子ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_post_user`(`post_id` ASC, `user_id` ASC) USING BTREE,
  INDEX `idx_post_id`(`post_id` ASC) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 8 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '帖子点赞表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of post_like
-- ----------------------------
INSERT INTO `post_like` VALUES (2, 2, 2, '2025-11-16 23:35:25');
INSERT INTO `post_like` VALUES (3, 1, 2, '2025-11-16 23:38:47');
INSERT INTO `post_like` VALUES (5, 3, 2, '2025-11-17 00:00:35');
INSERT INTO `post_like` VALUES (6, 5, 2, '2025-11-17 00:42:11');
INSERT INTO `post_like` VALUES (7, 6, 2, '2025-11-17 01:02:08');

-- ----------------------------
-- Table structure for sport_record
-- ----------------------------
DROP TABLE IF EXISTS `sport_record`;
CREATE TABLE `sport_record`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `sport_type_id` bigint NOT NULL COMMENT '运动类型ID',
  `sport_type_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '运动类型名称',
  `duration` int NOT NULL COMMENT '运动时长（分钟）',
  `calories` int NULL DEFAULT 0 COMMENT '消耗卡路里',
  `points` int NULL DEFAULT 0 COMMENT '获得积分',
  `checkin_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '打卡时间',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '备注',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_checkin_time`(`checkin_time` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 20 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '运动记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sport_record
-- ----------------------------
INSERT INTO `sport_record` VALUES (3, 2, 1, '跑步', 30, 300, 30, '2025-11-16 21:30:45', '666666', '2025-11-16 21:30:45');
INSERT INTO `sport_record` VALUES (4, 2, 2, '骑行', 20, 160, 20, '2025-11-15 22:19:21', '66666', '2025-11-15 22:19:48');
INSERT INTO `sport_record` VALUES (5, 2, 2, '骑行', 20, 160, 20, '2025-11-14 22:19:21', '66666', '2025-11-15 22:19:48');
INSERT INTO `sport_record` VALUES (6, 2, 2, '骑行', 20, 160, 20, '2025-11-13 22:19:21', '66666', '2025-11-15 22:19:48');
INSERT INTO `sport_record` VALUES (7, 2, 2, '骑行', 20, 160, 20, '2025-11-13 22:19:21', '66666', '2025-11-15 22:19:48');
INSERT INTO `sport_record` VALUES (8, 2, 2, '骑行', 20, 160, 20, '2025-11-12 22:19:21', '66666', '2025-11-15 22:19:48');
INSERT INTO `sport_record` VALUES (9, 2, 2, '骑行', 20, 160, 20, '2025-11-12 22:19:21', '66666', '2025-11-15 22:19:48');
INSERT INTO `sport_record` VALUES (10, 3, 2, '骑行', 30, 240, 30, '2025-11-16 22:57:44', '', '2025-11-16 22:57:44');
INSERT INTO `sport_record` VALUES (11, 3, 7, '羽毛球', 30, 210, 30, '2025-11-16 22:59:25', '的撒的撒', '2025-11-16 22:59:25');
INSERT INTO `sport_record` VALUES (12, 3, 4, '健身', 30, 270, 30, '2025-11-16 23:01:18', '是', '2025-11-16 23:01:17');
INSERT INTO `sport_record` VALUES (13, 4, 2, '骑行', 30, 240, 30, '2025-11-16 23:17:45', '', '2025-11-16 23:17:44');
INSERT INTO `sport_record` VALUES (14, 4, 6, '篮球', 30, 330, 30, '2025-11-16 23:17:57', '大大的', '2025-11-16 23:17:57');
INSERT INTO `sport_record` VALUES (15, 5, 6, '篮球', 30, 330, 30, '2025-11-16 23:18:14', '大萨达', '2025-11-16 23:18:14');
INSERT INTO `sport_record` VALUES (16, 6, 7, '羽毛球', 30, 210, 30, '2025-11-16 23:18:30', '', '2025-11-16 23:18:29');
INSERT INTO `sport_record` VALUES (17, 2, 1, '跑步', 30, 300, 3000, '2025-11-16 23:53:45', '请求', '2025-11-16 23:53:44');
INSERT INTO `sport_record` VALUES (18, 2, 6, '篮球', 10, 110, 10, '2025-11-17 01:00:31', '', '2025-11-17 01:00:30');
INSERT INTO `sport_record` VALUES (19, 2, 4, '健身', 30, 270, 30, '2025-11-17 01:01:53', '', '2025-11-17 01:01:52');

-- ----------------------------
-- Table structure for sport_type
-- ----------------------------
DROP TABLE IF EXISTS `sport_type`;
CREATE TABLE `sport_type`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '运动类型名称',
  `icon` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '图标',
  `description` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '描述',
  `calories_per_minute` int NULL DEFAULT 0 COMMENT '每分钟消耗卡路里',
  `points_per_minute` int NULL DEFAULT 1 COMMENT '每分钟获得积分',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `status` int NULL DEFAULT 1 COMMENT '状态：0-禁用 1-启用',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 9 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '运动类型表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sport_type
-- ----------------------------
INSERT INTO `sport_type` VALUES (1, '跑步', 'el-icon-coordinate ', '慢跑、快跑等跑步运动', 10, 100, '2025-11-16 20:49:55', '2025-11-16 23:53:21', 1);
INSERT INTO `sport_type` VALUES (2, '骑行', 'el-icon-bicycle', '自行车骑行运动', 8, 1, '2025-11-16 20:49:55', '2025-11-16 20:49:55', 1);
INSERT INTO `sport_type` VALUES (3, '游泳', 'el-icon-goblet', '游泳运动', 12, 1, '2025-11-16 20:49:55', '2025-11-16 21:02:15', 1);
INSERT INTO `sport_type` VALUES (4, '健身', 'el-icon-mic', '力量训练、器械训练', 9, 1, '2025-11-16 20:49:55', '2025-11-16 21:12:15', 1);
INSERT INTO `sport_type` VALUES (5, '瑜伽', 'el-icon-house', '瑜伽、普拉提等', 5, 1, '2025-11-16 20:49:55', '2025-11-16 21:12:55', 1);
INSERT INTO `sport_type` VALUES (6, '篮球', 'el-icon-basketball', '篮球运动', 11, 1, '2025-11-16 20:49:55', '2025-11-16 20:49:55', 1);
INSERT INTO `sport_type` VALUES (7, '羽毛球', 'el-icon-search', '羽毛球运动', 7, 1, '2025-11-16 20:49:55', '2025-11-16 21:13:07', 1);
INSERT INTO `sport_type` VALUES (8, '乒乓球', 'el-icon-male', '乒乓球运动', 6, 1, '2025-11-16 20:49:55', '2025-11-16 21:13:26', 1);

-- ----------------------------
-- Table structure for user
-- ----------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '用户名',
  `password` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '密码',
  `nickname` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '昵称',
  `avatar` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '头像',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '手机号',
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '邮箱',
  `role` int NULL DEFAULT 0 COMMENT '角色：0-用户 1-管理员',
  `points` int NULL DEFAULT 0 COMMENT '积分',
  `level` int NULL DEFAULT 1 COMMENT '等级',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `status` int NULL DEFAULT 1 COMMENT '状态：0-禁用 1-启用',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `username`(`username` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 76 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user
-- ----------------------------
INSERT INTO `user` VALUES (1, 'admin', '123456', '管理员', '/uploads/5a1b1375-8fa2-4b13-96be-1d6be5b1733a.png', '13053025350', '1657601603@qq.com', 1, 0, 1, '2025-11-16 20:49:55', '2025-11-16 23:38:00', 1);
INSERT INTO `user` VALUES (2, 'user', '123456', '我是测试1', '/uploads/cc7dbc13-3633-4d55-bb76-f9dcc7ce6c89.png', '18792051269', '18792051269@qq.com', NULL, 3140, NULL, '2025-11-16 21:21:37', '2025-11-17 01:01:52', 1);
INSERT INTO `user` VALUES (3, 'user001', '123456', '运动达人1', '/uploads/c99e8c36-9d80-402f-8f0a-56fccd198da6.png', '13800001001', 'user001@qq.com', 0, 290, 2, '2025-11-15 21:30:00', '2025-11-17 00:37:55', 1);
INSERT INTO `user` VALUES (4, 'user002', '123456', '健身爱好者', '/uploads/c99e8c36-9d80-402f-8f0a-56fccd198da6.png', '13800001002', 'user002@qq.com', 0, 140, 1, '2025-11-14 21:31:00', '2025-11-17 00:41:53', 1);
INSERT INTO `user` VALUES (5, 'user003', '123456', '跑步小王子', '/uploads/c99e8c36-9d80-402f-8f0a-56fccd198da6.png', '13800001003', 'user003@qq.com', 0, 350, 3, '2025-11-15 21:32:00', '2025-11-17 00:41:53', 1);
INSERT INTO `user` VALUES (6, 'user004', '123456', '瑜伽女神', '/uploads/c99e8c36-9d80-402f-8f0a-56fccd198da6.png', '13800001004', 'user004@qq.com', 0, 125, 1, '2025-11-14 21:33:00', '2025-11-17 00:41:53', 1);
INSERT INTO `user` VALUES (7, 'user005', '123456', '篮球高手', '/uploads/c99e8c36-9d80-402f-8f0a-56fccd198da6.png', '13800001005', 'user005@qq.com', 0, 450, 4, '2025-11-12 21:34:00', '2025-11-17 00:41:53', 1);
INSERT INTO `user` VALUES (8, 'user006', '123456', '游泳健将', '/uploads/c99e8c36-9d80-402f-8f0a-56fccd198da6.png', '13800001006', 'user006@qq.com', 0, 280, 3, '2025-11-16 21:35:00', '2025-11-17 00:41:53', 1);
INSERT INTO `user` VALUES (9, 'user007', '123456', '骑行爱好者', '/uploads/c99e8c36-9d80-402f-8f0a-56fccd198da6.png', '13800001007', 'user007@qq.com', 0, 120, 2, '2025-11-04 21:36:00', '2025-11-17 00:41:53', 1);
INSERT INTO `user` VALUES (10, 'user008', '123456', '羽毛球达人', '/uploads/c99e8c36-9d80-402f-8f0a-56fccd198da6.png', '13800001008', 'user008@qq.com', 0, 200, 2, '2025-11-11 21:37:00', '2025-11-17 00:41:53', 1);
INSERT INTO `user` VALUES (11, 'user009', '123456', '乒乓球高手', '/uploads/c99e8c36-9d80-402f-8f0a-56fccd198da6.png', '13800001009', 'user009@qq.com', 0, 65, 1, '2025-11-14 21:38:00', '2025-11-17 00:41:53', 1);
INSERT INTO `user` VALUES (12, 'user010', '123456', '运动新手', '/uploads/c99e8c36-9d80-402f-8f0a-56fccd198da6.png', '13800001010', 'user010@qq.com', 0, 25, 1, '2025-11-12 21:39:00', '2025-11-17 00:41:53', 1);

SET FOREIGN_KEY_CHECKS = 1;
