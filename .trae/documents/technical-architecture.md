# 智能猫砂盆健康管理系统 - 技术架构文档

## 1. 系统架构

```mermaid
graph TD
    A[Go 控制端] -->|HTTP POST| B[Java 后端服务]
    B -->|WebSocket| C[React 看板]
    B --> D[H2 数据库]
```

## 2. 前端架构

```mermaid
┌─────────────────────────────────┐
│         React App             │
├─────────────────────────────┤
│  ┌───────────────────────┐   │
│  │   Dashboard       │   │
│  │   Components    │   │
│  └───────────────────────┘   │
│  ┌───────────────────────┐   │
│  │   WebSocket       │   │
│  │   Service         │   │
│  └───────────────────────┘   │
│  ┌───────────────────────┐   │
│  │   API Service     │   │
│  └───────────────────────┘   │
└─────────────────────────────┘
```

## 3. 目录结构

```
react-dashboard/
├── src/
│   ├── components/
│   │   ├── CatCard.tsx
│   │   ├── EventList.tsx
│   │   ├── AlertBanner.tsx
│   │   ├── HealthChart.tsx
│   │   └── StatsPanel.tsx
│   ├── services/
│   │   ├── api.ts
│   │   └── websocket.ts
│   ├── types/
│   │   └── index.ts
│   ├── App.tsx
│   └── main.tsx
├── package.json
└── vite.config.ts
```

## 4. 核心组件

| 组件 | 功能 |
|------|------|
| CatCard | 展示单只猫咪健康卡片 |
| EventList | 实时事件列表 |
| AlertBanner | 报警横幅（带红光闪烁 |
| HealthChart | 健康数据曲线图 |
| StatsPanel | 统计面板 |

## 5. 数据结构

```typescript
interface Cat {
  chipId: string;
  name: string;
  weight: number;
  healthStatus: 'HEALTHY' | 'SICK';
}

interface LitterBoxEvent {
  id: number;
  catChipId: string;
  catName: string;
  excretaWeightG: number;
  durationSec: number;
}

interface HealthAlert {
  id: number;
  catChipId: string;
  message: string;
  severity: 'WARNING' | 'CRITICAL';
}
```
