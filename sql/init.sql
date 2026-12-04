-- ============================================================
-- P3R 官方网站 —— 建库建表脚本（B 档：图鉴 + 收藏 + 留言 + 后台）
--
-- 执行方式（本机便携版 MySQL，root 的密码是 root）：
--   D:\gulimall-tools\mysql-8.0.29-winx64\bin\mysql.exe -uroot -proot -e "source C:/Users/20859/Desktop/p3r/sql/init.sql"
--
-- 重复执行是安全的：库用 IF NOT EXISTS，表会先删后建。
-- 注意这里刻意不写 DROP DATABASE。
-- ============================================================

CREATE DATABASE IF NOT EXISTS `p3r`
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_0900_ai_ci;

USE `p3r`;

-- 有外键，先删子表再删父表
DROP TABLE IF EXISTS `favorite`;
DROP TABLE IF EXISTS `message`;
DROP TABLE IF EXISTS `character_info`;
DROP TABLE IF EXISTS `music`;
DROP TABLE IF EXISTS `user`;


-- ------------------------------------------------------------
-- 用户表
-- ------------------------------------------------------------
CREATE TABLE `user` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT  COMMENT '用户ID',
    `username`    VARCHAR(50)  NOT NULL                 COMMENT '登录名',
    `password`    VARCHAR(100) NOT NULL                 COMMENT '密码密文（BCrypt，固定60字符）',
    `nickname`    VARCHAR(50)  NOT NULL                 COMMENT '显示昵称',
    `role`        VARCHAR(20)  NOT NULL DEFAULT 'USER'  COMMENT '角色：USER 普通用户 / ADMIN 管理员',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`) COMMENT '登录名唯一'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';


-- ------------------------------------------------------------
-- 角色图鉴表
-- ------------------------------------------------------------
CREATE TABLE `character_info` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT  COMMENT '角色ID',
    `name`        VARCHAR(50)  NOT NULL                 COMMENT '角色名',
    `codename`    VARCHAR(50)  DEFAULT NULL             COMMENT '代号',
    `arcana`      VARCHAR(50)  DEFAULT NULL             COMMENT '阿尔卡那',
    `description` VARCHAR(500) NOT NULL                 COMMENT '角色介绍',
    `image_url`   VARCHAR(200) DEFAULT NULL             COMMENT '立绘路径（static 下的相对路径）',
    `sort`        INT          NOT NULL DEFAULT 0       COMMENT '显示顺序，越小越靠前',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_name` (`name`) COMMENT '按名字搜索用'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色图鉴表';


-- ------------------------------------------------------------
-- 歌曲表
-- ------------------------------------------------------------
CREATE TABLE `music` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT  COMMENT '歌曲ID',
    `title`       VARCHAR(100) NOT NULL                 COMMENT '歌曲名',
    `artist`      VARCHAR(100) DEFAULT NULL             COMMENT '歌手/来源',
    `file_path`   VARCHAR(200) NOT NULL                 COMMENT '音频路径（static 下的相对路径）',
    `description` VARCHAR(500) DEFAULT NULL             COMMENT '简介',
    `sort`        INT          NOT NULL DEFAULT 0       COMMENT '显示顺序，越小越靠前',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='歌曲表';


-- ------------------------------------------------------------
-- 收藏表（歌曲和角色共用一张表，用 type 区分）
-- ------------------------------------------------------------
CREATE TABLE `favorite` (
    `id`          BIGINT      NOT NULL AUTO_INCREMENT  COMMENT '收藏ID',
    `user_id`     BIGINT      NOT NULL                 COMMENT '收藏人',
    `type`        VARCHAR(20) NOT NULL                 COMMENT '类型：SONG 歌曲 / CHARACTER 角色',
    `target_id`   BIGINT      NOT NULL                 COMMENT '被收藏对象的ID（music.id 或 character_info.id）',
    `create_time` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_type_target` (`user_id`, `type`, `target_id`) COMMENT '同一用户同一对象只能收藏一次',
    KEY `idx_user_id` (`user_id`),
    CONSTRAINT `fk_favorite_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收藏表';


-- ------------------------------------------------------------
-- 留言表
-- ------------------------------------------------------------
CREATE TABLE `message` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT  COMMENT '留言ID',
    `user_id`     BIGINT       NOT NULL                 COMMENT '作者用户ID',
    `nickname`    VARCHAR(50)  NOT NULL                 COMMENT '作者昵称（冗余一份，列表面板免联表）',
    `content`     VARCHAR(200) NOT NULL                 COMMENT '留言内容（页面限100字，库里留一倍余量）',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '留言时间',
    PRIMARY KEY (`id`),
    KEY `idx_create_time` (`create_time`) COMMENT '按时间倒序分页用',
    KEY `idx_user_id` (`user_id`)         COMMENT '按作者筛选用',
    CONSTRAINT `fk_message_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='留言表';


-- ------------------------------------------------------------
-- 默认管理员账号：admin / admin123
-- 密码存的是 BCrypt 密文，登录后台管理页后请自行修改密码
-- ------------------------------------------------------------
INSERT INTO `user` (`username`, `password`, `nickname`, `role`) VALUES
('admin', '$2a$10$m0awuraAhlfZFmbtTDWl0.oMR1B83es4d0jaJ4Yq9cJ.1SZK6fVT.', '管理员', 'ADMIN');

-- 5 条测试用户（密码均为 123456），答辩演示用
INSERT INTO `user` (`username`, `password`, `nickname`, `role`) VALUES
('test1', '$2a$10$7anz/RvGoGVTYS8ZLCos1ezUw2I31/afnaRPSAQd98rV7CJKDfZ/O', '玩家一号', 'USER'),
('test2', '$2a$10$7anz/RvGoGVTYS8ZLCos1ezUw2I31/afnaRPSAQd98rV7CJKDfZ/O', '玩家二号', 'USER'),
('test3', '$2a$10$7anz/RvGoGVTYS8ZLCos1ezUw2I31/afnaRPSAQd98rV7CJKDfZ/O', '玩家三号', 'USER'),
('test4', '$2a$10$7anz/RvGoGVTYS8ZLCos1ezUw2I31/afnaRPSAQd98rV7CJKDfZ/O', '玩家四号', 'USER'),
('test5', '$2a$10$7anz/RvGoGVTYS8ZLCos1ezUw2I31/afnaRPSAQd98rV7CJKDfZ/O', '玩家五号', 'USER');


-- ------------------------------------------------------------
-- 歌曲种子数据（文件名和显示名取自前端播放器）
-- ------------------------------------------------------------
INSERT INTO `music` (`title`, `artist`, `file_path`, `sort`) VALUES
('Color Your Night', 'YukiAmmy', 'music/01_color_your_night.mp3', 1),
('Want To Be Close -Reload-', 'Atlus Sound Team', 'music/03_want_to_be_close.mp3', 2),
('When The Moon''s Reaching Out Stars', 'MajiNeko (Cover)', 'music/04_moons_reaching_cover.mp3', 3),
('It''s Going Down Now', 'YukiAmmy', 'music/05_its_going_down_now.mp3', 4),
('Mass Destruction -Reload-', 'YukiAmmy', 'music/06_mass_destruction.mp3', 5),
('When The Moon''s Reaching Out Stars -Reload-', 'YukiAmmy', 'music/07_moons_reaching_stars.mp3', 6);


-- ------------------------------------------------------------
-- 角色图鉴种子数据（名字、档案、立绘取自站内现有的角色区与详情弹窗）
-- ------------------------------------------------------------
INSERT INTO `character_info` (`name`, `codename`, `arcana`, `description`, `image_url`, `sort`) VALUES
('主人公', 'Hero', '愚者', '春天開始轉入月光館學園高中部的高中二年級生。\n年幼時住在港區，過了約10年重歸此地。\n人格面具的能力突然覺醒，被招募進入\n特別課外活動部（S.E.E.S.）。\n首次覺醒的人格面具為俄耳甫斯。\n但只有他具有可持有複數人格面具的特殊能力。\nCV：石田彰', 'resources/img/top/character1_badbd990dcbabe1f25c22de113f772a0.webp', 1),
('岳羽由加莉', 'Yukari', '恋人', '月光館學園高中部二年級生，主人公的同班同學。\n因活潑開朗的個性與秀麗的外貌，在校內很受歡迎，不過也有不服輸和冷酷的一面。\n以人格面具操控者的身分加入S.E.E.S.，\n和沒有實戰經驗的主人公一起遭到異形怪物襲擊，\n成為站上前線的契機。\n隸屬於弓道社，戰鬥中使用武器為弓箭。\n專用人格面具為伊俄。\n擅長使用疾風屬性技能與恢復技能。\nCV：豊口めぐみ', 'resources/img/top/character2_35a3dc87ea1a02e2e3d6397d46e1cbf9.webp', 2),
('伊織順平', 'Junpei', '魔术师', '主人公與由加莉的同班同學。\n人格面具能力覺醒的時間比剛轉學過來的主人公稍晚。\n住進巖戶台宿舍分館後加入了S.E.E.S.。\n溝通能力很好，是團隊中的開心果。\n但有時候會因為太過得意忘形\n而受到由加莉冷酷的對待。\n戰鬥中使用武器為大劍。\n專用人格面具為赫密斯。\n擅長使用物理攻擊技能與火焰屬性技能。\nCV：鳥海浩輔', 'resources/img/top/character3_cd155bb1faff87558813a0054f0f9436.webp', 3),
('真田明彥', 'Akihiko', '星', '月光館學園高中部三年級生，S.E.E.S.的創始成員。\n拳擊社的主將，文武雙全。在校內也有許多粉絲。\n雖然是嚴以律己的性格，但也有著頑固且腦筋轉不過來的一面。\n過去與陰影戰鬥時雖因受傷而療養了一陣子，\n但又再次回到前線。\n活用自身擅長的拳擊技巧，在戰鬥中揮舞著拳頭作戰。\n專用人格面具為波呂狄烏刻斯。\n擅長使用物理攻擊技能與電擊屬性技能。\nCV：緑川光', 'resources/img/top/character4_b11ad41cb7a01fef1d40aeb65d002471.webp', 4),
('桐条美鶴', 'Mitsuru', '女帝', '世界屈指可數的大型企業「桐条集團」社長的千金。月光館學園高中部\n三年級生，擔任學生會長的職務。此外也在S.E.E.S.擔任帶領與負責整合\n主人公一行人的角色。\n個性認真、喜歡按照規則行事，而且又是資優生，在各方面都十分活躍。\n另外，由於在特殊的環境下成長，多少有點不諳世事，\n偶爾會因突發的舉動而使周遭感到驚訝。\n她同時也擔任西洋劍社的社長，在戰鬥中使用單手劍。\n專用人格面具為彭忒西勒亞。\n擅長使用冰凍技能與恢復屬性技能。\nCV：田中理恵', 'resources/img/top/character5_fa07d2d06f3925eea4af9a91937506ba.webp', 5),
('山岸風花', 'Fuka', '女教皇', '和主人公一樣都是月光館學園高中部二年級生。\n性格穩重且內向。由於也有比較怯懦的一面，\n因此有時會成為被霸凌的對象。\n因某個契機被關在影時間中，被主人公一行人救出\n而使人格面具能力覺醒。在那之後回應了招募，\n以S.E.E.S.一員的身分共同行動。\n擅長收集與分析情報，因此她不是直接在前線作戰，\n而是以導航與支援技能協助主人公一行人。\n專用人格面具為露琪婭。\nCV：能登麻美子', 'resources/img/top/character6_0e3115e9f6076da20973ac40ef045866.webp', 6),
('虎狼丸', 'Koromaru', '力量', '因某個契機使人格面具能力覺醒的小狗。飼主是宿舍附近長鳴神社的神主。\n飼主過世後，受到主人公一行人的照顧，最後也加入了\nS.E.E.S.成為夥伴。聰明且十分忠誠。\n性格溫和且親人，馬上就跟S.E.E.S.的成員們相處得很好。尤其是跟好像能聽懂犬語的埃癸斯還有\n小學生天田特別親近。\n在戰鬥中咬著短劍進行攻擊。專用人格面具為克魯貝洛斯。擅長使用闇屬性技能。\nCV：高橋伸也', 'resources/img/top/character7_532c5a12d64704763e5cac354fb3874c.webp', 7),
('埃癸斯', 'Aegis', '战车', '由人類打造的對陰影用特別鎮壓兵器七式・埃癸斯。\n雖然是人型兵器但卻具有能夠召喚人格面具的心靈力量，因此加入了S.E.E.S.。\n對初次見面的主人公有某種異常的執著，但原因不明。\n原本總是以機械般的反應示人，不過與夥伴們相處久了之後，\n漸漸地擁有了類似人類的感情。\n在戰鬥中使用內建於身軀內的槍械。\n專用人格面具為智慧女神像。\n擅長使用物理攻擊技能，也能學習輔助技能。\nCV：坂本真綾', 'resources/img/top/character8_790cb89b62931cfe93f16d61c746464d.webp', 8),
('天田乾', 'Ken', '正义', '月光館學園初等部五年級生。是S.E.E.S.唯一的小學生成員。\n因母親在意外中身故，所以寄宿在巖戶台宿舍分館。\n在某個契機下使心中潛藏的人格面具能力覺醒，\n並決定加入S.E.E.S.。\n雖然禮儀端正且言行舉止像個大人，但還是有著符合其年齡的一面，\n例如喜歡特攝英雄等等。\n在戰鬥中使用長槍。\n專用人格面具為涅墨西斯。\n擅長使用光屬性技能。\nCV：緒方恵美', 'resources/img/top/character9_a298bc6fd82a5d83fd4c04fa9c031f4f.webp', 9),
('荒垣真次郎', 'Shinjiro', '月亮', '月光館學園高中部三年級生，但幾乎沒有在學校看過他。\n和美鶴、真田同為S.E.E.S.的創始成員。\n跟學校一樣，最近兩年也沒看過他出現在S.E.E.S.的集會，\n但在某個契機下決定重新回歸。\n雖然總是沉默寡言且給人很不親切的感覺，但其實很擅長烹飪，個性也很溫和。\n他也有喜愛動物的一面，總是偷偷地寵愛著虎狼丸。\n在戰鬥中使用斧頭等鈍器。\n專用人格面具為卡斯托耳。\n擅長使用強力的物理攻擊技能。\nCV：中井和哉', 'resources/img/top/character10_a301f968f599f0c8c5556d55da608f2d.webp', 10),
('隆也', 'Takaya', NULL, '利用「影時間」承接復仇委託的3人組集團「史特雷加」的團長。\n他認為影時間是「只有人格面具操控者被特別允許的領域」，對影時間抱持著肯定的態度。\n雖然外表可疑但卻具有強烈的領導魅力，因此有許多人受其影響而被吸引。\n戰鬥時使用腰間的槍進行攻擊。專用人格面具為修普諾斯。\nCV：神奈延年', 'resources/img/top/character11_4d8a7c2345cbb892172a28b62e258bd6.webp', 11),
('陣', 'Jin', NULL, '利用「影時間」承接復仇委託的3人組集團「史特雷加」的成員之一。\n腦袋非常聰明，負責營運復仇委託網站，同時也擅長收集情報。\n戰鬥時使用特製手榴彈進行攻擊。\n專用人格面具為摩羅斯。\nCV：小野坂昌也', 'resources/img/top/character12_f2b86e413b00e552aeca9b0960ca96d6.webp', 12),
('千鳥', 'Chidori', NULL, '利用「影時間」承接復仇委託的3人組集團「史特雷加」的成員之一，總是身穿白色洋裝的少女。\n不太表現出自己的感情，態度一向是拒他人於千里之外。\n戰鬥時使用單手斧進行攻擊。專用人格面具為美狄亞。\nCV：沢城みゆき', 'resources/img/top/character13_c47bbc2365b7492613827dd458c56138.webp', 13);


-- ------------------------------------------------------------
-- 自检：确认字符集和表结构都对
-- ------------------------------------------------------------
SELECT TABLE_NAME, TABLE_COLLATION, TABLE_COMMENT
FROM information_schema.TABLES
WHERE TABLE_SCHEMA = 'p3r';
