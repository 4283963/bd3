export interface Cat {
  chipId: string;
  name: string;
  weight: number;
  breed: string;
  estimatedAgeMonths: number;
  healthStatus: 'HEALTHY' | 'SICK' | 'LOITERING';
  createdAt: string;
  lastUpdated: string;
}

export interface LitterBoxEvent {
  id: number;
  deviceId: string;
  deviceName: string;
  catChipId: string;
  catName: string;
  enterTime: string;
  leaveTime: string;
  catWeightKg: number;
  excretaWeightG: number;
  durationSec: number;
  createdAt: string;
}

export interface HealthAlert {
  id: number;
  catChipId: string;
  catName: string;
  alertType: string;
  message: string;
  severity: 'WARNING' | 'CRITICAL';
  isAcknowledged: boolean;
  createdAt: string;
}

export interface DailyStats {
  date: string;
  visitCount: number;
  totalExcretaG: number;
  avgDurationSec: number;
}

export interface CatWeeklyStats {
  chipId: string;
  name: string;
  breed: string;
  weight: number;
  healthStatus: string;
  totalVisits: number;
  zeroExcretaCount: number;
  dailyStats: DailyStats[];
  alerts: HealthAlert[];
}

export interface WeeklyHealthReport {
  generatedAt: string;
  totalCats: number;
  healthyCats: number;
  sickCats: number;
  activeAlerts: number;
  catStats: CatWeeklyStats[];
}

export interface LitterBoxOccupancy {
  deviceId: string;
  deviceName: string;
  catChipId: string;
  catName: string;
  enterTime: string;
  catWeightKg: number;
  isOccupied: boolean;
  lastHeartbeat: string;
  loiteringNotified: boolean;
  vibrationSent: boolean;
}

export interface LoiteringEvent {
  type: 'LOITERING';
  deviceId: string;
  deviceName: string;
  catChipId: string;
  catName: string;
  durationSec: number;
  message: string;
}
