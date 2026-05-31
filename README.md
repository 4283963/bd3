# 🐱 流浪猫智能猫砂盆健康管理系统

一套完整的多猫智能猫砂盆健康管理系统，用于流浪猫救助站实时监测猫咪健康状态。

## 系统架构

```
┌─────────────────┐      HTTP      ┌─────────────────┐   WebSocket    ┌─────────────────┐
│  Go 控制端      │ ──────────────> │  Java 后端      │ ─────────────> │  React 看板     │
│  (硬件模拟)     │                │  (数据分析)     │                │  (监控大屏)     │
└─────────────────┘                └─────────────────┘                └─────────────────┘
                                          │
                                          ▼
                                  ┌─────────────────┐
                                  │  H2 数据库      │
                                  └─────────────────┘
```

## 功能特性

### 1. Go 控制端 ([go-control](go-control/))
- 模拟猫砂盆硬件传感器数据
- 芯片标签读取，识别猫咪身份
- 电子秤称重，计算体重和排泄物重量
- 自动检测猫咪进出猫砂盆
- 数据上报到 Java 后端

### 2. Java 后端 ([java-backend](java-backend/))
- REST API 接收猫砂盆数据
- H2 内存数据库持久化存储
- 健康监测算法：24小时内3次零排泄触发尿闭警报
- WebSocket 实时推送事件和警报
- 每日健康数据统计分析

### 3. React 看板 ([react-dashboard](react-dashboard/))
- 深色科技感大屏监控界面
- 猫咪健康状态总览卡片
- 实时事件流展示
- 每日如厕次数和排泄量曲线图
- **红光闪烁报警** - 尿闭时大屏红光动画警示
- 警报确认功能

## 快速开始

### 方式一：一键启动（推荐）

```bash
# 1. 启动 Java 后端
cd java-backend
mvn spring-boot:run

# 2. 新开终端，启动 React 看板
cd react-dashboard
npm install
npm run dev

# 3. 新开终端，启动 Go 控制端（模拟数据）
cd go-control
go mod tidy
go run main.go
```

### 方式二：分别启动

#### 启动 Java 后端

```bash
cd java-backend
./mvnw spring-boot:run  # 或 mvn spring-boot:run
```

后端服务地址: http://localhost:8080

- H2 控制台: http://localhost:8080/h2-console
  - JDBC URL: `jdbc:h2:mem:catlitterdb`
  - 用户名: `admin`
  - 密码: `admin123`

#### 启动 React 看板

```bash
cd react-dashboard
npm install
npm run dev
```

看板地址: http://localhost:5173

#### 启动 Go 控制端

```bash
cd go-control
go mod tidy
go run main.go
```

## API 接口

### 猫砂盆数据接口

| 方法 | 路径 | 描述 |
|------|------|------|
| POST | `/api/litter-box/data` | 上报猫砂盆数据 |
| GET | `/api/litter-box/events` | 获取最近事件 |
| GET | `/api/litter-box/events/cat/{chipId}` | 获取指定猫咪事件 |
| GET | `/api/litter-box/stats/daily/{chipId}` | 获取每日统计 |

### 猫咪管理接口

| 方法 | 路径 | 描述 |
|------|------|------|
| GET | `/api/cats` | 获取所有猫咪 |
| GET | `/api/cats/{chipId}` | 获取指定猫咪 |
| POST | `/api/cats` | 创建猫咪 |
| PUT | `/api/cats/{chipId}/health-status` | 更新健康状态 |
| DELETE | `/api/cats/{chipId}` | 删除猫咪 |

### 警报接口

| 方法 | 路径 | 描述 |
|------|------|------|
| GET | `/api/alerts` | 获取所有警报 |
| GET | `/api/alerts/active` | 获取活跃警报 |
| POST | `/api/alerts/{id}/acknowledge` | 确认警报 |

## WebSocket 实时推送

连接地址: `http://localhost:8080/ws`

订阅主题:
- `/topic/events` - 猫砂盆事件
- `/topic/alerts` - 健康警报

## 健康监测规则

**尿闭检测规则：**
- 时间窗口：24小时
- 触发条件：同一只猫进入猫砂盆 ≥3次
- 判定条件：每次排泄物重量 = 0g
- 警报级别：CRITICAL
- 警报效果：大屏顶部红光闪烁 + 猫咪卡片边框红色脉冲

## 测试方法

1. 启动所有服务后，Go 控制端会自动模拟猫咪使用猫砂盆
2. 观察 React 看板上的事件流实时更新
3. 点击猫咪卡片查看健康趋势图表
4. 当某只猫连续3次零排泄时，观察大屏红光报警效果

## 预置猫咪数据

| 芯片ID | 名字 | 品种 |
|--------|------|------|
| CHIP-001 | 橘子 | 橘猫 |
| CHIP-002 | 雪球 | 白猫 |
| CHIP-003 | 黑豆 | 黑猫 |
| CHIP-004 | 花花 | 三花猫 |
| CHIP-005 | 小黄 | 黄狸花 |

## 技术栈

- **Go 控制端**: Go 1.21 + Resty HTTP Client
- **Java 后端**: Spring Boot 3.2 + Spring Data JPA + WebSocket
- **React 看板**: React 18 + TypeScript + TailwindCSS + Recharts + SockJS
- **数据库**: H2 内存数据库

## 项目结构

```
bd3/
├── go-control/              # Go 猫砂盆控制端
│   ├── main.go
│   ├── config.yaml
│   └── go.mod
├── java-backend/            # Java 后端服务
│   ├── src/main/java/com/catrescue/litterbox/
│   │   ├── entity/         # 数据实体
│   │   ├── repository/     # 数据访问
│   │   ├── service/        # 业务逻辑
│   │   ├── controller/     # REST API
│   │   └── config/         # 配置
│   └── pom.xml
└── react-dashboard/        # React 监控看板
    ├── src/
    │   ├── components/     # UI 组件
    │   ├── services/       # API 和 WebSocket
    │   └── types/          # 类型定义
    └── package.json
```
