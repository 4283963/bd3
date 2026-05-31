import React from 'react';
import { Cat } from '../types';

interface CatCardProps {
  cat: Cat;
  onClick: (cat: Cat) => void;
  isSelected: boolean;
  isLoitering?: boolean;
  loiteringDurationSec?: number;
}

export const CatCard: React.FC<CatCardProps> = ({ cat, onClick, isSelected, isLoitering, loiteringDurationSec }) => {
  const isSick = cat.healthStatus === 'SICK';
  const isCatLoitering = isLoitering || cat.healthStatus === 'LOITERING';

  const getBorderClass = () => {
    if (isSick) return 'border-2 border-red-500 alert-border';
    if (isCatLoitering) return 'border-2 border-amber-400 animate-pulse';
    return 'border border-dark-border';
  };

  const getIconBgClass = () => {
    if (isSick) return 'bg-red-500/20';
    if (isCatLoitering) return 'bg-amber-500/20';
    return 'bg-emerald-500/20';
  };

  const getStatusText = () => {
    if (isCatLoitering) {
      const min = loiteringDurationSec ? Math.floor(loiteringDurationSec / 60) : '?';
      return `🟡 赖着不走 ${min}min`;
    }
    if (isSick) return '⚠️ 需关注';
    return '✓ 健康';
  };

  const getStatusColorClass = () => {
    if (isCatLoitering) return 'text-amber-400';
    if (isSick) return 'text-red-400';
    return 'text-emerald-400';
  };

  return (
    <div
      onClick={() => onClick(cat)}
      className={`
        relative p-4 rounded-xl cursor-pointer transition-all duration-300
        ${getBorderClass()}
        ${isSelected ? 'ring-2 ring-emerald-500 scale-105' : ''}
        bg-dark-card hover:bg-slate-700/50
      `}
    >
      {(isSick || isCatLoitering) && (
        <div className={`absolute top-2 right-2 w-3 h-3 rounded-full animate-pulse-fast ${
          isSick ? 'bg-red-500' : 'bg-amber-400'
        }`} />
      )}

      <div className="flex items-center gap-3">
        <div className={`
          w-12 h-12 rounded-full flex items-center justify-center text-2xl
          ${getIconBgClass()}
          ${isCatLoitering ? 'animate-bounce' : ''}
        `}>
          {isCatLoitering ? '😼' : '🐱'}
        </div>
        <div className="flex-1">
          <h3 className="font-semibold text-white">{cat.name}</h3>
          <p className="text-sm text-slate-400">{cat.chipId}</p>
        </div>
      </div>

      <div className="mt-3 grid grid-cols-2 gap-2 text-sm">
        <div className="text-slate-400">
          体重
          <span className="block text-white font-medium">{cat.weight?.toFixed(1)} kg</span>
        </div>
        <div className="text-slate-400">
          状态
          <span className={`block font-medium ${getStatusColorClass()}`}>
            {getStatusText()}
          </span>
        </div>
      </div>

      {isCatLoitering && (
        <div className="mt-2 px-2 py-1 bg-amber-500/10 rounded text-xs text-amber-400 flex items-center gap-1">
          <span className="animate-pulse">📳</span> 已发送震动提醒
        </div>
      )}

      {cat.breed && (
        <div className="mt-2 text-xs text-slate-500">
          {cat.breed} · {cat.estimatedAgeMonths ? `${Math.floor(cat.estimatedAgeMonths / 12)}岁${cat.estimatedAgeMonths % 12}个月` : '年龄未知'}
        </div>
      )}
    </div>
  );
};
