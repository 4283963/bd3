import React, { useState } from 'react';
import { WeeklyHealthReport } from '../types';
import { api } from '../services/api';

interface ExportReportProps {
  onClose: () => void;
}

export const ExportReport: React.FC<ExportReportProps> = ({ onClose }) => {
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [report, setReport] = useState<WeeklyHealthReport | null>(null);

  const generateReport = async () => {
    setLoading(true);
    setError(null);
    try {
      const data = await api.getWeeklyHealthReport();
      setReport(data);
    } catch (err) {
      const message = err instanceof Error ? err.message : '生成报表失败，请稍后重试';
      setError(message);
    } finally {
      setLoading(false);
    }
  };

  const downloadCSV = () => {
    if (!report) return;

    const headers = ['猫咪名称', '芯片ID', '品种', '体重(kg)', '健康状态', '本周如厕次数', '零排泄次数', '活跃警报'];
    const rows = report.catStats.map(cat => [
      cat.name,
      cat.chipId,
      cat.breed || '',
      cat.weight?.toFixed(1) || '',
      cat.healthStatus === 'HEALTHY' ? '健康' : '需关注',
      cat.totalVisits,
      cat.zeroExcretaCount,
      cat.alerts.length,
    ]);

    const dailyHeaders = report.catStats.flatMap(cat =>
      cat.dailyStats.map(d => `${cat.name}-${d.date}`)
    );

    let csv = '\uFEFF';
    csv += headers.join(',') + '\n';
    rows.forEach(row => {
      csv += row.join(',') + '\n';
    });

    csv += '\n\n每日详细数据\n';
    csv += '猫咪,日期,如厕次数,排泄总量(g),平均时长(s)\n';
    report.catStats.forEach(cat => {
      cat.dailyStats.forEach(d => {
        csv += `${cat.name},${d.date},${d.visitCount},${d.totalExcretaG.toFixed(1)},${d.avgDurationSec.toFixed(0)}\n`;
      });
    });

    const blob = new Blob([csv], { type: 'text/csv;charset=utf-8;' });
    const url = URL.createObjectURL(blob);
    const link = document.createElement('a');
    link.href = url;
    link.download = `猫咪健康周报_${new Date().toISOString().split('T')[0]}.csv`;
    link.click();
    URL.revokeObjectURL(url);
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/60 backdrop-blur-sm">
      <div className="bg-dark-card border border-dark-border rounded-2xl p-8 max-w-4xl w-full mx-4 max-h-[90vh] overflow-y-auto scrollbar-thin">
        <div className="flex items-center justify-between mb-6">
          <h2 className="text-2xl font-bold text-white flex items-center gap-3">
            <span className="text-3xl">📋</span>
            批量导出本周健康报表
          </h2>
          <button
            onClick={onClose}
            className="text-slate-400 hover:text-white text-2xl transition-colors"
          >
            ✕
          </button>
        </div>

        {!report && !loading && !error && (
          <div className="text-center py-12">
            <p className="text-slate-400 text-lg mb-6">
              点击下方按钮生成本周所有猫咪的健康数据报表
            </p>
            <button
              onClick={generateReport}
              className="px-8 py-4 bg-emerald-600 hover:bg-emerald-700 text-white font-semibold text-lg rounded-xl transition-colors"
            >
              生成周报
            </button>
          </div>
        )}

        {loading && (
          <div className="text-center py-12">
            <div className="w-16 h-16 border-4 border-emerald-500/30 border-t-emerald-500 rounded-full animate-spin mx-auto mb-4" />
            <p className="text-slate-400 text-lg">正在生成报表数据...</p>
          </div>
        )}

        {error && (
          <div className="bg-red-500/10 border border-red-500/30 rounded-xl p-6 mb-6">
            <p className="text-red-400 text-lg font-medium">❌ {error}</p>
            <button
              onClick={generateReport}
              className="mt-4 px-6 py-2 bg-red-600 hover:bg-red-700 text-white rounded-lg transition-colors"
            >
              重试
            </button>
          </div>
        )}

        {report && !loading && (
          <>
            <div className="grid grid-cols-2 md:grid-cols-4 gap-4 mb-6">
              <div className="bg-slate-800/50 rounded-lg p-4 text-center">
                <p className="text-3xl font-bold text-white">{report.totalCats}</p>
                <p className="text-sm text-slate-400">猫咪总数</p>
              </div>
              <div className="bg-emerald-500/10 rounded-lg p-4 text-center">
                <p className="text-3xl font-bold text-emerald-400">{report.healthyCats}</p>
                <p className="text-sm text-slate-400">健康</p>
              </div>
              <div className="bg-red-500/10 rounded-lg p-4 text-center">
                <p className="text-3xl font-bold text-red-400">{report.sickCats}</p>
                <p className="text-sm text-slate-400">需关注</p>
              </div>
              <div className="bg-amber-500/10 rounded-lg p-4 text-center">
                <p className="text-3xl font-bold text-amber-400">{report.activeAlerts}</p>
                <p className="text-sm text-slate-400">活跃警报</p>
              </div>
            </div>

            <div className="overflow-x-auto mb-6">
              <table className="w-full text-sm">
                <thead>
                  <tr className="border-b border-dark-border">
                    <th className="text-left py-3 px-4 text-slate-400">猫咪</th>
                    <th className="text-left py-3 px-4 text-slate-400">品种</th>
                    <th className="text-center py-3 px-4 text-slate-400">体重</th>
                    <th className="text-center py-3 px-4 text-slate-400">状态</th>
                    <th className="text-center py-3 px-4 text-slate-400">如厕次数</th>
                    <th className="text-center py-3 px-4 text-slate-400">零排泄</th>
                    <th className="text-center py-3 px-4 text-slate-400">警报</th>
                  </tr>
                </thead>
                <tbody>
                  {report.catStats.map(cat => (
                    <tr key={cat.chipId} className="border-b border-dark-border/50 hover:bg-slate-700/30">
                      <td className="py-3 px-4 text-white font-medium">{cat.name}</td>
                      <td className="py-3 px-4 text-slate-400">{cat.breed || '-'}</td>
                      <td className="py-3 px-4 text-center text-white">{cat.weight?.toFixed(1)}kg</td>
                      <td className="py-3 px-4 text-center">
                        <span className={`px-2 py-1 rounded text-xs font-medium ${
                          cat.healthStatus === 'HEALTHY' ? 'bg-emerald-500/20 text-emerald-400' : 'bg-red-500/20 text-red-400'
                        }`}>
                          {cat.healthStatus === 'HEALTHY' ? '健康' : '需关注'}
                        </span>
                      </td>
                      <td className="py-3 px-4 text-center text-white">{cat.totalVisits}</td>
                      <td className={`py-3 px-4 text-center font-medium ${cat.zeroExcretaCount > 0 ? 'text-red-400' : 'text-emerald-400'}`}>
                        {cat.zeroExcretaCount}
                      </td>
                      <td className="py-3 px-4 text-center text-amber-400">{cat.alerts.length}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>

            <div className="flex items-center justify-between">
              <p className="text-slate-500 text-sm">
                生成时间: {new Date(report.generatedAt).toLocaleString('zh-CN')}
              </p>
              <div className="flex gap-3">
                <button
                  onClick={generateReport}
                  className="px-6 py-3 bg-slate-600 hover:bg-slate-700 text-white font-semibold rounded-xl transition-colors"
                >
                  刷新数据
                </button>
                <button
                  onClick={downloadCSV}
                  className="px-6 py-3 bg-emerald-600 hover:bg-emerald-700 text-white font-semibold rounded-xl transition-colors flex items-center gap-2"
                >
                  <span>📥</span> 导出 CSV
                </button>
              </div>
            </div>
          </>
        )}
      </div>
    </div>
  );
};
