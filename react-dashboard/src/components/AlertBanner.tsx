import React from 'react';
import { HealthAlert } from '../types';
import { api } from '../services/api';

interface AlertBannerProps {
  alerts: HealthAlert[];
  onAcknowledge: (alertId: number) => void;
}

export const AlertBanner: React.FC<AlertBannerProps> = ({ alerts, onAcknowledge }) => {
  const activeAlerts = alerts.filter(a => !a.isAcknowledged);

  if (activeAlerts.length === 0) {
    return null;
  }

  const handleAcknowledge = async (alertId: number) => {
    await api.acknowledgeAlert(alertId);
    onAcknowledge(alertId);
  };

  return (
    <div className="fixed top-0 left-0 right-0 z-50">
      {activeAlerts.map((alert) => (
        <div
          key={alert.id}
          className="alert-bg border-b-4 border-red-500 p-4"
        >
          <div className="max-w-7xl mx-auto flex items-center justify-between">
            <div className="flex items-center gap-4">
              <div className="text-4xl animate-bounce">🚨</div>
              <div>
                <h3 className="text-xl font-bold text-red-400">
                  {alert.severity === 'CRITICAL' ? '紧急警报' : '警告'}
                </h3>
                <p className="text-white text-lg">{alert.message}</p>
                <p className="text-slate-400 text-sm mt-1">
                  {new Date(alert.createdAt).toLocaleString('zh-CN')}
                </p>
              </div>
            </div>
            <button
              onClick={() => handleAcknowledge(alert.id)}
              className="px-6 py-3 bg-red-600 hover:bg-red-700 text-white font-semibold rounded-lg transition-colors"
            >
              确认处理
            </button>
          </div>
        </div>
      ))}
    </div>
  );
};
