import { Cat, LitterBoxEvent, HealthAlert, DailyStats, WeeklyHealthReport, LitterBoxOccupancy } from '../types';

const API_BASE = 'http://localhost:8080/api';
const REQUEST_TIMEOUT = 30000;

async function fetchWithTimeout(url: string, options?: RequestInit): Promise<Response> {
  const controller = new AbortController();
  const timeoutId = setTimeout(() => controller.abort(), REQUEST_TIMEOUT);

  try {
    const response = await fetch(url, {
      ...options,
      signal: controller.signal,
    });
    return response;
  } catch (error) {
    if (error instanceof DOMException && error.name === 'AbortError') {
      throw new Error('请求超时，服务器响应时间过长，请稍后重试');
    }
    throw error;
  } finally {
    clearTimeout(timeoutId);
  }
}

export const api = {
  async getCats(): Promise<Cat[]> {
    const response = await fetchWithTimeout(`${API_BASE}/cats`);
    if (!response.ok) throw new Error(`获取猫咪列表失败: ${response.status}`);
    return response.json();
  },

  async getCat(chipId: string): Promise<Cat> {
    const response = await fetchWithTimeout(`${API_BASE}/cats/${chipId}`);
    if (!response.ok) throw new Error(`获取猫咪信息失败: ${response.status}`);
    return response.json();
  },

  async getRecentEvents(hours: number = 24): Promise<LitterBoxEvent[]> {
    const response = await fetchWithTimeout(`${API_BASE}/litter-box/events?hours=${hours}`);
    if (!response.ok) throw new Error(`获取事件列表失败: ${response.status}`);
    return response.json();
  },

  async getCatEvents(catChipId: string): Promise<LitterBoxEvent[]> {
    const response = await fetchWithTimeout(`${API_BASE}/litter-box/events/cat/${catChipId}`);
    if (!response.ok) throw new Error(`获取猫咪事件失败: ${response.status}`);
    return response.json();
  },

  async getDailyStats(catChipId: string, days: number = 7): Promise<DailyStats[]> {
    const response = await fetchWithTimeout(`${API_BASE}/litter-box/stats/daily/${catChipId}?days=${days}`);
    if (!response.ok) throw new Error(`获取统计数据失败: ${response.status}`);
    return response.json();
  },

  async getActiveAlerts(): Promise<HealthAlert[]> {
    const response = await fetchWithTimeout(`${API_BASE}/alerts/active`);
    if (!response.ok) throw new Error(`获取警报失败: ${response.status}`);
    return response.json();
  },

  async getAllAlerts(): Promise<HealthAlert[]> {
    const response = await fetchWithTimeout(`${API_BASE}/alerts`);
    if (!response.ok) throw new Error(`获取警报列表失败: ${response.status}`);
    return response.json();
  },

  async acknowledgeAlert(alertId: number): Promise<HealthAlert> {
    const response = await fetchWithTimeout(`${API_BASE}/alerts/${alertId}/acknowledge`, {
      method: 'POST',
    });
    if (!response.ok) throw new Error(`确认警报失败: ${response.status}`);
    return response.json();
  },

  async getWeeklyHealthReport(): Promise<WeeklyHealthReport> {
    const response = await fetchWithTimeout(`${API_BASE}/litter-box/report/weekly`);
    if (!response.ok) throw new Error(`获取周报失败: ${response.status}`);
    return response.json();
  },

  async getOccupancy(): Promise<LitterBoxOccupancy[]> {
    const response = await fetchWithTimeout(`${API_BASE}/litter-box/occupancy`);
    if (!response.ok) throw new Error(`获取占用状态失败: ${response.status}`);
    return response.json();
  },
};
