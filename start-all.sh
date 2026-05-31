#!/bin/bash

echo "🐱 流浪猫智能猫砂盆健康管理系统 - 一键启动脚本"
echo "=================================================="

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m'

# 检查 Java
if ! command -v mvn &> /dev/null; then
    echo -e "${RED}❌ 请先安装 Maven${NC}"
    exit 1
fi

# 检查 Node.js
if ! command -v npm &> /dev/null; then
    echo -e "${RED}❌ 请先安装 Node.js${NC}"
    exit 1
fi

# 检查 Go
if ! command -v go &> /dev/null; then
    echo -e "${RED}❌ 请先安装 Go${NC}"
    exit 1
fi

echo -e "${GREEN}✅ 环境检查通过${NC}"
echo ""

# 创建日志目录
mkdir -p logs

echo -e "${BLUE}📦 正在启动 Java 后端...${NC}"
cd java-backend
mvn clean package -DskipTests -q
mvn spring-boot:run > ../logs/java-backend.log 2>&1 &
JAVA_PID=$!
echo "Java 后端 PID: $JAVA_PID"
sleep 15

echo -e "${BLUE}🎨 正在启动 React 看板...${NC}"
cd ../react-dashboard
npm install --silent
npm run dev > ../logs/react-dashboard.log 2>&1 &
REACT_PID=$!
echo "React 看板 PID: $REACT_PID"
sleep 5

echo -e "${BLUE}🤖 正在启动 Go 控制端...${NC}"
cd ../go-control
go mod tidy
go run main.go > ../logs/go-control.log 2>&1 &
GO_PID=$!
echo "Go 控制端 PID: $GO_PID"
sleep 3

echo ""
echo "=================================================="
echo -e "${GREEN}🚀 所有服务启动完成！${NC}"
echo ""
echo -e "${YELLOW}📊 服务地址：${NC}"
echo "   - React 看板: http://localhost:5173"
echo "   - Java 后端: http://localhost:8080"
echo "   - H2 控制台: http://localhost:8080/h2-console"
echo ""
echo -e "${YELLOW}📝 日志文件：${NC}"
echo "   - Java 后端: logs/java-backend.log"
echo "   - React 看板: logs/react-dashboard.log"
echo "   - Go 控制端: logs/go-control.log"
echo ""
echo -e "${YELLOW}⚠️  停止服务请运行: ./stop-all.sh${NC}"
echo "=================================================="

# 保存 PID
echo "$JAVA_PID $REACT_PID $GO_PID" > .service-pids

# 等待用户按 Ctrl+C
trap "echo -e '\n${YELLOW}正在停止服务...${NC}'; kill $JAVA_PID $REACT_PID $GO_PID 2>/dev/null; exit" INT
echo "按 Ctrl+C 停止所有服务"
tail -f /dev/null
