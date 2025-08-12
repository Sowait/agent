# 智能家居 Web 项目

## 项目简介
基于 Java Spring Boot + Vue 3 的智能家居管理系统，支持设备管理、场景控制、数据统计等功能。

## 技术栈
- 后端：Java 17 + Spring Boot + MyBatis-Plus + MySQL + WebSocket
- 前端：Vue 3 + Element Plus + ECharts + Vite
- 数据库：MySQL 8.0

## 项目结构
```
smart-home/
├── backend/                 # 后端代码
│   ├── src/main/java/
│   │   └── com/smarthome/
│   │       ├── SmartHomeApplication.java
│   │       ├── config/      # 配置类
│   │       ├── controller/  # 控制器
│   │       ├── service/     # 服务层
│   │       ├── mapper/      # 数据访问层
│   │       ├── entity/      # 实体类
│   │       ├── dto/         # 数据传输对象
│   │       └── utils/       # 工具类
│   ├── src/main/resources/
│   │   ├── application.yml
│   │   └── mapper/          # MyBatis XML映射文件
│   └── pom.xml
├── frontend/                # 前端代码
│   ├── src/
│   │   ├── components/      # 组件
│   │   ├── views/          # 页面
│   │   ├── router/         # 路由
│   │   ├── store/          # 状态管理
│   │   ├── api/            # API接口
│   │   └── utils/          # 工具类
│   ├── package.json
│   └── vite.config.js
└── sql/                     # 数据库脚本
    └── init.sql
```

## 快速开始

### 环境要求
- JDK 17+
- Node.js 16+
- MySQL 8.0+

### 后端启动
1. 创建数据库 `smart_home`
2. 执行 `sql/init.sql` 初始化数据库
3. 修改 `backend/src/main/resources/application.yml` 中的数据库配置
4. 在 backend 目录下运行：
   ```bash
   ./mvnw spring-boot:run
   ```

### 前端启动
1. 在 frontend 目录下安装依赖：
   ```bash
   npm install
   ```
2. 启动开发服务器：
   ```bash
   npm run dev
   ```

## 功能特性
- 🏠 用户管理：注册、登录、个人信息修改
- 🔌 设备管理：5种设备类型（智能灯、空调、窗帘、插座、传感器）
- 🎭 场景模式：预设场景一键控制
- 📊 数据统计：设备使用统计和操作日志
- 🔄 实时更新：WebSocket实时设备状态推送

## 默认账号
- 用户名：admin
- 密码：123456

- 用户名：testuser
- 密码：123456
