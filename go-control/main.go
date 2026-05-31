package main

import (
	"encoding/json"
	"fmt"
	"log"
	"math/rand"
	"net"
	"net/http"
	"os"
	"os/signal"
	"sync"
	"syscall"
	"time"

	"github.com/go-resty/resty/v2"
	"gopkg.in/yaml.v2"
)

type Config struct {
	Device struct {
		ID   string `yaml:"id"`
		Name string `yaml:"name"`
	} `yaml:"device"`
	Server struct {
		Endpoint          string `yaml:"endpoint"`
		EnterEndpoint     string `yaml:"enter_endpoint"`
		HeartbeatEndpoint string `yaml:"heartbeat_endpoint"`
	} `yaml:"server"`
	Command struct {
		Port int `yaml:"port"`
	} `yaml:"command"`
	Sensor struct {
		ChipReadIntervalMs   int     `yaml:"chip_read_interval_ms"`
		WeightStableThreshold float64 `yaml:"weight_stable_threshold"`
		MinCatWeightKg       float64 `yaml:"min_cat_weight_kg"`
		MaxCatWeightKg       float64 `yaml:"max_cat_weight_kg"`
		HeartbeatIntervalSec int     `yaml:"heartbeat_interval_sec"`
	} `yaml:"sensor"`
}

type CatEvent struct {
	DeviceID       string    `json:"deviceId"`
	DeviceName     string    `json:"deviceName"`
	CatChipID      string    `json:"catChipId"`
	CatName        string    `json:"catName"`
	EnterTime      time.Time `json:"enterTime"`
	LeaveTime      time.Time `json:"leaveTime"`
	CatWeightKg    float64   `json:"catWeightKg"`
	ExcretaWeightG float64   `json:"excretaWeightG"`
	DurationSec    int       `json:"durationSec"`
}

type EnterNotification struct {
	DeviceID   string    `json:"deviceId"`
	DeviceName string    `json:"deviceName"`
	CatChipID  string    `json:"catChipId"`
	CatName    string    `json:"catName"`
	EnterTime  time.Time `json:"enterTime"`
	CatWeightKg float64  `json:"catWeightKg"`
}

type HeartbeatRequest struct {
	DeviceID    string    `json:"deviceId"`
	DeviceName  string    `json:"deviceName"`
	CatChipID   string    `json:"catChipId"`
	CatName     string    `json:"catName"`
	EnterTime   time.Time `json:"enterTime"`
	DurationSec int       `json:"durationSec"`
}

type VibrationCommand struct {
	Command   string `json:"command"`
	DeviceID  string `json:"deviceId"`
	Intensity int    `json:"intensity"`
	DurationMs int   `json:"durationMs"`
	Message   string `json:"message"`
}

type LitterBoxController struct {
	config          *Config
	httpClient      *resty.Client
	currentCatID    string
	currentCatName  string
	enterWeight     float64
	enterTime       time.Time
	mu              sync.Mutex
	isOccupied      bool
	vibrationActive bool
	stopHeartbeat   chan struct{}
}

func LoadConfig(path string) (*Config, error) {
	data, err := os.ReadFile(path)
	if err != nil {
		return nil, err
	}
	var config Config
	err = yaml.Unmarshal(data, &config)
	return &config, err
}

func NewLitterBoxController(config *Config) *LitterBoxController {
	return &LitterBoxController{
		config: config,
		httpClient: resty.New().
			SetTimeout(10 * time.Second).
			SetHeader("Content-Type", "application/json"),
		stopHeartbeat: make(chan struct{}),
	}
}

func (lbc *LitterBoxController) ReadChip() (string, string) {
	chips := map[string]string{
		"CHIP-001": "橘子",
		"CHIP-002": "雪球",
		"CHIP-003": "黑豆",
		"CHIP-004": "花花",
		"CHIP-005": "小黄",
	}
	ids := make([]string, 0, len(chips))
	for id := range chips {
		ids = append(ids, id)
	}
	selected := ids[rand.Intn(len(ids))]
	return selected, chips[selected]
}

func (lbc *LitterBoxController) ReadWeight() float64 {
	baseWeight := 1.2
	if lbc.isOccupied {
		catWeight := lbc.config.Sensor.MinCatWeightKg +
			rand.Float64()*(lbc.config.Sensor.MaxCatWeightKg-lbc.config.Sensor.MinCatWeightKg)
		return baseWeight + catWeight
	}
	return baseWeight + rand.Float64()*0.1
}

func (lbc *LitterBoxController) DetectCatPresence() bool {
	weight := lbc.ReadWeight()
	return weight > lbc.config.Sensor.MinCatWeightKg+1.2
}

func (lbc *LitterBoxController) SendData(event *CatEvent) error {
	resp, err := lbc.httpClient.R().
		SetBody(event).
		Post(lbc.config.Server.Endpoint)

	if err != nil {
		return fmt.Errorf("发送数据失败: %v", err)
	}

	if resp.StatusCode() != 200 {
		return fmt.Errorf("服务器返回错误: %s, 状态码: %d", resp.String(), resp.StatusCode())
	}

	log.Printf("数据上报成功 - 猫咪: %s, 排泄物: %.2fg\n", event.CatName, event.ExcretaWeightG)
	return nil
}

func (lbc *LitterBoxController) SendEnterNotification(notif *EnterNotification) error {
	resp, err := lbc.httpClient.R().
		SetBody(notif).
		Post(lbc.config.Server.EnterEndpoint)

	if err != nil {
		return fmt.Errorf("发送进入通知失败: %v", err)
	}

	if resp.StatusCode() != 200 {
		return fmt.Errorf("服务器返回错误: %s, 状态码: %d", resp.String(), resp.StatusCode())
	}

	log.Printf("进入通知已发送 - 猫咪: %s\n", notif.CatName)
	return nil
}

func (lbc *LitterBoxController) SendHeartbeat(hb *HeartbeatRequest) error {
	resp, err := lbc.httpClient.R().
		SetBody(hb).
		Post(lbc.config.Server.HeartbeatEndpoint)

	if err != nil {
		return fmt.Errorf("发送心跳失败: %v", err)
	}

	if resp.StatusCode() != 200 {
		return fmt.Errorf("心跳服务器返回错误: %s, 状态码: %d", resp.String(), resp.StatusCode())
	}

	return nil
}

func (lbc *LitterBoxController) StartHeartbeat() {
	interval := time.Duration(lbc.config.Sensor.HeartbeatIntervalSec) * time.Second
	ticker := time.NewTicker(interval)
	defer ticker.Stop()

	for {
		select {
		case <-ticker.C:
			lbc.mu.Lock()
			if lbc.isOccupied {
				duration := int(time.Since(lbc.enterTime).Seconds())
				hb := &HeartbeatRequest{
					DeviceID:    lbc.config.Device.ID,
					DeviceName:  lbc.config.Device.Name,
					CatChipID:   lbc.currentCatID,
					CatName:     lbc.currentCatName,
					EnterTime:   lbc.enterTime,
					DurationSec: duration,
				}
				log.Printf("心跳上报 - 猫咪: %s, 已停留: %ds\n", lbc.currentCatName, duration)
				go func(h *HeartbeatRequest) {
					if err := lbc.SendHeartbeat(h); err != nil {
						log.Printf("心跳上报失败: %v\n", err)
					}
				}(hb)
			}
			lbc.mu.Unlock()
		case <-lbc.stopHeartbeat:
			log.Println("心跳上报已停止")
			return
		}
	}
}

func (lbc *LitterBoxController) TriggerVibration(intensity int, durationMs int) {
	lbc.mu.Lock()
	defer lbc.mu.Unlock()

	if !lbc.isOccupied {
		log.Println("猫砂盆空闲，忽略震动指令")
		return
	}

	log.Printf("🔔🔔🔔 震动马达启动！强度: %d, 持续: %dms, 提醒猫咪 [%s] 该出来了！\n",
		intensity, durationMs, lbc.currentCatName)

	lbc.vibrationActive = true

	go func() {
		time.Sleep(time.Duration(durationMs) * time.Millisecond)
		lbc.mu.Lock()
		lbc.vibrationActive = false
		lbc.mu.Unlock()
		log.Println("震动马达已停止")
	}()
}

func (lbc *LitterBoxController) handleVibrationCommand(w http.ResponseWriter, r *http.Request) {
	if r.Method != http.MethodPost {
		http.Error(w, "Method not allowed", http.StatusMethodNotAllowed)
		return
	}

	var cmd VibrationCommand
	if err := json.NewDecoder(r.Body).Decode(&cmd); err != nil {
		http.Error(w, "Invalid request body", http.StatusBadRequest)
		return
	}

	if cmd.DeviceID != lbc.config.Device.ID {
		http.Error(w, "Device ID mismatch", http.StatusBadRequest)
		return
	}

	log.Printf("收到后端指令: %s, 消息: %s\n", cmd.Command, cmd.Message)
	lbc.TriggerVibration(cmd.Intensity, cmd.DurationMs)

	w.Header().Set("Content-Type", "application/json")
	json.NewEncoder(w).Encode(map[string]interface{}{
		"status":  "ok",
		"message": "震动指令已执行",
	})
}

func (lbc *LitterBoxController) handleStatus(w http.ResponseWriter, r *http.Request) {
	lbc.mu.Lock()
	defer lbc.mu.Unlock()

	status := map[string]interface{}{
		"deviceId":        lbc.config.Device.ID,
		"deviceName":      lbc.config.Device.Name,
		"isOccupied":      lbc.isOccupied,
		"currentCatId":    lbc.currentCatID,
		"currentCatName":  lbc.currentCatName,
		"vibrationActive": lbc.vibrationActive,
	}

	if lbc.isOccupied {
		status["durationSec"] = int(time.Since(lbc.enterTime).Seconds())
	}

	w.Header().Set("Content-Type", "application/json")
	json.NewEncoder(w).Encode(status)
}

func (lbc *LitterBoxController) StartCommandServer() {
	mux := http.NewServeMux()
	mux.HandleFunc("/api/command/vibrate", lbc.handleVibrationCommand)
	mux.HandleFunc("/api/status", lbc.handleStatus)

	addr := fmt.Sprintf(":%d", lbc.config.Command.Port)
	server := &http.Server{
		Addr:    addr,
		Handler: mux,
	}

	listener, err := net.Listen("tcp", addr)
	if err != nil {
		log.Fatalf("命令服务启动失败: %v\n", err)
	}

	log.Printf("📡 命令接收服务已启动 - 端口: %d\n", lbc.config.Command.Port)
	log.Printf("   震动指令: POST http://localhost%s/api/command/vibrate\n", addr)
	log.Printf("   设备状态: GET  http://localhost%s/api/status\n", addr)

	if err := server.Serve(listener); err != nil && err != http.ErrServerClosed {
		log.Printf("命令服务异常: %v\n", err)
	}
}

func (lbc *LitterBoxController) Run() {
	log.Printf("智能猫砂盆控制器启动 - 设备ID: %s, 名称: %s\n",
		lbc.config.Device.ID, lbc.config.Device.Name)

	go lbc.StartCommandServer()
	go lbc.StartHeartbeat()

	ticker := time.NewTicker(time.Duration(lbc.config.Sensor.ChipReadIntervalMs) * time.Millisecond)
	defer ticker.Stop()

	sigChan := make(chan os.Signal, 1)
	signal.Notify(sigChan, syscall.SIGINT, syscall.SIGTERM)

	for {
		select {
		case <-ticker.C:
			lbc.mu.Lock()
			presence := lbc.DetectCatPresence()

			if presence && !lbc.isOccupied {
				log.Println("\n=== 检测到猫咪进入 ===")
				catID, catName := lbc.ReadChip()
				lbc.currentCatID = catID
				lbc.currentCatName = catName
				lbc.enterWeight = lbc.ReadWeight()
				lbc.enterTime = time.Now()
				lbc.isOccupied = true
				log.Printf("芯片读取成功 - ID: %s, 名字: %s, 进入体重: %.2fkg\n",
					catID, catName, lbc.enterWeight-1.2)

				notif := &EnterNotification{
					DeviceID:    lbc.config.Device.ID,
					DeviceName:  lbc.config.Device.Name,
					CatChipID:   catID,
					CatName:     catName,
					EnterTime:   lbc.enterTime,
					CatWeightKg: lbc.enterWeight - 1.2,
				}
				go func(n *EnterNotification) {
					if err := lbc.SendEnterNotification(n); err != nil {
						log.Printf("进入通知发送失败: %v\n", err)
					}
				}(notif)

			} else if !presence && lbc.isOccupied {
				log.Println("=== 检测到猫咪离开 ===")
				leaveWeight := lbc.ReadWeight()
				leaveTime := time.Now()
				duration := int(leaveTime.Sub(lbc.enterTime).Seconds())

				catWeight := lbc.enterWeight - 1.2
				excretaWeightG := (lbc.enterWeight - leaveWeight) * 1000

				if excretaWeightG < 0 {
					excretaWeightG = 0
				}

				event := &CatEvent{
					DeviceID:       lbc.config.Device.ID,
					DeviceName:     lbc.config.Device.Name,
					CatChipID:      lbc.currentCatID,
					CatName:        lbc.currentCatName,
					EnterTime:      lbc.enterTime,
					LeaveTime:      leaveTime,
					CatWeightKg:    catWeight,
					ExcretaWeightG: excretaWeightG,
					DurationSec:    duration,
				}

				log.Printf("排泄记录 - 体重: %.2fkg, 排泄物: %.2fg, 时长: %ds\n",
					catWeight, excretaWeightG, duration)

				go func(e *CatEvent) {
					if err := lbc.SendData(e); err != nil {
						log.Printf("数据上报失败: %v\n", err)
					}
				}(event)

				lbc.currentCatID = ""
				lbc.currentCatName = ""
				lbc.enterWeight = 0
				lbc.isOccupied = false
			}
			lbc.mu.Unlock()

		case <-sigChan:
			log.Println("\n正在关闭猫砂盆控制器...")
			close(lbc.stopHeartbeat)
			return
		}
	}
}

func main() {
	rand.Seed(time.Now().UnixNano())

	config, err := LoadConfig("config.yaml")
	if err != nil {
		log.Fatalf("加载配置失败: %v", err)
	}

	controller := NewLitterBoxController(config)
	controller.Run()
}
