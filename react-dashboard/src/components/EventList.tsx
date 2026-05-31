import React from 'react';
import { LitterBoxEvent } from '../types';

interface EventListProps {
  events: LitterBoxEvent[];
  maxItems?: number;
}

export const EventList: React.FC<EventListProps> = ({ events, maxItems = 20 }) => {
  const displayEvents = events.slice(0, maxItems);

  const formatTime = (timeStr: string) => {
    const date = new Date(timeStr);
    return date.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit', second: '2-digit' });
  };

  return (
    <div className="bg-dark-card rounded-xl border border-dark-border overflow-hidden">
      <div className="p-4 border-b border-dark-border">
        <h2 className="text-lg font-semibold text-white flex items-center gap-2">
          <span className="text-xl">📋</span>
          实时事件流
        </h2>
      </div>

      <div className="max-h-96 overflow-y-auto scrollbar-thin">
        {displayEvents.length === 0 ? (
          <div className="p-8 text-center text-slate-500">
            暂无事件记录
          </div>
        ) : (
          <div className="divide-y divide-dark-border">
            {displayEvents.map((event, index) => (
              <div
                key={event.id || index}
                className={`
                  p-4 hover:bg-slate-700/30 transition-colors
                  ${event.excretaWeightG === 0 ? 'bg-red-500/5' : ''}
                `}
              >
                <div className="flex items-start justify-between">
                  <div className="flex items-center gap-3">
                    <span className="text-2xl">🐾</span>
                    <div>
                      <p className="font-medium text-white">
                        {event.catName}
                        <span className="text-slate-400 font-normal ml-2">{event.deviceName}</span>
                      </p>
                      <p className="text-sm text-slate-500">
                        {formatTime(event.enterTime)} · 停留 {event.durationSec}秒
                      </p>
                    </div>
                  </div>
                  <div className="text-right">
                    <p className={`font-semibold ${event.excretaWeightG === 0 ? 'text-red-400' : 'text-emerald-400'}`}>
                      {event.excretaWeightG.toFixed(1)} g
                    </p>
                    <p className="text-xs text-slate-500">排泄量</p>
                  </div>
                </div>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
};
