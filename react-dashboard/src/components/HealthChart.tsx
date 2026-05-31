import React from 'react';
import {
  LineChart,
  Line,
  BarChart,
  Bar,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
  ResponsiveContainer,
  Legend,
} from 'recharts';
import { DailyStats } from '../types';

interface HealthChartProps {
  stats: DailyStats[];
  catName: string;
}

export const HealthChart: React.FC<HealthChartProps> = ({ stats, catName }) => {
  const chartData = stats.map(stat => ({
    date: new Date(stat.date).toLocaleDateString('zh-CN', { month: 'short', day: 'numeric' }),
    如厕次数: stat.visitCount,
    排泄总量: Math.round(stat.totalExcretaG),
    平均时长: Math.round(stat.avgDurationSec),
  }));

  return (
    <div className="bg-dark-card rounded-xl border border-dark-border p-6">
      <h3 className="text-lg font-semibold text-white mb-6 flex items-center gap-2">
        <span className="text-xl">📊</span>
        {catName} - 每日健康趋势
      </h3>

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <div>
          <h4 className="text-sm text-slate-400 mb-3">每日如厕次数</h4>
          <ResponsiveContainer width="100%" height={200}>
            <BarChart data={chartData}>
              <CartesianGrid strokeDasharray="3 3" stroke="#334155" />
              <XAxis dataKey="date" stroke="#94a3b8" fontSize={12} />
              <YAxis stroke="#94a3b8" fontSize={12} />
              <Tooltip
                contentStyle={{
                  backgroundColor: '#1e293b',
                  border: '1px solid #334155',
                  borderRadius: '8px',
                }}
                labelStyle={{ color: '#e2e8f0' }}
              />
              <Bar dataKey="如厕次数" fill="#10b981" radius={[4, 4, 0, 0]} />
            </BarChart>
          </ResponsiveContainer>
        </div>

        <div>
          <h4 className="text-sm text-slate-400 mb-3">排泄总量 (g)</h4>
          <ResponsiveContainer width="100%" height={200}>
            <LineChart data={chartData}>
              <CartesianGrid strokeDasharray="3 3" stroke="#334155" />
              <XAxis dataKey="date" stroke="#94a3b8" fontSize={12} />
              <YAxis stroke="#94a3b8" fontSize={12} />
              <Tooltip
                contentStyle={{
                  backgroundColor: '#1e293b',
                  border: '1px solid #334155',
                  borderRadius: '8px',
                }}
                labelStyle={{ color: '#e2e8f0' }}
              />
              <Line
                type="monotone"
                dataKey="排泄总量"
                stroke="#0ea5e9"
                strokeWidth={2}
                dot={{ fill: '#0ea5e9', r: 4 }}
                activeDot={{ r: 6 }}
              />
            </LineChart>
          </ResponsiveContainer>
        </div>
      </div>

      <div className="mt-6 grid grid-cols-3 gap-4">
        <div className="bg-slate-800/50 rounded-lg p-4 text-center">
          <p className="text-3xl font-bold text-emerald-400">
            {stats.reduce((sum, s) => sum + s.visitCount, 0)}
          </p>
          <p className="text-sm text-slate-400">本周总次数</p>
        </div>
        <div className="bg-slate-800/50 rounded-lg p-4 text-center">
          <p className="text-3xl font-bold text-sky-400">
            {Math.round(stats.reduce((sum, s) => sum + s.totalExcretaG, 0))}g
          </p>
          <p className="text-sm text-slate-400">本周排泄总量</p>
        </div>
        <div className="bg-slate-800/50 rounded-lg p-4 text-center">
          <p className="text-3xl font-bold text-amber-400">
            {Math.round(stats.reduce((sum, s) => sum + s.avgDurationSec, 0) / stats.length || 0)}s
          </p>
          <p className="text-sm text-slate-400">平均停留时长</p>
        </div>
      </div>
    </div>
  );
};
