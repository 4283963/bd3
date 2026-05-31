import { useState, useEffect } from 'react';
import { Cat, LitterBoxEvent, HealthAlert, DailyStats, LitterBoxOccupancy, LoiteringEvent } from './types';
import { api } from './services/api';
import { wsService } from './services/websocket';
import { CatCard } from './components/CatCard';
import { EventList } from './components/EventList';
import { AlertBanner } from './components/AlertBanner';
import { HealthChart } from './components/HealthChart';
import { StatsPanel } from './components/StatsPanel';
import { ExportReport } from './components/ExportReport';

function App() {
  const [cats, setCats] = useState<Cat[]>([]);
  const [events, setEvents] = useState<LitterBoxEvent[]>([]);
  const [alerts, setAlerts] = useState<HealthAlert[]>([]);
  const [selectedCat, setSelectedCat] = useState<Cat | null>(null);
  const [dailyStats, setDailyStats] = useState<DailyStats[]>([]);
  const [isConnected, setIsConnected] = useState(false);
  const [showExport, setShowExport] = useState(false);
  const [occupancies, setOccupancies] = useState<LitterBoxOccupancy[]>([]);
  const [loiteringCats, setLoiteringCats] = useState<Map<string, { durationSec: number; message: string }>>(new Map());
  const [loiteringNotifications, setLoiteringNotifications] = useState<LoiteringEvent[]>([]);

  useEffect(() => {
    loadInitialData();
    wsService.connect();

    const unsubscribeEvent = wsService.onEvent((event) => {
      setEvents(prev => [event, ...prev]);
    });

    const unsubscribeAlert = wsService.onAlert((alert) => {
      setAlerts(prev => [alert, ...prev]);
      loadCats();
    });

    const unsubscribeLoitering = wsService.onLoitering((loiteringEvent) => {
      setLoiteringNotifications(prev => [loiteringEvent, ...prev].slice(0, 10));
      setLoiteringCats(prev => {
        const next = new Map(prev);
        next.set(loiteringEvent.catChipId, {
          durationSec: loiteringEvent.durationSec,
          message: loiteringEvent.message,
        });
        return next;
      });
    });

    const unsubscribeOccupancy = wsService.onOccupancy((occupancy) => {
      setOccupancies(prev => {
        const idx = prev.findIndex(o => o.deviceId === occupancy.deviceId);
        if (idx >= 0) {
          const next = [...prev];
          next[idx] = occupancy;
          return next;
        }
        return [...prev, occupancy];
      });

      if (!occupancy.isOccupied) {
        setLoiteringCats(prev => {
          const next = new Map(prev);
          if (occupancy.catChipId) {
            next.delete(occupancy.catChipId);
          }
          return next;
        });
      }
    });

    return () => {
      unsubscribeEvent();
      unsubscribeAlert();
      unsubscribeLoitering();
      unsubscribeOccupancy();
      wsService.disconnect();
    };
  }, []);

  useEffect(() => {
    if (selectedCat) {
      loadDailyStats(selectedCat.chipId);
    }
  }, [selectedCat]);

  const loadInitialData = async () => {
    await Promise.all([loadCats(), loadEvents(), loadAlerts(), loadOccupancy()]);
    setIsConnected(true);
  };

  const loadCats = async () => {
    try {
      const data = await api.getCats();
      setCats(data);
    } catch (error) {
      console.error('加载猫咪数据失败:', error);
    }
  };

  const loadEvents = async () => {
    try {
      const data = await api.getRecentEvents(24);
      setEvents(data);
    } catch (error) {
      console.error('加载事件数据失败:', error);
    }
  };

  const loadAlerts = async () => {
    try {
      const data = await api.getAllAlerts();
      setAlerts(data);
    } catch (error) {
      console.error('加载警报数据失败:', error);
    }
  };

  const loadOccupancy = async () => {
    try {
      const data = await api.getOccupancy();
      setOccupancies(data);
    } catch (error) {
      console.error('加载占用状态失败:', error);
    }
  };

  const loadDailyStats = async (catChipId: string) => {
    try {
      const data = await api.getDailyStats(catChipId, 7);
      setDailyStats(data);
    } catch (error) {
      console.error('加载统计数据失败:', error);
    }
  };

  const handleAlertAcknowledge = (alertId: number) => {
    setAlerts(prev => prev.map(a => 
      a.id === alertId ? { ...a, isAcknowledged: true } : a
    ));
  };

  const isCatLoitering = (catChipId: string): boolean => {
    return loiteringCats.has(catChipId);
  };

  const getLoiteringDuration = (catChipId: string): number | undefined => {
    return loiteringCats.get(catChipId)?.durationSec;
  };

  const hasActiveAlerts = alerts.some(a => !a.isAcknowledged);
  const loiteringCount = loiteringCats.size;

  return (
    <div className={`min-h-screen transition-all duration-300 ${hasActiveAlerts ? 'alert-bg' : ''}`}>
      <AlertBanner alerts={alerts} onAcknowledge={handleAlertAcknowledge} />

      <div className={`${hasActiveAlerts ? 'pt-24' : 'pt-0'} p-6`}>
        <header className="mb-8">
          <div className="flex items-center justify-between">
            <div>
              <h1 className="text-3xl font-bold text-white flex items-center gap-3">
                <span className="text-4xl">🐱</span>
                流浪猫智能健康管理系统
              </h1>
              <p className="text-slate-400 mt-1">
                实时监控猫咪健康状态 · 尿闭风险自动检测 · 赖着不走智能驱赶
              </p>
            </div>
            <div className="flex items-center gap-4">
              <button
                onClick={() => setShowExport(true)}
                className="px-5 py-2.5 bg-emerald-600 hover:bg-emerald-700 text-white font-medium rounded-lg transition-colors flex items-center gap-2"
              >
                <span>📋</span> 导出周报
              </button>
              <div className="flex items-center gap-2">
                <span className={`w-3 h-3 rounded-full ${isConnected ? 'bg-emerald-500 animate-pulse' : 'bg-red-500'}`} />
                <span className="text-slate-400 text-sm">
                  {isConnected ? '实时连接中' : '连接断开'}
                </span>
              </div>
              <div className="text-right">
                <p className="text-2xl font-bold text-white">
                  {new Date().toLocaleTimeString('zh-CN')}
                </p>
                <p className="text-slate-500 text-sm">
                  {new Date().toLocaleDateString('zh-CN', { year: 'numeric', month: 'long', day: 'numeric', weekday: 'long' })}
                </p>
              </div>
            </div>
          </div>
        </header>

        {loiteringCount > 0 && (
          <div className="mb-6 bg-amber-500/10 border border-amber-500/30 rounded-xl p-4">
            <div className="flex items-center gap-3 mb-2">
              <span className="text-2xl animate-bounce">😼</span>
              <h3 className="text-lg font-bold text-amber-400">
                赖着不走提醒 ({loiteringCount}只)
              </h3>
            </div>
            <div className="space-y-1">
              {Array.from(loiteringCats.entries()).map(([chipId, info]) => (
                <p key={chipId} className="text-amber-300 text-sm">
                  📳 {info.message}
                </p>
              ))}
            </div>
          </div>
        )}

        <div className="mb-8">
          <StatsPanel cats={cats} events={events} alerts={alerts} />
        </div>

        <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
          <div className="lg:col-span-2">
            <div className="bg-dark-card rounded-xl border border-dark-border p-6 mb-6">
              <h2 className="text-xl font-semibold text-white mb-6 flex items-center gap-2">
                <span className="text-2xl">🏠</span>
                猫咪健康状态一览
              </h2>
              <div className="grid grid-cols-1 md:grid-cols-2 xl:grid-cols-3 gap-4">
                {cats.map(cat => (
                  <CatCard
                    key={cat.chipId}
                    cat={cat}
                    onClick={setSelectedCat}
                    isSelected={selectedCat?.chipId === cat.chipId}
                    isLoitering={isCatLoitering(cat.chipId)}
                    loiteringDurationSec={getLoiteringDuration(cat.chipId)}
                  />
                ))}
              </div>
            </div>

            {selectedCat && (
              <div className="mb-6">
                <HealthChart stats={dailyStats} catName={selectedCat.name} />
              </div>
            )}
          </div>

          <div>
            <EventList events={events} />

            {loiteringNotifications.length > 0 && (
              <div className="mt-6 bg-dark-card rounded-xl border border-amber-500/30 overflow-hidden">
                <div className="p-4 border-b border-dark-border">
                  <h2 className="text-lg font-semibold text-amber-400 flex items-center gap-2">
                    <span className="text-xl animate-pulse">📳</span>
                    驱赶记录
                  </h2>
                </div>
                <div className="max-h-48 overflow-y-auto scrollbar-thin divide-y divide-dark-border">
                  {loiteringNotifications.map((notif, index) => (
                    <div key={index} className="p-3 hover:bg-slate-700/30">
                      <p className="text-sm text-white font-medium">{notif.catName}</p>
                      <p className="text-xs text-amber-400 mt-1">{notif.message}</p>
                      <p className="text-xs text-slate-500 mt-1">
                        {new Date().toLocaleTimeString('zh-CN')}
                      </p>
                    </div>
                  ))}
                </div>
              </div>
            )}
          </div>
        </div>

        <footer className="mt-12 text-center text-slate-500 text-sm">
          <p>🐾 流浪猫救助站智能猫砂盆健康管理系统 · 守护每一只毛孩子的健康</p>
        </footer>
      </div>

      {showExport && <ExportReport onClose={() => setShowExport(false)} />}
    </div>
  );
}

export default App;
