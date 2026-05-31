#!/bin/bash

echo "🛑 正在停止所有服务..."

if [ -f .service-pids ]; then
    PIDS=$(cat .service-pids)
    kill $PIDS 2>/dev/null
    rm .service-pids
    echo "已停止服务 PID: $PIDS"
else
    echo "未找到运行中的服务"
    pkill -f "spring-boot"
    pkill -f "vite"
    pkill -f "go run"
fi

echo "✅ 所有服务已停止"
