import React from 'react';
import { Cat, LitterBoxEvent, HealthAlert } from '../types';

interface StatsPanelProps {
  cats: Cat[];
  events: LitterBoxEvent[];
  alerts: HealthAlert[];
}

export const StatsPanel: React.FC<StatsPanelProps> = ({ cats, events, alerts }) => {
  const healthyCats = cats.filter(c => c.healthStatus === 'HEALTHY').length;
  const sickCats = cats.filter(c => c.healthStatus === 'SICK').length;
  const activeAlerts = alerts.filter(a => !a.isAcknowledged).length;
  const todayEvents = events.filter(e => {
    const eventDate = new Date(e.enterTime).toDateString();
    return eventDate === new Date().toDateString();
  }).length;

  const stats = [
    {
      label: '猫咪总数',
      value: cats.length,
      icon: '🐱',
      color: 'text-emerald-400',
      bgColor: 'bg-emerald-500/20',
    },
    {
      label: '健康猫咪',
      value: healthyCats,
      icon: '💚',
      color: 'text-green-400',
      bgColor: 'bg-green-500/20',
    },
    {
      label: '需要关注',
      value: sickCats,
      icon: '⚠️',
      color: sickCats > 0 ? 'text-red-400' : 'text-slate-400',
      bgColor: sickCats > 0 ? 'bg-red-500/20' : 'bg-slate-500/20',
    },
    {
      label: '今日如厕',
      value: todayEvents,
      icon: '🚽',
      color: 'text-sky-400',
      bgColor: 'bg-sky-500/20',
    },
    {
      label: '活跃警报',
      value: activeAlerts,
      icon: '🚨',
      color: activeAlerts > 0 ? 'text-red-400' : 'text-slate-400',
      bgColor: activeAlerts > 0 ? 'bg-red-500/20' : 'bg-slate-500/20',
    },
    {
      label: '24小时记录',
      value: events.length,
      icon: '📝',
      color: 'text-amber-400',
      bgColor: 'bg-amber-500/20',
    },
  ];

  return (
    <div className="grid grid-cols-2 md:grid-cols-3 lg:grid-cols-6 gap-4">
      {stats.map((stat, index) => (
        <div
          key={index}
          className={`${stat.bgColor} rounded-xl p-4 border border-dark-border`}
        >
          <div className="flex items-center gap-2 mb-2">
            <span className="text-2xl">{stat.icon}</span>
            <span className="text-sm text-slate-400">{stat.label}</span>
          </div>
          <p className={`text-3xl font-bold ${stat.color}`}>
            {stat.value}
          </p>
        </div>
      ))}
    </div>
  );
};
