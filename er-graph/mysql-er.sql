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
-- Position to start replication or point-in-time recovery from
--

-- CHANGE REPLICATION SOURCE TO SOURCE_LOG_FILE='binlog.000032', SOURCE_LOG_POS=33904300;

--
-- Current Database: `my-express-user`
--

CREATE DATABASE /*!32312 IF NOT EXISTS*/ `my-express-user` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;

USE `my-express-user`;

--
-- Table structure for table `address_book`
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
  CONSTRAINT `courier_task_courier_id_foreign` FOREIGN KEY (`courier_id`) REFERENCES `courier` (`id`),
  CONSTRAINT `courier_task_order_id_foreign` FOREIGN KEY (`order_id`) REFERENCES `user_order` (`id`),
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
  CONSTRAINT `task_waybill_task_id_foreign` FOREIGN KEY (`task_id`) REFERENCES `transport_task` (`id`),
  CONSTRAINT `task_waybill_waybill_id_foreign` FOREIGN KEY (`waybill_id`) REFERENCES `waybill` (`id`),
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
  CONSTRAINT `transport_task_driver_id_foreign` FOREIGN KEY (`driver_id`) REFERENCES `driver` (`id`),
  CONSTRAINT `transport_task_truck_id_foreign` FOREIGN KEY (`truck_id`) REFERENCES `truck` (`id`),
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

LOCK TABLES `truck_driver` WRITE;
/*!40000 ALTER TABLE `truck_driver` DISABLE KEYS */;
/*!40000 ALTER TABLE `truck_driver` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `undo_log`
--
-- Dumping data for table `undo_log`
--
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
  CONSTRAINT `user_order_user_id_foreign` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`),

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
  CONSTRAINT `waybill_order_id_foreign` FOREIGN KEY (`order_id`) REFERENCES `user_order` (`id`),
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
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-11-04  7:41:10
