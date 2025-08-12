-- 创建数据库
CREATE DATABASE IF NOT EXISTS smart_home DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE smart_home;

-- 用户表
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码',
    email VARCHAR(100) COMMENT '邮箱',
    phone VARCHAR(20) COMMENT '手机号',
    nickname VARCHAR(50) COMMENT '昵称',
    avatar VARCHAR(255) COMMENT '头像URL',
    status TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT '用户表';

-- 房间表
CREATE TABLE IF NOT EXISTS rooms (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL COMMENT '房间名称',
    description VARCHAR(200) COMMENT '房间描述',
    image_url VARCHAR(255) COMMENT '房间图片',
    user_id BIGINT NOT NULL COMMENT '所属用户ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_user_id (user_id)
) COMMENT '房间表';

-- 设备表
CREATE TABLE IF NOT EXISTS devices (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    sn_code VARCHAR(50) NOT NULL UNIQUE COMMENT '设备序列号',
    name VARCHAR(100) NOT NULL COMMENT '设备名称',
    type VARCHAR(50) NOT NULL COMMENT '设备类型：light,air_conditioner,curtain,socket,sensor',
    brand VARCHAR(50) COMMENT '设备品牌',
    model VARCHAR(50) COMMENT '设备型号',
    image_url VARCHAR(255) COMMENT '设备图片URL',
    room_id BIGINT COMMENT '所在房间ID',
    user_id BIGINT NOT NULL COMMENT '所属用户ID',
    status TINYINT DEFAULT 0 COMMENT '设备状态：0-离线，1-在线',
    power_status TINYINT DEFAULT 0 COMMENT '电源状态：0-关闭，1-开启',
    properties JSON COMMENT '设备属性（如亮度、温度等）',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_user_id (user_id),
    INDEX idx_room_id (room_id),
    INDEX idx_type (type)
) COMMENT '设备表';

-- 场景表
CREATE TABLE IF NOT EXISTS scenes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL COMMENT '场景名称',
    description VARCHAR(200) COMMENT '场景描述',
    icon VARCHAR(255) COMMENT '场景图标URL',
    user_id BIGINT NOT NULL COMMENT '所属用户ID',
    actions JSON COMMENT '场景动作配置',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_user_id (user_id)
) COMMENT '场景表';

-- 操作日志表
CREATE TABLE IF NOT EXISTS operation_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    device_id BIGINT COMMENT '设备ID',
    scene_id BIGINT COMMENT '场景ID',
    operation_type VARCHAR(50) NOT NULL COMMENT '操作类型：device_control,scene_execute',
    operation_content VARCHAR(500) COMMENT '操作内容描述',
    old_value JSON COMMENT '操作前的值',
    new_value JSON COMMENT '操作后的值',
    result TINYINT DEFAULT 1 COMMENT '操作结果：0-失败，1-成功',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_user_id (user_id),
    INDEX idx_device_id (device_id),
    INDEX idx_create_time (create_time)
) COMMENT '操作日志表';

-- 设备使用统计表
CREATE TABLE IF NOT EXISTS device_usage_stats (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    device_id BIGINT NOT NULL COMMENT '设备ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    date DATE NOT NULL COMMENT '统计日期',
    usage_duration INT DEFAULT 0 COMMENT '使用时长（分钟）',
    power_consumption DECIMAL(10,2) DEFAULT 0.00 COMMENT '耗电量（度）',
    operation_count INT DEFAULT 0 COMMENT '操作次数',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_device_date (device_id, date),
    INDEX idx_user_id (user_id),
    INDEX idx_date (date)
) COMMENT '设备使用统计表';

-- 插入初始数据
-- 插入默认用户
INSERT INTO users (username, password, email, nickname, status) VALUES 
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iKKE6M7qhNST1VL7xQWQ.jdrJl3K', 'admin@smarthome.com', '管理员', 1);
INSERT INTO `users` (`username`, `password`, `email`, `phone`, `nickname`, `avatar`, `status`, `create_time`, `update_time`) VALUES ('testuser', '$2a$10$U77Yccbp8DD6s7p4MFvh9.R6nXYPQVIn.hZ2EVMlOpUbiy5LWQBnK', 'test@example.com', NULL, 'Test User', NULL, 1, NULL, NULL);

-- 获取用户ID
SET @user_id = LAST_INSERT_ID();

-- 插入默认房间
INSERT INTO rooms (name, description, image_url, user_id) VALUES 
('客厅', '家庭活动中心', 'https://picsum.photos/300/200?random=1', @user_id),
('卧室', '休息睡眠区域', 'https://picsum.photos/300/200?random=2', @user_id),
('厨房', '烹饪用餐区域', 'https://picsum.photos/300/200?random=3', @user_id),
('书房', '学习工作区域', 'https://picsum.photos/300/200?random=4', @user_id);

-- 插入默认设备
INSERT INTO devices (sn_code, name, type, brand, model, image_url, room_id, user_id, status, power_status, properties) VALUES 
('SN001', '客厅主灯', 'light', 'Philips', 'Hue White', 'https://picsum.photos/200/200?random=10', 1, @user_id, 1, 0, '{"brightness": 80, "color": "#FFFFFF"}'),
('SN002', '客厅空调', 'air_conditioner', 'Gree', 'KFR-35GW', 'https://picsum.photos/200/200?random=11', 1, @user_id, 1, 0, '{"temperature": 26, "mode": "cool", "wind_speed": 2}'),
('SN003', '客厅窗帘', 'curtain', 'Aqara', 'Smart Curtain', 'https://picsum.photos/200/200?random=12', 1, @user_id, 1, 0, '{"openness": 50}'),
('SN004', '卧室智能插座', 'socket', 'Xiaomi', 'Smart Socket', 'https://picsum.photos/200/200?random=13', 2, @user_id, 1, 0, '{"power": 0}'),
('SN005', '卧室温湿度传感器', 'sensor', 'Xiaomi', 'Temperature Sensor', 'https://picsum.photos/200/200?random=14', 2, @user_id, 1, 1, '{"temperature": 24.5, "humidity": 65}'),
('SN006', '卧室台灯', 'light', 'Yeelight', 'Bedside Lamp', 'https://picsum.photos/200/200?random=15', 2, @user_id, 1, 0, '{"brightness": 30, "color": "#FFE4B5"}'),
('SN007', '厨房排气扇', 'socket', 'Panasonic', 'Exhaust Fan', 'https://picsum.photos/200/200?random=16', 3, @user_id, 1, 0, '{"power": 0}'),
('SN008', '书房台灯', 'light', 'IKEA', 'Study Lamp', 'https://picsum.photos/200/200?random=17', 4, @user_id, 1, 0, '{"brightness": 90, "color": "#FFFFFF"}');

-- 插入默认场景
INSERT INTO scenes (name, description, icon, user_id, actions) VALUES 
('回家模式', '开启客厅主灯、打开空调、调节窗帘', 'https://picsum.photos/100/100?random=20', @user_id, '[{"deviceId": 1, "action": "power_on", "properties": {"brightness": 80}}, {"deviceId": 2, "action": "power_on", "properties": {"temperature": 26, "mode": "cool"}}, {"deviceId": 3, "action": "power_on", "properties": {"openness": 70}}]'),
('睡眠模式', '关闭主灯、开启夜灯、调节空调温度', 'https://picsum.photos/100/100?random=21', @user_id, '[{"deviceId": 1, "action": "power_off"}, {"deviceId": 6, "action": "power_on", "properties": {"brightness": 20}}, {"deviceId": 2, "action": "power_on", "properties": {"temperature": 27, "mode": "cool"}}]'),
('离家模式', '关闭所有设备', 'https://picsum.photos/100/100?random=22', @user_id, '[{"deviceId": 1, "action": "power_off"}, {"deviceId": 2, "action": "power_off"}, {"deviceId": 3, "action": "power_off"}, {"deviceId": 4, "action": "power_off"}, {"deviceId": 6, "action": "power_off"}, {"deviceId": 7, "action": "power_off"}, {"deviceId": 8, "action": "power_off"}]'),
('观影模式', '调暗灯光、关闭窗帘', 'https://picsum.photos/100/100?random=23', @user_id, '[{"deviceId": 1, "action": "power_on", "properties": {"brightness": 20}}, {"deviceId": 3, "action": "power_on", "properties": {"openness": 0}}]');

-- 插入一些操作日志示例数据
INSERT INTO operation_logs (user_id, device_id, operation_type, operation_content, old_value, new_value, result) VALUES 
(@user_id, 1, 'device_control', '开启客厅主灯', '{"power_status": 0}', '{"power_status": 1, "brightness": 80}', 1),
(@user_id, 2, 'device_control', '调节空调温度', '{"temperature": 25}', '{"temperature": 26}', 1),
(@user_id, NULL, 'scene_execute', '执行回家模式', NULL, '{"scene_name": "回家模式"}', 1);

-- 插入设备使用统计示例数据
INSERT INTO device_usage_stats (device_id, user_id, date, usage_duration, power_consumption, operation_count) VALUES 
(1, @user_id, CURDATE() - INTERVAL 1 DAY, 480, 2.4, 8),
(1, @user_id, CURDATE() - INTERVAL 2 DAY, 360, 1.8, 6),
(1, @user_id, CURDATE() - INTERVAL 3 DAY, 420, 2.1, 7),
(2, @user_id, CURDATE() - INTERVAL 1 DAY, 600, 12.0, 5),
(2, @user_id, CURDATE() - INTERVAL 2 DAY, 540, 10.8, 4),
(2, @user_id, CURDATE() - INTERVAL 3 DAY, 720, 14.4, 6);