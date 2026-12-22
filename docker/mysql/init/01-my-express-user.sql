-- MySQL dump 10.13  Distrib 8.4.7, for Linux (x86_64)
--
-- Host: localhost    Database: my-express-user
-- ------------------------------------------------------
-- Server version	8.4.7

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Current Database: `my-express-user`
--

CREATE DATABASE /*!32312 IF NOT EXISTS*/ `my-express-user` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;

USE `my-express-user`;

--
-- Table structure for table `address_book`
--

DROP TABLE IF EXISTS `address_book`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `address_book` (
  `id` bigint NOT NULL,
  `user_id` bigint NOT NULL,
  `name` varchar(50) NOT NULL,
  `address` varchar(255) NOT NULL,
  `phone` varchar(20) NOT NULL,
  `is_default` tinyint(1) NOT NULL DEFAULT '0',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_address_book_user_default_time` (`user_id`,`is_default` DESC,`update_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `address_book`
--

LOCK TABLES `address_book` WRITE;
/*!40000 ALTER TABLE `address_book` DISABLE KEYS */;
INSERT INTO `address_book` VALUES (2078729757767729153,121231122332123,'伊森','北京市北京市东城区景山大道1号','19709291876',1,'2026-07-23 18:51:43','2026-07-23 18:51:43'),(2078730657701789698,121231122332123,'米娅','江苏省南京市鼓楼区鼓楼广场','19709291876',0,'2026-07-19 14:36:24','2026-07-19 14:36:24'),(2078802472130211841,121231122332123,'杰克','广西壮族自治区南宁市江南区良凤江国家森林公园','18978765656',0,'2026-07-19 19:21:46','2026-07-23 18:51:43'),(2078802625339748354,121231122332123,'玛格丽特','北京市北京市东城区故宫博物馆','15267847564',0,'2026-07-19 19:22:23','2026-07-19 19:22:23'),(2079819342669078529,121231122332123,'伊芙琳','北京市北京市西城区北京动物园','18987876787',0,'2026-07-22 14:42:27','2026-07-22 14:42:27');
/*!40000 ALTER TABLE `address_book` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `admin`
--

DROP TABLE IF EXISTS `admin`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `admin` (
  `id` bigint NOT NULL COMMENT '主键ID(雪花算法)',
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '用户姓名',
  `account` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '登录账号',
  `password` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '登录密码(加密后)',
  `salt` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '密码盐值',
  `image` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '头像',
  `last_login_in` datetime DEFAULT NULL COMMENT '最后登录时间',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_account` (`account`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='管理员表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `admin`
--

LOCK TABLES `admin` WRITE;
/*!40000 ALTER TABLE `admin` DISABLE KEYS */;
INSERT INTO `admin` VALUES (1,'史蒂芬','jinsaiyang','579d9ec9d0c3d687aaa91289ac2854e4','123','https://tse3-mm.cn.bing.net/th/id/OIP-C.fQekf-57dh9wQEWmJWtTMwHaJZ?w=146&h=186&c=7&r=0&o=7&dpr=1.4&pid=1.7&rm=3','2026-07-27 13:21:31','2026-07-27 13:21:34','2026-07-27 14:38:44');
/*!40000 ALTER TABLE `admin` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `courier`
--

DROP TABLE IF EXISTS `courier`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `courier` (
  `id` bigint NOT NULL COMMENT '快递员ID（雪花算法生成）',
  `organ_bid` bigint NOT NULL COMMENT '所属机构id',
  `account` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '账号',
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '姓名',
  `password` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '密码（加密后）',
  `salt` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '密码盐值',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '手机号',
  `on_duty` tinyint NOT NULL DEFAULT '0' COMMENT '在岗与否,0休息,1在岗',
  `status` tinyint DEFAULT '1' COMMENT '状态：0-禁用，1-启用',
  `app_image` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT 'https://ts1.tc.mm.bing.net/th/id/OIP-C.vZBLq0dPIFnapKWAmsUa6gHaHa?w=111&h=128&c=8&rs=1&qlt=90&o=6&dpr=1.4&pid=3.1&rm=2' COMMENT '快递员app头像',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `delete_flag` tinyint DEFAULT '0' COMMENT '删除标志：0-未删除，1-已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_account` (`account`),
  KEY `idx_phone` (`phone`),
  KEY `idx_status` (`status`),
  KEY `idx_courier_organ_delete` (`organ_bid`,`delete_flag`),
  KEY `idx_courier_on_duty_delete` (`on_duty`,`delete_flag`),
  KEY `idx_updateTime_deleteFlag` (`update_time`,`delete_flag`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='快递员表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `courier`
--

LOCK TABLES `courier` WRITE;
/*!40000 ALTER TABLE `courier` DISABLE KEYS */;
INSERT INTO `courier` VALUES (2070347814768361473,2068882907082412035,'my_J4T8Ve','悟空','e2948ad3e0395682597d3b363ac8a8b9','B2kI4ewjhl','19709211828',1,1,'https://ts1.tc.mm.bing.net/th/id/OIP-C.nQKDK3zuDT2WG3UFbvs9NQAAAA?w=193&h=193&c=8&rs=1&qlt=90&o=6&dpr=1.4&pid=3.1&rm=2','2026-06-26 11:25:58','2026-07-02 11:05:27',0),(2070348100002004993,2069652937449537538,'my_udTEKP','达尔','4ba3f45710147a51d7c2f2c0244097d2','weiCDEYKGz','15984655875',1,1,'https://tse4-mm.cn.bing.net/th/id/OIP-C.jpT_D-GV6dTTjr0EBb0_qgHaHa?w=159&h=180&c=7&r=0&o=7&dpr=1.4&pid=1.7&rm=3','2026-06-26 11:27:06','2026-07-02 11:05:27',0),(2070423189724790786,2068879663379767300,'my_6pYqgS','未来悟饭','bff2c690b33d094e850d68ea4f22a453','ygYmSotG1z','19709291876',1,1,'https://my-express-manager-courier-image-bucket.oss-cn-beijing.aliyuncs.com/images/2026/06/26/1782462311212_tgeifh.jpg','2026-06-26 16:25:29','2026-07-02 11:05:27',0),(2072576421091745794,2072575862523699201,'my_SHJAic','布尔玛','8a491e70ee815042cb6803106b97e3f9','aiY20jZ641','19789899898',1,1,'https://my-express-manager-courier-image-bucket.oss-cn-beijing.aliyuncs.com/images/2026/07/02/1782975698214_a0ittk.webp','2026-07-02 15:01:40','2026-07-02 15:01:40',0),(2079817717367889922,2079816586306658305,'my_6QMlYl','比克','25de136296df1ef12ed41fc27461d8a9','PaA7api9Oh','18978787656',1,1,'https://my-express-manager-courier-image-bucket.oss-cn-beijing.aliyuncs.com/images/2026/07/22/1784702158253_3em67b.jpg','2026-07-22 14:35:59','2026-07-22 14:35:59',0),(2081182445809934338,2068878997680754690,'my_3TDmkE','测试','5a51879846a28c5f404b24fc2d69b44e','1Gt9ovRuTr','19892839821',1,1,'https://my-express-manager-courier-image-bucket.oss-cn-beijing.aliyuncs.com/images/2026/07/26/1785027530019_q2b1ht.png','2026-07-26 08:58:56','2026-07-26 08:59:07',1),(2096192311832416258,2069652937449537538,'my_xBMSaz','测试1','6595dd91b32bf0fbcff6cc283835f99d','dsNNtHuuqM','19809283782',1,1,'https://my-express-manager-courier-image-bucket.oss-cn-beijing.aliyuncs.com/images/2026/09/05/1788606163504_ftl1ik.jpg','2026-09-05 11:02:47','2026-09-06 08:41:31',1),(2096755117109010434,2096519242055073793,'my_NynnVe','dw2','f3ed8e684c21b31916725ad04020a942','4yNw9rilhF','14323232322',1,1,'','2026-09-07 00:19:10','2026-09-07 00:19:19',1),(2097201726477938690,2068882907082412033,'my_Wux6DR','测试1','74442d4c5e6323f3324a0ffbdcc90040','tie6hAbERh','19709291876',1,1,'https://my-express-manager-courier-image-bucket.oss-cn-beijing.aliyuncs.com/images/2026/09/08/1788846823330_kvcnp8.jpg','2026-09-08 05:53:50','2026-09-08 05:54:29',1),(2097202472560734209,2068878997680754690,'my_1Aq9LM','测试1','e018d8e3c6993886f2751c6b1dcc9414','GUT8znJEak','19798987878',1,1,'https://my-express-manager-courier-image-bucket.oss-cn-beijing.aliyuncs.com/images/2026/09/08/1788847006648_o5usmq.jpg','2026-09-08 05:56:48','2026-09-08 05:57:27',1);
/*!40000 ALTER TABLE `courier` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `courier_task`
--

DROP TABLE IF EXISTS `courier_task`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `courier_task` (
  `id` bigint NOT NULL COMMENT '主键ID (建议雪花算法生成)',
  `task_type` tinyint NOT NULL COMMENT '1取件，2派件',
  `order_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '关联订单号/运单号',
  `courier_id` bigint NOT NULL COMMENT '运递员ID',
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '客户姓名',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '客户手机号',
  `address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '详细用户地址',
  `item_info` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '物品信息(重量/体积/物品名)',
  `estimate_weight` int NOT NULL COMMENT '用户认为的重量',
  `estimate_volume` int NOT NULL COMMENT '用户认为的体积',
  `cred_images` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '凭证照片',
  `status` tinyint NOT NULL DEFAULT '0' COMMENT '任务状态: 0新建，1进行中，2已完成',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_phone` (`phone`),
  KEY `idx_courier_task_courier_status_type` (`courier_id`,`status`,`task_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='快递员任务表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `courier_task`
--

LOCK TABLES `courier_task` WRITE;
/*!40000 ALTER TABLE `courier_task` DISABLE KEYS */;
INSERT INTO `courier_task` VALUES (9000000000000000201,1,'MYTEST0001',2070347814768361473,'测试寄件人1','13800000001','北京市东城区测试路1号','文件，重约1kg',1,1,NULL,2,'2026-10-05 09:00:00','2026-10-05 10:00:00'),(9000000000000000202,2,'MYTEST0001',2070423189724790786,'测试收件人1','13900000001','江苏省南京市鼓楼区测试路1号','文件，重约1kg',1,1,NULL,2,'2026-10-06 09:30:00','2026-10-06 11:00:00'),(9000000000000000203,1,'MYTEST0002',2070347814768361473,'测试寄件人2','13800000002','北京市东城区测试路2号','衣物，重约3kg',3,2,NULL,2,'2026-10-05 09:10:00','2026-10-05 10:10:00'),(9000000000000000204,2,'MYTEST0002',2070423189724790786,'测试收件人2','13900000002','江苏省南京市鼓楼区测试路2号','衣物，重约3kg',3,2,NULL,2,'2026-10-06 09:35:00','2026-10-06 11:00:00'),(9000000000000000205,1,'MYTEST0003',2070347814768361473,'测试寄件人3','13800000003','北京市东城区测试路3号','数码产品，重约5kg',5,1,NULL,2,'2026-10-05 09:20:00','2026-10-05 10:20:00'),(9000000000000000206,2,'MYTEST0003',2070423189724790786,'测试收件人3','13900000003','江苏省南京市鼓楼区测试路3号','数码产品，重约5kg',5,1,NULL,2,'2026-10-06 09:40:00','2026-10-06 11:00:00'),(9000000000000000207,1,'MYTEST0004',2070347814768361473,'测试寄件人4','13800000004','北京市东城区测试路4号','书籍，重约8kg',8,3,NULL,2,'2026-10-05 09:30:00','2026-10-05 10:30:00'),(9000000000000000208,2,'MYTEST0004',2070423189724790786,'测试收件人4','13900000004','江苏省南京市鼓楼区测试路4号','书籍，重约8kg',8,3,NULL,2,'2026-10-06 09:45:00','2026-10-06 11:00:00'),(9000000000000000209,1,'MYTEST0005',2070347814768361473,'测试寄件人5','13800000005','北京市东城区测试路5号','日用品，重约10kg',10,4,NULL,2,'2026-10-05 09:40:00','2026-10-05 10:40:00'),(9000000000000000210,2,'MYTEST0005',2070423189724790786,'测试收件人5','13900000005','江苏省南京市鼓楼区测试路5号','日用品，重约10kg',10,4,NULL,2,'2026-10-06 09:50:00','2026-10-06 11:00:00');
/*!40000 ALTER TABLE `courier_task` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `driver`
--

DROP TABLE IF EXISTS `driver`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `driver` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` varchar(64) NOT NULL COMMENT '司机姓名',
  `organ_id` bigint NOT NULL COMMENT '所属机构ID',
  `status` tinyint NOT NULL COMMENT '1,空閑2,接货中3,运输中',
  `phone` varchar(20) NOT NULL COMMENT '手机号(登录凭证)',
  `account` varchar(64) DEFAULT NULL COMMENT '账号',
  `password` varchar(128) DEFAULT NULL COMMENT '密码',
  `salt` varchar(64) DEFAULT NULL COMMENT '密码盐',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `is_deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '逻辑删除(0未删除 1已删除)',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_phone` (`phone`),
  UNIQUE KEY `uk_driver_account` (`account`),
  KEY `idx_driver_organ_status_deleted` (`organ_id`,`status`,`is_deleted`)
) ENGINE=InnoDB AUTO_INCREMENT=2097203544729694211 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='司机表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `driver`
--

LOCK TABLES `driver` WRITE;
/*!40000 ALTER TABLE `driver` DISABLE KEYS */;
INSERT INTO `driver` VALUES (8,'银时',2068882907082412033,1,'15756473879','MYD_S0EG89','422314fe09d44880f1be53844d2ecc2c','ltH8qbbanU','2026-07-15 18:06:47','2026-09-09 07:50:32',0),(9,'测试',114514,1,'19709291876','MYD_5GhoUd','c60320a43f507dd09f08a643dddecd24','I2RY9iwqhg','2026-07-16 14:47:35','2026-07-19 18:07:55',1),(10,'神乐',2068882907082412035,1,'19878675645','MYD_xrt9Aa','50bb04aa8b578e1fb8bc245d0eb959f0','97g4sV3HRl','2026-07-19 18:37:37','2026-10-31 11:31:37',0),(11,'阿8',2068882907082412035,1,'18978876776','MYD_GNCyAC','8aaee8d71a106af31e96454a7588fec0','dMufwWYzvy','2026-07-19 18:38:01','2026-10-22 01:29:59',0),(12,'猿飞菖蒲',2068882907082412034,1,'18978876772','MYD_kibwFw','709404d875d0a30b6a13a5388fa64288','0rXQ9fnRC3','2026-07-19 18:38:41','2026-09-09 07:50:43',0),(2079818193966653442,'志村妙',2068882907082412035,2,'18978567464','MYD_JvFnfF','cc23d045aba5e9b0206a50e6980463eb','eMZ76Q5yNn','2026-07-22 14:37:53','2026-10-23 01:35:03',0),(2079818383469502465,'近藤勋',2068882907082412034,1,'17867676568','MYD_TAeRhx','6a7ae504a7657f4c2f9bb06aaf3459cd','SKCYVx8faG','2026-07-22 14:38:38','2026-09-09 07:50:43',0),(2079887631776628737,'土方十四郎',2068882907082412034,1,'16576765656','MYD_UIIjzw','1dfaf9f4106007b90d0c5056d93f4f0d','PbWHMcjwQ6','2026-07-22 19:13:49','2026-08-04 16:31:49',0),(2079887812517576705,'总悟',2068882907082412033,1,'17685474638','MYD_V8jhWw','2941db0faa952e098b65ccd5d96c5303','LBKp0yNk5x','2026-07-22 19:14:32','2026-07-22 19:14:32',0),(2079888088792186881,'桂',2068878997680754690,1,'17767667722','MYD_EBMQrZ','823242cb6aa7815c073db051b1b6ee21','em3RCUFHEb','2026-07-22 19:15:37','2026-10-17 06:12:29',0),(2079888166487474177,'伊丽莎白',2068878997680754690,1,'14765647364','MYD_TXhd4n','04822dc8af1fb78daec6e6cd0e2bff5f','Dez3kPSdEe','2026-07-22 19:15:56','2026-07-22 19:15:56',0),(2079888281986023426,'凯瑟琳',2068879176823709699,1,'17685474634','MYD_1VNPQm','940d4c7cd2c0d92320f94d55ecf82c68','oolV0mQCCe','2026-07-22 19:16:24','2026-07-22 20:18:27',0),(2079888359089913858,'登势',2068879176823709699,1,'17685474633','MYD_lz6rDG','2303dc84bba834197c22e02e5c349c49','pGJwBPfFPd','2026-07-22 19:16:42','2026-07-22 19:16:42',0),(2080116571187318786,'小玉',2072573857432477698,1,'16738574635','MYD_ygKhui','5fd29a81f03a136715f8a0f6d4bda98c','L0KnBs0SEd','2026-07-23 10:23:32','2026-07-23 10:32:11',0),(2081183002930962433,'你好',2068882907082412033,1,'19892839283','MYD_M7Esix','c471ac0afdfab5e55af69f6f8a1dfa7e','Ex4Eqw60zo','2026-07-26 09:01:09','2026-07-26 09:01:17',1),(2097203544729694210,'你好',2068878997680754690,1,'18978987887','MYD_EJzA4P','9f8fa5e0981c0d073e2c9d19019ce308','taSQlslQZh','2026-09-08 06:01:04','2026-09-08 06:01:04',1);
/*!40000 ALTER TABLE `driver` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `freight_rule`
--

DROP TABLE IF EXISTS `freight_rule`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `freight_rule` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `rule_type` tinyint NOT NULL COMMENT '策略类型: 1- 同县,2-同城,3-省内, 4-跨省',
  `coefficient` int NOT NULL DEFAULT '6000' COMMENT '轻抛系数(通常快递为6000或8000)',
  `first_weight` int NOT NULL COMMENT '首重重量, 单位: 克(g)',
  `first_price` int NOT NULL COMMENT '首重价格, 单位: 分(例如: 1200代表12元)',
  `additional_weight` int NOT NULL COMMENT '续重步长, 单位: 克(g)',
  `additional_price` int NOT NULL COMMENT '续重价格(每个步长), 单位: 分',
  `created_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `is_deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '逻辑删除: 0-未删除, 1-已删除',
  PRIMARY KEY (`id`),
  KEY `idx_freight_rule_type_deleted` (`rule_type`,`is_deleted`)
) ENGINE=InnoDB AUTO_INCREMENT=15 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='物流运费计费规则表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `freight_rule`
--

LOCK TABLES `freight_rule` WRITE;
/*!40000 ALTER TABLE `freight_rule` DISABLE KEYS */;
INSERT INTO `freight_rule` VALUES (7,1,6000,1000,500,1000,100,'2026-07-23 18:35:03','2026-07-23 18:35:03',0),(8,2,6000,1000,800,1000,200,'2026-07-23 18:35:03','2026-07-23 18:35:03',0),(9,3,6000,1000,1000,1000,300,'2026-07-23 18:35:03','2026-07-23 18:35:03',0),(10,4,6000,1000,1200,1000,500,'2026-07-23 18:35:03','2026-07-23 18:35:03',0);
/*!40000 ALTER TABLE `freight_rule` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `leaf_alloc`
--

DROP TABLE IF EXISTS `leaf_alloc`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `leaf_alloc` (
  `biz_tag` varchar(128) NOT NULL DEFAULT '' COMMENT '业务标识',
  `max_id` bigint NOT NULL DEFAULT '1' COMMENT '当前最大ID',
  `step` int NOT NULL COMMENT '号段步长',
  `description` varchar(256) DEFAULT NULL COMMENT '业务描述',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`biz_tag`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `leaf_alloc`
--

LOCK TABLES `leaf_alloc` WRITE;
/*!40000 ALTER TABLE `leaf_alloc` DISABLE KEYS */;
INSERT INTO `leaf_alloc` VALUES ('order',1,2000,'订单服务','2026-06-15 02:47:54'),('user',1,2000,'用户服务','2026-06-15 02:47:54');
/*!40000 ALTER TABLE `leaf_alloc` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `message_outbox`
--

DROP TABLE IF EXISTS `message_outbox`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `message_outbox` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `biz_id` varchar(64) NOT NULL COMMENT '业务id，和exchange、routing_key组合成唯一的幂等键，防止重复发送',
  `exchange` varchar(128) NOT NULL COMMENT '目标交换机',
  `routing_key` varchar(128) NOT NULL COMMENT '路由键',
  `payload` text NOT NULL COMMENT '消息内容，只序列化文本，需要发送的时候再反序列化',
  `status` tinyint NOT NULL DEFAULT '0' COMMENT '0-待发送 1-已发送 2-失败',
  `retry_count` int NOT NULL DEFAULT '0' COMMENT '重试次数',
  `next_retry_at` datetime DEFAULT NULL COMMENT '下次重试时间',
  `claimed_at` datetime DEFAULT NULL COMMENT '持有过期时间',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_biz` (`biz_id`,`exchange`,`routing_key`) COMMENT '业务id+交换机+路由键,唯一,幂等,防止重复发送',
  KEY `idx_status_next` (`status`,`next_retry_at`),
  KEY `idx_status` (`status`) COMMENT '状态索引'
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='outbox本地事务表，存储rabbitmq的消息们';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `message_outbox`
--

LOCK TABLES `message_outbox` WRITE;
/*!40000 ALTER TABLE `message_outbox` DISABLE KEYS */;
INSERT INTO `message_outbox` VALUES (1,'MY12000006','courierTask.direct','courierTask.create','{\"name\":\"张三\",\"orderId\":\"MY12000006\",\"phone\":\"13800138000\",\"address\":\"北京市东城区解放路1号\",\"itemInfo\":\"笔记本电脑一台，含原装充电器\",\"longitude\":116.416334,\"latitude\":39.928359,\"taskType\":\"PICK_UP\",\"estimateWeight\":1500,\"estimateVolume\":5000}',1,1,'2026-11-03 10:55:18','2026-11-03 18:56:17','2026-11-02 11:51:26','2026-11-03 18:53:17'),(2,'MY12000007','courierTask.direct','courierTask.create','{\"name\":\"张三\",\"orderId\":\"MY12000007\",\"phone\":\"13800138000\",\"address\":\"北京市东城区解放路1号\",\"itemInfo\":\"烧饼10个装(新鲜日期)\",\"longitude\":116.416334,\"latitude\":39.928359,\"taskType\":\"PICK_UP\",\"estimateWeight\":1500,\"estimateVolume\":5000}',1,1,'2026-11-03 10:55:21','2026-11-03 18:56:18','2026-11-02 11:53:13','2026-11-03 18:53:17');
/*!40000 ALTER TABLE `message_outbox` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `redis_message_outbox`
--

DROP TABLE IF EXISTS `redis_message_outbox`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `redis_message_outbox` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `biz_id` varchar(64) NOT NULL COMMENT '业务id，和action组合成唯一幂等键',
  `action` varchar(128) NOT NULL COMMENT 'Redis动作名，如freight.push',
  `payload` text NOT NULL COMMENT '动作参数，JSON',
  `status` tinyint NOT NULL DEFAULT '0' COMMENT '0-待发送 1-已发送 2-失败',
  `retry_count` int NOT NULL DEFAULT '0' COMMENT '重试次数',
  `next_retry_at` datetime DEFAULT NULL COMMENT '下次重试时间',
  `claimed_at` datetime DEFAULT NULL COMMENT '持有过期时间',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_biz_action` (`biz_id`,`action`) COMMENT '业务id+动作名,唯一,幂等,防止重复执行',
  KEY `idx_status_next` (`status`,`next_retry_at`),
  KEY `idx_status` (`status`) COMMENT '状态索引'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='Redis outbox本地事务表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `mongo_message_outbox`
--

DROP TABLE IF EXISTS `mongo_message_outbox`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `mongo_message_outbox` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `biz_id` varchar(64) NOT NULL COMMENT '业务id，和action组合成唯一幂等键',
  `action` varchar(128) NOT NULL COMMENT 'Mongo动作名，如route.save',
  `payload` text NOT NULL COMMENT '动作参数，JSON',
  `status` tinyint NOT NULL DEFAULT '0' COMMENT '0-待发送 1-已发送 2-失败',
  `retry_count` int NOT NULL DEFAULT '0' COMMENT '重试次数',
  `next_retry_at` datetime DEFAULT NULL COMMENT '下次重试时间',
  `claimed_at` datetime DEFAULT NULL COMMENT '持有过期时间',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_biz_action` (`biz_id`,`action`) COMMENT '业务id+动作名,唯一,幂等,防止重复执行',
  KEY `idx_status_next` (`status`,`next_retry_at`),
  KEY `idx_status` (`status`) COMMENT '状态索引'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='Mongo outbox本地事务表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `task_waybill`
--

DROP TABLE IF EXISTS `task_waybill`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `task_waybill` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键(自增)',
  `task_id` bigint NOT NULL COMMENT '任务ID(关联transport_task.id)',
  `waybill_id` bigint NOT NULL COMMENT '运单ID(关联waybill.id)',
  `load_time` datetime DEFAULT NULL COMMENT '装车时间',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_task_waybill` (`task_id`,`waybill_id`),
  KEY `idx_waybill_id` (`waybill_id`)
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='任务-运单关联表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `task_waybill`
--

LOCK TABLES `task_waybill` WRITE;
/*!40000 ALTER TABLE `task_waybill` DISABLE KEYS */;
INSERT INTO `task_waybill` VALUES (6,9000000000000000101,9000000000000000001,'2026-10-05 12:05:00','2026-10-05 12:05:00'),(7,9000000000000000101,9000000000000000002,'2026-10-05 12:05:00','2026-10-05 12:05:00'),(8,9000000000000000101,9000000000000000003,'2026-10-05 12:05:00','2026-10-05 12:05:00'),(9,9000000000000000102,9000000000000000004,'2026-10-05 12:05:00','2026-10-05 12:05:00'),(10,9000000000000000102,9000000000000000005,'2026-10-05 12:05:00','2026-10-05 12:05:00');
/*!40000 ALTER TABLE `task_waybill` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `tiny_id_info`
--

DROP TABLE IF EXISTS `tiny_id_info`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `tiny_id_info` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT COMMENT '自增主键',
  `biz_type` varchar(63) NOT NULL DEFAULT '' COMMENT '业务类型，唯一',
  `begin_id` bigint NOT NULL DEFAULT '0' COMMENT '开始id，仅记录初始值，无其他含义。初始化时begin_id和max_id应相同',
  `max_id` bigint NOT NULL DEFAULT '0' COMMENT '当前最大id',
  `step` int DEFAULT '0' COMMENT '步长',
  `delta` int NOT NULL DEFAULT '1' COMMENT '每次id增量',
  `remainder` int NOT NULL DEFAULT '0' COMMENT '余数',
  `create_time` timestamp NOT NULL DEFAULT '2009-12-31 16:00:00' COMMENT '创建时间',
  `update_time` timestamp NOT NULL DEFAULT '2009-12-31 16:00:00' COMMENT '更新时间',
  `version` bigint NOT NULL DEFAULT '0' COMMENT '版本号',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uniq_biz_type` (`biz_type`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb3 COMMENT='id信息表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `tiny_id_info`
--

LOCK TABLES `tiny_id_info` WRITE;
/*!40000 ALTER TABLE `tiny_id_info` DISABLE KEYS */;
INSERT INTO `tiny_id_info` VALUES (1,'test',1,400001,100000,1,0,'2018-07-21 15:52:58','2026-07-19 06:52:38',5),(2,'test_odd',1,300001,100000,2,1,'2018-07-21 15:52:58','2026-06-15 05:53:34',6),(3,'user_order',1,12100000,100000,1,0,'2009-12-31 16:00:00','2026-11-02 11:10:52',21),(4,'transport_task',1,1400001,100000,1,0,'2009-12-31 16:00:00','2026-10-31 11:31:34',19);
/*!40000 ALTER TABLE `tiny_id_info` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `tiny_id_token`
--

DROP TABLE IF EXISTS `tiny_id_token`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `tiny_id_token` (
  `id` int unsigned NOT NULL AUTO_INCREMENT COMMENT '自增id',
  `token` varchar(255) NOT NULL DEFAULT '' COMMENT 'token',
  `biz_type` varchar(63) NOT NULL DEFAULT '' COMMENT '此token可访问的业务类型标识',
  `remark` varchar(255) NOT NULL DEFAULT '' COMMENT '备注',
  `create_time` timestamp NOT NULL DEFAULT '2009-12-31 16:00:00' COMMENT '创建时间',
  `update_time` timestamp NOT NULL DEFAULT '2009-12-31 16:00:00' COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb3 COMMENT='token信息表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `tiny_id_token`
--

LOCK TABLES `tiny_id_token` WRITE;
/*!40000 ALTER TABLE `tiny_id_token` DISABLE KEYS */;
INSERT INTO `tiny_id_token` VALUES (1,'0f673adf80504e2eaa552f5d791b644c','test','1','2017-12-14 08:36:46','2017-12-14 08:36:48'),(2,'0f673adf80504e2eaa552f5d791b644c','test_odd','1','2017-12-14 08:36:46','2017-12-14 08:36:48'),(3,'0f673adf80504e2eaa552f5d791b644c','user_order','用户下寄快订单','2026-06-15 05:51:10','2026-06-15 05:51:12'),(4,'0f673adf80504e2eaa552f5d791b644b','transport_task','运输任务','2026-06-15 05:51:10','2026-06-15 05:51:12');
/*!40000 ALTER TABLE `tiny_id_token` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `transport_task`
--

DROP TABLE IF EXISTS `transport_task`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `transport_task` (
  `id` bigint NOT NULL COMMENT '主键(雪花算法)',
  `task_no` varchar(32) NOT NULL COMMENT '任务单号(给人看的，如TR20260718001)',
  `driver_id` bigint NOT NULL COMMENT '司机id',
  `start_id` bigint DEFAULT NULL COMMENT '起点ID(站点/城市)',
  `end_id` bigint DEFAULT NULL COMMENT '终点ID(站点/城市)',
  `truck_id` bigint DEFAULT NULL COMMENT '车辆ID',
  `plan_leaving_time` datetime DEFAULT NULL COMMENT '计划发车时间',
  `leaving_time` datetime DEFAULT NULL COMMENT '实际发车时间',
  `plan_arriving_time` datetime DEFAULT NULL COMMENT '计划到达时间',
  `arriving_time` datetime DEFAULT NULL COMMENT '实际到达时间',
  `back_time` datetime DEFAULT NULL COMMENT '回车时间',
  `weight` int DEFAULT '0' COMMENT '载重(kg)',
  `volume` int DEFAULT '0' COMMENT '体积(m³)',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '状态: 1-待出发 2-运输中 3-已到达 4-已结束',
  `start_cred_list` varchar(512) DEFAULT NULL COMMENT '拉货运输凭证凭证列表',
  `end_cred_list` varchar(512) DEFAULT NULL COMMENT '到站凭证',
  `is_deleted` tinyint NOT NULL DEFAULT '0' COMMENT '逻辑删除: 0-未删除 1-已删除',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_task_no` (`task_no`),
  KEY `idx_truck_id` (`truck_id`),
  KEY `idx_status` (`status`),
  KEY `idx_plan_leaving_time` (`plan_leaving_time`),
  KEY `idx_transport_task_start_deleted` (`start_id`,`is_deleted`),
  KEY `idx_transport_task_driver_status_deleted` (`driver_id`,`status`,`is_deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='运输任务表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `transport_task`
--

LOCK TABLES `transport_task` WRITE;
/*!40000 ALTER TABLE `transport_task` DISABLE KEYS */;
INSERT INTO `transport_task` VALUES (2116493296847753218,'DTT1300002',10,2068882907082412035,2068882907082412034,2097203855502200837,'2026-10-31 21:31:39',NULL,'2026-10-31 23:31:39',NULL,NULL,500000,10000000,1,NULL,NULL,0,'2026-10-31 11:31:39','2026-10-31 11:31:39'),(9000000000000000101,'DTTTEST001',10,2068882907082412035,2068879663379767300,2078799289131708418,'2026-10-05 12:00:00','2026-10-05 12:05:00','2026-10-06 08:00:00','2026-10-06 08:10:00','2026-10-06 09:00:00',9,4,4,NULL,NULL,0,'2026-10-05 11:50:00','2026-10-06 09:00:00'),(9000000000000000102,'DTTTEST002',11,2068882907082412035,2068879663379767300,2079888790830596097,'2026-10-05 12:00:00','2026-10-05 12:05:00','2026-10-06 08:00:00','2026-10-06 08:10:00','2026-10-06 09:00:00',18,7,4,NULL,NULL,0,'2026-10-05 11:50:00','2026-10-06 09:00:00');
/*!40000 ALTER TABLE `transport_task` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `truck`
--

DROP TABLE IF EXISTS `truck`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `truck` (
  `id` bigint NOT NULL COMMENT '主键ID',
  `number` varchar(20) NOT NULL COMMENT '车牌号',
  `next_organ_id` bigint DEFAULT NULL,
  `type` tinyint NOT NULL COMMENT '车辆类型: 1-微卡, 2-轻卡, 3-中卡, 4-重卡, 5-半挂车',
  `organ_id` bigint NOT NULL COMMENT '所属机构id',
  `weight` int NOT NULL DEFAULT '0' COMMENT '最大载重(g)',
  `volume` int NOT NULL DEFAULT '0' COMMENT '车厢体积(立方厘米)',
  `status` tinyint NOT NULL COMMENT '1待调度2运输中',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `is_deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '逻辑删除: 0-未删除, 1-已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_number` (`number`),
  KEY `idx_truck_organ_status_deleted` (`organ_id`,`status`,`is_deleted`),
  KEY `idx_truck_deleted_create` (`is_deleted`,`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='卡车/车辆信息表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `truck`
--

LOCK TABLES `truck` WRITE;
/*!40000 ALTER TABLE `truck` DISABLE KEYS */;
INSERT INTO `truck` VALUES (2078376840325947394,'苏f11433',NULL,2,2068882907082412033,11111,22222,1,'2026-07-18 15:10:27','2026-07-18 19:58:52',1),(2078799289131708418,'苏FB5742',NULL,1,2068882907082412035,10000001,20000000,1,'2026-07-19 19:09:07','2026-10-31 11:26:45',0),(2079818727989633026,'苏FFF700',NULL,4,2068882907082412034,20000000,30000000,1,'2026-07-22 14:40:00','2026-09-07 01:17:26',0),(2079888685364822018,'苏FFF782',NULL,4,2068882907082412034,2000000,20000000,1,'2026-07-22 19:17:59','2026-10-21 05:51:46',0),(2079888790830596097,'苏FFF790',NULL,3,2068882907082412035,10000001,20000000,2,'2026-07-22 19:18:24','2026-10-23 01:35:02',0),(2079888880383180801,'苏FFF781',NULL,3,2068882907082412033,1500000,15000000,1,'2026-07-22 19:18:46','2026-10-21 05:51:46',0),(2079888963283599362,'苏FFF783',NULL,3,2068878997680754690,1500000,15000000,1,'2026-07-22 19:19:05','2026-10-21 05:51:46',0),(2079889137020059650,'苏FFF784',NULL,5,2068879176823709699,2500000,2500000,1,'2026-07-22 19:19:47','2026-10-21 05:51:46',0),(2080116726057799681,'苏AB9999',NULL,1,2072573857432477698,1000000,20000000,1,'2026-07-23 10:24:08','2026-09-08 06:01:44',0),(2081183110435065858,'苏f1232122',NULL,1,2068878997680754690,12,12,1,'2026-07-26 09:01:34','2026-07-26 09:01:49',1),(2097203855502200833,'苏F11451',NULL,5,2068882907082412035,2121,2112,1,'2026-09-08 06:02:17','2026-10-21 05:36:54',1),(2097203855502200834,'苏FB5743',NULL,1,2068882907082412035,10000001,20000000,1,'2026-07-19 19:09:07','2026-10-31 11:28:18',0),(2097203855502200835,'苏FB5744',NULL,1,2068882907082412035,10000001,20000000,1,'2026-07-19 19:09:07','2026-10-31 11:29:38',0),(2097203855502200836,'苏FB5745',NULL,1,2068882907082412035,10000001,20000000,1,'2026-07-19 19:09:07','2026-10-21 03:55:33',0),(2097203855502200837,'苏FB5746',NULL,1,2068882907082412035,10000001,20000000,1,'2026-07-19 19:09:07','2026-10-31 11:31:37',0),(2097203855502200838,'苏FB5747',NULL,1,2068882907082412035,10000001,20000000,2,'2026-07-19 19:09:07','2026-11-04 14:15:35',0);
/*!40000 ALTER TABLE `truck` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `truck_driver`
--

DROP TABLE IF EXISTS `truck_driver`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `truck_driver` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '主键id',
  `turck_id` bigint NOT NULL COMMENT '卡车id',
  `driver_id` bigint NOT NULL COMMENT '司机id',
  `createTime` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updateTime` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `truck_driver_pk` (`turck_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='卡车司机绑定关系表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `truck_driver`
--

LOCK TABLES `truck_driver` WRITE;
/*!40000 ALTER TABLE `truck_driver` DISABLE KEYS */;
/*!40000 ALTER TABLE `truck_driver` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `undo_log`
--

DROP TABLE IF EXISTS `undo_log`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `undo_log` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `branch_id` bigint NOT NULL COMMENT '分支事务ID',
  `xid` varchar(100) NOT NULL COMMENT '全局事务ID',
  `context` varchar(128) NOT NULL COMMENT '上下文',
  `rollback_info` longblob NOT NULL COMMENT '回滚日志(前后镜像)',
  `log_status` int NOT NULL COMMENT '状态',
  `log_created` datetime NOT NULL COMMENT '创建时间',
  `log_modified` datetime NOT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `ux_undo_log` (`xid`,`branch_id`)
) ENGINE=InnoDB AUTO_INCREMENT=944 DEFAULT CHARSET=utf8mb3 COMMENT='AT transaction mode undo table';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `undo_log`
--

LOCK TABLES `undo_log` WRITE;
/*!40000 ALTER TABLE `undo_log` DISABLE KEYS */;
INSERT INTO `undo_log` VALUES (789,2234620174508573919,'172.18.0.6:8091:2234620174508573918','serializer=jackson&compressorType=NONE',0x7B2240636C617373223A22696F2E73656174612E726D2E64617461736F757263652E756E646F2E4272616E6368556E646F4C6F67222C22786964223A223137322E31382E302E363A383039313A32323334363230313734353038353733393138222C226272616E63684964223A323233343632303137343530383537333931392C2273716C556E646F4C6F6773223A5B226A6176612E7574696C2E41727261794C697374222C5B7B2240636C617373223A22696F2E73656174612E726D2E64617461736F757263652E756E646F2E53514C556E646F4C6F67222C2273716C54797065223A22555044415445222C227461626C654E616D65223A22747275636B222C226265666F7265496D616765223A7B2240636C617373223A22696F2E73656174612E726D2E64617461736F757263652E73716C2E7374727563742E5461626C655265636F726473222C227461626C654E616D65223A22747275636B222C22726F7773223A5B226A6176612E7574696C2E41727261794C697374222C5B7B2240636C617373223A22696F2E73656174612E726D2E64617461736F757263652E73716C2E7374727563742E526F77222C226669656C6473223A5B226A6176612E7574696C2E41727261794C697374222C5B7B2240636C617373223A22696F2E73656174612E726D2E64617461736F757263652E73716C2E7374727563742E4669656C64222C226E616D65223A226964222C226B657954797065223A225052494D4152595F4B4559222C2274797065223A2D352C2276616C7565223A5B226A6176612E6C616E672E4C6F6E67222C323039373230333835353530323230303833345D7D2C7B2240636C617373223A22696F2E73656174612E726D2E64617461736F757263652E73716C2E7374727563742E4669656C64222C226E616D65223A22737461747573222C226B657954797065223A224E554C4C222C2274797065223A2D362C2276616C7565223A317D2C7B2240636C617373223A22696F2E73656174612E726D2E64617461736F757263652E73716C2E7374727563742E4669656C64222C226E616D65223A227570646174655F74696D65222C226B657954797065223A224E554C4C222C2274797065223A39332C2276616C7565223A5B226A6176612E74696D652E4C6F63616C4461746554696D65222C313739323532363133333030305D7D5D5D7D5D5D7D2C226166746572496D616765223A7B2240636C617373223A22696F2E73656174612E726D2E64617461736F757263652E73716C2E7374727563742E5461626C655265636F726473222C227461626C654E616D65223A22747275636B222C22726F7773223A5B226A6176612E7574696C2E41727261794C697374222C5B7B2240636C617373223A22696F2E73656174612E726D2E64617461736F757263652E73716C2E7374727563742E526F77222C226669656C6473223A5B226A6176612E7574696C2E41727261794C697374222C5B7B2240636C617373223A22696F2E73656174612E726D2E64617461736F757263652E73716C2E7374727563742E4669656C64222C226E616D65223A226964222C226B657954797065223A225052494D4152595F4B4559222C2274797065223A2D352C2276616C7565223A5B226A6176612E6C616E672E4C6F6E67222C323039373230333835353530323230303833345D7D2C7B2240636C617373223A22696F2E73656174612E726D2E64617461736F757263652E73716C2E7374727563742E4669656C64222C226E616D65223A22737461747573222C226B657954797065223A224E554C4C222C2274797065223A2D362C2276616C7565223A327D2C7B2240636C617373223A22696F2E73656174612E726D2E64617461736F757263652E73716C2E7374727563742E4669656C64222C226E616D65223A227570646174655F74696D65222C226B657954797065223A224E554C4C222C2274797065223A39332C2276616C7565223A5B226A6176612E74696D652E4C6F63616C4461746554696D65222C313739323533333536373030305D7D5D5D7D5D5D7D7D5D5D7D,0,'2026-10-21 05:59:28','2026-10-21 05:59:28'),(790,2234620174508573921,'172.18.0.6:8091:2234620174508573918','serializer=jackson&compressorType=NONE',0x7B2240636C617373223A22696F2E73656174612E726D2E64617461736F757263652E756E646F2E4272616E6368556E646F4C6F67222C22786964223A223137322E31382E302E363A383039313A32323334363230313734353038353733393138222C226272616E63684964223A323233343632303137343530383537333932312C2273716C556E646F4C6F6773223A5B226A6176612E7574696C2E41727261794C697374222C5B7B2240636C617373223A22696F2E73656174612E726D2E64617461736F757263652E756E646F2E53514C556E646F4C6F67222C2273716C54797065223A22494E53455254222C227461626C654E616D65223A227472616E73706F72745F7461736B222C226265666F7265496D616765223A7B2240636C617373223A22696F2E73656174612E726D2E64617461736F757263652E73716C2E7374727563742E5461626C655265636F72647324456D7074795461626C655265636F726473222C227461626C654E616D65223A227472616E73706F72745F7461736B222C22726F7773223A5B226A6176612E7574696C2E41727261794C697374222C5B5D5D7D2C226166746572496D616765223A7B2240636C617373223A22696F2E73656174612E726D2E64617461736F757263652E73716C2E7374727563742E5461626C655265636F726473222C227461626C654E616D65223A227472616E73706F72745F7461736B222C22726F7773223A5B226A6176612E7574696C2E41727261794C697374222C5B7B2240636C617373223A22696F2E73656174612E726D2E64617461736F757263652E73716C2E7374727563742E526F77222C226669656C6473223A5B226A6176612E7574696C2E41727261794C697374222C5B7B2240636C617373223A22696F2E73656174612E726D2E64617461736F757263652E73716C2E7374727563742E4669656C64222C226E616D65223A226964222C226B657954797065223A225052494D4152595F4B4559222C2274797065223A2D352C2276616C7565223A5B226A6176612E6C616E672E4C6F6E67222C323131323738353833363732353336363738355D7D2C7B2240636C617373223A22696F2E73656174612E726D2E64617461736F757263652E73716C2E7374727563742E4669656C64222C226E616D65223A227461736B5F6E6F222C226B657954797065223A224E554C4C222C2274797065223A31322C2276616C7565223A2244545431323030303430227D2C7B2240636C617373223A22696F2E73656174612E726D2E64617461736F757263652E73716C2E7374727563742E4669656C64222C226E616D65223A226472697665725F6964222C226B657954797065223A224E554C4C222C2274797065223A2D352C2276616C7565223A5B226A6176612E6C616E672E4C6F6E67222C31315D7D2C7B2240636C617373223A22696F2E73656174612E726D2E64617461736F757263652E73716C2E7374727563742E4669656C64222C226E616D65223A2273746172745F6964222C226B657954797065223A224E554C4C222C2274797065223A2D352C2276616C7565223A5B226A6176612E6C616E672E4C6F6E67222C323036383838323930373038323431323033355D7D2C7B2240636C617373223A22696F2E73656174612E726D2E64617461736F757263652E73716C2E7374727563742E4669656C64222C226E616D65223A22656E645F6964222C226B657954797065223A224E554C4C222C2274797065223A2D352C2276616C7565223A5B226A6176612E6C616E672E4C6F6E67222C323036383838323930373038323431323033345D7D2C7B2240636C617373223A22696F2E73656174612E726D2E64617461736F757263652E73716C2E7374727563742E4669656C64222C226E616D65223A22747275636B5F6964222C226B657954797065223A224E554C4C222C2274797065223A2D352C2276616C7565223A5B226A6176612E6C616E672E4C6F6E67222C323039373230333835353530323230303833345D7D2C7B2240636C617373223A22696F2E73656174612E726D2E64617461736F757263652E73716C2E7374727563742E4669656C64222C226E616D65223A22706C616E5F6C656176696E675F74696D65222C226B657954797065223A224E554C4C222C2274797065223A39332C2276616C7565223A5B226A6176612E74696D652E4C6F63616C4461746554696D65222C313739323536393537323030305D7D2C7B2240636C617373223A22696F2E73656174612E726D2E64617461736F757263652E73716C2E7374727563742E4669656C64222C226E616D65223A22706C616E5F6172726976696E675F74696D65222C226B657954797065223A224E554C4C222C2274797065223A39332C2276616C7565223A5B226A6176612E74696D652E4C6F63616C4461746554696D65222C313739323537363737323030305D7D2C7B2240636C617373223A22696F2E73656174612E726D2E64617461736F757263652E73716C2E7374727563742E4669656C64222C226E616D65223A22776569676874222C226B657954797065223A224E554C4C222C2274797065223A342C2276616C7565223A37373535307D2C7B2240636C617373223A22696F2E73656174612E726D2E64617461736F757263652E73716C2E7374727563742E4669656C64222C226E616D65223A22766F6C756D65222C226B657954797065223A224E554C4C222C2274797065223A342C2276616C7565223A313535313030307D2C7B2240636C617373223A22696F2E73656174612E726D2E64617461736F757263652E73716C2E7374727563742E4669656C64222C226E616D65223A22737461747573222C226B657954797065223A224E554C4C222C2274797065223A2D362C2276616C7565223A317D2C7B2240636C617373223A22696F2E73656174612E726D2E64617461736F757263652E73716C2E7374727563742E4669656C64222C226E616D65223A227570646174655F74696D65222C226B657954797065223A224E554C4C222C2274797065223A39332C2276616C7565223A5B226A6176612E74696D652E4C6F63616C4461746554696D65222C313739323533333537313030305D7D5D5D7D5D5D7D7D5D5D7D,0,'2026-10-21 05:59:32','2026-10-21 05:59:32'),(792,2234620174508573922,'172.18.0.6:8091:2234620174508573890','serializer=jackson&compressorType=NONE',0x7B2240636C617373223A22696F2E73656174612E726D2E64617461736F757263652E756E646F2E4272616E6368556E646F4C6F67222C22786964223A223137322E31382E302E363A383039313A32323334363230313734353038353733383930222C226272616E63684964223A323233343632303137343530383537333932322C2273716C556E646F4C6F6773223A5B226A6176612E7574696C2E41727261794C697374222C5B7B2240636C617373223A22696F2E73656174612E726D2E64617461736F757263652E756E646F2E53514C556E646F4C6F67222C2273716C54797065223A22555044415445222C227461626C654E616D65223A22647269766572222C226265666F7265496D616765223A7B2240636C617373223A22696F2E73656174612E726D2E64617461736F757263652E73716C2E7374727563742E5461626C655265636F726473222C227461626C654E616D65223A22647269766572222C22726F7773223A5B226A6176612E7574696C2E41727261794C697374222C5B7B2240636C617373223A22696F2E73656174612E726D2E64617461736F757263652E73716C2E7374727563742E526F77222C226669656C6473223A5B226A6176612E7574696C2E41727261794C697374222C5B7B2240636C617373223A22696F2E73656174612E726D2E64617461736F757263652E73716C2E7374727563742E4669656C64222C226E616D65223A226964222C226B657954797065223A225052494D4152595F4B4559222C2274797065223A2D352C2276616C7565223A5B226A6176612E6C616E672E4C6F6E67222C31315D7D2C7B2240636C617373223A22696F2E73656174612E726D2E64617461736F757263652E73716C2E7374727563742E4669656C64222C226E616D65223A22737461747573222C226B657954797065223A224E554C4C222C2274797065223A2D362C2276616C7565223A317D2C7B2240636C617373223A22696F2E73656174612E726D2E64617461736F757263652E73716C2E7374727563742E4669656C64222C226E616D65223A227570646174655F74696D65222C226B657954797065223A224E554C4C222C2274797065223A39332C2276616C7565223A5B226A6176612E74696D652E4C6F63616C4461746554696D65222C313738353833323232353030305D7D5D5D7D5D5D7D2C226166746572496D616765223A7B2240636C617373223A22696F2E73656174612E726D2E64617461736F757263652E73716C2E7374727563742E5461626C655265636F726473222C227461626C654E616D65223A22647269766572222C22726F7773223A5B226A6176612E7574696C2E41727261794C697374222C5B7B2240636C617373223A22696F2E73656174612E726D2E64617461736F757263652E73716C2E7374727563742E526F77222C226669656C6473223A5B226A6176612E7574696C2E41727261794C697374222C5B7B2240636C617373223A22696F2E73656174612E726D2E64617461736F757263652E73716C2E7374727563742E4669656C64222C226E616D65223A226964222C226B657954797065223A225052494D4152595F4B4559222C2274797065223A2D352C2276616C7565223A5B226A6176612E6C616E672E4C6F6E67222C31315D7D2C7B2240636C617373223A22696F2E73656174612E726D2E64617461736F757263652E73716C2E7374727563742E4669656C64222C226E616D65223A22737461747573222C226B657954797065223A224E554C4C222C2274797065223A2D362C2276616C7565223A327D2C7B2240636C617373223A22696F2E73656174612E726D2E64617461736F757263652E73716C2E7374727563742E4669656C64222C226E616D65223A227570646174655F74696D65222C226B657954797065223A224E554C4C222C2274797065223A39332C2276616C7565223A5B226A6176612E74696D652E4C6F63616C4461746554696D65222C313739323533333537313030305D7D5D5D7D5D5D7D7D5D5D7D,0,'2026-10-21 05:59:32','2026-10-21 05:59:32'),(793,2234620174508573930,'172.18.0.6:8091:2234620174508573890','serializer=jackson&compressorType=ZIP',0x504B03041400080808006F6F555D000000000000000000000000030000007A6970EDDD4D6F1B871586D1FF4274A912F3C1E1CC78D5147501A3AAD12ACE22080C839668570D2DA51415D708F2DF3B728D263070D3A4B75DF4FA003122C8223596790C3E7CC9E177ABDF5C1E767777AB47ABEBDBF5DD7E77DAAD8F6FD657CBFFEF6EEF8F97FBF5FDCDD5EDFAB7C7DDCDE55FBE583E3CBF7DBD3A5BFDFDFA6AB9443B76EB765A37EBEDA3A999DB475DD76FB65DD38E9BA19986B19FE666F9DA97EF2FFB64B9C0C7BF3FF7CDD9EAEE6F870FD7BB1CC457ABBFEEBEDDADEF4FD787F567C7E3EEDDF9F5DD6975F6D5773FEF303FFFF3F90FC7B85CF1B377DFEC978B3C79FAF9E38B67CBA74EBB9787FDD3DD9B874F2E97FCFAC5DBDDBB97D787C3C351EE5FDD1EF74FDEEC5E2FBFF9EFBFDD72E5EBBBD3F1FEF2B47EF670A517FBCBDBE3D5DDAF1EBFF9E6F4EEC79FF9E9EF7ABC7DFB137FEAE7CFBF3F5BED5E9DF6C7EC71658EE2177DD38BDBB7CB15BEBADE1FAEFE5B57F9FB872B5BAEF4E69FC77EFDF0F1D7FB771FFE6EFF74F1E48F9F5D7CF9E20F8FBF7CF843BEFFE4AF87B3D5B7BBC3FDFE5F4770D8DDBC5E9FDFDE2CB78BA1D94ECBCF357308EF7F7C1F1DC7D32FCECF7FDE01746DDB8DD330F5DBB11BFAED769CB6C9E3F9F037F99F1FD2D4CDCDD84CDDA6ED9AE4B11C6E77572F4ED7CBC7E1A1CCFDC787F2F0F5CBA15CEE0EBFDB9DF6CFDE5FBA1DE76ED876FDD8354DF6A02E8FCB97EFFF1787F5FC971ED9FF05901990104807C8270F64CCFEBC2B03D90002480B4808247B2C80140092BD1B511948B6CF002900A4072402D28B7440C6ECFDECCA40443A20E300480844A40332666F909581887440C611901088480764B4A4874036221D90D1921E0311E9804C96F41888480764B2A4C740443A2093253D0622D201992CE9219041A4033259D26320221D90C9921E0311E980A46F909581887440264B7A0C44A4033259D243205B910EC864498F81887440664B7A0C44A403325BD26320221D90D9921E0311E980CC96F41048FA944880140062498F81887440664B7A0C44A403325BD26320221D90D9921E0311E980CC96F41048FAD59680140062498F8188F44F1E489BFE79570622D201692CE93110910E4863498F818874401A4B7A0824FD444E400A00B1A4C740443A208D253D0622D201692CE93110910E4863498F818874401A4B7A04A44BDF16012900C4921E0311E980B496F418884807A4B5A4C740443A20AD253D0622D201692DE92190F4DD4F400A00B1A4C740443A20AD253D0622D201692DE93110910E486B498F81887440D23782C2403A910E486B498F81887440D2FF4A560622D201E92CE93110910E48FA6E446520221D90CE921E02E9453A20E9FBD995818874403A4B7A0C44A403920ED1CA40443A209D253D0622D201493F525318C846A403D259D26320221D90F4439995818874407A4B7A0C44A403927EACBF3210910E486F490F810C221D90F4185619884807A4B7A4C740443A20E9B5B83210910E486F498F81887440D24FA7280C642BD201E92DE93110910E48FAF94695818874403696F41888480724FD84BCCA40443A201B4B7A086414E980A49FB15A198848076463498F81887440D24FE9AE0C44A403B2B1A4C740443A20E9D73C1406328974403696F41888480724FDA2A0CA40443A2083253D0622D20149BF6AAE3210910EC860490F81CC221D90F4CB4A2B0311E9800C96F41888480724FDBAEBCA40443A2083253D0622D201499F98A02E903E7D5B04A400104B7A0C44A403923E73476520221D90AD253D0622D201499FDAA63210910EC8D6921E0269453A20E9733F550622D201D95AD26320221D90F4C9D12A0311E9806C2DE93110910E48FAEC81858174221D90AD253D0622D201499F5EB33210910EC868498F81887440D2E79FAD0C44A403325AD24320BD4807247D82E6CA40443A20A3253D0622D201499FC1BC3210910EC868498F81887440D2A7F82F0C24FD0EC080140062498F81887440D2EF81511988480764B2A4C740443A20E93789A90C44A4033259D24320E9371702A400104B7A0C44A4033259D26320221D90F40DB23210910EC864498F81887440D2EFC3571848FABCC580140062498F81887440D26F54591988480764B6A4C740443A20E97772AD0C44A403325BD24320E9532201520088253D0622D201992DE93110910E48FABDC02B0311E980CC96F41888480764B6A48740D2AFB604A400104B7A0C44A47FF240BAF4CFBB3210910E4863498F818874401A4B7A0C44A403D258D24320E9277202520088253D0622D201692CE93110910E4863498F818874401A4B7A0C44A403D258D223209BF46D119002402CE93110910E486B498F818874405A4B7A0C44A403D25AD26320221D90D6921E0249DFFD04A400104B7A0C44A403D25AD26320221D90D6921E0311E980B496F418884807247D23280CA413E980B496F41888480724FDAF646520221D90CE921E0311E980A4EF46540622D201E92CE921905EA40392BE9F5D19884807A4B3A4C740443A20E910AD0C44A403D259D26320221D90F4233585816C443A209D253D0622D201493F945919884807A4B7A4C740443A20E9C7FA2B0311E980F496F410C820D201498F6195818874407A4B7A0C44A403925E8B2B0311E980F496F41888480724FD748AC240B6221D90DE921E0311E980A49F6F54198848076463498F81887440D24FC8AB0C44A403B2B1A4874046910E48FA19AB95818874403696F41888480724FD94EECA40443A201B4B7A0C44A403927ECD4361209348076463498F81887440D22F0AAA0C44A4033258D26320221D90F4ABE62A0311E9800C96F410C82CD20149BFACB43210910EC860498F81887440D2AFBBAE0C44A4033258D26320221D90F48909EA0219D2B745400A00B1A4C740443A20E93377540622D201D95AD26320221D90F4A96D2A0311E9806C2DE9219056A403923EF7536520221D90AD253D0622D201499F1CAD3210910EC8D6921E03C9FE6C3E3D20CB7F0FBFFE01504B07088C269D6756080000F1730200,0,'2026-10-21 05:59:32','2026-10-21 05:59:32'),(794,2234620174508573938,'172.18.0.6:8091:2234620174508573890','serializer=jackson&compressorType=ZIP',0x504B0304140008080800706F555D000000000000000000000000030000007A6970EDDDDF6F5B0719C7E1FFC5E23258E71CFBFCEA154314A92254907517D354556EE29630371E8EB3124DFCEF38A50254E91D2B2F5CE4DD23AD5A94C6CE69EA27F5C75FFBE487C5AF2E779BDBDBC593C5F57E79BBDD1C37CBC3BBE5D5E9FFB7FBBBC3E576797773B55FFEFAB0B9B9FCD357A737CFF76F17678BBF5E5F9D2ED18EDDB29D96CD7278323573FBA4EB56EBA16BDA71DD37533FAEA6B9397DECEB0F977D76BAC0A7BF3FAFA6B3C5ED5F761FAFF77410DF2CFEBCF97EB3BC3B5EEF965F1C0E9BFBF3EBDBE3E2EC9B1F7EDA617EF9C7F37F1DE3E98A5FDC7FB73D5DE4D9F32F9F5EBC38BDEBB879BDDB3EDFBC7B78E7E992DFBE7ABFB97F7DBDDB3D1CE5F6CDFEB07DF66EF3F6F49BFFF9D39DAE7C797B3CDC5D1E972F1EAEF4627BB93F5CDDFEE2E9BBEF8EF7FFFE9E1FFFAC87FDFB1FF953BF7CF9B7B3C5E6CD717BC81E57E6283EEB935EECDF9FAEF0CDF57677F5BFBACADF3E5CD9E94A6FFE71ECD70F6F7FBBBDFFF877FB878B67BFFFE2E2EB57BF7BFAF5C31FF2C33B7FD99F2DBEDFECEEB6FF3C82DDE6E6EDF27C7F73BA5DF4DD309DBEAE9943F8F0E5FBE4389E7F757EFED30EA06BDB6E9CFA69358C5DBF1A86711A92C7F3F16FF2BF3FA4A99B9BB199BA75DF35C963D9ED3757AF8ED7A7B7C34399579F1ECAC3C79F0EE572B3FBCDE6B87DF1E1D2ED3877FDD0ADC6AE69B2077579387DF8F6FF71582F3FF7C81E05901990104807C8CF1EC898FD7A5706B206049016901048F658002900247B37A232906C9F015200C80A9008C84AA4033266EF67570622D201197B404220221D90317B83AC0C44A403328E808440443A20A3253D04B216E9808C96F41888480764B2A4C740443A2093253D0622D201992CE93110910EC864490F81F4221D90C9921E0311E9804C96F418884807247D83AC0C44A4033259D26320221D90C9921E0219443A2093253D0622D201992DE93110910EC86C498F81887440664B7A0C44A403325BD24320E9532201520088253D0622D201992DE93110910EC86C498F81887440664B7A0C44A403325BD24320E9575B02520088253D0622D27FF64056E9AF776520221D90C6921E0311E9803496F418884807A4B1A48740D24FE404A400104B7A0C44A403D258D26320221D90C6921E0311E9803496F418884807A4B1A4474086F46D119002402CE93110910E486B498F818874405A4B7A0C44A403D25AD26320221D90D6921E0249DFFD04A400104B7A0C44A403D25AD26320221D90D6921E0311E980B496F418884807247D23280CA413E980B496F41888480724FD5DB23210910E4867498F81887440D277232A0311E9807496F410C84AA40392BE9F5D19884807A4B3A4C740443A20E910AD0C44A403D259D26320221D90F423358581AC453A209D253D06927D840F90C70F24FD50666520D90730002900C4921E03C9F61920058058D26320D9BB9F80140062490F81F4D97F5D012900C4921E03B1A403B2B2A4C7402CE980A4D7E2CA402CE980AC2CE931104B3A20E9A75314063258D2015959D26320221D90F4F38D2A0311E980AC2DE93110910EC8DA921E0311E980A49FB15A18C828D201595BD26320221D90F453BA2B0311E980AC2DE93110910E48FA350F9581887440D696F410C824D20149BF28A83210910E486F498F81887440D2AF9AAB0C44A403927ED55C6520221D90DE921E0299453A20E99795560622D201E92DE93110910E48FA75D795818874407A4B7A0C44A403923E31415D2063FAB60848012096F418884807247DE68ECA40443A2083253D0622D201499FDAA63210910EC860490F81B4221D90F4B99F2A0311E9800C96F418884807247D72B4CA40443A2083253D0622D201499F3DB030904EA4033258D26320221D90F4E9352B0311E9808C96F418884807247DFED9CA40443A20A3253D04B212E980A44FD05C1988480764B4A4C740443A20E93398570622D201192DE93110910E48FA14FF8581A47F023020058058D26320221D90F4CFC0A80C44A4033259D26320221D90F40F89A90C44A4033259D24320E91F2E0448012096F41888480764B2A4C740443A20E91B646520221D90C9921E03C97E6D002900C4921E02499FB7189002402CE93190EC4604C8E30792FE41959581887440664B7A0C24FB081F20058058D26320221D90D9921E03C9F61920058058D24320E9532201520088253D0692FDD7159002402CE93110910EC86C498F81887440664B7A0C44A403325BD24320E9575B02F2E881ACD35FEFCA40443A208D253D0622D201692CE93110910E4863498F818874401A4B7A0824FD444E400A00B1A4C740443A208D253D0622D201692CE93110910E4863498F818874401A4B7A04644A6F44803C7E20AD253D0622D201692DE93110910E486B498F818874405A4B7A0C44A403D25AD24320E9BB9F80140062498F818874405A4B7A0C44A403D25AD26320221D90D6921E0311E980A46F04858174221D90CE921E0311E980A4BF4B560622D201E92CE93110910E48FA6E446520221D90CE921E0259897440D2F7B32B0311E9807496F418884807241DA295818874403A4B7A0C44A403927EA4A63090B548076465498F81887440D20F65560622D2015959D26320221D90F463FD95818874405696F410482FD201498F6195818874405696F41888480724BD165706921D51012900C4921E0311E980A49F4E5118C8907D081C90C70F646D498F81887440D2CF37AA0C44A403B2B6A4C740443A20E927E4150632666F8B80140062498F81887440D2CF58AD0C24FBCD039002402CE93190ECB100520088253D0622D201595BD2432093480724FD9A87CA40443A20BD253D0622D20149BF28A83210910E486F498F81887440D2AF9A2B0C6416E980F496F41888480724FDB2D2CA40443A20BD253D0622D201E92DE93110910E48FAC4047581CCE9DB2220058058D26320221D90C1921E0311E9800C96F418884807247D6A9BCA40443A20E953DB1406D28A7440064B7A0C44A403923EF7536520221D90C1921E0311E9800C96F4188848FF5C20A7FF1E7EFD1D504B0708394017187B080000F1730200,0,'2026-10-21 05:59:32','2026-10-21 05:59:32'),(795,2234620174508573945,'172.18.0.6:8091:2234620174508573890','serializer=jackson&compressorType=ZIP',0x504B0304140008080800706F555D000000000000000000000000030000007A6970EDDD6D6F5B0719C7E1EF12F1B258E7C1E7A9AF18A24815A182AC7B314D55E5266E097393E1242BD5C477E7A454802ADD63E58617B977499B16A5B5739AFACAFCF3DF3EFEE1E457E787DDCDCDC9E393CBEBCDCD7E77BBDB1CDF6E2ED6FFDE5CDF1DCFF79BBBAB8BEBCDAF8FBBABF33F7DB57E787AFDE6E4D1C95F2F2FD64BB453B769E74DB3191FCFCDD23EEEBA7E3B764D3B6D87661EA67E5E9AF5F7BEFA70D9A7EB053EFDF5653B3C3AB9F9CBE1E3F5AE07F1CDC99F77DFEF3677B79787CD17C7E3EEFDE9E5CDEDC9A36F7EF86987F9E51F4FFF758CEB153F7FFFDD7EBDC8D3675F3E397BBE7EEA76F7EAB07FB67B7BFFC9F592DFBE7CB77BFFEAF270B83FCAFDEBEBE3FEE9DBDD9BF517FFF3975BAF7C73737BBC3BBFDD3CBFBFD2B3FDF9F5F1E2E6174FDE7E77FBFEDF3FF3E35FF578FDEE47FED42F5EFCEDD1C9EEF5EDFE983DAECC517CD6173DBB7EB75EE1EBCBFDE1E27F7595BFBDBFB2F54AAFFE71EC97F71F7FBB7FFFF1EFF60F674F7FFFC5D9D72F7FF7E4EBFB3FE4874FFE72BD597DBF3BDCEDFF790487DDD59BCDE9F5D57ABB18B6E3BC7E5F3387F0E1DBF7C9713CFBEAF4F4A71D40D7B6DD340F733F4EDDD08FE3348FC9E3F9F837F9DF1FD2DC2DCDD4CCDD76E99AE4B11CAE77172F6F2FD78FC34359FA4F0FE5FEF7AF8772BE3BFC6677BB7FFEE1D2EDB474C3D8F553D734D9833A3FAEBF7DFFFF38AC179F7B640F02C8024808A403E4670F64CA7EBF2B03D90202480B4808247B2C80140092BD1B511948B6CF002900A4072402D28B7440A6ECFDECCA40443A20D300480844A40332656F909581887440A609901088480764B2A48740B6221D90C9921E0311E980CC96F41888480764B6A4C740443A20B3253D0622D201992DE9219041A403325BD26320221D90D9921E0311E980A46F909581887440664B7A0C44A403325BD24320A3480764B6A4C740443A208B253D0622D201592CE93110910EC862498F81887440164B7A08247D4A24400A00B1A4C740443A208B253D0622D201592CE93110910EC862498F81887440164B7A0824FD6A4B400A00B1A4C74044FACF1EC890FE7E570622D201692CE93110910E4863498F818874401A4B7A0824FD444E400A00B1A4C740443A208D253D0622D201692CE93110910E4863498F818874401A4B7A0064C8DF16012900C4921E0311E980B496F418884807A4B5A4C740443A20AD253D0622D201692DE92190F4DD4F400A00B1A4C740443A20AD253D0622D201692DE93110910E486B498F81887440D23782C2403A910E486B498F81887440D23F252B0311E9807496F418884807247D37A23210910E4867490F81F4221D90F4FDECCA40443A209D253D0622D2014987686520221D90CE921E0311E980A41FA9290C642BD201E92CE93110910E48FAA1CCCA40443A20BD253D0622D201493FD65F19884807A4B7A4874006910E487A0CAB0C44A403D25BD26320221D90F45A5C19884807A4B7A4C740443A20E9A7531406328A74407A4B7A0C44A403927EBE516520221D90AD253D0622D201493F21AF3210910EC8D6921E0299443A20E967AC560622D201D95AD26320221D90F453BA2B0311E9806C2DE93110910E48FA350F8581CC221D90AD253D0622D20149BF28A83210910EC860498F81887440D2AF9AAB0C44A4033258D243208B480724FDB2D2CA40443A2083253D0692FDBF2B20058058D26320D91F1E80140062498F8164BF3780140062498F81644754400A00B1A44740DA26BB1101F2F081A4CFDC511988480764B4A4C740443A20E953DB540622D201192DE93110910E48FADC4F8581B4221D90D1921E0311E980A44F8E561988480764B4A4C740443A20E9B307560622D201192DE921904EA403923EBD666520221D90C9921E0311E980A4CF3F5B1988480764B2A4C740443A20E913341706D28B7440264B7A0C44A403923E83796520221D90C9921E0311E980A44FF15F1988480764B2A48740D2EF000CC8C307927E0F8CCA40443A20B3253D0622D20149BF494C6520221D90D9921E0311E980A4DF45A93090F49B0B01520088253D0622D20149DF202B0311E980CC96F41888480724FD3E7C9581887440664B7A08247DDE62401E3E90F41B55560622D201592CE93110910E48FA9D5C2B0311E980A4DFC9B53210910EC862490F81A44F890448012096F41888480764B1A4C740443A20E9F702AF0C44A403B258D26320221D90C5921E0249BFDA1290070F644C7FBF2B0311E9803496F418884807A4B1A4C740443A208D253D0622D201692CE92190F41339012900C4921E0311E9803496F418884807A4B1A4C740443A208D253D0622D201692CE911902EBD1101F2F081B496F418884807A4B5A4C740443A20AD253D0622D201692DE93110910E486B490F81A4EF7E02520088253D0622D201692DE93110910E486B498F818874405A4B7A08A4CBDE16012900C4921E03C93E040EC8C30792FE295919884807A4B3A4C740443A20E9BB119581887440D277232A03B1A403D259D24320BD251D90F4FDECCA40443A209D253D0622D2014987686520221D90CE921E0311E980A41FA9290C642BD201E92DE93110910E48FAA1CCCA40443A20BD253D0622D201493FD65F19884807A4B7A4874006910E487A0CAB0C44A403D25BD26320221D90F45A5C19884807A4B7A4C740443A20E9A7531406328A7440B696F41888480724FD7CA3CA40443A205B4B7A0C44A403927E425E6520221D90AD253D0432897440D2CF58AD0C44A403B2B5A4C740443A20E9A774570622D201D95AD26320221D90F46B1E0A0399453A2083253D0622D20149BF28A83210910EC860498F81887440D2AF9AAB0C44A4033258D243208B480724FDB2D2CA40443A2083253D0622D20149BFEEBA3210910EC860498F81887440D22726A80BA46F443A20A3253D0622D201499FB9A33210910EC868498F81887440D2A7B6A90C44A403325AD24320AD4807247DEEA7CA40443A20A3253D0622D201499F1CAD321091FEB940D67FEEFFFD3B504B07086A25A6AC6A080000F1730200,0,'2026-10-21 05:59:32','2026-10-21 05:59:32'),(796,2234620174508573952,'172.18.0.6:8091:2234620174508573890','serializer=jackson&compressorType=ZIP',0x504B0304140008080800706F555D000000000000000000000000030000007A6970EDDD6D6F5B0719C7E1EF12F13258E7C1E7A9AF18A24815A182AC7B314D55E5266E097393E1242BD5C477E7A454802ADD63E58617BD77499B16A5B5739AFACAFCF3DF3EFEE1E4571787DDEDEDC9A393AB9BCDED7E77B7DB1CDF6C2ED7FFDEDEDC1F2FF69BFBEBCB9BCDAF8FBBEB8B3F7DB57E7876F3FAE4F4E4AF5797EB25DAA9DBB4F3A6D98C8FE666691F755DBF1DBBA69DB643330F533F2FCDFA7B5FBEBFEC93F5021FFFFA3274A727B77F397CB8DEF520BE39F9F3EEFBDDE6FEEEEAB0F9E278DCBD3BBBBABD3B39FDE6879F76985FFEF1EC5FC7B85EF1B377DFEDD78B3C79FAE5E3F367EBA7EE762F0FFBA7BB370F9F5C2FF9ED8BB7BB772FAF0E8787A3DCBFBA39EE9FBCD9BD5E7FF13F7FB9F5CA37B777C7FB8BBBCDB3872B3DDF5FDC1C2F6F7FF1F8CD7777EFFEFD333FFE558F376F7FE44FFDFCF9DF4E4F76AFEEF6C7EC71658EE293BEE8F9CDDBF50A5F5DED0F97FFABABFCEDC395AD577AFD8F63BF7AF8F8DBFDBB0F7FB77F387FF2FB2FCEBF7EF1BBC75F3FFC21DF7FF297C3E9C9F7BBC3FDFE9F4770D85DBFDE9CDD5CAFB78B611CE7F5FB9A3984F7DFBE8F8EE3E95767673FED00BAB6EDA67998FB71EA867E1CA7794C1ECF87BFC9FFFE90E66E69A6665E0FA75D92C772B8D95DBEB8BB5A3F0E0F65E93F3E9487DFBF1ECAC5EEF09BDDDDFED9FB4BB7D3D20D63D74F5DD334C983BA38AEBF7DFFFF38ACE79F7A649F0590EC8DA03090AE05E4670F64CA7EBF2B03E9010124FB53B232900110403A40422013208064EF46540622D20199B68044407A910EC894BD9F5D1988480764CADE202B0311E9804CD910AD0C44A4033259D26320221D90C9921E02D98A7440664B7A0C44A403325BD26320221D90D9921E0311E980CC96F41888480764B6A4874006910EC86C498F81887440D237C8CA40443A20B3253D0622D201992DE93110910EC86C490F818C221D90C5921E0311E9802C96F41888480764B1A4C740443A208B253D0622D201592CE92190F42991002900C4921E0311E9802C96F41888480764B1A4C740443A208B253D0622D201592CE92190F4AB2D01F9EC814CE9EF776520221D90C6921E0311E9803496F418884807A4B1A4C740443A208D253D04927E222720058058D26320221D90C6921E0311E9803496F418884807A4B1A4C740443A208D253D02B24D6F44807CFE405A4B7A0C44A403D25AD26320221D90D6921E0311E980B496F418884807A4B5A48740D2773F012900C4921E0311E980B496F418884807A4B5A4C740443A20AD253D0622D20149DF080A03E9443A209D253D0622D20149FF94AC0C44A403D259D26320221D90F4DD88CA40443A209D253D04D28B7440D2F7B32B0311E9807496F418884807241DA295818874403A4B7A0C44A403927EA4A63090AD4807A4B7A4C740443A20E987322B0311E980F496F41888480724FD587F6520221D90DE921E0219443A20E931AC3210910E486F498F81887440D26B716520221D90DE921E0311E980A49F4E5118C828D201D95AD26320221D90F4F38D2A0311E9806C2DE93110910E48FA09799581887440B696F410C824D201493F63B53210910EC8D6921E0311E980A49FD25D19884807646B498F81887440D2AF79280C6416E9800C96F41888480724FDA2A0CA40443A2083253D0622D20149BF6AAE3210910EC860490F812C221D90F4CB4A2B0311E9800C96F41888480724FDBAEBCA40443A2083253D0622D201499F98A02E90A111E9808C96F418884807247DE68ECA40443A20A3253D0622D201499FDAA63210910EC868490F81B4221D90F4B99F2A0311E9808C96F418884807247D72B4CA40443A20A3253D0622D201499F3DB030904EA4033259D26320221D90F4E9352B0311E9804C96F418884807247DFED9CA40443A2093253D04D2676F8B80140062498F8178140B90C9921E03F1281620E933985706E2512C40264B7A0CC4A35880A44FF15F198847B100992DE92190F45B6403520088253D0622D201992DE93190ECB100520088253D06927D00039002402CE92190F4BB6F01520088253D0622D20149DF202B03C9FEDF159002402CE931104B3A20B3253D0662490724FD3E7C958158D201592CE92190F489BD012900C4921E03B1A403B258D26320221D90F43BB9560622D201592CE93110910E48FAAD8E0B03499F330C9002402CE93110910E48FABDC02B0311E9802C96F41888480764B1A4C74044FACF1EC89CFE7E1706927E393220058058D26320221D90C6921E0311E9803496F418884807A4B1A4C740443A208D253D04927EA63320058058D26320221D90C6921E0311E9803496F418884807A4B1A4C740443A20AD253D0232A64754400A00B1A4C740443A20AD253D0622D201692DE93110910E486B498F818874405A4B7A0824DD6780140062498F818874405A4B7A0C44A403D25AD26320221D90D6921E0311E9807496F4104827D20149DF082A0311E9807496F41888480724FD53B23210910E4867498F81887440D277230A03E9453A209D253D0622D20149DFCFAE0C44A403D259D26320221D907488560622D201E92DE92190AD480724FD484D6520221D90DE921E0311E980A41FCAAC0C44A403D25BD26320221D90F463FD85810C221D90DE921E0311E980A4C7B0CA40443A20BD253D0622D20149AFC59581887440B696F410C828D201493F9DA23210910EC8D6921E0311E980A49F6F5419884807646B498F81887440D24FC82B0C6412E9806C2DE93110910E48FA19AB9581887440B696F41888480724FD94EECA40443A2083253D04328B7440D2AF79A80C44A4033258D26320221D90F48B822A0311E9800C96F41888480724FDAAB9C24016910EC860498F81887440D22F2BAD0C44A4033258D26320221D90F4EBAE2B0311E9808C96F408C8D4887440D22726A80C44A403325AD26320221D90F4993B2A0311E9808C96F418884807247D6A9BC2405A910EC868498F81887440D2E77EAA0C44A47F2A90F59F877FFF0E504B0708EA32CF4C5B080000F1730200,0,'2026-10-21 05:59:32','2026-10-21 05:59:32'),(797,2234620174508573958,'172.18.0.6:8091:2234620174508573890','serializer=jackson&compressorType=ZIP',0x504B0304140008080800716F555D000000000000000000000000030000007A6970EDDDDF6F538719C7E1FFC5DA65669D1F3E3EE770B54E63125A86B6945E54154226312CAB893BC7298BAAFEEF73185A2BA4B72B7BBB0BDE3E52515120E660FC44F9F87B7CFCDDE27797BBCDEDEDE2D1E27ABFBCDD6E8E9BE5E1CDF2EAF4FFDBFDDDE172BBBCBBB9DA2F7F7FD8DC5CFEED8BD34FCFF7AF17678B7F5E5F9D3EA31DBB653B2D9BE5FAD1D4CCEDA3AEEB57EBAE69C7D5D04CC3D84F7373FABD2FDF7DEE93D3277CF8EBF3309D2D6EFFB17B7FBBA783F86AF1F7CDB79BE5DDF17AB7FCEC70D8DC9F5FDF1E17675F7DF7F30EF3F3BF9EFF708CA71B7E76FFCDF6F4294F9E7EFEF8E2D9E943C7CDCBDDF6E9E6CDC3074F9FF9F58BB79BFB97D7BBDDC3516E5FED0FDB276F36AF4FBFF8DFFFB8D38D2F6F8F87BBCBE3F2D9C38D5E6C2FF787ABDBDF3C7EF3CDF1FEC71FF9E93FF5B07FFB137FEBE7CFBF3F5B6C5E1DB787EC71658EE2A3FED08BFDDBD30DBEBADEEEAE7EA99BFCE3C38D9D6EF4E6DFC77EFDF0F3AFB7F7EFFF6DFF72F1E4CF9F5D7CF9E24F8FBF7CF84BBEFBE06F87B3C5B79BDDDDF63F47B0DBDCBC5E9EEF6F4E8F8B615A4FA7FB357308EFEEBE0F8EE3E917E7E73FEF00BAB6EDC66998FAF5D80DFD7A3D4EEBE4F1BCFF97FCDF0F69EAE6666CA66E18DB31792CBBFDE6EAC5F1FAF4F3F050E6FEC34379F8FDA743B9DCECFEB0396E9FBDFBEC769CBB61DDF563D7344DF2A02E0FA7DFBEFD7F1CD6F38F3DB24F02C80C4808247BDF00F2E90319B3F77761205D0B0820D9074165203D208074808440064000C97E95AC0C44A40332AE000981887440C6ECB7118581F4221D9031FB80AC0C44A4033266BFCFAE0C44A403325AD26320221D90D1921E0311E9804C96F410C84AA4033259D26320221D90C9921E0311E9804C96F41888480764B2A4C740443A2093253D0432887440D20FC8CA40443A2093253D0622D201992CE93110910EC864498F81887440664B7A08642DD201992DE93110910EC86C498F81887440664B7A0C44A403325BD26320221D90D9921E02495F330C9002402CE93110910EC86C498F81887440664B7A0C44A403325BD2632022FD570F644EDFDF8581A45F8E0C48012096F418884807A4B1A4C740443A208D253D0622D201692CE93110910E4863490F81A4CF7406A400104B7A0C44A403D258D26320221D90C6921E0311E9803496F418884807A4B5A44740A6F4880A48012096F418884807A4B5A4C740443A20AD253D0622D201692DE93110910E486B490F81A4FB0C9002402CE93110910E486B498F818874405A4B7A0C44A403D25AD26320221D90CE921E02E9443A20E907416520221D90CE921E0311E980A4BF4A560622D201E92CE93110910E48FADB88C2407A910E4867498F81887440D2DF67570622D201E92CE93110910E483A442B0311E980F496F410C84AA403927EA6A63210910E486F498F81887440D24F65560622D201E92DE93110910E48FAB9FEC24006910E486F498F81887440D263586520221D90DE921E0311E980A4D7E2CA40443A202B4B7A08642DD201499F4E51198848076465498F81887440D2E71B550622D2015959D26320221D90F4097985818C221D9095253D0622D201499FB15A198848076465498F81887440D2A774570622D201192CE9219049A403927ECD436520221D90C1921E0311E980A45F14541988480764B0A4C740443A20E957CD1506328B7440064B7A0C44A403927E59696520221D90C1921E03C9DE3780140062498F80CCE9C722209F3E90B5253D0692DD88002900C4921E03C93E050E48012096F41848F658002900C4921E0311E980AC2DE9219056A40392BEB44D6520221D90B5253D06624907247DEDA7CA402CE980AC2DE93110A7BB0392BE385A65204E770764B4A487403AA7BB0392BE7A606520221D90D1921E0311E980A42FAF591988480764B4A4C740443A20E9EBCF1606D28B7440464B7A0C44A40392BE40736520221D90D1921E0311E980A4AF605E1988480764B2A48740D26F910D48012096F41888480764B2A4C740443A20E9F7C0A80C44A4033259D26320221D90F49BC41406927EF72D400A00B1A4C740443A20E97751AA0C44A4033259D26320221D90F4DB8C550622D201992DE92190F485BD012900C4921E0311E980CC96F41888480724FD46959581887440664B7A0C44A403927E27D7C240D2D70C03A400104B7A0C44A403325BD26320221D90F47B81570622D201992DE9311091FE6B07B2CEDFDF8581A45F8E0C48012096F418884807A4B1A4C740443A208D253D0622D201692CE93110910E4863490F81A4CF7406A400104B7A0C44A403D258D26320221D90C6921E0311E9803496F418884807A4B5A407407E8111159002402CE93110910E486B498F818874405A4B7A0C44A403D25AD26320221D90D6921E0249F71920058058D26320221D90D6921E0311E980B496F418884807A4B5A4C740443A209D253D04D2897440D20F82CA40443A209D253D0622D201497F95AC0C44A403D259D26320221D90F4B7118581F4221D90CE921E0311E980A4BFCFAE0C44A403D259D26320221D907488560622D201E92DE9219095480724FD4C4D6520221D90DE921E0311E980A49FCAAC0C44A403D25BD26320221D90F473FD85810C221D90DE921E0311E980A4C7B0CA40443A20BD253D0622D20149AFC595818874405696F410C85AA403923E9DA23210910EC8CA921E0311E980A4CF37AA0C44A403B2B2A4C740443A20E913F20A0319453A202B4B7A0C44A403923E63B53210910EC8CA921E0311E980A44FE9AE0C44A4033258D2432093480724FD9A87CA40443A2083253D0622D20149BF28A83210910EC860498F81887440D2AF9A2B0C6416E9800C96F41888480724FDB2D2CA40443A2083253D0622D20149BFEEBA3210910EC8DA921E01691B910E48FAC2049581887440D696F418884807247DE58ECA40443A206B4B7A0C44A40392BEB44D6120AD4807646D498F81887440D2D77EAA0C44A47F2C90D37F0F3FFE05504B0708D2AD02715C080000F1730200,0,'2026-10-21 05:59:35','2026-10-21 05:59:35');
/*!40000 ALTER TABLE `undo_log` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `user`
--

DROP TABLE IF EXISTS `user`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user` (
  `id` bigint NOT NULL COMMENT 'long主键id雪花',
  `account` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '账号，50字符最长，18汉字',
  `user_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '用户名，不会很长的吧',
  `phone_number` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `password` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '密码，100长',
  `salt` varchar(20) NOT NULL COMMENT '盐值，加密密码',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_account` (`account`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `user`
--

LOCK TABLES `user` WRITE;
/*!40000 ALTER TABLE `user` DISABLE KEYS */;
INSERT INTO `user` VALUES (121231122332123,'mita123','米塔','19878787676','2026-07-19 12:51:47','2026-07-19 12:51:47','2032cf8d03cec35aacd1585394fb2527','mita');
/*!40000 ALTER TABLE `user` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `user_order`
--

DROP TABLE IF EXISTS `user_order`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user_order` (
  `id` varchar(50) NOT NULL,
  `user_id` bigint NOT NULL COMMENT '发订单的用户Id',
  `status` tinyint NOT NULL COMMENT '1,未取件2,已取件3,运输中4,已完成5,拒,6,被用户取消',
  `sender_organ_id` bigint NOT NULL COMMENT '起始机构',
  `sender_name` varchar(30) NOT NULL,
  `sender_address` varchar(255) NOT NULL,
  `sender_province` varchar(50) DEFAULT NULL COMMENT '发件人省份',
  `sender_city` varchar(50) DEFAULT NULL COMMENT '发件人城市',
  `sender_region` varchar(50) DEFAULT NULL COMMENT '发件人区/县',
  `sender_longitude` decimal(10,6) DEFAULT NULL COMMENT '发件人经度',
  `sender_latitude` decimal(10,6) DEFAULT NULL COMMENT '发件人纬度',
  `sender_phone` varchar(20) NOT NULL,
  `receiver_organ_id` bigint NOT NULL COMMENT '终点机构',
  `receiver_name` varchar(30) NOT NULL,
  `receiver_phone` varchar(20) NOT NULL,
  `receiver_address` varchar(255) NOT NULL,
  `receiver_province` varchar(50) DEFAULT NULL COMMENT '收件人省份',
  `receiver_city` varchar(50) DEFAULT NULL COMMENT '收件人城市',
  `receiver_region` varchar(50) DEFAULT NULL COMMENT '收件人区/县',
  `receiver_longitude` decimal(10,6) DEFAULT NULL COMMENT '收件人经度',
  `receiver_latitude` decimal(10,6) DEFAULT NULL COMMENT '收件人纬度',
  `item_info` varchar(255) NOT NULL,
  `estimate_weight` int NOT NULL COMMENT '用户预估重量',
  `estimate_volume` int NOT NULL COMMENT '用户预估体积',
  `weight` int DEFAULT NULL COMMENT '实际重量(g）',
  `volume` int DEFAULT NULL COMMENT '实际体积(cm3)',
  `total_price` int DEFAULT NULL COMMENT '总价是多少(分)',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `cancel_time` datetime DEFAULT NULL COMMENT '取消时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_order_user_status` (`user_id`,`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `user_order`
--

LOCK TABLES `user_order` WRITE;
/*!40000 ALTER TABLE `user_order` DISABLE KEYS */;
INSERT INTO `user_order` VALUES ('MY12000006',121231122332123,1,2068882907082412035,'张三','北京市东城区解放路1号','北京市','北京市','东城区',116.416334,39.928359,'13800138000',2068879663379767300,'李四','13900139000','江苏省南京市鼓楼区鼓楼广场','江苏省','南京市','鼓楼区',118.782807,32.060648,'笔记本电脑一台，含原装充电器',1500,5000,NULL,NULL,NULL,'2026-11-02 11:51:26','2026-11-02 11:51:26',NULL),('MY12000007',121231122332123,1,2068882907082412035,'张三','北京市东城区解放路1号','北京市','北京市','东城区',116.416334,39.928359,'13800138000',2068879663379767300,'李四','13900139000','江苏省南京市鼓楼区鼓楼广场','江苏省','南京市','鼓楼区',118.782807,32.060648,'烧饼10个装(新鲜日期)',1500,5000,NULL,NULL,NULL,'2026-11-02 11:53:13','2026-11-02 11:53:13',NULL),('MYTEST0001',121231122332123,4,2068882907082412035,'测试寄件人1','北京市东城区测试路1号','北京市','北京市','东城区',116.398479,39.924562,'13800000001',2068879663379767300,'测试收件人1','13900000001','江苏省南京市鼓楼区测试路1号','江苏省','南京市','鼓楼区',118.782807,32.060648,'文件，重约1kg',1,1,1,1,1200,'2026-10-05 08:00:00','2026-10-06 11:00:00',NULL),('MYTEST0002',121231122332123,4,2068882907082412035,'测试寄件人2','北京市东城区测试路2号','北京市','北京市','东城区',116.398479,39.924562,'13800000002',2068879663379767300,'测试收件人2','13900000002','江苏省南京市鼓楼区测试路2号','江苏省','南京市','鼓楼区',118.782807,32.060648,'衣物，重约3kg',3,2,3,2,1800,'2026-10-05 08:10:00','2026-10-06 11:00:00',NULL),('MYTEST0003',121231122332123,4,2068882907082412035,'测试寄件人3','北京市东城区测试路3号','北京市','北京市','东城区',116.398479,39.924562,'13800000003',2068879663379767300,'测试收件人3','13900000003','江苏省南京市鼓楼区测试路3号','江苏省','南京市','鼓楼区',118.782807,32.060648,'数码产品，重约5kg',5,1,5,1,3500,'2026-10-05 08:20:00','2026-10-06 11:00:00',NULL),('MYTEST0004',121231122332123,4,2068882907082412035,'测试寄件人4','北京市东城区测试路4号','北京市','北京市','东城区',116.398479,39.924562,'13800000004',2068879663379767300,'测试收件人4','13900000004','江苏省南京市鼓楼区测试路4号','江苏省','南京市','鼓楼区',118.782807,32.060648,'书籍，重约8kg',8,3,8,3,2200,'2026-10-05 08:30:00','2026-10-06 11:00:00',NULL),('MYTEST0005',121231122332123,4,2068882907082412035,'测试寄件人5','北京市东城区测试路5号','北京市','北京市','东城区',116.398479,39.924562,'13800000005',2068879663379767300,'测试收件人5','13900000005','江苏省南京市鼓楼区测试路5号','江苏省','南京市','鼓楼区',118.782807,32.060648,'日用品，重约10kg',10,4,10,4,2600,'2026-10-05 08:40:00','2026-10-06 11:00:00',NULL);
/*!40000 ALTER TABLE `user_order` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `waybill`
--

DROP TABLE IF EXISTS `waybill`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `waybill` (
  `id` bigint NOT NULL COMMENT '主键ID(运单号ID)',
  `order_id` varchar(64) NOT NULL COMMENT '对应订单号',
  `start_organ_id` bigint NOT NULL COMMENT '起始地机构ID',
  `end_organ_id` bigint NOT NULL COMMENT '终止地机构ID',
  `current_organ_id` bigint DEFAULT NULL COMMENT '目前在的机构ID',
  `next_organ_id` bigint DEFAULT NULL COMMENT '下一个机构ID',
  `weight` int DEFAULT NULL COMMENT 'g为单位',
  `volume` int DEFAULT NULL COMMENT 'cm3为单位',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '状态: 1-新建, 2-到达节点, 3-运输中, 4-到达终点',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_current_organ` (`current_organ_id`),
  KEY `idx_status` (`status`),
  KEY `idx_waybill_start_organ` (`start_organ_id`),
  KEY `idx_waybill_order_status` (`order_id`,`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='运单表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `waybill`
--

LOCK TABLES `waybill` WRITE;
/*!40000 ALTER TABLE `waybill` DISABLE KEYS */;
INSERT INTO `waybill` VALUES (9000000000000000001,'MYTEST0001',2068882907082412035,2068879663379767300,2068879663379767300,2068879663379767300,1,1,4,'2026-10-05 08:30:00','2026-10-06 11:00:00'),(9000000000000000002,'MYTEST0002',2068882907082412035,2068879663379767300,2068879663379767300,2068879663379767300,3,2,4,'2026-10-05 08:40:00','2026-10-06 11:00:00'),(9000000000000000003,'MYTEST0003',2068882907082412035,2068879663379767300,2068879663379767300,2068879663379767300,5,1,4,'2026-10-05 08:50:00','2026-10-06 11:00:00'),(9000000000000000004,'MYTEST0004',2068882907082412035,2068879663379767300,2068879663379767300,2068879663379767300,8,3,4,'2026-10-05 09:00:00','2026-10-06 11:00:00'),(9000000000000000005,'MYTEST0005',2068882907082412035,2068879663379767300,2068879663379767300,2068879663379767300,10,4,4,'2026-10-05 09:10:00','2026-10-06 11:00:00');
/*!40000 ALTER TABLE `waybill` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping events for database 'my-express-user'
--

--
-- Dumping routines for database 'my-express-user'
--
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-13  8:18:55
