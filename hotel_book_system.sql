-- MySQL dump 10.13  Distrib 8.0.41, for Win64 (x86_64)
--
-- Host: localhost    Database: hotel_book_system_new
-- ------------------------------------------------------
-- Server version	8.0.41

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
-- Table structure for table `hotel`
--
create database hotel_book_system_new;
DROP TABLE IF EXISTS `hotel`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `hotel` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '酒店ID',
  `name` varchar(100) NOT NULL COMMENT '酒店名称',
  `description` text COMMENT '酒店描述',
  `star_level` tinyint NOT NULL COMMENT '酒店星级：1-5星',
  `score` double DEFAULT '0' COMMENT '酒店评分',
  `business_district_id` bigint DEFAULT NULL COMMENT '商圈ID',
  `business_district_name` varchar(50) DEFAULT NULL COMMENT '商圈名称',
  `address_id` bigint DEFAULT NULL COMMENT '地址ID',
  `longitude` double DEFAULT NULL COMMENT '经度',
  `latitude` double DEFAULT NULL COMMENT '纬度',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '酒店状态：0-下架，1-上架',
  `phone` varchar(20) NOT NULL COMMENT '联系电话',
  `opening_time` datetime DEFAULT NULL COMMENT '开业时间',
  `renovation_time` datetime DEFAULT NULL COMMENT '装修时间',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `lowest_price` decimal(10,2) DEFAULT '0.00' COMMENT '冗余字段，酒店最低价',
  PRIMARY KEY (`id`),
  KEY `idx_status` (`status`),
  KEY `idx_business_district_id` (`business_district_id`),
  KEY `idx_hotel_star_status` (`star_level`,`status`)
) ENGINE=InnoDB AUTO_INCREMENT=2009675294823239682 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='酒店表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `hotel_address`
--

DROP TABLE IF EXISTS `hotel_address`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `hotel_address` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '地址ID',
  `hotel_id` bigint NOT NULL COMMENT '酒店ID',
  `province` varchar(50) NOT NULL COMMENT '省份',
  `city` varchar(50) NOT NULL COMMENT '城市',
  `district` varchar(50) NOT NULL COMMENT '区县',
  `detail` varchar(255) NOT NULL COMMENT '详细地址',
  `zip_code` varchar(10) DEFAULT NULL COMMENT '邮政编码',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_hotel_id` (`hotel_id`),
  CONSTRAINT `fk_hotel_address_hotel` FOREIGN KEY (`hotel_id`) REFERENCES `hotel` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='酒店地址表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `hotel_apply`
--

DROP TABLE IF EXISTS `hotel_apply`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `hotel_apply` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL COMMENT '申请人ID',
  `hotel_name` varchar(100) NOT NULL COMMENT '酒店名称',
  `hotel_type` tinyint DEFAULT '0' COMMENT '酒店类型：0-连锁酒店, 1-精品酒店, 2-度假酒店, 3-商务酒店',
  `star_level` tinyint DEFAULT NULL COMMENT '星级(1-5)',
  `address` varchar(200) DEFAULT NULL COMMENT '酒店地址',
  `room_count` int DEFAULT NULL COMMENT '客房数量',
  `contact_name` varchar(50) DEFAULT NULL COMMENT '联系人姓名',
  `contact_phone` varchar(20) NOT NULL COMMENT '联系电话',
  `email` varchar(100) DEFAULT NULL COMMENT '邮箱',
  `license_url` varchar(500) DEFAULT NULL COMMENT '营业执照URL',
  `remark` varchar(500) DEFAULT NULL COMMENT '申请备注',
  `status` tinyint DEFAULT '0' COMMENT '0-待审核, 1-通过, 2-拒绝',
  `admin_remark` varchar(255) DEFAULT NULL COMMENT '管理员审核备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `fk_hotel_apply_user` (`user_id`),
  CONSTRAINT `fk_hotel_apply_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='酒店入驻申请表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `hotel_facility`
--

DROP TABLE IF EXISTS `hotel_facility`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `hotel_facility` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '设施ID',
  `hotel_id` bigint NOT NULL COMMENT '酒店ID',
  `facility_name` varchar(50) NOT NULL COMMENT '设施名称',
  `facility_des` varchar(100) NOT NULL COMMENT '设施类型',
  PRIMARY KEY (`id`),
  KEY `idx_hotel_id` (`hotel_id`),
  CONSTRAINT `fk_hotel_facility_hotel` FOREIGN KEY (`hotel_id`) REFERENCES `hotel` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='酒店设施表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `hotel_image`
--

DROP TABLE IF EXISTS `hotel_image`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `hotel_image` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '图片ID',
  `hotel_id` bigint NOT NULL COMMENT '酒店ID',
  `image_url` varchar(255) NOT NULL COMMENT '图片URL',
  `image_type` tinyint NOT NULL COMMENT '图片类型：0-封面，1-房间，2-设施，3-其他',
  `sort_order` int NOT NULL DEFAULT '0' COMMENT '排序顺序',
  PRIMARY KEY (`id`),
  KEY `idx_hotel_id` (`hotel_id`),
  CONSTRAINT `fk_hotel_image_hotel` FOREIGN KEY (`hotel_id`) REFERENCES `hotel` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=13 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='酒店图片表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `hotel_policy`
--

DROP TABLE IF EXISTS `hotel_policy`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `hotel_policy` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '政策ID',
  `hotel_id` bigint NOT NULL COMMENT '酒店ID',
  `policy_type` varchar(50) NOT NULL COMMENT '政策类型',
  `policy_content` text NOT NULL COMMENT '政策内容',
  `policy_name` varchar(50) NOT NULL COMMENT '政策名称',
  PRIMARY KEY (`id`),
  KEY `idx_hotel_id` (`hotel_id`),
  CONSTRAINT `fk_hotel_policy_hotel` FOREIGN KEY (`hotel_id`) REFERENCES `hotel` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='酒店政策表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `hotel_tag`
--

DROP TABLE IF EXISTS `hotel_tag`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `hotel_tag` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `hotel_id` bigint NOT NULL COMMENT '酒店ID',
  `tag_name` varchar(20) NOT NULL COMMENT '标签名称',
  PRIMARY KEY (`id`),
  KEY `idx_hotel_id` (`hotel_id`),
  CONSTRAINT `fk_hotel_tag_hotel` FOREIGN KEY (`hotel_id`) REFERENCES `hotel` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=13 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='酒店标签表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `notification`
--

DROP TABLE IF EXISTS `notification`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `notification` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '通知ID',
  `user_id` bigint NOT NULL COMMENT '接收者用户ID',
  `sender_id` bigint DEFAULT NULL COMMENT '发送者用户ID',
  `sender_role` varchar(50) DEFAULT NULL COMMENT '发送者角色(ADMIN/HOTEL_MANAGER)',
  `title` varchar(100) NOT NULL COMMENT '通知标题',
  `content` text NOT NULL COMMENT '通知内容',
  `type` tinyint NOT NULL COMMENT '通知类型：1-短信，2-邮件，3-站内信',
  `priority` tinyint NOT NULL DEFAULT '0' COMMENT '优先级: 0-普通, 1-紧急',
  `status` tinyint NOT NULL DEFAULT '0' COMMENT '通知状态: 0-未读, 1-已读, 2-已删除',
  `read_time` datetime DEFAULT NULL COMMENT '阅读时间',
  `send_time` datetime DEFAULT NULL COMMENT '发送时间',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_type` (`type`),
  KEY `idx_status` (`status`),
  KEY `idx_notification_user_status` (`user_id`,`status`),
  KEY `idx_notification_sender` (`sender_id`),
  KEY `idx_notification_priority` (`priority`),
  KEY `idx_notification_read_time` (`read_time`),
  KEY `idx_notification_create_time` (`create_time` DESC),
  CONSTRAINT `fk_notification_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=40 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='通知表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `order_item`
--

DROP TABLE IF EXISTS `order_item`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `order_item` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '订单项ID',
  `order_id` bigint NOT NULL COMMENT '订单ID',
  `room_type_id` bigint NOT NULL COMMENT '房型ID',
  `room_type_name` varchar(50) NOT NULL COMMENT '房型名称',
  `quantity` int NOT NULL COMMENT '房间数量',
  `price` double NOT NULL COMMENT '单价',
  `subtotal_amount` double NOT NULL COMMENT '小计金额',
  `check_in_date` date NOT NULL COMMENT '入住日期',
  `check_out_date` date NOT NULL COMMENT '退房日期',
  PRIMARY KEY (`id`),
  KEY `idx_order_id` (`order_id`),
  KEY `idx_room_type_id` (`room_type_id`),
  CONSTRAINT `fk_order_item_order` FOREIGN KEY (`order_id`) REFERENCES `orders` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_order_item_room_type` FOREIGN KEY (`room_type_id`) REFERENCES `room_type` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=52 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='订单项表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `orders`
--

DROP TABLE IF EXISTS `orders`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `orders` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '订单ID',
  `order_no` varchar(50) NOT NULL COMMENT '订单号',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `hotel_id` bigint NOT NULL COMMENT '酒店ID',
  `check_in_date` date NOT NULL COMMENT '入住日期',
  `check_out_date` date NOT NULL COMMENT '退房日期',
  `guest_count` int NOT NULL COMMENT '入住人数',
  `status` tinyint NOT NULL COMMENT '订单状态：1-待支付，2-已支付，3-已取消，4-已完成，5-已退款',
  `total_amount` double NOT NULL COMMENT '总金额',
  `actual_amount` double NOT NULL COMMENT '实际支付金额',
  `payment_method` tinyint DEFAULT NULL COMMENT '支付方式：1-支付宝，2-微信支付',
  `payment_time` datetime DEFAULT NULL COMMENT '支付时间',
  `cancel_time` datetime DEFAULT NULL COMMENT '取消时间',
  `complete_time` datetime DEFAULT NULL COMMENT '完成时间',
  `contact_name` varchar(50) NOT NULL COMMENT '联系人姓名',
  `contact_phone` varchar(20) NOT NULL COMMENT '联系人电话',
  `remark` varchar(255) DEFAULT NULL COMMENT '订单备注',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_hotel_id` (`hotel_id`),
  KEY `idx_status` (`status`),
  KEY `idx_check_date_range` (`check_in_date`,`check_out_date`),
  KEY `idx_order_user_status` (`user_id`,`status`),
  CONSTRAINT `fk_order_hotel` FOREIGN KEY (`hotel_id`) REFERENCES `hotel` (`id`),
  CONSTRAINT `fk_order_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2010227070458740738 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='订单表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `payment_record`
--

DROP TABLE IF EXISTS `payment_record`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `payment_record` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '支付记录ID',
  `order_no` varchar(50) NOT NULL COMMENT '订单号',
  `payment_amount` double NOT NULL COMMENT '支付金额',
  `payment_method` tinyint NOT NULL COMMENT '支付方式：1-支付宝，2-微信支付',
  `payment_status` tinyint NOT NULL COMMENT '支付状态：0-失败，1-成功，2-处理中',
  `transaction_no` varchar(100) DEFAULT NULL COMMENT '第三方交易号',
  `payment_time` datetime DEFAULT NULL COMMENT '支付时间',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `user_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_order_no` (`order_no`),
  KEY `idx_transaction_no` (`transaction_no`),
  KEY `idx_payment_status` (`payment_status`)
) ENGINE=InnoDB AUTO_INCREMENT=38 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='支付记录表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `permission`
--

DROP TABLE IF EXISTS `permission`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `permission` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '权限ID',
  `permission_name` varchar(50) NOT NULL COMMENT '权限名称',
  `permission_key` varchar(50) NOT NULL COMMENT '权限标识',
  `description` varchar(255) DEFAULT NULL COMMENT '权限描述',
  `parent_id` bigint DEFAULT '0' COMMENT '父权限ID',
  `type` tinyint NOT NULL COMMENT '权限类型：0-菜单，1-按钮',
  `url` varchar(255) DEFAULT NULL COMMENT '权限路径',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '权限状态：0-禁用，1-启用',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_permission_key` (`permission_key`),
  KEY `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB AUTO_INCREMENT=105 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='权限表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `point_history`
--

DROP TABLE IF EXISTS `point_history`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `point_history` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `order_no` varchar(64) NOT NULL,
  `type` tinyint NOT NULL COMMENT '1-增加(支付), 2-扣减(取消/退款)',
  `points` double NOT NULL,
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `description` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_type` (`order_no`,`type`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `refund_record`
--

DROP TABLE IF EXISTS `refund_record`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `refund_record` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '退款记录ID',
  `order_id` bigint NOT NULL COMMENT '订单ID',
  `order_no` varchar(50) NOT NULL COMMENT '订单号',
  `refund_amount` double NOT NULL COMMENT '退款金额',
  `refund_reason` varchar(255) DEFAULT NULL COMMENT '退款原因',
  `refund_status` tinyint NOT NULL COMMENT '退款状态：0-失败，1-成功，2-处理中',
  `transaction_no` varchar(100) DEFAULT NULL COMMENT '第三方退款交易号',
  `refund_time` datetime DEFAULT NULL COMMENT '退款时间',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_order_id` (`order_id`),
  KEY `idx_order_no` (`order_no`),
  KEY `idx_refund_status` (`refund_status`),
  CONSTRAINT `fk_refund_record_order` FOREIGN KEY (`order_id`) REFERENCES `orders` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='退款记录表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `review`
--

DROP TABLE IF EXISTS `review`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `review` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '评价ID',
  `order_id` bigint NOT NULL COMMENT '订单ID',
  `hotel_id` bigint NOT NULL COMMENT '酒店ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `score` tinyint NOT NULL COMMENT '评分：1-5分',
  `content` text COMMENT '评价内容',
  `status` tinyint NOT NULL DEFAULT '0' COMMENT '审核状态：0-待审核，1-已审核，2-审核不通过',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_id` (`order_id`),
  KEY `idx_hotel_id` (`hotel_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_status` (`status`),
  KEY `idx_score` (`score`),
  KEY `idx_review_hotel_score` (`hotel_id`,`score`),
  CONSTRAINT `fk_review_hotel` FOREIGN KEY (`hotel_id`) REFERENCES `hotel` (`id`),
  CONSTRAINT `fk_review_order` FOREIGN KEY (`order_id`) REFERENCES `orders` (`id`),
  CONSTRAINT `fk_review_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=12 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='评价表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `review_reply`
--

DROP TABLE IF EXISTS `review_reply`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `review_reply` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '回复ID',
  `review_id` bigint NOT NULL COMMENT '评价ID',
  `reply_content` text NOT NULL COMMENT '回复内容',
  `reply_type` tinyint NOT NULL COMMENT '回复类型：0-用户回复，1-酒店回复',
  `reply_user_id` bigint NOT NULL COMMENT '回复人ID',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_review_id` (`review_id`),
  CONSTRAINT `fk_review_reply_review` FOREIGN KEY (`review_id`) REFERENCES `review` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='评价回复表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `role`
--

DROP TABLE IF EXISTS `role`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `role` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '角色ID',
  `role_name` varchar(50) NOT NULL COMMENT '角色名称',
  `role_key` varchar(50) NOT NULL COMMENT '角色权限标识',
  `description` varchar(255) DEFAULT NULL COMMENT '角色描述',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '角色状态：0-禁用，1-启用',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_name` (`role_name`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='角色表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `role_permission`
--

DROP TABLE IF EXISTS `role_permission`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `role_permission` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `role_id` bigint NOT NULL COMMENT '角色ID',
  `permission_id` bigint NOT NULL COMMENT '权限ID',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_permission` (`role_id`,`permission_id`),
  KEY `idx_role_id` (`role_id`),
  KEY `idx_permission_id` (`permission_id`),
  CONSTRAINT `fk_role_permission_permission` FOREIGN KEY (`permission_id`) REFERENCES `permission` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_role_permission_role` FOREIGN KEY (`role_id`) REFERENCES `role` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=61 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='角色权限关联表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `room_inventory`
--

DROP TABLE IF EXISTS `room_inventory`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `room_inventory` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '库存ID',
  `room_type_id` bigint NOT NULL COMMENT '房型ID',
  `check_date` date NOT NULL COMMENT '日期',
  `available_quantity` int NOT NULL COMMENT '可用数量',
  `total_quantity` int NOT NULL COMMENT '总数量',
  `locked_quantity` int NOT NULL DEFAULT '0' COMMENT '锁定数量',
  `sold_quantity` int NOT NULL DEFAULT '0' COMMENT '已售数量(支付确认)',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_room_type_date` (`room_type_id`,`check_date`),
  KEY `idx_room_type_id` (`room_type_id`),
  KEY `idx_check_date` (`check_date`),
  CONSTRAINT `fk_room_inventory_room_type` FOREIGN KEY (`room_type_id`) REFERENCES `room_type` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=159 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='房间库存表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `room_price_policy`
--

DROP TABLE IF EXISTS `room_price_policy`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `room_price_policy` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '价格政策ID',
  `room_type_id` bigint NOT NULL COMMENT '房型ID',
  `policy_name` varchar(50) NOT NULL COMMENT '政策名称',
  `start_date` date NOT NULL COMMENT '开始日期',
  `end_date` date NOT NULL COMMENT '结束日期',
  `price` double NOT NULL COMMENT '价格',
  `price_type` tinyint NOT NULL COMMENT '价格类型：0-固定价格，1-折扣',
  PRIMARY KEY (`id`),
  KEY `idx_room_type_id` (`room_type_id`),
  KEY `idx_date_range` (`start_date`,`end_date`),
  CONSTRAINT `fk_room_price_policy_room_type` FOREIGN KEY (`room_type_id`) REFERENCES `room_type` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='房间价格政策表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `room_type`
--

DROP TABLE IF EXISTS `room_type`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `room_type` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '房型ID',
  `hotel_id` bigint NOT NULL COMMENT '酒店ID',
  `name` varchar(50) NOT NULL COMMENT '房型名称',
  `description` text COMMENT '房型描述',
  `room_area` double NOT NULL COMMENT '房间面积',
  `bed_type` varchar(20) NOT NULL COMMENT '床型',
  `max_guest_count` int NOT NULL COMMENT '最大入住人数',
  `price` double NOT NULL COMMENT '基础价格',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '房型状态：0-下架，1-上架',
  `total_quantity` int NOT NULL COMMENT '总数量',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_hotel_id` (`hotel_id`),
  KEY `idx_status` (`status`),
  CONSTRAINT `fk_room_type_hotel` FOREIGN KEY (`hotel_id`) REFERENCES `hotel` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=1767979115151 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='房型表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `user`
--

DROP TABLE IF EXISTS `user`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` varchar(50) NOT NULL COMMENT '用户名',
  `password` varchar(100) NOT NULL COMMENT '密码',
  `phone` varchar(20) DEFAULT NULL COMMENT '手机号',
  `email` varchar(100) DEFAULT NULL COMMENT '邮箱',
  `real_name` varchar(50) DEFAULT NULL COMMENT '真实姓名',
  `id_card` varchar(20) DEFAULT NULL COMMENT '身份证号',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '用户状态：0-禁用，1-启用',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `last_login_time` datetime DEFAULT NULL COMMENT '最后登录时间',
  `avatar` varchar(255) DEFAULT NULL COMMENT '头像URL',
  `gender` tinyint DEFAULT '0' COMMENT '性别：0-未知，1-男，2-女',
  `birthday` date DEFAULT NULL COMMENT '生日',
  `points` int NOT NULL DEFAULT '0' COMMENT '积分',
  `hotel_id` bigint DEFAULT '-1' COMMENT '对应每个酒店的管理员',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  UNIQUE KEY `uk_phone` (`phone`),
  UNIQUE KEY `uk_email` (`email`)
) ENGINE=InnoDB AUTO_INCREMENT=2007353402569355268 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `user_role`
--

DROP TABLE IF EXISTS `user_role`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user_role` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `role_id` bigint NOT NULL COMMENT '角色ID',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_role` (`user_id`,`role_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_role_id` (`role_id`),
  CONSTRAINT `fk_user_role_role` FOREIGN KEY (`role_id`) REFERENCES `role` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_user_role_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=2009675295242682371 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户角色关联表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Temporary view structure for view `view_hotel_rating_stat`
--

DROP TABLE IF EXISTS `view_hotel_rating_stat`;
/*!50001 DROP VIEW IF EXISTS `view_hotel_rating_stat`*/;
SET @saved_cs_client     = @@character_set_client;
/*!50503 SET character_set_client = utf8mb4 */;
/*!50001 CREATE VIEW `view_hotel_rating_stat` AS SELECT 
 1 AS `hotel_id`,
 1 AS `review_count`,
 1 AS `avg_score`,
 1 AS `five_star_count`,
 1 AS `four_star_count`,
 1 AS `three_star_count`,
 1 AS `two_star_count`,
 1 AS `one_star_count`*/;
SET character_set_client = @saved_cs_client;

--
-- Temporary view structure for view `view_hotel_room_inventory`
--

DROP TABLE IF EXISTS `view_hotel_room_inventory`;
/*!50001 DROP VIEW IF EXISTS `view_hotel_room_inventory`*/;
SET @saved_cs_client     = @@character_set_client;
/*!50503 SET character_set_client = utf8mb4 */;
/*!50001 CREATE VIEW `view_hotel_room_inventory` AS SELECT 
 1 AS `room_type_id`,
 1 AS `room_type_name`,
 1 AS `hotel_id`,
 1 AS `hotel_name`,
 1 AS `check_date`,
 1 AS `available_quantity`,
 1 AS `total_quantity`,
 1 AS `locked_quantity`,
 1 AS `base_price`,
 1 AS `actual_price`*/;
SET character_set_client = @saved_cs_client;

--
-- Final view structure for view `view_hotel_rating_stat`
--

/*!50001 DROP VIEW IF EXISTS `view_hotel_rating_stat`*/;
/*!50001 SET @saved_cs_client          = @@character_set_client */;
/*!50001 SET @saved_cs_results         = @@character_set_results */;
/*!50001 SET @saved_col_connection     = @@collation_connection */;
/*!50001 SET character_set_client      = utf8mb4 */;
/*!50001 SET character_set_results     = utf8mb4 */;
/*!50001 SET collation_connection      = utf8mb4_0900_ai_ci */;
/*!50001 CREATE ALGORITHM=UNDEFINED */
/*!50013 DEFINER=`root`@`localhost` SQL SECURITY DEFINER */
/*!50001 VIEW `view_hotel_rating_stat` AS select `review`.`hotel_id` AS `hotel_id`,count(0) AS `review_count`,avg(`review`.`score`) AS `avg_score`,count((case when (`review`.`score` = 5) then 1 end)) AS `five_star_count`,count((case when (`review`.`score` = 4) then 1 end)) AS `four_star_count`,count((case when (`review`.`score` = 3) then 1 end)) AS `three_star_count`,count((case when (`review`.`score` = 2) then 1 end)) AS `two_star_count`,count((case when (`review`.`score` = 1) then 1 end)) AS `one_star_count` from `review` where (`review`.`status` = 1) group by `review`.`hotel_id` */;
/*!50001 SET character_set_client      = @saved_cs_client */;
/*!50001 SET character_set_results     = @saved_cs_results */;
/*!50001 SET collation_connection      = @saved_col_connection */;

--
-- Final view structure for view `view_hotel_room_inventory`
--

/*!50001 DROP VIEW IF EXISTS `view_hotel_room_inventory`*/;
/*!50001 SET @saved_cs_client          = @@character_set_client */;
/*!50001 SET @saved_cs_results         = @@character_set_results */;
/*!50001 SET @saved_col_connection     = @@collation_connection */;
/*!50001 SET character_set_client      = utf8mb4 */;
/*!50001 SET character_set_results     = utf8mb4 */;
/*!50001 SET collation_connection      = utf8mb4_0900_ai_ci */;
/*!50001 CREATE ALGORITHM=UNDEFINED */
/*!50013 DEFINER=`root`@`localhost` SQL SECURITY DEFINER */
/*!50001 VIEW `view_hotel_room_inventory` AS select `rt`.`id` AS `room_type_id`,`rt`.`name` AS `room_type_name`,`rt`.`hotel_id` AS `hotel_id`,`h`.`name` AS `hotel_name`,`ri`.`check_date` AS `check_date`,`ri`.`available_quantity` AS `available_quantity`,`ri`.`total_quantity` AS `total_quantity`,`ri`.`locked_quantity` AS `locked_quantity`,`rt`.`price` AS `base_price`,coalesce(`rpp`.`price`,`rt`.`price`) AS `actual_price` from (((`room_type` `rt` left join `hotel` `h` on((`rt`.`hotel_id` = `h`.`id`))) left join `room_inventory` `ri` on((`rt`.`id` = `ri`.`room_type_id`))) left join `room_price_policy` `rpp` on(((`rt`.`id` = `rpp`.`room_type_id`) and (`ri`.`check_date` between `rpp`.`start_date` and `rpp`.`end_date`)))) where ((`rt`.`status` = 1) and (`h`.`status` = 1)) */;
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

-- Dump completed on 2026-01-11 20:22:51
