-- MySQL dump 10.13  Distrib 8.4.7, for Win64 (x86_64)
--
-- Host: 127.0.0.1    Database: my-express-user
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
INSERT INTO `address_book` VALUES (2078729757767729153,121231122332123,'ä¼Šæ£®','åŒ—äº¬å¸‚åŒ—äº¬å¸‚ä¸œåŸŽåŒºæ™¯å±±å¤§é“1å·','19709291876',1,'2026-07-23 18:51:43','2026-07-23 18:51:43');
INSERT INTO `address_book` VALUES (2078730657701789698,121231122332123,'ç±³å¨…','æ±Ÿè‹çœå—äº¬å¸‚é¼“æ¥¼åŒºé¼“æ¥¼å¹¿åœº','19709291876',0,'2026-07-19 14:36:24','2026-07-19 14:36:24');
INSERT INTO `address_book` VALUES (2078802472130211841,121231122332123,'æ°å…‹','å¹¿è¥¿å£®æ—è‡ªæ²»åŒºå—å®å¸‚æ±Ÿå—åŒºè‰¯å‡¤æ±Ÿå›½å®¶æ£®æž—å…¬å›­','18978765656',0,'2026-07-19 19:21:46','2026-07-23 18:51:43');
INSERT INTO `address_book` VALUES (2078802625339748354,121231122332123,'çŽ›æ ¼ä¸½ç‰¹','åŒ—äº¬å¸‚åŒ—äº¬å¸‚ä¸œåŸŽåŒºæ•…å®«åšç‰©é¦†','15267847564',0,'2026-07-19 19:22:23','2026-07-19 19:22:23');
INSERT INTO `address_book` VALUES (2079819342669078529,121231122332123,'ä¼ŠèŠ™ç³','åŒ—äº¬å¸‚åŒ—äº¬å¸‚è¥¿åŸŽåŒºåŒ—äº¬åŠ¨ç‰©å›­','18987876787',0,'2026-07-22 14:42:27','2026-07-22 14:42:27');
/*!40000 ALTER TABLE `address_book` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `admin`
--

DROP TABLE IF EXISTS `admin`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `admin` (
  `id` bigint NOT NULL COMMENT 'ä¸»é”®ID(é›ªèŠ±ç®—æ³•)',
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'ç”¨æˆ·å§“å',
  `account` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'ç™»å½•è´¦å·',
  `password` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'ç™»å½•å¯†ç (åŠ å¯†åŽ)',
  `salt` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'å¯†ç ç›å€¼',
  `image` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'å¤´åƒ',
  `last_login_in` datetime DEFAULT NULL COMMENT 'æœ€åŽç™»å½•æ—¶é—´',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'åˆ›å»ºæ—¶é—´',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'æ›´æ–°æ—¶é—´',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_account` (`account`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='ç®¡ç†å‘˜è¡¨';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `admin`
--

LOCK TABLES `admin` WRITE;
/*!40000 ALTER TABLE `admin` DISABLE KEYS */;
INSERT INTO `admin` VALUES (1,'å²è’‚èŠ¬','jinsaiyang','579d9ec9d0c3d687aaa91289ac2854e4','123','https://tse3-mm.cn.bing.net/th/id/OIP-C.fQekf-57dh9wQEWmJWtTMwHaJZ?w=146&h=186&c=7&r=0&o=7&dpr=1.4&pid=1.7&rm=3','2026-07-27 13:21:31','2026-07-27 13:21:34','2026-07-27 14:38:44');
/*!40000 ALTER TABLE `admin` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `courier`
--

DROP TABLE IF EXISTS `courier`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `courier` (
  `id` bigint NOT NULL COMMENT 'å¿«é€’å‘˜IDï¼ˆé›ªèŠ±ç®—æ³•ç”Ÿæˆï¼‰',
  `organ_bid` bigint NOT NULL COMMENT 'æ‰€å±žæœºæž„id',
  `account` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'è´¦å·',
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'å§“å',
  `password` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'å¯†ç ï¼ˆåŠ å¯†åŽï¼‰',
  `salt` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'å¯†ç ç›å€¼',
  `phone` char(11) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'æ‰‹æœºå·',
  `on_duty` tinyint NOT NULL DEFAULT '0' COMMENT 'åœ¨å²—ä¸Žå¦,0ä¼‘æ¯,1åœ¨å²—',
  `status` tinyint DEFAULT '1' COMMENT 'çŠ¶æ€ï¼š0-ç¦ç”¨ï¼Œ1-å¯ç”¨',
  `app_image` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT 'https://ts1.tc.mm.bing.net/th/id/OIP-C.vZBLq0dPIFnapKWAmsUa6gHaHa?w=111&h=128&c=8&rs=1&qlt=90&o=6&dpr=1.4&pid=3.1&rm=2' COMMENT 'å¿«é€’å‘˜appå¤´åƒ',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT 'åˆ›å»ºæ—¶é—´',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'æ›´æ–°æ—¶é—´',
  `delete_flag` tinyint DEFAULT '0' COMMENT 'åˆ é™¤æ ‡å¿—ï¼š0-æœªåˆ é™¤ï¼Œ1-å·²åˆ é™¤',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_account` (`account`),
  KEY `idx_phone` (`phone`),
  KEY `idx_status` (`status`),
  KEY `idx_courier_organ_delete` (`organ_bid`,`delete_flag`),
  KEY `idx_courier_on_duty_delete` (`on_duty`,`delete_flag`),
  KEY `idx_updateTime_deleteFlag` (`update_time`,`delete_flag`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='å¿«é€’å‘˜è¡¨';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `courier`
--

LOCK TABLES `courier` WRITE;
/*!40000 ALTER TABLE `courier` DISABLE KEYS */;
INSERT INTO `courier` VALUES (2070347814768361473,2068882907082412035,'my_J4T8Ve','æ‚Ÿç©º','e2948ad3e0395682597d3b363ac8a8b9','B2kI4ewjhl','19709211828',1,1,'https://ts1.tc.mm.bing.net/th/id/OIP-C.nQKDK3zuDT2WG3UFbvs9NQAAAA?w=193&h=193&c=8&rs=1&qlt=90&o=6&dpr=1.4&pid=3.1&rm=2','2026-06-26 11:25:58','2026-07-02 11:05:27',0);
INSERT INTO `courier` VALUES (2070348100002004993,2069652937449537538,'my_udTEKP','è¾¾å°”','4ba3f45710147a51d7c2f2c0244097d2','weiCDEYKGz','15984655875',1,1,'https://tse4-mm.cn.bing.net/th/id/OIP-C.jpT_D-GV6dTTjr0EBb0_qgHaHa?w=159&h=180&c=7&r=0&o=7&dpr=1.4&pid=1.7&rm=3','2026-06-26 11:27:06','2026-07-02 11:05:27',0);
INSERT INTO `courier` VALUES (2070423189724790786,2068879663379767300,'my_6pYqgS','æœªæ¥æ‚Ÿé¥­','bff2c690b33d094e850d68ea4f22a453','ygYmSotG1z','19709291876',1,1,'https://my-express-manager-courier-image-bucket.oss-cn-beijing.aliyuncs.com/images/2026/06/26/1782462311212_tgeifh.jpg','2026-06-26 16:25:29','2026-07-02 11:05:27',0);
INSERT INTO `courier` VALUES (2072576421091745794,2072575862523699201,'my_SHJAic','å¸ƒå°”çŽ›','8a491e70ee815042cb6803106b97e3f9','aiY20jZ641','19789899898',1,1,'https://my-express-manager-courier-image-bucket.oss-cn-beijing.aliyuncs.com/images/2026/07/02/1782975698214_a0ittk.webp','2026-07-02 15:01:40','2026-07-02 15:01:40',0);
INSERT INTO `courier` VALUES (2079817717367889922,2079816586306658305,'my_6QMlYl','æ¯”å…‹','25de136296df1ef12ed41fc27461d8a9','PaA7api9Oh','18978787656',1,1,'https://my-express-manager-courier-image-bucket.oss-cn-beijing.aliyuncs.com/images/2026/07/22/1784702158253_3em67b.jpg','2026-07-22 14:35:59','2026-07-22 14:35:59',0);
INSERT INTO `courier` VALUES (2081182445809934338,2068878997680754690,'my_3TDmkE','æµ‹è¯•','5a51879846a28c5f404b24fc2d69b44e','1Gt9ovRuTr','19892839821',1,1,'https://my-express-manager-courier-image-bucket.oss-cn-beijing.aliyuncs.com/images/2026/07/26/1785027530019_q2b1ht.png','2026-07-26 08:58:56','2026-07-26 08:59:07',1);
INSERT INTO `courier` VALUES (2096192311832416258,2069652937449537538,'my_xBMSaz','æµ‹è¯•1','6595dd91b32bf0fbcff6cc283835f99d','dsNNtHuuqM','19809283782',1,1,'https://my-express-manager-courier-image-bucket.oss-cn-beijing.aliyuncs.com/images/2026/09/05/1788606163504_ftl1ik.jpg','2026-09-05 11:02:47','2026-09-06 08:41:31',1);
INSERT INTO `courier` VALUES (2096755117109010434,2096519242055073793,'my_NynnVe','dw2','f3ed8e684c21b31916725ad04020a942','4yNw9rilhF','14323232322',1,1,'','2026-09-07 00:19:10','2026-09-07 00:19:19',1);
INSERT INTO `courier` VALUES (2097201726477938690,2068882907082412033,'my_Wux6DR','æµ‹è¯•1','74442d4c5e6323f3324a0ffbdcc90040','tie6hAbERh','19709291876',1,1,'https://my-express-manager-courier-image-bucket.oss-cn-beijing.aliyuncs.com/images/2026/09/08/1788846823330_kvcnp8.jpg','2026-09-08 05:53:50','2026-09-08 05:54:29',1);
INSERT INTO `courier` VALUES (2097202472560734209,2068878997680754690,'my_1Aq9LM','æµ‹è¯•1','e018d8e3c6993886f2751c6b1dcc9414','GUT8znJEak','19798987878',1,1,'https://my-express-manager-courier-image-bucket.oss-cn-beijing.aliyuncs.com/images/2026/09/08/1788847006648_o5usmq.jpg','2026-09-08 05:56:48','2026-09-08 05:57:27',1);
/*!40000 ALTER TABLE `courier` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `courier_task`
--

DROP TABLE IF EXISTS `courier_task`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `courier_task` (
  `id` bigint NOT NULL COMMENT 'ä¸»é”®ID (å»ºè®®é›ªèŠ±ç®—æ³•ç”Ÿæˆ)',
  `task_type` tinyint NOT NULL COMMENT '1å–ä»¶ï¼Œ2æ´¾ä»¶',
  `order_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'å…³è”è®¢å•å·/è¿å•å·',
  `courier_id` bigint NOT NULL COMMENT 'è¿é€’å‘˜ID',
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'å®¢æˆ·å§“å',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'å®¢æˆ·æ‰‹æœºå·',
  `address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'è¯¦ç»†ç”¨æˆ·åœ°å€',
  `item_info` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'ç‰©å“ä¿¡æ¯(é‡é‡/ä½“ç§¯/ç‰©å“å)',
  `estimate_weight` int NOT NULL COMMENT 'ç”¨æˆ·è®¤ä¸ºçš„é‡é‡',
  `estimate_volume` int NOT NULL COMMENT 'ç”¨æˆ·è®¤ä¸ºçš„ä½“ç§¯',
  `cred_images` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'å‡­è¯ç…§ç‰‡',
  `status` tinyint NOT NULL DEFAULT '0' COMMENT 'ä»»åŠ¡çŠ¶æ€: 0æ–°å»ºï¼Œ1è¿›è¡Œä¸­ï¼Œ2å·²å®Œæˆ',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'åˆ›å»ºæ—¶é—´',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'æ›´æ–°æ—¶é—´',
  PRIMARY KEY (`id`),
  KEY `idx_phone` (`phone`),
  KEY `idx_courier_task_courier_status_type` (`courier_id`,`status`,`task_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='å¿«é€’å‘˜ä»»åŠ¡è¡¨';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `courier_task`
--

LOCK TABLES `courier_task` WRITE;
/*!40000 ALTER TABLE `courier_task` DISABLE KEYS */;
INSERT INTO `courier_task` VALUES (9900000000000001,1,'TST_ORDER_PICKUP_1',9900000000000010,'æµ‹è¯•å¯„ä»¶äºº','13800138001','æµ‹è¯•åœ°å€A','å–ä»¶æµ‹è¯•ç‰©å“',1000,2000,'[\"pickup.jpg\"]',2,'2026-12-20 07:12:56','2026-12-20 07:12:56');
INSERT INTO `courier_task` VALUES (9900000000000002,2,'TST_ORDER_DISPATCH_1',9900000000000010,'æµ‹è¯•æ”¶ä»¶äºº','13800138002','æµ‹è¯•åœ°å€B','æ´¾ä»¶æµ‹è¯•ç‰©å“',1000,2000,NULL,2,'2026-12-20 07:12:56','2026-12-20 07:13:29');
INSERT INTO `courier_task` VALUES (9000000000000000201,1,'MYTEST0001',2070347814768361473,'æµ‹è¯•å¯„ä»¶äºº1','13800000001','åŒ—äº¬å¸‚ä¸œåŸŽåŒºæµ‹è¯•è·¯1å·','æ–‡ä»¶ï¼Œé‡çº¦1kg',1,1,NULL,2,'2026-10-05 09:00:00','2026-10-05 10:00:00');
INSERT INTO `courier_task` VALUES (9000000000000000202,2,'MYTEST0001',2070423189724790786,'æµ‹è¯•æ”¶ä»¶äºº1','13900000001','æ±Ÿè‹çœå—äº¬å¸‚é¼“æ¥¼åŒºæµ‹è¯•è·¯1å·','æ–‡ä»¶ï¼Œé‡çº¦1kg',1,1,NULL,2,'2026-10-06 09:30:00','2026-10-06 11:00:00');
INSERT INTO `courier_task` VALUES (9000000000000000203,1,'MYTEST0002',2070347814768361473,'æµ‹è¯•å¯„ä»¶äºº2','13800000002','åŒ—äº¬å¸‚ä¸œåŸŽåŒºæµ‹è¯•è·¯2å·','è¡£ç‰©ï¼Œé‡çº¦3kg',3,2,NULL,2,'2026-10-05 09:10:00','2026-10-05 10:10:00');
INSERT INTO `courier_task` VALUES (9000000000000000204,2,'MYTEST0002',2070423189724790786,'æµ‹è¯•æ”¶ä»¶äºº2','13900000002','æ±Ÿè‹çœå—äº¬å¸‚é¼“æ¥¼åŒºæµ‹è¯•è·¯2å·','è¡£ç‰©ï¼Œé‡çº¦3kg',3,2,NULL,2,'2026-10-06 09:35:00','2026-10-06 11:00:00');
INSERT INTO `courier_task` VALUES (9000000000000000205,1,'MYTEST0003',2070347814768361473,'æµ‹è¯•å¯„ä»¶äºº3','13800000003','åŒ—äº¬å¸‚ä¸œåŸŽåŒºæµ‹è¯•è·¯3å·','æ•°ç äº§å“ï¼Œé‡çº¦5kg',5,1,NULL,2,'2026-10-05 09:20:00','2026-10-05 10:20:00');
INSERT INTO `courier_task` VALUES (9000000000000000206,2,'MYTEST0003',2070423189724790786,'æµ‹è¯•æ”¶ä»¶äºº3','13900000003','æ±Ÿè‹çœå—äº¬å¸‚é¼“æ¥¼åŒºæµ‹è¯•è·¯3å·','æ•°ç äº§å“ï¼Œé‡çº¦5kg',5,1,NULL,2,'2026-10-06 09:40:00','2026-10-06 11:00:00');
INSERT INTO `courier_task` VALUES (9000000000000000207,1,'MYTEST0004',2070347814768361473,'æµ‹è¯•å¯„ä»¶äºº4','13800000004','åŒ—äº¬å¸‚ä¸œåŸŽåŒºæµ‹è¯•è·¯4å·','ä¹¦ç±ï¼Œé‡çº¦8kg',8,3,NULL,2,'2026-10-05 09:30:00','2026-10-05 10:30:00');
INSERT INTO `courier_task` VALUES (9000000000000000208,2,'MYTEST0004',2070423189724790786,'æµ‹è¯•æ”¶ä»¶äºº4','13900000004','æ±Ÿè‹çœå—äº¬å¸‚é¼“æ¥¼åŒºæµ‹è¯•è·¯4å·','ä¹¦ç±ï¼Œé‡çº¦8kg',8,3,NULL,2,'2026-10-06 09:45:00','2026-10-06 11:00:00');
INSERT INTO `courier_task` VALUES (9000000000000000209,1,'MYTEST0005',2070347814768361473,'æµ‹è¯•å¯„ä»¶äºº5','13800000005','åŒ—äº¬å¸‚ä¸œåŸŽåŒºæµ‹è¯•è·¯5å·','æ—¥ç”¨å“ï¼Œé‡çº¦10kg',10,4,NULL,2,'2026-10-05 09:40:00','2026-10-05 10:40:00');
INSERT INTO `courier_task` VALUES (9000000000000000210,2,'MYTEST0005',2070423189724790786,'æµ‹è¯•æ”¶ä»¶äºº5','13900000005','æ±Ÿè‹çœå—äº¬å¸‚é¼“æ¥¼åŒºæµ‹è¯•è·¯5å·','æ—¥ç”¨å“ï¼Œé‡çº¦10kg',10,4,NULL,2,'2026-10-06 09:50:00','2026-10-06 11:00:00');
/*!40000 ALTER TABLE `courier_task` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `driver`
--

DROP TABLE IF EXISTS `driver`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `driver` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ä¸»é”®ID',
  `name` varchar(64) NOT NULL COMMENT 'å¸æœºå§“å',
  `organ_id` bigint NOT NULL COMMENT 'æ‰€å±žæœºæž„ID',
  `status` tinyint NOT NULL COMMENT '1,ç©ºé–‘2,æŽ¥è´§ä¸­3,è¿è¾“ä¸­',
  `phone` char(11) NOT NULL COMMENT 'æ‰‹æœºå·(ç™»å½•å‡­è¯)',
  `account` varchar(64) DEFAULT NULL COMMENT 'è´¦å·',
  `password` varchar(128) DEFAULT NULL COMMENT 'å¯†ç ',
  `salt` varchar(64) DEFAULT NULL COMMENT 'å¯†ç ç›',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT 'åˆ›å»ºæ—¶é—´',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'æ›´æ–°æ—¶é—´',
  `is_deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT 'é€»è¾‘åˆ é™¤(0æœªåˆ é™¤ 1å·²åˆ é™¤)',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_phone` (`phone`),
  UNIQUE KEY `uk_driver_account` (`account`),
  KEY `idx_driver_organ_status_deleted` (`organ_id`,`status`,`is_deleted`)
) ENGINE=InnoDB AUTO_INCREMENT=2097203544729694211 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='å¸æœºè¡¨';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `driver`
--

LOCK TABLES `driver` WRITE;
/*!40000 ALTER TABLE `driver` DISABLE KEYS */;
INSERT INTO `driver` VALUES (8,'é“¶æ—¶',2068882907082412033,1,'15756473879','MYD_S0EG89','422314fe09d44880f1be53844d2ecc2c','ltH8qbbanU','2026-07-15 18:06:47','2026-09-09 07:50:32',0);
INSERT INTO `driver` VALUES (9,'æµ‹è¯•',114514,1,'19709291876','MYD_5GhoUd','c60320a43f507dd09f08a643dddecd24','I2RY9iwqhg','2026-07-16 14:47:35','2026-07-19 18:07:55',1);
INSERT INTO `driver` VALUES (10,'ç¥žä¹',2068882907082412035,1,'19878675645','MYD_xrt9Aa','50bb04aa8b578e1fb8bc245d0eb959f0','97g4sV3HRl','2026-07-19 18:37:37','2026-10-31 11:31:37',0);
INSERT INTO `driver` VALUES (11,'é˜¿8',2068882907082412035,1,'18978876776','MYD_GNCyAC','8aaee8d71a106af31e96454a7588fec0','dMufwWYzvy','2026-07-19 18:38:01','2026-10-22 01:29:59',0);
INSERT INTO `driver` VALUES (12,'çŒ¿é£žè–è’²',2068882907082412034,1,'18978876772','MYD_kibwFw','709404d875d0a30b6a13a5388fa64288','0rXQ9fnRC3','2026-07-19 18:38:41','2026-09-09 07:50:43',0);
INSERT INTO `driver` VALUES (9900000000000020,'æµ‹è¯•å¸æœº20',2068882907082412035,3,'13900000020','tstdrv20',NULL,NULL,'2026-12-20 07:12:56','2026-12-20 07:13:32',0);
INSERT INTO `driver` VALUES (9900000000000021,'æµ‹è¯•å¸æœº21',2068882907082412035,3,'13900000021','tstdrv21',NULL,NULL,'2026-12-20 07:12:56','2026-12-20 07:12:56',0);
INSERT INTO `driver` VALUES (9900000000000022,'æµ‹è¯•å¸æœº22',2068882907082412035,1,'13900000022','tstdrv22',NULL,NULL,'2026-12-20 07:12:56','2026-12-20 07:13:36',0);
INSERT INTO `driver` VALUES (2079818193966653442,'å¿—æ‘å¦™',2068882907082412035,2,'18978567464','MYD_JvFnfF','cc23d045aba5e9b0206a50e6980463eb','eMZ76Q5yNn','2026-07-22 14:37:53','2026-10-23 01:35:03',0);
INSERT INTO `driver` VALUES (2079818383469502465,'è¿‘è—¤å‹‹',2068882907082412034,1,'17867676568','MYD_TAeRhx','6a7ae504a7657f4c2f9bb06aaf3459cd','SKCYVx8faG','2026-07-22 14:38:38','2026-09-09 07:50:43',0);
INSERT INTO `driver` VALUES (2079887631776628737,'åœŸæ–¹åå››éƒŽ',2068882907082412034,1,'16576765656','MYD_UIIjzw','1dfaf9f4106007b90d0c5056d93f4f0d','PbWHMcjwQ6','2026-07-22 19:13:49','2026-08-04 16:31:49',0);
INSERT INTO `driver` VALUES (2079887812517576705,'æ€»æ‚Ÿ',2068882907082412033,1,'17685474638','MYD_V8jhWw','2941db0faa952e098b65ccd5d96c5303','LBKp0yNk5x','2026-07-22 19:14:32','2026-07-22 19:14:32',0);
INSERT INTO `driver` VALUES (2079888088792186881,'æ¡‚',2068878997680754690,1,'17767667722','MYD_EBMQrZ','823242cb6aa7815c073db051b1b6ee21','em3RCUFHEb','2026-07-22 19:15:37','2026-10-17 06:12:29',0);
INSERT INTO `driver` VALUES (2079888166487474177,'ä¼Šä¸½èŽŽç™½',2068878997680754690,1,'14765647364','MYD_TXhd4n','04822dc8af1fb78daec6e6cd0e2bff5f','Dez3kPSdEe','2026-07-22 19:15:56','2026-07-22 19:15:56',0);
INSERT INTO `driver` VALUES (2079888281986023426,'å‡¯ç‘Ÿç³',2068879176823709699,1,'17685474634','MYD_1VNPQm','940d4c7cd2c0d92320f94d55ecf82c68','oolV0mQCCe','2026-07-22 19:16:24','2026-07-22 20:18:27',0);
INSERT INTO `driver` VALUES (2079888359089913858,'ç™»åŠ¿',2068879176823709699,1,'17685474633','MYD_lz6rDG','2303dc84bba834197c22e02e5c349c49','pGJwBPfFPd','2026-07-22 19:16:42','2026-07-22 19:16:42',0);
INSERT INTO `driver` VALUES (2080116571187318786,'å°çŽ‰',2072573857432477698,1,'16738574635','MYD_ygKhui','5fd29a81f03a136715f8a0f6d4bda98c','L0KnBs0SEd','2026-07-23 10:23:32','2026-07-23 10:32:11',0);
INSERT INTO `driver` VALUES (2081183002930962433,'ä½ å¥½',2068882907082412033,1,'19892839283','MYD_M7Esix','c471ac0afdfab5e55af69f6f8a1dfa7e','Ex4Eqw60zo','2026-07-26 09:01:09','2026-07-26 09:01:17',1);
INSERT INTO `driver` VALUES (2097203544729694210,'ä½ å¥½',2068878997680754690,1,'18978987887','MYD_EJzA4P','9f8fa5e0981c0d073e2c9d19019ce308','taSQlslQZh','2026-09-08 06:01:04','2026-09-08 06:01:04',1);
/*!40000 ALTER TABLE `driver` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `freight_rule`
--

DROP TABLE IF EXISTS `freight_rule`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `freight_rule` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ä¸»é”®ID',
  `rule_type` tinyint NOT NULL COMMENT 'ç­–ç•¥ç±»åž‹: 1- åŒåŽ¿,2-åŒåŸŽ,3-çœå†…, 4-è·¨çœ',
  `coefficient` int NOT NULL DEFAULT '6000' COMMENT 'è½»æŠ›ç³»æ•°(é€šå¸¸å¿«é€’ä¸º6000æˆ–8000)',
  `first_weight` int NOT NULL COMMENT 'é¦–é‡é‡é‡, å•ä½: å…‹(g)',
  `first_price` int NOT NULL COMMENT 'é¦–é‡ä»·æ ¼, å•ä½: åˆ†(ä¾‹å¦‚: 1200ä»£è¡¨12å…ƒ)',
  `additional_weight` int NOT NULL COMMENT 'ç»­é‡æ­¥é•¿, å•ä½: å…‹(g)',
  `additional_price` int NOT NULL COMMENT 'ç»­é‡ä»·æ ¼(æ¯ä¸ªæ­¥é•¿), å•ä½: åˆ†',
  `created_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'åˆ›å»ºæ—¶é—´',
  `updated_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'æ›´æ–°æ—¶é—´',
  `is_deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT 'é€»è¾‘åˆ é™¤: 0-æœªåˆ é™¤, 1-å·²åˆ é™¤',
  PRIMARY KEY (`id`),
  KEY `idx_freight_rule_type_deleted` (`rule_type`,`is_deleted`)
) ENGINE=InnoDB AUTO_INCREMENT=15 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='ç‰©æµè¿è´¹è®¡è´¹è§„åˆ™è¡¨';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `freight_rule`
--

LOCK TABLES `freight_rule` WRITE;
/*!40000 ALTER TABLE `freight_rule` DISABLE KEYS */;
INSERT INTO `freight_rule` VALUES (7,1,6000,1000,500,1000,100,'2026-07-23 18:35:03','2026-07-23 18:35:03',0);
INSERT INTO `freight_rule` VALUES (8,2,6000,1000,800,1000,200,'2026-07-23 18:35:03','2026-07-23 18:35:03',0);
INSERT INTO `freight_rule` VALUES (9,3,6000,1000,1000,1000,300,'2026-07-23 18:35:03','2026-07-23 18:35:03',0);
INSERT INTO `freight_rule` VALUES (10,4,6000,1000,1200,1000,500,'2026-07-23 18:35:03','2026-07-23 18:35:03',0);
/*!40000 ALTER TABLE `freight_rule` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Temporary view structure for view `hard_courier`
--

DROP TABLE IF EXISTS `hard_courier`;
/*!50001 DROP VIEW IF EXISTS `hard_courier`*/;
SET @saved_cs_client     = @@character_set_client;
/*!50503 SET character_set_client = utf8mb4 */;
/*!50001 CREATE VIEW `hard_courier` AS SELECT 
 1 AS `id`*/;
SET character_set_client = @saved_cs_client;

--
-- Table structure for table `leaf_alloc`
--

DROP TABLE IF EXISTS `leaf_alloc`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `leaf_alloc` (
  `biz_tag` varchar(128) NOT NULL DEFAULT '' COMMENT 'ä¸šåŠ¡æ ‡è¯†',
  `max_id` bigint NOT NULL DEFAULT '1' COMMENT 'å½“å‰æœ€å¤§ID',
  `step` int NOT NULL COMMENT 'å·æ®µæ­¥é•¿',
  `description` varchar(256) DEFAULT NULL COMMENT 'ä¸šåŠ¡æè¿°',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`biz_tag`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `leaf_alloc`
--

LOCK TABLES `leaf_alloc` WRITE;
/*!40000 ALTER TABLE `leaf_alloc` DISABLE KEYS */;
INSERT INTO `leaf_alloc` VALUES ('order',1,2000,'è®¢å•æœåŠ¡','2026-06-15 02:47:54');
INSERT INTO `leaf_alloc` VALUES ('user',1,2000,'ç”¨æˆ·æœåŠ¡','2026-06-15 02:47:54');
/*!40000 ALTER TABLE `leaf_alloc` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `message_outbox`
--

DROP TABLE IF EXISTS `message_outbox`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `message_outbox` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `biz_id` varchar(64) NOT NULL COMMENT 'ä¸šåŠ¡idï¼Œå’Œbiz_typeç»„åˆæˆå”¯ä¸€çš„å¹‚ç­‰idï¼Œé˜²æ­¢é‡å¤å‘é€',
  `exchange` varchar(128) NOT NULL DEFAULT '',
  `routing_key` varchar(128) NOT NULL DEFAULT '',
  `payload` text NOT NULL COMMENT 'æ¶ˆæ¯å†…å®¹ï¼Œåªåºåˆ—åŒ–æ–‡æœ¬ï¼Œéœ€è¦å‘é€çš„æ—¶å€™å†ååºåˆ—åŒ–',
  `status` tinyint NOT NULL DEFAULT '0' COMMENT '0-å¾…å‘é€ 1-å·²å‘é€ 2-å¤±è´¥',
  `retry_count` int NOT NULL DEFAULT '0' COMMENT 'é‡è¯•æ¬¡æ•°',
  `next_retry_at` datetime DEFAULT NULL COMMENT 'ä¸‹æ¬¡é‡è¯•æ—¶é—´',
  `claimed_at` datetime DEFAULT NULL COMMENT 'æŒæœ‰è¿‡æœŸæ—¶é—´',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'åˆ›å»ºæ—¶é—´',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'æ›´æ–°æ—¶é—´',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_biz` (`biz_id`,`exchange`,`routing_key`),
  KEY `idx_status_next` (`status`,`next_retry_at`),
  KEY `idx_status` (`status`) COMMENT 'çŠ¶æ€ç´¢å¼•'
) ENGINE=InnoDB AUTO_INCREMENT=12 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='outboxæœ¬åœ°äº‹åŠ¡è¡¨ï¼Œå­˜å‚¨rabbitmqçš„æ¶ˆæ¯ä»¬';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `message_outbox`
--

LOCK TABLES `message_outbox` WRITE;
/*!40000 ALTER TABLE `message_outbox` DISABLE KEYS */;
INSERT INTO `message_outbox` VALUES (1,'MY12000006','courierTask.direct','courierTask.create','{\"name\":\"å¼ ä¸‰\",\"orderId\":\"MY12000006\",\"phone\":\"13800138000\",\"address\":\"åŒ—äº¬å¸‚ä¸œåŸŽåŒºè§£æ”¾è·¯1å·\",\"itemInfo\":\"ç¬”è®°æœ¬ç”µè„‘ä¸€å°ï¼Œå«åŽŸè£…å……ç”µå™¨\",\"longitude\":116.416334,\"latitude\":39.928359,\"taskType\":\"PICK_UP\",\"estimateWeight\":1500,\"estimateVolume\":5000}',1,1,'2026-11-03 10:55:18','2026-11-03 18:56:17','2026-11-02 11:51:26','2026-12-20 07:00:55');
INSERT INTO `message_outbox` VALUES (2,'MY12000007','courierTask.direct','courierTask.create','{\"name\":\"å¼ ä¸‰\",\"orderId\":\"MY12000007\",\"phone\":\"13800138000\",\"address\":\"åŒ—äº¬å¸‚ä¸œåŸŽåŒºè§£æ”¾è·¯1å·\",\"itemInfo\":\"çƒ§é¥¼10ä¸ªè£…(æ–°é²œæ—¥æœŸ)\",\"longitude\":116.416334,\"latitude\":39.928359,\"taskType\":\"PICK_UP\",\"estimateWeight\":1500,\"estimateVolume\":5000}',1,1,'2026-11-03 10:55:21','2026-11-03 18:56:18','2026-11-02 11:53:13','2026-12-20 07:00:55');
INSERT INTO `message_outbox` VALUES (6,'TST_ORDER_SENDMSG_1:PICK_UP','courierTask.direct','courierTask.create','{\"name\":\"Test Receiver\",\"orderId\":\"TST_ORDER_SENDMSG_1\",\"phone\":\"13800138002\",\"address\":\"Test Address B\",\"itemInfo\":\"Test Item\",\"longitude\":116.4,\"latitude\":39.9,\"taskType\":1,\"estimateWeight\":1000,\"estimateVolume\":2000}',1,0,NULL,'2026-12-20 15:16:06','2026-12-20 07:12:56','2026-12-20 07:13:05');
INSERT INTO `message_outbox` VALUES (7,'9900000000000040','dispatch.direct','dispatch.arriveFreightPlan','{\"organId\":\"2068879663379767300\",\"wayBillIdList\":[]}',1,0,NULL,'2026-12-20 15:16:16','2026-12-20 07:13:07','2026-12-20 07:13:15');
INSERT INTO `message_outbox` VALUES (8,'TST_ORDER_PICKUP_1','order.direct','order.statusUpdate','{\"orderId\":\"TST_ORDER_PICKUP_1\",\"weight\":1200,\"volume\":3000}',1,0,NULL,'2026-12-20 15:16:26','2026-12-20 07:13:17','2026-12-20 07:13:25');
INSERT INTO `message_outbox` VALUES (9,'TST_ORDER_PICKUP_1','transport.direct','transport.infoCreate','{\"startId\":\"2068882907082412035\",\"orderId\":\"TST_ORDER_PICKUP_1\",\"endId\":\"2068879663379767300\"}',1,0,NULL,'2026-12-20 15:16:26','2026-12-20 07:13:17','2026-12-20 07:13:26');
/*!40000 ALTER TABLE `message_outbox` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `mongo_message_outbox`
--

DROP TABLE IF EXISTS `mongo_message_outbox`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `mongo_message_outbox` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `biz_id` varchar(64) NOT NULL COMMENT 'ä¸šåŠ¡idï¼Œå’Œactionç»„åˆæˆå”¯ä¸€å¹‚ç­‰é”®',
  `action` varchar(128) NOT NULL COMMENT 'MongoåŠ¨ä½œåï¼Œå¦‚route.save',
  `payload` text NOT NULL COMMENT 'åŠ¨ä½œå‚æ•°ï¼ŒJSON',
  `status` tinyint NOT NULL DEFAULT '0' COMMENT '0-å¾…å‘é€ 1-å·²å‘é€ 2-å¤±è´¥',
  `retry_count` int NOT NULL DEFAULT '0' COMMENT 'é‡è¯•æ¬¡æ•°',
  `next_retry_at` datetime DEFAULT NULL COMMENT 'ä¸‹æ¬¡é‡è¯•æ—¶é—´',
  `claimed_at` datetime DEFAULT NULL COMMENT 'æŒæœ‰è¿‡æœŸæ—¶é—´',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'åˆ›å»ºæ—¶é—´',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'æ›´æ–°æ—¶é—´',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_biz_action` (`biz_id`,`action`) COMMENT 'ä¸šåŠ¡id+åŠ¨ä½œå,å”¯ä¸€,å¹‚ç­‰,é˜²æ­¢é‡å¤æ‰§è¡Œ',
  KEY `idx_status_next` (`status`,`next_retry_at`),
  KEY `idx_status` (`status`) COMMENT 'çŠ¶æ€ç´¢å¼•'
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='Mongo outboxæœ¬åœ°äº‹åŠ¡è¡¨';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `mongo_message_outbox`
--

LOCK TABLES `mongo_message_outbox` WRITE;
/*!40000 ALTER TABLE `mongo_message_outbox` DISABLE KEYS */;
/*!40000 ALTER TABLE `mongo_message_outbox` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `redis_message_outbox`
--

DROP TABLE IF EXISTS `redis_message_outbox`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `redis_message_outbox` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `biz_id` varchar(64) NOT NULL COMMENT 'ä¸šåŠ¡idï¼Œå’Œactionç»„åˆæˆå”¯ä¸€å¹‚ç­‰é”®',
  `action` varchar(128) NOT NULL COMMENT 'RedisåŠ¨ä½œåï¼Œå¦‚freight.push',
  `payload` text NOT NULL COMMENT 'åŠ¨ä½œå‚æ•°ï¼ŒJSON',
  `status` tinyint NOT NULL DEFAULT '0' COMMENT '0-å¾…å‘é€ 1-å·²å‘é€ 2-å¤±è´¥',
  `retry_count` int NOT NULL DEFAULT '0' COMMENT 'é‡è¯•æ¬¡æ•°',
  `next_retry_at` datetime DEFAULT NULL COMMENT 'ä¸‹æ¬¡é‡è¯•æ—¶é—´',
  `claimed_at` datetime DEFAULT NULL COMMENT 'æŒæœ‰è¿‡æœŸæ—¶é—´',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'åˆ›å»ºæ—¶é—´',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'æ›´æ–°æ—¶é—´',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_biz_action` (`biz_id`,`action`) COMMENT 'ä¸šåŠ¡id+åŠ¨ä½œå,å”¯ä¸€,å¹‚ç­‰,é˜²æ­¢é‡å¤æ‰§è¡Œ',
  KEY `idx_status_next` (`status`,`next_retry_at`),
  KEY `idx_status` (`status`) COMMENT 'çŠ¶æ€ç´¢å¼•'
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='Redis outboxæœ¬åœ°äº‹åŠ¡è¡¨';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `redis_message_outbox`
--

LOCK TABLES `redis_message_outbox` WRITE;
/*!40000 ALTER TABLE `redis_message_outbox` DISABLE KEYS */;
/*!40000 ALTER TABLE `redis_message_outbox` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `task_waybill`
--

DROP TABLE IF EXISTS `task_waybill`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `task_waybill` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT COMMENT 'ä¸»é”®(è‡ªå¢ž)',
  `task_id` bigint NOT NULL COMMENT 'ä»»åŠ¡ID(å…³è”transport_task.id)',
  `waybill_id` bigint NOT NULL COMMENT 'è¿å•ID(å…³è”waybill.id)',
  `load_time` datetime DEFAULT NULL COMMENT 'è£…è½¦æ—¶é—´',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'åˆ›å»ºæ—¶é—´',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_task_waybill` (`task_id`,`waybill_id`),
  KEY `idx_waybill_id` (`waybill_id`)
) ENGINE=InnoDB AUTO_INCREMENT=13 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='ä»»åŠ¡-è¿å•å…³è”è¡¨';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `task_waybill`
--

LOCK TABLES `task_waybill` WRITE;
/*!40000 ALTER TABLE `task_waybill` DISABLE KEYS */;
INSERT INTO `task_waybill` VALUES (6,9000000000000000101,9000000000000000001,'2026-10-05 12:05:00','2026-10-05 12:05:00');
INSERT INTO `task_waybill` VALUES (7,9000000000000000101,9000000000000000002,'2026-10-05 12:05:00','2026-10-05 12:05:00');
INSERT INTO `task_waybill` VALUES (8,9000000000000000101,9000000000000000003,'2026-10-05 12:05:00','2026-10-05 12:05:00');
INSERT INTO `task_waybill` VALUES (9,9000000000000000102,9000000000000000004,'2026-10-05 12:05:00','2026-10-05 12:05:00');
INSERT INTO `task_waybill` VALUES (10,9000000000000000102,9000000000000000005,'2026-10-05 12:05:00','2026-10-05 12:05:00');
INSERT INTO `task_waybill` VALUES (12,9900000000000041,9900000000000050,'2026-12-20 07:12:56','2026-12-20 07:12:56');
/*!40000 ALTER TABLE `task_waybill` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `tiny_id_info`
--

DROP TABLE IF EXISTS `tiny_id_info`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `tiny_id_info` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT COMMENT 'è‡ªå¢žä¸»é”®',
  `biz_type` varchar(63) NOT NULL DEFAULT '' COMMENT 'ä¸šåŠ¡ç±»åž‹ï¼Œå”¯ä¸€',
  `begin_id` bigint NOT NULL DEFAULT '0' COMMENT 'å¼€å§‹idï¼Œä»…è®°å½•åˆå§‹å€¼ï¼Œæ— å…¶ä»–å«ä¹‰ã€‚åˆå§‹åŒ–æ—¶begin_idå’Œmax_idåº”ç›¸åŒ',
  `max_id` bigint NOT NULL DEFAULT '0' COMMENT 'å½“å‰æœ€å¤§id',
  `step` int DEFAULT '0' COMMENT 'æ­¥é•¿',
  `delta` int NOT NULL DEFAULT '1' COMMENT 'æ¯æ¬¡idå¢žé‡',
  `remainder` int NOT NULL DEFAULT '0' COMMENT 'ä½™æ•°',
  `create_time` timestamp NOT NULL DEFAULT '2009-12-31 16:00:00' COMMENT 'åˆ›å»ºæ—¶é—´',
  `update_time` timestamp NOT NULL DEFAULT '2009-12-31 16:00:00' COMMENT 'æ›´æ–°æ—¶é—´',
  `version` bigint NOT NULL DEFAULT '0' COMMENT 'ç‰ˆæœ¬å·',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uniq_biz_type` (`biz_type`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb3 COMMENT='idä¿¡æ¯è¡¨';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `tiny_id_info`
--

LOCK TABLES `tiny_id_info` WRITE;
/*!40000 ALTER TABLE `tiny_id_info` DISABLE KEYS */;
INSERT INTO `tiny_id_info` VALUES (1,'test',1,400001,100000,1,0,'2018-07-21 15:52:58','2026-07-19 06:52:38',5);
INSERT INTO `tiny_id_info` VALUES (2,'test_odd',1,300001,100000,2,1,'2018-07-21 15:52:58','2026-06-15 05:53:34',6);
INSERT INTO `tiny_id_info` VALUES (3,'user_order',1,12100000,100000,1,0,'2009-12-31 16:00:00','2026-11-02 11:10:52',21);
INSERT INTO `tiny_id_info` VALUES (4,'transport_task',1,1400001,100000,1,0,'2009-12-31 16:00:00','2026-10-31 11:31:34',19);
/*!40000 ALTER TABLE `tiny_id_info` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `tiny_id_token`
--

DROP TABLE IF EXISTS `tiny_id_token`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `tiny_id_token` (
  `id` int unsigned NOT NULL AUTO_INCREMENT COMMENT 'è‡ªå¢žid',
  `token` varchar(255) NOT NULL DEFAULT '' COMMENT 'token',
  `biz_type` varchar(63) NOT NULL DEFAULT '' COMMENT 'æ­¤tokenå¯è®¿é—®çš„ä¸šåŠ¡ç±»åž‹æ ‡è¯†',
  `remark` varchar(255) NOT NULL DEFAULT '' COMMENT 'å¤‡æ³¨',
  `create_time` timestamp NOT NULL DEFAULT '2009-12-31 16:00:00' COMMENT 'åˆ›å»ºæ—¶é—´',
  `update_time` timestamp NOT NULL DEFAULT '2009-12-31 16:00:00' COMMENT 'æ›´æ–°æ—¶é—´',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb3 COMMENT='tokenä¿¡æ¯è¡¨';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `tiny_id_token`
--

LOCK TABLES `tiny_id_token` WRITE;
/*!40000 ALTER TABLE `tiny_id_token` DISABLE KEYS */;
INSERT INTO `tiny_id_token` VALUES (1,'0f673adf80504e2eaa552f5d791b644c','test','1','2017-12-14 08:36:46','2017-12-14 08:36:48');
INSERT INTO `tiny_id_token` VALUES (2,'0f673adf80504e2eaa552f5d791b644c','test_odd','1','2017-12-14 08:36:46','2017-12-14 08:36:48');
INSERT INTO `tiny_id_token` VALUES (3,'0f673adf80504e2eaa552f5d791b644c','user_order','ç”¨æˆ·ä¸‹å¯„å¿«è®¢å•','2026-06-15 05:51:10','2026-06-15 05:51:12');
INSERT INTO `tiny_id_token` VALUES (4,'0f673adf80504e2eaa552f5d791b644b','transport_task','è¿è¾“ä»»åŠ¡','2026-06-15 05:51:10','2026-06-15 05:51:12');
/*!40000 ALTER TABLE `tiny_id_token` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `transport_task`
--

DROP TABLE IF EXISTS `transport_task`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `transport_task` (
  `id` bigint NOT NULL COMMENT 'ä¸»é”®(é›ªèŠ±ç®—æ³•)',
  `task_no` varchar(32) NOT NULL COMMENT 'ä»»åŠ¡å•å·(ç»™äººçœ‹çš„ï¼Œå¦‚TR20260718001)',
  `driver_id` bigint NOT NULL COMMENT 'å¸æœºid',
  `start_id` bigint DEFAULT NULL COMMENT 'èµ·ç‚¹ID(ç«™ç‚¹/åŸŽå¸‚)',
  `end_id` bigint DEFAULT NULL COMMENT 'ç»ˆç‚¹ID(ç«™ç‚¹/åŸŽå¸‚)',
  `truck_id` bigint DEFAULT NULL COMMENT 'è½¦è¾†ID',
  `plan_leaving_time` datetime DEFAULT NULL COMMENT 'è®¡åˆ’å‘è½¦æ—¶é—´',
  `leaving_time` datetime DEFAULT NULL COMMENT 'å®žé™…å‘è½¦æ—¶é—´',
  `plan_arriving_time` datetime DEFAULT NULL COMMENT 'è®¡åˆ’åˆ°è¾¾æ—¶é—´',
  `arriving_time` datetime DEFAULT NULL COMMENT 'å®žé™…åˆ°è¾¾æ—¶é—´',
  `back_time` datetime DEFAULT NULL COMMENT 'å›žè½¦æ—¶é—´',
  `weight` int DEFAULT '0' COMMENT 'è½½é‡(kg)',
  `volume` int DEFAULT '0' COMMENT 'ä½“ç§¯(mÂ³)',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT 'çŠ¶æ€: 1-å¾…å‡ºå‘ 2-è¿è¾“ä¸­ 3-å·²åˆ°è¾¾ 4-å·²ç»“æŸ',
  `start_cred_list` varchar(512) DEFAULT NULL COMMENT 'æ‹‰è´§è¿è¾“å‡­è¯å‡­è¯åˆ—è¡¨',
  `end_cred_list` varchar(512) DEFAULT NULL COMMENT 'åˆ°ç«™å‡­è¯',
  `is_deleted` tinyint NOT NULL DEFAULT '0' COMMENT 'é€»è¾‘åˆ é™¤: 0-æœªåˆ é™¤ 1-å·²åˆ é™¤',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'åˆ›å»ºæ—¶é—´',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'æ›´æ–°æ—¶é—´',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_task_no` (`task_no`),
  KEY `idx_truck_id` (`truck_id`),
  KEY `idx_status` (`status`),
  KEY `idx_plan_leaving_time` (`plan_leaving_time`),
  KEY `idx_transport_task_start_deleted` (`start_id`,`is_deleted`),
  KEY `idx_transport_task_driver_status_deleted` (`driver_id`,`status`,`is_deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='è¿è¾“ä»»åŠ¡è¡¨';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `transport_task`
--

LOCK TABLES `transport_task` WRITE;
/*!40000 ALTER TABLE `transport_task` DISABLE KEYS */;
INSERT INTO `transport_task` VALUES (9900000000000040,'TSTARRIVE01',9900000000000020,2068882907082412035,2068879663379767300,9900000000000030,NULL,NULL,NULL,'2026-12-20 15:13:07',NULL,0,0,3,NULL,'[\"arrive.jpg\"]',0,'2026-12-20 07:12:56','2026-12-20 07:13:06');
INSERT INTO `transport_task` VALUES (9900000000000041,'TSTSTART01',9900000000000020,2068882907082412035,2068879663379767300,9900000000000030,NULL,'2026-12-20 15:13:32',NULL,NULL,NULL,0,0,2,'[\"start.jpg\"]',NULL,0,'2026-12-20 07:12:56','2026-12-20 07:13:31');
INSERT INTO `transport_task` VALUES (9900000000000042,'TSTBACK01',9900000000000022,2068882907082412035,2068879663379767300,9900000000000031,NULL,NULL,NULL,NULL,'2026-12-20 15:13:36',0,0,4,NULL,NULL,0,'2026-12-20 07:12:56','2026-12-20 07:13:36');
INSERT INTO `transport_task` VALUES (9900000000000043,'TSTBACK02',9900000000000021,2068882907082412035,2068879663379767300,NULL,NULL,NULL,NULL,NULL,NULL,0,0,3,NULL,NULL,0,'2026-12-20 07:12:56','2026-12-20 07:12:56');
INSERT INTO `transport_task` VALUES (2116493296847753218,'DTT1300002',10,2068882907082412035,2068882907082412034,2097203855502200837,'2026-10-31 21:31:39',NULL,'2026-10-31 23:31:39',NULL,NULL,500000,10000000,1,NULL,NULL,0,'2026-10-31 11:31:39','2026-10-31 11:31:39');
INSERT INTO `transport_task` VALUES (9000000000000000101,'DTTTEST001',10,2068882907082412035,2068879663379767300,2078799289131708418,'2026-10-05 12:00:00','2026-10-05 12:05:00','2026-10-06 08:00:00','2026-10-06 08:10:00','2026-10-06 09:00:00',9,4,4,NULL,NULL,0,'2026-10-05 11:50:00','2026-10-06 09:00:00');
INSERT INTO `transport_task` VALUES (9000000000000000102,'DTTTEST002',11,2068882907082412035,2068879663379767300,2079888790830596097,'2026-10-05 12:00:00','2026-10-05 12:05:00','2026-10-06 08:00:00','2026-10-06 08:10:00','2026-10-06 09:00:00',18,7,4,NULL,NULL,0,'2026-10-05 11:50:00','2026-10-06 09:00:00');
/*!40000 ALTER TABLE `transport_task` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `truck`
--

DROP TABLE IF EXISTS `truck`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `truck` (
  `id` bigint NOT NULL COMMENT 'ä¸»é”®ID',
  `number` varchar(20) NOT NULL COMMENT 'è½¦ç‰Œå·',
  `next_organ_id` bigint DEFAULT NULL,
  `type` tinyint NOT NULL COMMENT 'è½¦è¾†ç±»åž‹: 1-å¾®å¡, 2-è½»å¡, 3-ä¸­å¡, 4-é‡å¡, 5-åŠæŒ‚è½¦',
  `organ_id` bigint NOT NULL COMMENT 'æ‰€å±žæœºæž„id',
  `weight` int NOT NULL DEFAULT '0' COMMENT 'æœ€å¤§è½½é‡(g)',
  `volume` int NOT NULL DEFAULT '0' COMMENT 'è½¦åŽ¢ä½“ç§¯(ç«‹æ–¹åŽ˜ç±³)',
  `status` tinyint NOT NULL COMMENT '1å¾…è°ƒåº¦2è¿è¾“ä¸­',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'åˆ›å»ºæ—¶é—´',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'æ›´æ–°æ—¶é—´',
  `is_deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT 'é€»è¾‘åˆ é™¤: 0-æœªåˆ é™¤, 1-å·²åˆ é™¤',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_number` (`number`),
  KEY `idx_truck_organ_status_deleted` (`organ_id`,`status`,`is_deleted`),
  KEY `idx_truck_deleted_create` (`is_deleted`,`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='å¡è½¦/è½¦è¾†ä¿¡æ¯è¡¨';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `truck`
--

LOCK TABLES `truck` WRITE;
/*!40000 ALTER TABLE `truck` DISABLE KEYS */;
INSERT INTO `truck` VALUES (9900000000000030,'TSTTRK030',NULL,1,2068882907082412035,5000,5000,1,'2026-12-20 07:12:56','2026-12-20 07:12:56',0);
INSERT INTO `truck` VALUES (9900000000000031,'TSTTRK031',NULL,1,2068882907082412035,5000,5000,1,'2026-12-20 07:12:56','2026-12-20 07:13:36',0);
INSERT INTO `truck` VALUES (2078376840325947394,'è‹f11433',NULL,2,2068882907082412033,11111,22222,1,'2026-07-18 15:10:27','2026-07-18 19:58:52',1);
INSERT INTO `truck` VALUES (2078799289131708418,'è‹FB5742',NULL,1,2068882907082412035,10000001,20000000,1,'2026-07-19 19:09:07','2026-10-31 11:26:45',0);
INSERT INTO `truck` VALUES (2079818727989633026,'è‹FFF700',NULL,4,2068882907082412034,20000000,30000000,1,'2026-07-22 14:40:00','2026-09-07 01:17:26',0);
INSERT INTO `truck` VALUES (2079888685364822018,'è‹FFF782',NULL,4,2068882907082412034,2000000,20000000,1,'2026-07-22 19:17:59','2026-10-21 05:51:46',0);
INSERT INTO `truck` VALUES (2079888790830596097,'è‹FFF790',NULL,3,2068882907082412035,10000001,20000000,2,'2026-07-22 19:18:24','2026-10-23 01:35:02',0);
INSERT INTO `truck` VALUES (2079888880383180801,'è‹FFF781',NULL,3,2068882907082412033,1500000,15000000,1,'2026-07-22 19:18:46','2026-10-21 05:51:46',0);
INSERT INTO `truck` VALUES (2079888963283599362,'è‹FFF783',NULL,3,2068878997680754690,1500000,15000000,1,'2026-07-22 19:19:05','2026-10-21 05:51:46',0);
INSERT INTO `truck` VALUES (2079889137020059650,'è‹FFF784',NULL,5,2068879176823709699,2500000,2500000,1,'2026-07-22 19:19:47','2026-10-21 05:51:46',0);
INSERT INTO `truck` VALUES (2080116726057799681,'è‹AB9999',NULL,1,2072573857432477698,1000000,20000000,1,'2026-07-23 10:24:08','2026-09-08 06:01:44',0);
INSERT INTO `truck` VALUES (2081183110435065858,'è‹f1232122',NULL,1,2068878997680754690,12,12,1,'2026-07-26 09:01:34','2026-07-26 09:01:49',1);
INSERT INTO `truck` VALUES (2097203855502200833,'è‹F11451',NULL,5,2068882907082412035,2121,2112,1,'2026-09-08 06:02:17','2026-10-21 05:36:54',1);
INSERT INTO `truck` VALUES (2097203855502200834,'è‹FB5743',NULL,1,2068882907082412035,10000001,20000000,1,'2026-07-19 19:09:07','2026-10-31 11:28:18',0);
INSERT INTO `truck` VALUES (2097203855502200835,'è‹FB5744',NULL,1,2068882907082412035,10000001,20000000,1,'2026-07-19 19:09:07','2026-10-31 11:29:38',0);
INSERT INTO `truck` VALUES (2097203855502200836,'è‹FB5745',NULL,1,2068882907082412035,10000001,20000000,1,'2026-07-19 19:09:07','2026-10-21 03:55:33',0);
INSERT INTO `truck` VALUES (2097203855502200837,'è‹FB5746',NULL,1,2068882907082412035,10000001,20000000,1,'2026-07-19 19:09:07','2026-10-31 11:31:37',0);
INSERT INTO `truck` VALUES (2097203855502200838,'è‹FB5747',NULL,1,2068882907082412035,10000001,20000000,2,'2026-07-19 19:09:07','2026-11-04 14:15:35',0);
/*!40000 ALTER TABLE `truck` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `truck_driver`
--

DROP TABLE IF EXISTS `truck_driver`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `truck_driver` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT 'ä¸»é”®id',
  `turck_id` bigint NOT NULL COMMENT 'å¡è½¦id',
  `driver_id` bigint NOT NULL COMMENT 'å¸æœºid',
  `createTime` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'åˆ›å»ºæ—¶é—´',
  `updateTime` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'æ›´æ–°æ—¶é—´',
  PRIMARY KEY (`id`),
  UNIQUE KEY `truck_driver_pk` (`turck_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='å¡è½¦å¸æœºç»‘å®šå…³ç³»è¡¨';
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
  `branch_id` bigint NOT NULL COMMENT 'åˆ†æ”¯äº‹åŠ¡ID',
  `xid` varchar(100) NOT NULL COMMENT 'å…¨å±€äº‹åŠ¡ID',
  `context` varchar(128) NOT NULL COMMENT 'ä¸Šä¸‹æ–‡',
  `rollback_info` longblob NOT NULL COMMENT 'å›žæ»šæ—¥å¿—(å‰åŽé•œåƒ)',
  `log_status` int NOT NULL COMMENT 'çŠ¶æ€',
  `log_created` datetime NOT NULL COMMENT 'åˆ›å»ºæ—¶é—´',
  `log_modified` datetime NOT NULL COMMENT 'ä¿®æ”¹æ—¶é—´',
  PRIMARY KEY (`id`),
  UNIQUE KEY `ux_undo_log` (`xid`,`branch_id`)
) ENGINE=InnoDB AUTO_INCREMENT=970 DEFAULT CHARSET=utf8mb3 COMMENT='AT transaction mode undo table';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `undo_log`
--

LOCK TABLES `undo_log` WRITE;
/*!40000 ALTER TABLE `undo_log` DISABLE KEYS */;
INSERT INTO `undo_log` VALUES (789,2234620174508573919,'172.18.0.6:8091:2234620174508573918','serializer=jackson&compressorType=NONE',_binary '{\"@class\":\"io.seata.rm.datasource.undo.BranchUndoLog\",\"xid\":\"172.18.0.6:8091:2234620174508573918\",\"branchId\":2234620174508573919,\"sqlUndoLogs\":[\"java.util.ArrayList\",[{\"@class\":\"io.seata.rm.datasource.undo.SQLUndoLog\",\"sqlType\":\"UPDATE\",\"tableName\":\"truck\",\"beforeImage\":{\"@class\":\"io.seata.rm.datasource.sql.struct.TableRecords\",\"tableName\":\"truck\",\"rows\":[\"java.util.ArrayList\",[{\"@class\":\"io.seata.rm.datasource.sql.struct.Row\",\"fields\":[\"java.util.ArrayList\",[{\"@class\":\"io.seata.rm.datasource.sql.struct.Field\",\"name\":\"id\",\"keyType\":\"PRIMARY_KEY\",\"type\":-5,\"value\":[\"java.lang.Long\",2097203855502200834]},{\"@class\":\"io.seata.rm.datasource.sql.struct.Field\",\"name\":\"status\",\"keyType\":\"NULL\",\"type\":-6,\"value\":1},{\"@class\":\"io.seata.rm.datasource.sql.struct.Field\",\"name\":\"update_time\",\"keyType\":\"NULL\",\"type\":93,\"value\":[\"java.time.LocalDateTime\",1792526133000]}]]}]]},\"afterImage\":{\"@class\":\"io.seata.rm.datasource.sql.struct.TableRecords\",\"tableName\":\"truck\",\"rows\":[\"java.util.ArrayList\",[{\"@class\":\"io.seata.rm.datasource.sql.struct.Row\",\"fields\":[\"java.util.ArrayList\",[{\"@class\":\"io.seata.rm.datasource.sql.struct.Field\",\"name\":\"id\",\"keyType\":\"PRIMARY_KEY\",\"type\":-5,\"value\":[\"java.lang.Long\",2097203855502200834]},{\"@class\":\"io.seata.rm.datasource.sql.struct.Field\",\"name\":\"status\",\"keyType\":\"NULL\",\"type\":-6,\"value\":2},{\"@class\":\"io.seata.rm.datasource.sql.struct.Field\",\"name\":\"update_time\",\"keyType\":\"NULL\",\"type\":93,\"value\":[\"java.time.LocalDateTime\",1792533567000]}]]}]]}}]]}',0,'2026-10-21 05:59:28','2026-10-21 05:59:28');
INSERT INTO `undo_log` VALUES (790,2234620174508573921,'172.18.0.6:8091:2234620174508573918','serializer=jackson&compressorType=NONE',_binary '{\"@class\":\"io.seata.rm.datasource.undo.BranchUndoLog\",\"xid\":\"172.18.0.6:8091:2234620174508573918\",\"branchId\":2234620174508573921,\"sqlUndoLogs\":[\"java.util.ArrayList\",[{\"@class\":\"io.seata.rm.datasource.undo.SQLUndoLog\",\"sqlType\":\"INSERT\",\"tableName\":\"transport_task\",\"beforeImage\":{\"@class\":\"io.seata.rm.datasource.sql.struct.TableRecords$EmptyTableRecords\",\"tableName\":\"transport_task\",\"rows\":[\"java.util.ArrayList\",[]]},\"afterImage\":{\"@class\":\"io.seata.rm.datasource.sql.struct.TableRecords\",\"tableName\":\"transport_task\",\"rows\":[\"java.util.ArrayList\",[{\"@class\":\"io.seata.rm.datasource.sql.struct.Row\",\"fields\":[\"java.util.ArrayList\",[{\"@class\":\"io.seata.rm.datasource.sql.struct.Field\",\"name\":\"id\",\"keyType\":\"PRIMARY_KEY\",\"type\":-5,\"value\":[\"java.lang.Long\",2112785836725366785]},{\"@class\":\"io.seata.rm.datasource.sql.struct.Field\",\"name\":\"task_no\",\"keyType\":\"NULL\",\"type\":12,\"value\":\"DTT1200040\"},{\"@class\":\"io.seata.rm.datasource.sql.struct.Field\",\"name\":\"driver_id\",\"keyType\":\"NULL\",\"type\":-5,\"value\":[\"java.lang.Long\",11]},{\"@class\":\"io.seata.rm.datasource.sql.struct.Field\",\"name\":\"start_id\",\"keyType\":\"NULL\",\"type\":-5,\"value\":[\"java.lang.Long\",2068882907082412035]},{\"@class\":\"io.seata.rm.datasource.sql.struct.Field\",\"name\":\"end_id\",\"keyType\":\"NULL\",\"type\":-5,\"value\":[\"java.lang.Long\",2068882907082412034]},{\"@class\":\"io.seata.rm.datasource.sql.struct.Field\",\"name\":\"truck_id\",\"keyType\":\"NULL\",\"type\":-5,\"value\":[\"java.lang.Long\",2097203855502200834]},{\"@class\":\"io.seata.rm.datasource.sql.struct.Field\",\"name\":\"plan_leaving_time\",\"keyType\":\"NULL\",\"type\":93,\"value\":[\"java.time.LocalDateTime\",1792569572000]},{\"@class\":\"io.seata.rm.datasource.sql.struct.Field\",\"name\":\"plan_arriving_time\",\"keyType\":\"NULL\",\"type\":93,\"value\":[\"java.time.LocalDateTime\",1792576772000]},{\"@class\":\"io.seata.rm.datasource.sql.struct.Field\",\"name\":\"weight\",\"keyType\":\"NULL\",\"type\":4,\"value\":77550},{\"@class\":\"io.seata.rm.datasource.sql.struct.Field\",\"name\":\"volume\",\"keyType\":\"NULL\",\"type\":4,\"value\":1551000},{\"@class\":\"io.seata.rm.datasource.sql.struct.Field\",\"name\":\"status\",\"keyType\":\"NULL\",\"type\":-6,\"value\":1},{\"@class\":\"io.seata.rm.datasource.sql.struct.Field\",\"name\":\"update_time\",\"keyType\":\"NULL\",\"type\":93,\"value\":[\"java.time.LocalDateTime\",1792533571000]}]]}]]}}]]}',0,'2026-10-21 05:59:32','2026-10-21 05:59:32');
INSERT INTO `undo_log` VALUES (792,2234620174508573922,'172.18.0.6:8091:2234620174508573890','serializer=jackson&compressorType=NONE',_binary '{\"@class\":\"io.seata.rm.datasource.undo.BranchUndoLog\",\"xid\":\"172.18.0.6:8091:2234620174508573890\",\"branchId\":2234620174508573922,\"sqlUndoLogs\":[\"java.util.ArrayList\",[{\"@class\":\"io.seata.rm.datasource.undo.SQLUndoLog\",\"sqlType\":\"UPDATE\",\"tableName\":\"driver\",\"beforeImage\":{\"@class\":\"io.seata.rm.datasource.sql.struct.TableRecords\",\"tableName\":\"driver\",\"rows\":[\"java.util.ArrayList\",[{\"@class\":\"io.seata.rm.datasource.sql.struct.Row\",\"fields\":[\"java.util.ArrayList\",[{\"@class\":\"io.seata.rm.datasource.sql.struct.Field\",\"name\":\"id\",\"keyType\":\"PRIMARY_KEY\",\"type\":-5,\"value\":[\"java.lang.Long\",11]},{\"@class\":\"io.seata.rm.datasource.sql.struct.Field\",\"name\":\"status\",\"keyType\":\"NULL\",\"type\":-6,\"value\":1},{\"@class\":\"io.seata.rm.datasource.sql.struct.Field\",\"name\":\"update_time\",\"keyType\":\"NULL\",\"type\":93,\"value\":[\"java.time.LocalDateTime\",1785832225000]}]]}]]},\"afterImage\":{\"@class\":\"io.seata.rm.datasource.sql.struct.TableRecords\",\"tableName\":\"driver\",\"rows\":[\"java.util.ArrayList\",[{\"@class\":\"io.seata.rm.datasource.sql.struct.Row\",\"fields\":[\"java.util.ArrayList\",[{\"@class\":\"io.seata.rm.datasource.sql.struct.Field\",\"name\":\"id\",\"keyType\":\"PRIMARY_KEY\",\"type\":-5,\"value\":[\"java.lang.Long\",11]},{\"@class\":\"io.seata.rm.datasource.sql.struct.Field\",\"name\":\"status\",\"keyType\":\"NULL\",\"type\":-6,\"value\":2},{\"@class\":\"io.seata.rm.datasource.sql.struct.Field\",\"name\":\"update_time\",\"keyType\":\"NULL\",\"type\":93,\"value\":[\"java.time.LocalDateTime\",1792533571000]}]]}]]}}]]}',0,'2026-10-21 05:59:32','2026-10-21 05:59:32');
INSERT INTO `undo_log` VALUES (793,2234620174508573930,'172.18.0.6:8091:2234620174508573890','serializer=jackson&compressorType=ZIP',_binary 'PK\0\0ooU]\0\0\0\0\0\0\0\0\0\0\0\0\0\0\0zip\í\ÝMo‡†\ÑÿBt©\óÁ\á\Ìx\Õu£ª\Ñ*\Î\"ƒ–hW\r-¥\×\ò\ß;r&0pÓ¤·]\ôú\01\"\È\"5–y>|\É\áw«\ß\\vww«G«\ë\Û\õ\Ý~wÚ­o\ÖW\Ëÿ\ïnï—û\õý\Í\Õ\íú·\Ç\Ý\Í\å_¾X><¿}½:[ýýúj¹D;v\ëvZ7\ë\í£©™\ÛG]\×o¶]ÓŽ›¡™†±Ÿ\æfùÚ—\ï/ûd¹ÀÇ¿?\÷\Í\Ù\ê\îo‡×»\ÄW«¿\î¾Ý­\ïO×‡\õg\Ç\ã\î\Ýù\õ\Ýiu\ö\Õw?\ï0?ÿ\óùÇ¸\\\ñ³w\ßì—‹<yúù\ã‹gË§N»—‡ý\ÓÝ›‡O.—üú\Å\ÛÝ»—×‡\Ã\ÃQ\î_\Ý\÷O\Þ\ì^/¿ù\ï¿\Ýr\å\ë»\Ó\ñþ\ò´~\öp¥û\Ë\Û\ã\ÕÝ¯¿ù\æ\ô\îÇŸù\é\ïz¼}û\ê\çÏ¿?[\í^\ö\Ç\ìqeŽ\â}Ó‹Û·\Ë¾º\Þ®þ[Wùû‡+[®\ô\æŸ\Ç~ý\ð\ñ\×ûwþnÿt\ñäŸ]|ù\â¿|øC¾ÿä¯‡³Õ·»\Ãýþ_Gp\ØÝ¼^Ÿ\ß\Þ,·‹¡\ÙN\Ë\Ï5s\ï|\Ç\Ó/\Î\Ï\ÞtmÛ\Ó0\õÛ±ú\ívœ¶\É\ãù\ð7ùŸ\Ò\Ô\Í\Í\ØLÝ¦\íš\ä±nwW/N\×\Ë\Ç\á¡\ÌýÇ‡\ò\ð\õË¡\\\î¿Û\ö\Ï\Þ_º\çn\Øvý\Ø5M\ö .Ë—\ïÿ‡\õü—\ÙÿH\È\'d\Ìþ¼+\Ù\0HH${,€\0’½QH¶\Ï\0)\0¤$Ò‹t@\Æ\ìý\ì\Ê@D: \ã\0HD¤2fo•ˆt@\ÆˆHd´¤‡@6\"Ñ’\é€L–\ôˆHd²¤\Ç@D: “%=\"\Ò™,\é!A¤2Y\Òc \"É’é€¤o•ˆt@&KzD¤2Y\ÒC [‘\ÈdIˆt@fKzD¤2[\Òc \"Ù’\é€Ì–\ôHú”H€\0bIˆt@fKzD¤2[\Òc \"Ù’\é€Ì–\ôHúÕ–€\0bIˆ\ôOH›þyW\"\Òi,\é1‘HcIˆt@\ZKz$ýDN@\n\0±¤\Ç@D: %=\"\Òi,\é1‘HcIˆt@\ZKz¤K\ß)\0Ä’é€´–\ôˆH¤µ¤\Ç@D: ­%=\"\Òi-\é!\ô\ÝO@\n\0±¤\Ç@D: ­%=\"\Òi-\é1‘HkIˆt@\Ò7‚\Â@:‘HkIˆt@\ÒÿJV\"\Ò\é,\é1‘HúnDe \"Î’\éE: \éûÙ•ˆt@:KzD¤’\Ñ\Ê@D: %=\"\ÒI?RS\ÈF¤\ÒY\Òc \"\ôC™•ˆt@zKzD¤’~¬¿2‘HoI\"\ôVˆH¤·¤\Ç@D: éµ¸2‘HoIˆt@\ÒO§(d+\Ò\é-\é1‘HúùF•ˆt@6–\ôˆH$ý„¼\Ê@D: Kzdé€¤Ÿ±ZˆHdcIˆt@\ÒO\é®D¤²±¤\Ç@D: \é\×<2‰t@6–\ôˆH$ý¢ \Ê@D: ƒ%=\"\ÒI¿j®2‘\È`I\Ì\"\ô\ËJ+\é€–\ôˆH$ýº\ë\Ê@D: ƒ%=\"\ÒIŸ˜ .>}[¤\0KzD¤’>sGe \"­%=\"\ÒIŸÚ¦2‘\ÈÖ’iE: \és?U\"\Ò\ÙZ\Òc \"\ô\É\Ñ*\é€l-\é1‘Húì…t\"­%=\"\ÒIŸ^³2‘\ÈhIˆt@\ÒçŸ­D¤2Z\ÒC ½H$}‚\æ\Ê@D: £%=\"\ÒIŸÁ¼2‘\ÈhIˆt@Ò§ø/$ýÀ€\0bIˆt@\Ò\ïQˆHd²¤\Ç@D: \é7‰©D¤2Y\ÒC \é7¤\0KzD¤2Y\Òc \"\ô\r²2‘\ÈdIˆt@\Ò\ï\ÃWHú¼Å€\0bIˆt@\ÒoTYˆHd¶¤\Ç@D: \éwr­D¤2[\ÒC \éS\"R\0ˆ%=\"\Ò™-\é1‘Hú½À+\é€Ì–\ôˆHd¶¤‡@Ò¯¶¤\0KzD¤\ò@º\ôÏ»2‘HcIˆt@\ZKzD¤\ÒX\ÒC \é\'rR\0ˆ%=\"\Òi,\é1‘HcIˆt@\ZKzD¤\ÒX\Ò# ›\ôm@,\é1‘HkIˆt@ZKzD¤\ÒZ\Òc \"Ö’I\ßý¤\0KzD¤\ÒZ\Òc \"Ö’é€´–\ôˆH$}#(¤é€´–\ôˆH$ý¯de \"Î’é€¤\ïFT\"\Ò\é,\é!^¤’¾Ÿ]ˆH¤³¤\Ç@D: \é­D¤\ÒY\Òc \"\ô#5…lD: %=\"\ÒI?”YˆH¤·¤\Ç@D: \é\Çú+\é€\ô–\ô\È \ÒIa•ˆt@zKzD¤’^‹+\é€\ô–\ôˆH$ýtŠ\Â@¶\"Þ’é€¤ŸoTˆHdcIˆt@\ÒOÈ«D¤²±¤‡@F‘Hú«•ˆt@6–\ôˆH$ý”\î\Ê@D: KzD¤’~\ÍCa “HdcIˆt@\Ò/\nªD¤2X\Òc \"\ô«\æ*\é€–\ô\È,\ÒI¿¬´2‘\È`Iˆt@Ò¯»®D¤2X\Òc \"\ô‰	\êÒ·E@\n\0±¤\Ç@D: \é3wT\"\Ò\ÙZ\Òc \"\ô©m*\é€l-\é!V¤’>\÷Se \"­%=\"\ÒIŸ­2‘\ÈÖ’\Éþl>= \Ë¿þPKŒ&gV\0\0\ñs\0',0,'2026-10-21 05:59:32','2026-10-21 05:59:32');
INSERT INTO `undo_log` VALUES (794,2234620174508573938,'172.18.0.6:8091:2234620174508573890','serializer=jackson&compressorType=ZIP',_binary 'PK\0\0poU]\0\0\0\0\0\0\0\0\0\0\0\0\0\0\0zip\í\Ý\ßo[\Ç\áÿ\Å\â2X\çûü\êC©\"Tu\ÓTUn\â–07Ž³Mü\ï8¥T\é+/\\\ä\Ý#­Z”\Æ\Îi\ê\'\õ\Ç_û\ä‡Å¯.w›\Û\ÛÅ“\Å\õ~y»\Ý7\ËÃ»\å\Õ\éÿ·û»\Ã\åvywsµ_þú°¹¹ü\ÓW§7\Ï\÷og‹¿^_.ÑŽÝ²–\Írx25sû¤\ëV\ë¡k\Úq\Ý7S?®¦¹9}\ì\ë—}vºÀ§¿?¯¦³\Å\í_v¯\÷t\ß,þ¼ù~³¼;^\ï–_›û\ó\ë\Û\ã\â\ì›~\Úa~ù\Ç\ó\ã\éŠ_\Ü·=]\ä\Ù\ó/Ÿ^¼8½\ë¸y½\Û>ß¼{x\ç\é’ß¾z¿¹}½\Û=\å\ö\Íþ°}\ön\ó\ö\ô›ÿùÓ®|y{<\Ü]—/®\ôb{¹?\\\Ýþ\â\é»\ïŽ\÷ÿþžÿ¬‡ýûùS¿|ù·³\Å\æ\Íq{\ÈW\æ(>\ë“^\ìßŸ®\ð\Í\õvw\õ¿º\Ê\ß>\\\Ù\éJoþq\ì\×o»½ÿøwû‡‹g¿ÿ\â\â\ëW¿{ú\õ\Ã\ò\Ã;ÙŸ-¾\ß\ì\î¶ÿ<‚\Ý\æ\æ\í\ò|sº]\ô\Ý0¾®™Cø\ð\åû\ä8žu~þ\Ó k\Ûnœúi5Œ]¿\Z†q\Z’\Ç\ó\ño\ò¿?¤©››±™ºu\ß5\Éc\Ù\í7W¯Ž×§·\ÃC™WŸ\Ê\ÃÇŸ\år³û\Í\æ¸}\ñ\á\Ò\í8wýÐ­Æ®i²uy8}ø\öÿqX/?\÷\ÈH\È\ÏÈ˜ýzW²H\öX\0)\0${7¢2lŸR\0\È\n\ÈJ¤2f\ïgW\"\Ò{@B \"1{ƒ¬D¤2Ž€„@D: £%=²é€Œ–\ôˆHd²¤\Ç@D: “%=\"\Ò™,\é1‘\ÈdI\ô\"É’\é€L–\ôˆH$}ƒ¬D¤2Y\Òc \"É’D: “%=\"\Ò™-\é1‘\ÈlIˆt@fKzD¤2[\ÒC \éS\"R\0ˆ%=\"\Ò™-\é1‘\ÈlIˆt@fKzD¤2[\ÒC \éW[R\0ˆ%=\"\Ò\ö@V\é¯we \"Æ’\é€4–\ôˆH¤±¤‡@\ÒO\ä¤\0KzD¤\ÒX\Òc \"Æ’\é€4–\ôˆH¤±¤G@†\ôm@,\é1‘HkIˆt@ZKzD¤\ÒZ\Òc \"Ö’I\ßý¤\0KzD¤\ÒZ\Òc \"Ö’é€´–\ôˆH$}#(¤é€´–\ôˆH$ý]²2‘HgIˆt@\Òw#*\é€t–\ô\ÈJ¤’¾Ÿ]ˆH¤³¤\Ç@D: \é­D¤\ÒY\Òc \"\ô#5…¬E: %=’}„\Ç$ýPfe \Ù0\0)\0Ä’\É\ö €X\Òc Ù»Ÿ€\0bI\ô\Ù])\0Ä’±¤²²¤\Ç@,é€¤\×\â\Ê@,é€¬,\é1K: \é§S2X\ÒYY\Òc \"\ô\ó*é€¬-\é1‘\ÈÚ’é€¤Ÿ±Z\È(\ÒY[\Òc \"\ôSº+é€¬-\é1‘Hú5•ˆt@Ö–\ô\È$\ÒI¿(¨2‘HoIˆt@Ò¯š«D¤’~\Õ\\e \"Þ’™E: é—•V\"\Ò\é-\é1‘Húu×•ˆt@zKzD¤’>1A] cú¶H –\ôˆH$}\æŽ\Ê@D: ƒ%=\"\ÒIŸÚ¦2‘\È`I´\"\ô¹Ÿ*\é€–\ôˆH$}r´\Ê@D: ƒ%=\"\ÒIŸ=°0N¤2X\Òc \"\ô\é5+é€Œ–\ôˆH$}þ\Ù\Ê@D: £%=²é€¤O\Ð\\ˆHd´¤\Ç@D: \é3˜W\"\Ò-\é1‘Húÿ…¤0 €X\Òc \"\ô\ÏÀ¨D¤2Y\Òc \"\ô‰©D¤2Y\ÒC \é.H –\ôˆHd²¤\Ç@D: \éde \"É’\É~m\0)\0Ä’IŸ·@,\é1\ìF\È\ã’þA••ˆt@fKz$û €X\Òc \"Ù’\É\ö €X\ÒC \éS\"R\0ˆ%=’ý\×@,\é1‘\ÈlIˆt@fKzD¤2[\ÒC \éW[\òè¬\Ó_\ï\Ê@D: %=\"\Òi,\é1‘HcIˆt@\ZKz$ýDN@\n\0±¤\Ç@D: %=\"\Òi,\é1‘HcIˆt@\ZKzdJoD€<~ ­%=\"\Òi-\é1‘HkIˆt@ZKzD¤\ÒZ\ÒC é»Ÿ€\0bIˆt@ZKzD¤\ÒZ\Òc \"Ö’é€¤o…t\"Î’é€¤¿KV\"\Ò\é,\é1‘HúnDe \"Î’Y‰t@\Ò\÷³+\é€t–\ôˆH$¢•ˆt@:KzD¤’~¤¦0µHdeIˆt@\ÒeV\"\ÒYY\Òc \"\ôcý•ˆt@V–\ôH/\ÒIa•ˆt@V–\ôˆH$½W’Q)\0Ä’é€¤ŸNQÈ}\ÇdmIˆt@\Ò\Ï7ªD¤²¶¤\Ç@D: \é\'\ä2fo‹€\0bIˆt@\Ò\ÏX­$û\Í@,\é1\ì±\0R\0ˆ%=\"\ÒY[\ÒC “H$ýš‡\Ê@D: ½%=\"\ÒI¿(¨2‘HoIˆt@Ò¯š+d\é€\ô–\ôˆH$ý²\Ò\Ê@D: ½%=\"\Ò\é-\é1‘Hú\Äu\Ì\é\Û\" €X\Òc \"Á’\é€–\ôˆH$}j›\Ê@D: \éS\ÛÒŠt@KzD¤’>\÷Se \"Á’\é€–\ôˆHÿ\\ §ÿ~ýPK9@{\0\0\ñs\0',0,'2026-10-21 05:59:32','2026-10-21 05:59:32');
INSERT INTO `undo_log` VALUES (795,2234620174508573945,'172.18.0.6:8091:2234620174508573890','serializer=jackson&compressorType=ZIP',_binary 'PK\0\0poU]\0\0\0\0\0\0\0\0\0\0\0\0\0\0\0zip\í\Ýmo[\Ç\á\ï\ñ²X\çÁç©¯¢H¡‚¬{1MU\å&n	s“\á$+\Õ\Äw\ç¤T€*\Ýc\å†¹wI›¥µsšú\Êü\ó\ß>þ\á\äW\ç‡\Ý\Í\Í\É\ã“\Ë\ë\Í\Í~w»\Û\ßn.\Öÿ\Þ\\\ß\Ï\÷›»«‹\ëÍ¯»«\ó?}µ~xzý\æ\ä\Ñ\É_//\ÖK´S·i\çM³\Ï\Í\Ò>\îº~;vM;m‡f¦~^š\õ\÷¾úpÙ§\ë>ý\õe;<:¹ù\Ë\á\ã\õ®\ñ\ÍÉŸw\ß\ï6w·—‡\Í\Ç\ã\îý\é\å\Í\íÉ£o~øi‡ù\åOÿuŒ\ë?ÿ\Ý~½\È\Óg_>9{¾~\êv\÷\ê°¶{{ÿ\É\õ’ß¾|·{ÿ\ê\òp¸?\Êý\ë\ë\ãþ\é\ÛÝ›\õÿ\ó—[¯|ss{¼;¿\Ý<¿¿Ò³ýù\õ\ñ\â\æO\Þ~wûþ\ß?\ó\ã_\õxý\îGþ\Ô/^ü\í\Ñ\É\î\õ\íþ˜=®\ÌQ|\Ö=»~·^\á\ë\Ëý\á\âu•¿½¿²\õJ¯þq\ì—\÷»ÿ\ñ\ï\ögOÿ\Å\Ù\×/\÷\ä\ëû?\ä‡Oþr½Y}¿;\Ü\íÿy‡\ÝÕ›\Í\é\õ\Õz»¶\ã¼~_3‡\ð\á\Û\÷\Éq<û\ê\ô\ô§@×¶\Ý4s?N\ÝÐ\ã4\É\ãùø7ù\ß\Ò\Ü-\Í\Ô\Ì\Ýv\éš\ä±®w/o/×\ÃCYúO\åþ\÷¯‡r¾;üfw»þ\á\Ò\í´t\Ã\Ø\õS\×4Ùƒ:?®¿}ÿÿ8¬Ÿ{d\ÈH¤\ägd\Ê~¿+\ÙHH${,€\0’½QH¶\Ï\0)\0¤$Ò‹t@¦\ìý\ì\Ê@D: \Ó\0HD¤2eo•ˆt@¦	ˆHd²¤‡@¶\"É’\é€Ì–\ôˆHd¶¤\Ç@D: ³%=\"\Ò™-\é!A¤2[\Òc \"Ù’é€¤o•ˆt@fKzD¤2[\ÒC £Hd¶¤\Ç@D: ‹%=\"\ÒY,\é1‘\ÈbIˆt@Kz$}J$@\n\0±¤\Ç@D: ‹%=\"\ÒY,\é1‘\ÈbIˆt@Kz$ýjK@\n\0±¤\Ç@Dú\ÏÈþ~W\"\Òi,\é1‘HcIˆt@\ZKz$ýDN@\n\0±¤\Ç@D: %=\"\Òi,\é1‘HcIˆt@\ZKz\0d\È\ß)\0Ä’é€´–\ôˆH¤µ¤\Ç@D: ­%=\"\Òi-\é!\ô\ÝO@\n\0±¤\Ç@D: ­%=\"\Òi-\é1‘HkIˆt@\Ò7‚\Â@:‘HkIˆt@\Ò?%+\é€t–\ôˆH$}7¢2‘HgI\ô\"\ôý\ì\Ê@D: %=\"\ÒI‡he \"Î’é€¤©)d+\Ò\é,\é1‘Hú¡\Ì\Ê@D: ½%=\"\ÒI?\Ö_ˆH¤·¤‡@‘Hz«D¤\Ò[\Òc \"\ôZ\\ˆH¤·¤\Ç@D: \é§S2Št@zKzD¤’~¾Qe \"­%=\"\ÒI?!¯2‘\ÈÖ’™D: \ég¬V\"\Ò\ÙZ\Òc \"\ôSº+\é€l-\é1‘Hú5…\Ì\"­%=\"\ÒI¿(¨2‘\È`Iˆt@Ò¯š«D¤2X\ÒC ‹H$ý²\Ò\Ê@D: ƒ%=’ý¿+ €X\Òc \Ù€\0bId¿7€\0bIdGT@\n\0±¤G@\Ú&»\ò\ð¤\Ï\ÜQˆHd´¤\Ç@D: \éS\ÛT\"\Ò-\é1‘Hú\ÜO…´\"Ñ’é€¤OŽVˆHd´¤\Ç@D: \é³V\"\Ò-\é!N¤’>½fe \"É’é€¤\Ï?[ˆHd²¤\Ç@D: \é4Ò‹t@&KzD¤’>ƒye \"É’é€¤O\ñ_ˆHd²¤‡@\Ò\ï\0\È\Ã’~Œ\Ê@D: ³%=\"\ÒI¿ILe \"Ù’é€¤\ßE©0\ô›R\0ˆ%=\"\ÒI\ß +\é€Ì–\ôˆH$ý>|•ˆt@fKz$}\Þb@>\ôUV\"\ÒY,\é1‘Hú\\+é€¤\ßÉµ2‘\ÈbI¤O‰H –\ôˆHd±¤\Ç@D: \é\÷¯D¤²X\Òc \"Å’I¿\ÚdL¿+\é€4–\ôˆH¤±¤\Ç@D: %=\"\Òi,\é!\ô9)\0Ä’\é€4–\ôˆH¤±¤\Ç@D: %=\"\Òi,\é.½\ò\ð´–\ôˆH¤µ¤\Ç@D: ­%=\"\Òi-\é1‘HkI¤\ï~R\0ˆ%=\"\Òi-\é1‘HkIˆt@ZKz¤\Ë\Þ)\0Ä’\É>\È\Ã’þ)YˆH¤³¤\Ç@D: \é»•ˆt@\Òw#*±¤\ÒY\ÒC ½%\ôý\ì\Ê@D: %=\"\ÒI‡he \"Î’é€¤©)d+\Ò\é-\é1‘Hú¡\Ì\Ê@D: ½%=\"\ÒI?\Ö_ˆH¤·¤‡@‘Hz«D¤\Ò[\Òc \"\ôZ\\ˆH¤·¤\Ç@D: \é§S2Št@¶–\ôˆH$ý|£\Ê@D: [KzD¤’~B^e \"­%=2‰t@\Ò\ÏX­D¤²µ¤\Ç@D: \é§tW\"\Ò\ÙZ\Òc \"\ôk\n™E: ƒ%=\"\ÒI¿(¨2‘\È`Iˆt@Ò¯š«D¤2X\ÒC ‹H$ý²\Ò\Ê@D: ƒ%=\"\ÒI¿\îº2‘\È`Iˆt@\Ò\'&¨¤oD: £%=\"\ÒIŸ¹£2‘\ÈhIˆt@Ò§¶©D¤2Z\ÒC ­H$}\î§\Ê@D: £%=\"\ÒIŸ­2‘þ¹@\Ö\îÿý;PKj%¦¬j\0\0\ñs\0',0,'2026-10-21 05:59:32','2026-10-21 05:59:32');
INSERT INTO `undo_log` VALUES (796,2234620174508573952,'172.18.0.6:8091:2234620174508573890','serializer=jackson&compressorType=ZIP',_binary 'PK\0\0poU]\0\0\0\0\0\0\0\0\0\0\0\0\0\0\0zip\í\Ýmo[\Ç\á\ï\ñ2X\çÁç©¯¢H¡‚¬{1MU\å&n	s“\á$+\Õ\Äw\ç¤T€*\Ýc\å†½wI›¥µsšú\Êü\ó\ß>þ\á\äW‡\Ý\í\íÉ£“«›\Í\í~w·\Û\ßl.\×ÿ\Þ\Þ\Ü/\ö›û\ëË›Í¯»\ë‹?}µ~xv\óú\ä\ô\ä¯W—\ë%Ú©Û´\ó¦ÙŒ\æfiu]¿»¦¶C3S?/\Íú{_¾¿\ì“\õÿú2t§\'·9|¸\Þ\õ ¾9ù\ó\îû\Ý\æþ\î\ê°ù\âxÜ½;»º½;9ýæ‡Ÿv˜_þ\ñ\ì_Ç¸^\ñ³w\ß\í×‹<yú\å\ã\óg\ë§\îv/û§»7Ÿ\\/ùí‹·»w/¯‡‡£Ü¿º9îŸ¼Ù½^\ñ?¹\õ\Ê7·w\Çû‹»Í³‡+=\ß_\Ü/o\ñø\Íww\ïþý3?þU7o\äOýüù\ßNOv¯\î\ö\Ç\ìqeŽâ“¾\èù\Í\Û\õ\n_]\í—ÿ««ü\íÃ•­Wzýc¿zøø\Ûý»·8\òû/Î¿~\ñ»\Ç_?ü!\ß\ò—\Ã\é\É\÷»\ÃýþŸGp\Ø]¿Þœ\Ý\\¯·‹a\ç\õûš9„\÷ß¾Ž\ã\éWgg?\í\0º¶\í¦y˜ûq\ê†~§yLÏ‡¿\Éÿþ\æni¦f^§]’\Çr¸\Ù]¾¸»Z?e\é?>”‡ß¿\Ê\Å\î\ð›\Ý\Ýþ\ÙûK·\Ó\Ò\rc\×O]\Ó4Éƒº8®¿}ÿÿ8¬\çŸzdŸì 0®\ägd\Ê~¿+\é$ûS²2@:@B  €d\ïFT\"\Ò™¶€D@z‘È”½Ÿ]ˆHd\Ê\Þ +\é€L\Ù­D¤2Y\Òc \"É’ÙŠt@fKzD¤2[\Òc \"Ù’\é€Ì–\ôˆHd¶¤‡@‘\ÈlIˆt@\Ò7\È\Ê@D: ³%=\"\Ò™-\é1‘\ÈlIŒ\"Å’\é€,–\ôˆHd±¤\Ç@D: ‹%=\"\ÒY,\é!\ô)‘\0)\0Ä’\é€,–\ôˆHd±¤\Ç@D: ‹%=\"\ÒY,\é!\ô«-ù\ìL\é\ïwe \"Æ’\é€4–\ôˆH¤±¤\Ç@D: %=’~\"\' €X\Òc \"Æ’\é€4–\ôˆH¤±¤\Ç@D: %=²MoD€|þ@ZKzD¤\ÒZ\Òc \"Ö’é€´–\ôˆH¤µ¤‡@\Òw?)\0Ä’é€´–\ôˆH¤µ¤\Ç@D: ­%=\"\ÒI\ß\n\éD: %=\"\ÒIÿ”¬D¤\ÒY\Òc \"\ôÝˆ\Ê@D: %=Ò‹t@\Ò\÷³+\é€t–\ôˆH$¢•ˆt@:KzD¤’~¤¦0­H¤·¤\Ç@D: \é‡2+\é€\ô–\ôˆH$ýXe \"Þ’D: \é1¬2‘HoIˆt@\Òkqe \"Þ’é€¤ŸNQ\È(\Ò\ÙZ\Òc \"\ô\ó*\é€l-\é1‘Hú	y•ˆt@¶–\ô\È$\ÒI?cµ2‘\ÈÖ’é€¤Ÿ\Ò]ˆHdkIˆt@Ò¯y(d\é€–\ôˆH$ý¢ \Ê@D: ƒ%=\"\ÒI¿j®2‘\È`I,\"\ô\ËJ+\é€–\ôˆH$ýº\ë\Ê@D: ƒ%=\"\ÒIŸ˜ .¡é€Œ–\ôˆH$}\æŽ\Ê@D: £%=\"\ÒIŸÚ¦2‘\ÈhI´\"\ô¹Ÿ*é€Œ–\ôˆH$}r´\Ê@D: £%=\"\ÒIŸ=°0N¤2Y\Òc \"\ô\é5+\é€L–\ôˆH$}þ\Ù\Ê@D: “%=\Ògo‹€\0bIxÉ’\ñ( \é3˜W\âQ,@&KzÄ£X€¤O\ñ_ˆG±\0™-\é!\ô[dR\0ˆ%=\"\Ò™-\é1\ì±\0R\0ˆ%=’}\0@,\é!\ô»oR\0ˆ%=\"\ÒI\ß +\Éþ\ß@,\é1K: ³%=bI$ý>|•X\ÒY,\é!\ô‰½)\0Ä’±¤²X\Òc \"\ô;¹V\"\ÒY,\é1‘Hú­ŽIŸ3@,\é1‘Hú½À+\é€,–\ôˆHd±¤\Ç@Dú\ÏÈœþ~’~92 €X\Òc \"Æ’\é€4–\ôˆH¤±¤\Ç@D: %=’~¦3 €X\Òc \"Æ’\é€4–\ôˆH¤±¤\Ç@D: ­%=2¦GT@\n\0±¤\Ç@D: ­%=\"\Òi-\é1‘HkIˆt@ZKz$\Ýg€\0bIˆt@ZKzD¤\ÒZ\Òc \"Ö’\é€t–\ôH\'\ÒI\ß*\é€t–\ôˆH$ýS²2‘HgIˆt@\Òw#\n\éE: %=\"\ÒI\ßÏ®D¤\ÒY\Òc \"tˆV\"\Ò\é-\é!­H$ýHMe \"Þ’é€¤Ê¬D¤\Ò[\Òc \"\ôcý…\"Þ’é€¤Ç°\Ê@D: ½%=\"\ÒI¯Å•ˆt@¶–\ô\È(\ÒI?¢2‘\ÈÖ’é€¤ŸoTˆHdkIˆt@\ÒO\È+d\é€l-\é1‘Hú«•ˆt@¶–\ôˆH$ý”\î\Ê@D: ƒ%=2‹t@Ò¯y¨D¤2X\Òc \"\ô‹‚*\é€–\ôˆH$ýª¹\Â@‘\È`Iˆt@\Ò/+­D¤2X\Òc \"\ô\ë®+é€Œ–\ô\ÈÔˆt@\Ò\'&¨D¤2Z\Òc \"\ô™;*é€Œ–\ôˆH$}j›\Â@Z‘\ÈhIˆt@\Ò\ç~ªD¤*\õŸ‡ÿPK\ê2\ÏL[\0\0\ñs\0',0,'2026-10-21 05:59:32','2026-10-21 05:59:32');
INSERT INTO `undo_log` VALUES (797,2234620174508573958,'172.18.0.6:8091:2234620174508573890','serializer=jackson&compressorType=ZIP',_binary 'PK\0\0qoU]\0\0\0\0\0\0\0\0\0\0\0\0\0\0\0zip\í\Ý\ßoS‡\Ç\áÿ\Å\Úef>>\çpµNcZ†¶”^TB&1,«‰;\Ç)‹ªþ\ïsZ+¤·+{»\Þ>RQQ \æ`üDùø{|ü\Ý\âw—»\Í\í\í\â\Ñ\âz¿¼\ÝnŽ›\å\á\Í\ò\ê\ôÿ\Ûý\Ý\ár»¼»¹\Ú/\Ø\Ü\\þ\í‹\ÓO\Ï\÷¯g‹^_>£»e;-›\åú\Ñ\Ô\Ì\í£®\ëW\ë®i\Ç\Õ\ÐL\Ã\ØOssú½/\ß}\î“\Ó\'|ø\ë\ó0-nÿ±{»§ƒøj\ñ\÷Í·›\å\Ý\ñz·ü\ìp\ØÜŸ_\ßg_}\÷\ó\ó\ó¿žÿpŒ§~vÿ\Í\ö\ô)Ož~þø\â\Ù\éC\Ç\Í\Ë\Ý\ö\é\æ\Í\ÃOŸù\õ‹·›û—×»\Ý\ÃQn_\í\Û\'o6¯O¿ø\ßÿ¸Ó/o‡»\Ë\ã\ò\ÙÃ^l/\÷‡«\Û\ß<~\ó\Í\ñþ\Çù\é?\õ°û\ë\çÏ¿?[l^·‡\ìqeŽ\â£þÐ‹ý\Û\Ó\r¾º\Þ\î®~©›ü\ãÃn\ô\æ\ß\Ç~ý\ð\ó¯·\÷\ïÿmÿr\ñ\äÏŸ]|ù\âO¿|øK¾û\ào‡³Å·›\Ý\Ý\ö?G°\ÛÜ¼^ž\ïoN‹aZO§û5s\ï\î¾Ž\ã\é\ç\ç?\ï\0º¶\í\Æi˜ú\õ\Ø\rýz=N\ë\ä\ñ¼ÿ—ü\ßi\ê\æfl¦n\Û1y,»ý\æ\ê\Å\ñú\ô\ó\ðP\æþ\ÃCyøý§C¹\Ü\ìþ°9nŸ½û\ìvœ»a\Ý\õc\×4M\ò .§ß¾ý\Ö\ó=²O\ÈH${\ß\0\ò\é³\÷wa ] \ÙAe = €t€„@@\0\É~•¬D¤2®\0	ˆt@\Æ\ì·…\ô\"1û€¬D¤2f¿Ï®D¤2Z\Òc \"Ñ’\é€L–\ô\ÈJ¤2Y\Òc \"É’\é€L–\ôˆHd²¤\Ç@D: “%=2ˆt@\Ò\È\Ê@D: “%=\"\Ò™,\é1‘\ÈdIˆt@fKzd-\Ò™-\é1‘\ÈlIˆt@fKzD¤2[\Òc \"Ù’I_3@,\é1‘\ÈlIˆt@fKzD¤2[\Òc \"ýWdN\ßß…¤_ŽH –\ôˆH¤±¤\Ç@D: %=\"\Òi,\é1‘HcI¤\Ït¤\0KzD¤\ÒX\Òc \"Æ’\é€4–\ôˆH¤µ¤G@¦\ôˆ\nH –\ôˆH¤µ¤\Ç@D: ­%=\"\Òi-\é1‘HkI¤û@,\é1‘HkIˆt@ZKzD¤\ÒZ\Òc \"Î’\éD: \éAe \"Î’é€¤¿JV\"\Ò\é,\é1‘HúÛˆ\Â@z‘HgIˆt@\Ò\ßgW\"\Ò\é,\é1‘H:D+\é€\ô–\ô\ÈJ¤’~¦¦2‘HoIˆt@\ÒOeV\"\Ò\é-\é1‘Hú¹þ\Â@‘HoIˆt@\ÒcXe \"Þ’é€¤\×\â\Ê@D: +Kzd-\ÒIŸNQˆHdeIˆt@\Ò\çU\"\ÒYY\Òc \"\ô	y…Œ\"•%=\"\ÒIŸ±ZˆHdeIˆt@Ò§tW\"\Ò,\é!I¤’~\ÍCe \"Á’é€¤_TˆHd°¤\Ç@D: \éW\Í2‹t@KzD¤’~Yie \"Á’\É\Þ7€\0bI€\Ì\é\Ç\" Ÿ>µ%=’Ýˆ\0)\0Ä’\É>H –\ôH\öX\0)\0Ä’é€¬-\é!V¤’¾´Me \"µ%=bI$}\í§\Ê@,é€¬-\é1§»’¾8Ze Nwd´¤‡@:§»’¾z`e \"Ñ’é€¤/¯YˆHd´¤\Ç@D: \é\ë\ÏÒ‹t@FKzD¤’¾@se \"Ñ’é€¤¯`^ˆHd²¤‡@\Òo‘\rH –\ôˆHd²¤\Ç@D: \é\÷À¨D¤2Y\Òc \"\ô›\Ä’~\÷-@\n\0±¤\Ç@D: \éwQªD¤2Y\Òc \"\ôÛŒU\"\Ò™-\é!\ô…½)\0Ä’\é€Ì–\ôˆH$ýF••ˆt@fKzD¤’~\'\×\Â@\Ò\×¤\0KzD¤2[\Òc \"\ô{W\"\Ò™-\é1‘þk²\Î\ßß…¤_ŽH –\ôˆH¤±¤\Ç@D: %=\"\Òi,\é1‘HcI¤\Ït¤\0KzD¤\ÒX\Òc \"Æ’\é€4–\ôˆH¤µ¤@~@,\é1‘HkIˆt@ZKzD¤\ÒZ\Òc \"Ö’I\÷ €X\Òc \"Ö’é€´–\ôˆH¤µ¤\Ç@D: %=Ò‰t@\Ò‚\Ê@D: %=\"\ÒI•¬D¤\ÒY\Òc \"\ô·…\ô\"Î’é€¤¿Ï®D¤\ÒY\Òc \"tˆV\"\Ò\é-\é!•H$ýLMe \"Þ’é€¤ŸÊ¬D¤\Ò[\Òc \"\ôsý…\"Þ’é€¤Ç°\Ê@D: ½%=\"\ÒI¯Å•ˆt@V–\ô\ÈZ¤’>¢2‘\ÈÊ’é€¤\Ï7ªD¤²²¤\Ç@D: \é\ò\nE: +KzD¤’>cµ2‘\ÈÊ’é€¤O\é®D¤2X\ÒC “H$ýš‡\Ê@D: ƒ%=\"\ÒI¿(¨2‘\È`Iˆt@Ò¯š+d\é€–\ôˆH$ý²\Ò\Ê@D: ƒ%=\"\ÒI¿\îº2‘\ÈÚ’i‘Hú\Â•ˆt@Ö–\ôˆH$}\åŽ\Ê@D: kKzD¤’¾´Ma ­HdmIˆt@\Ò\×~ªD¤,\Ó?þPKÒ­q\\\0\0\ñs\0',0,'2026-10-21 05:59:35','2026-10-21 05:59:35');
/*!40000 ALTER TABLE `undo_log` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `user`
--

DROP TABLE IF EXISTS `user`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user` (
  `id` bigint NOT NULL COMMENT 'longä¸»é”®idé›ªèŠ±',
  `account` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'è´¦å·ï¼Œ50å­—ç¬¦æœ€é•¿ï¼Œ18æ±‰å­—',
  `user_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'ç”¨æˆ·åï¼Œä¸ä¼šå¾ˆé•¿çš„å§',
  `phone_number` varchar(20) DEFAULT NULL,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `password` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT 'å¯†ç ï¼Œ100é•¿',
  `salt` varchar(20) NOT NULL COMMENT 'ç›å€¼ï¼ŒåŠ å¯†å¯†ç ',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_account` (`account`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `user`
--

LOCK TABLES `user` WRITE;
/*!40000 ALTER TABLE `user` DISABLE KEYS */;
INSERT INTO `user` VALUES (121231122332123,'mita123','ç±³å¡”','19878787676','2026-07-19 12:51:47','2026-07-19 12:51:47','2032cf8d03cec35aacd1585394fb2527','mita');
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
  `user_id` bigint NOT NULL COMMENT 'å‘è®¢å•çš„ç”¨æˆ·Id',
  `status` tinyint NOT NULL COMMENT '1,æœªå–ä»¶2,å·²å–ä»¶3,è¿è¾“ä¸­4,å·²å®Œæˆ5,æ‹’,6,è¢«ç”¨æˆ·å–æ¶ˆ',
  `sender_organ_id` bigint NOT NULL COMMENT 'èµ·å§‹æœºæž„',
  `sender_name` varchar(30) NOT NULL,
  `sender_address` varchar(255) NOT NULL,
  `sender_province` varchar(50) DEFAULT NULL COMMENT 'å‘ä»¶äººçœä»½',
  `sender_city` varchar(50) DEFAULT NULL COMMENT 'å‘ä»¶äººåŸŽå¸‚',
  `sender_region` varchar(50) DEFAULT NULL COMMENT 'å‘ä»¶äººåŒº/åŽ¿',
  `sender_longitude` decimal(10,6) DEFAULT NULL COMMENT 'å‘ä»¶äººç»åº¦',
  `sender_latitude` decimal(10,6) DEFAULT NULL COMMENT 'å‘ä»¶äººçº¬åº¦',
  `sender_phone` varchar(20) NOT NULL,
  `receiver_organ_id` bigint NOT NULL COMMENT 'ç»ˆç‚¹æœºæž„',
  `receiver_name` varchar(30) NOT NULL,
  `receiver_phone` varchar(20) NOT NULL,
  `receiver_address` varchar(255) NOT NULL,
  `receiver_province` varchar(50) DEFAULT NULL COMMENT 'æ”¶ä»¶äººçœä»½',
  `receiver_city` varchar(50) DEFAULT NULL COMMENT 'æ”¶ä»¶äººåŸŽå¸‚',
  `receiver_region` varchar(50) DEFAULT NULL COMMENT 'æ”¶ä»¶äººåŒº/åŽ¿',
  `receiver_longitude` decimal(10,6) DEFAULT NULL COMMENT 'æ”¶ä»¶äººç»åº¦',
  `receiver_latitude` decimal(10,6) DEFAULT NULL COMMENT 'æ”¶ä»¶äººçº¬åº¦',
  `item_info` varchar(255) NOT NULL,
  `estimate_weight` int NOT NULL COMMENT 'ç”¨æˆ·é¢„ä¼°é‡é‡',
  `estimate_volume` int NOT NULL COMMENT 'ç”¨æˆ·é¢„ä¼°ä½“ç§¯',
  `weight` int DEFAULT NULL COMMENT 'å®žé™…é‡é‡(gï¼‰',
  `volume` int DEFAULT NULL COMMENT 'å®žé™…ä½“ç§¯(cm3)',
  `total_price` int DEFAULT NULL COMMENT 'æ€»ä»·æ˜¯å¤šå°‘(åˆ†)',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `cancel_time` datetime DEFAULT NULL COMMENT 'å–æ¶ˆæ—¶é—´',
  PRIMARY KEY (`id`),
  KEY `idx_user_order_user_status` (`user_id`,`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `user_order`
--

LOCK TABLES `user_order` WRITE;
/*!40000 ALTER TABLE `user_order` DISABLE KEYS */;
INSERT INTO `user_order` VALUES ('MY12000006',121231122332123,1,2068882907082412035,'å¼ ä¸‰','åŒ—äº¬å¸‚ä¸œåŸŽåŒºè§£æ”¾è·¯1å·','åŒ—äº¬å¸‚','åŒ—äº¬å¸‚','ä¸œåŸŽåŒº',116.416334,39.928359,'13800138000',2068879663379767300,'æŽå››','13900139000','æ±Ÿè‹çœå—äº¬å¸‚é¼“æ¥¼åŒºé¼“æ¥¼å¹¿åœº','æ±Ÿè‹çœ','å—äº¬å¸‚','é¼“æ¥¼åŒº',118.782807,32.060648,'ç¬”è®°æœ¬ç”µè„‘ä¸€å°ï¼Œå«åŽŸè£…å……ç”µå™¨',1500,5000,NULL,NULL,NULL,'2026-11-02 11:51:26','2026-11-02 11:51:26',NULL);
INSERT INTO `user_order` VALUES ('MY12000007',121231122332123,1,2068882907082412035,'å¼ ä¸‰','åŒ—äº¬å¸‚ä¸œåŸŽåŒºè§£æ”¾è·¯1å·','åŒ—äº¬å¸‚','åŒ—äº¬å¸‚','ä¸œåŸŽåŒº',116.416334,39.928359,'13800138000',2068879663379767300,'æŽå››','13900139000','æ±Ÿè‹çœå—äº¬å¸‚é¼“æ¥¼åŒºé¼“æ¥¼å¹¿åœº','æ±Ÿè‹çœ','å—äº¬å¸‚','é¼“æ¥¼åŒº',118.782807,32.060648,'çƒ§é¥¼10ä¸ªè£…(æ–°é²œæ—¥æœŸ)',1500,5000,NULL,NULL,NULL,'2026-11-02 11:53:13','2026-11-02 11:53:13',NULL);
INSERT INTO `user_order` VALUES ('MYTEST0001',121231122332123,4,2068882907082412035,'æµ‹è¯•å¯„ä»¶äºº1','åŒ—äº¬å¸‚ä¸œåŸŽåŒºæµ‹è¯•è·¯1å·','åŒ—äº¬å¸‚','åŒ—äº¬å¸‚','ä¸œåŸŽåŒº',116.398479,39.924562,'13800000001',2068879663379767300,'æµ‹è¯•æ”¶ä»¶äºº1','13900000001','æ±Ÿè‹çœå—äº¬å¸‚é¼“æ¥¼åŒºæµ‹è¯•è·¯1å·','æ±Ÿè‹çœ','å—äº¬å¸‚','é¼“æ¥¼åŒº',118.782807,32.060648,'æ–‡ä»¶ï¼Œé‡çº¦1kg',1,1,1,1,1200,'2026-10-05 08:00:00','2026-10-06 11:00:00',NULL);
INSERT INTO `user_order` VALUES ('MYTEST0002',121231122332123,4,2068882907082412035,'æµ‹è¯•å¯„ä»¶äºº2','åŒ—äº¬å¸‚ä¸œåŸŽåŒºæµ‹è¯•è·¯2å·','åŒ—äº¬å¸‚','åŒ—äº¬å¸‚','ä¸œåŸŽåŒº',116.398479,39.924562,'13800000002',2068879663379767300,'æµ‹è¯•æ”¶ä»¶äºº2','13900000002','æ±Ÿè‹çœå—äº¬å¸‚é¼“æ¥¼åŒºæµ‹è¯•è·¯2å·','æ±Ÿè‹çœ','å—äº¬å¸‚','é¼“æ¥¼åŒº',118.782807,32.060648,'è¡£ç‰©ï¼Œé‡çº¦3kg',3,2,3,2,1800,'2026-10-05 08:10:00','2026-10-06 11:00:00',NULL);
INSERT INTO `user_order` VALUES ('MYTEST0003',121231122332123,4,2068882907082412035,'æµ‹è¯•å¯„ä»¶äºº3','åŒ—äº¬å¸‚ä¸œåŸŽåŒºæµ‹è¯•è·¯3å·','åŒ—äº¬å¸‚','åŒ—äº¬å¸‚','ä¸œåŸŽåŒº',116.398479,39.924562,'13800000003',2068879663379767300,'æµ‹è¯•æ”¶ä»¶äºº3','13900000003','æ±Ÿè‹çœå—äº¬å¸‚é¼“æ¥¼åŒºæµ‹è¯•è·¯3å·','æ±Ÿè‹çœ','å—äº¬å¸‚','é¼“æ¥¼åŒº',118.782807,32.060648,'æ•°ç äº§å“ï¼Œé‡çº¦5kg',5,1,5,1,3500,'2026-10-05 08:20:00','2026-10-06 11:00:00',NULL);
INSERT INTO `user_order` VALUES ('MYTEST0004',121231122332123,4,2068882907082412035,'æµ‹è¯•å¯„ä»¶äºº4','åŒ—äº¬å¸‚ä¸œåŸŽåŒºæµ‹è¯•è·¯4å·','åŒ—äº¬å¸‚','åŒ—äº¬å¸‚','ä¸œåŸŽåŒº',116.398479,39.924562,'13800000004',2068879663379767300,'æµ‹è¯•æ”¶ä»¶äºº4','13900000004','æ±Ÿè‹çœå—äº¬å¸‚é¼“æ¥¼åŒºæµ‹è¯•è·¯4å·','æ±Ÿè‹çœ','å—äº¬å¸‚','é¼“æ¥¼åŒº',118.782807,32.060648,'ä¹¦ç±ï¼Œé‡çº¦8kg',8,3,8,3,2200,'2026-10-05 08:30:00','2026-10-06 11:00:00',NULL);
INSERT INTO `user_order` VALUES ('MYTEST0005',121231122332123,4,2068882907082412035,'æµ‹è¯•å¯„ä»¶äºº5','åŒ—äº¬å¸‚ä¸œåŸŽåŒºæµ‹è¯•è·¯5å·','åŒ—äº¬å¸‚','åŒ—äº¬å¸‚','ä¸œåŸŽåŒº',116.398479,39.924562,'13800000005',2068879663379767300,'æµ‹è¯•æ”¶ä»¶äºº5','13900000005','æ±Ÿè‹çœå—äº¬å¸‚é¼“æ¥¼åŒºæµ‹è¯•è·¯5å·','æ±Ÿè‹çœ','å—äº¬å¸‚','é¼“æ¥¼åŒº',118.782807,32.060648,'æ—¥ç”¨å“ï¼Œé‡çº¦10kg',10,4,10,4,2600,'2026-10-05 08:40:00','2026-10-06 11:00:00',NULL);
INSERT INTO `user_order` VALUES ('TST_ORDER_DISPATCH_1',1,4,2068882907082412035,'æµ‹è¯•å¯„ä»¶äºº','æµ‹è¯•åœ°å€A',NULL,NULL,NULL,NULL,NULL,'13800138001',2068879663379767300,'æµ‹è¯•æ”¶ä»¶äºº','13800138002','æµ‹è¯•åœ°å€B',NULL,NULL,NULL,NULL,NULL,'æ´¾ä»¶æµ‹è¯•ç‰©å“',1000,2000,NULL,NULL,NULL,'2026-12-20 07:13:29','2026-12-20 07:13:29',NULL);
INSERT INTO `user_order` VALUES ('TST_ORDER_PICKUP_1',1,2,2068882907082412035,'æµ‹è¯•å¯„ä»¶äºº','æµ‹è¯•åœ°å€A',NULL,NULL,NULL,NULL,NULL,'13800138001',2068879663379767300,'æµ‹è¯•æ”¶ä»¶äºº','13800138002','æµ‹è¯•åœ°å€B',NULL,NULL,NULL,NULL,NULL,'å–ä»¶æµ‹è¯•ç‰©å“',1000,2000,1200,3000,NULL,'2026-12-20 07:13:26','2026-12-20 07:13:26',NULL);
INSERT INTO `user_order` VALUES ('TST_ORDER_START_1',1,3,2068882907082412035,'æµ‹è¯•å¯„ä»¶äºº','æµ‹è¯•åœ°å€A',NULL,NULL,NULL,NULL,NULL,'13800138001',2068879663379767300,'æµ‹è¯•æ”¶ä»¶äºº','13800138002','æµ‹è¯•åœ°å€B',NULL,NULL,NULL,NULL,NULL,'å‘è½¦æµ‹è¯•ç‰©å“',1000,2000,1000,2000,NULL,'2026-12-20 07:13:32','2026-12-20 07:13:32',NULL);
INSERT INTO `user_order` VALUES ('TST_ORDER_WAYSTATUS_1',1,3,2068882907082412035,'æµ‹è¯•å¯„ä»¶äºº','æµ‹è¯•åœ°å€A',NULL,NULL,NULL,NULL,NULL,'13800138001',2068879663379767300,'æµ‹è¯•æ”¶ä»¶äºº','13800138002','æµ‹è¯•åœ°å€B',NULL,NULL,NULL,NULL,NULL,'è¿å•çŠ¶æ€æµ‹è¯•ç‰©å“',1000,2000,1000,2000,NULL,'2026-12-20 07:13:34','2026-12-20 07:13:34',NULL);
/*!40000 ALTER TABLE `user_order` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `waybill`
--

DROP TABLE IF EXISTS `waybill`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `waybill` (
  `id` bigint NOT NULL COMMENT 'ä¸»é”®ID(è¿å•å·ID)',
  `order_id` varchar(64) NOT NULL COMMENT 'å¯¹åº”è®¢å•å·',
  `start_organ_id` bigint NOT NULL COMMENT 'èµ·å§‹åœ°æœºæž„ID',
  `end_organ_id` bigint NOT NULL COMMENT 'ç»ˆæ­¢åœ°æœºæž„ID',
  `current_organ_id` bigint DEFAULT NULL COMMENT 'ç›®å‰åœ¨çš„æœºæž„ID',
  `next_organ_id` bigint DEFAULT NULL COMMENT 'ä¸‹ä¸€ä¸ªæœºæž„ID',
  `weight` int DEFAULT NULL COMMENT 'gä¸ºå•ä½',
  `volume` int DEFAULT NULL COMMENT 'cm3ä¸ºå•ä½',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT 'çŠ¶æ€: 1-æ–°å»º, 2-åˆ°è¾¾èŠ‚ç‚¹, 3-è¿è¾“ä¸­, 4-åˆ°è¾¾ç»ˆç‚¹',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'åˆ›å»ºæ—¶é—´',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'æ›´æ–°æ—¶é—´',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_waybill_order_id` (`order_id`),
  KEY `idx_current_organ` (`current_organ_id`),
  KEY `idx_status` (`status`),
  KEY `idx_waybill_start_organ` (`start_organ_id`),
  KEY `idx_waybill_order_status` (`order_id`,`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='è¿å•è¡¨';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `waybill`
--

LOCK TABLES `waybill` WRITE;
/*!40000 ALTER TABLE `waybill` DISABLE KEYS */;
INSERT INTO `waybill` VALUES (9900000000000050,'TST_ORDER_START_1',2068882907082412035,2068879663379767300,2068882907082412035,2068879663379767300,1000,2000,3,'2026-12-20 07:12:56','2026-12-20 07:13:32');
INSERT INTO `waybill` VALUES (9900000000000051,'TST_ORDER_WAYSTATUS_1',2068882907082412035,2068879663379767300,2068882907082412035,2068879663379767300,1000,2000,3,'2026-12-20 07:12:56','2026-12-20 07:13:34');
INSERT INTO `waybill` VALUES (90000000000000006,'MYTEST0006',2068882907082412034,2068879663379767345,2068879663379767334,2068879663379767335,10,4,4,'2026-10-05 09:10:00','2026-10-06 11:00:00');
INSERT INTO `waybill` VALUES (9000000000000000001,'MYTEST0001',2068882907082412035,2068879663379767300,2068879663379767300,2068879663379767300,1,1,4,'2026-10-05 08:30:00','2026-10-06 11:00:00');
INSERT INTO `waybill` VALUES (9000000000000000002,'MYTEST0002',2068882907082412035,2068879663379767300,2068879663379767300,2068879663379767300,3,2,4,'2026-10-05 08:40:00','2026-10-06 11:00:00');
INSERT INTO `waybill` VALUES (9000000000000000003,'MYTEST0003',2068882907082412035,2068879663379767300,2068879663379767300,2068879663379767300,5,1,4,'2026-10-05 08:50:00','2026-10-06 11:00:00');
INSERT INTO `waybill` VALUES (9000000000000000004,'MYTEST0004',2068882907082412035,2068879663379767300,2068879663379767300,2068879663379767300,8,3,4,'2026-10-05 09:00:00','2026-10-06 11:00:00');
INSERT INTO `waybill` VALUES (9000000000000000005,'MYTEST0005',2068882907082412035,2068879663379767300,2068879663379767300,2068879663379767300,10,4,4,'2026-10-05 09:10:00','2026-10-06 11:00:00');
/*!40000 ALTER TABLE `waybill` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Final view structure for view `hard_courier`
--

/*!50001 DROP VIEW IF EXISTS `hard_courier`*/;
/*!50001 SET @saved_cs_client          = @@character_set_client */;
/*!50001 SET @saved_cs_results         = @@character_set_results */;
/*!50001 SET @saved_col_connection     = @@collation_connection */;
/*!50001 SET character_set_client      = utf8mb4 */;
/*!50001 SET character_set_results     = utf8mb4 */;
/*!50001 SET collation_connection      = utf8mb4_0900_ai_ci */;
/*!50001 CREATE ALGORITHM=UNDEFINED */
/*!50013 DEFINER=`root`@`%` SQL SECURITY DEFINER */
/*!50001 VIEW `hard_courier` AS select `courier`.`id` AS `id` from `courier` where ((select count(0) from `courier_task` where (`courier_task`.`courier_id` = `courier`.`id`)) > ((select count(0) from `courier_task`) / (select count(0) from `courier`))) */;
/*!50001 SET character_set_client      = @saved_cs_client */;
/*!50001 SET character_set_results     = @saved_cs_results */;
/*!50001 SET collation_connection      = @saved_col_connection */;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-26 15:39:05
