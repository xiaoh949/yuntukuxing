'use client';

import { Button, Tag } from 'antd';
import { AimOutlined, ShoppingOutlined } from '@ant-design/icons';
import type { Stop } from '@/lib/types';

interface Props {
  stop: Stop;
  index: number;
}

export default function StopCard({ stop, index }: Props) {
  const durationHours = stop.suggestedDuration
    ? `${Math.round(stop.suggestedDuration / 6) / 10}h`
    : null;

  return (
    <div className="relative bg-white rounded-xl p-5 mb-5 shadow-sm border border-gray-100 hover:shadow-md transition-shadow">
      {/* Timeline dot */}
      <div className="absolute -left-[34px] top-6 w-3 h-3 rounded-full bg-[#6c5ce7] border-[3px] border-white shadow-[0_0_0_2px_#6c5ce7]" />

      {/* Time badge */}
      <div className="inline-block bg-[#f0edff] text-[#6c5ce7] px-3 py-1 rounded-lg text-xs font-semibold mb-3">
        {stop.startTime || '09:00'}
      </div>

      {/* Name & meta */}
      <h4 className="text-lg font-semibold text-[#2d3436] mb-1">{stop.name}</h4>
      <div className="flex gap-3 text-xs text-gray-500 mb-3">
        {durationHours && <span>建议游览 {durationHours}</span>}
        {stop.transportFromPrevious && (
          <Tag color="green" className="!text-xs">
            {stop.transportFromPrevious}
          </Tag>
        )}
      </div>

      {/* Description */}
      {stop.description && (
        <p className="text-sm text-gray-600 leading-relaxed mb-3">{stop.description}</p>
      )}

      {/* Image gallery */}
      {stop.imageUrls && stop.imageUrls.length > 0 && (
        <div className="flex gap-2 overflow-x-auto mb-3 -mx-1 px-1 pb-1">
          {stop.imageUrls.map((url, i) => (
            <img
              key={i}
              src={url}
              alt={`${stop.name} ${i + 1}`}
              className="h-24 w-36 object-cover rounded-lg flex-shrink-0"
              loading="lazy"
            />
          ))}
        </div>
      )}

      {/* Transport info */}
      {stop.routeDistanceKm > 0 && (
        <div className="flex items-center gap-2 text-xs text-gray-500 bg-gray-50 px-3 py-2 rounded-lg mb-3">
          <AimOutlined />
          {stop.transportFromPrevious || '上一站'} 出发 · {stop.routeDistanceKm.toFixed(1)}km · 约 {stop.routeDurationMin} 分钟
        </div>
      )}

      {/* Actions */}
      <div className="flex gap-2 flex-wrap">
        {stop.ticketUrl && (
          <a href={stop.ticketUrl} target="_blank" rel="noreferrer">
            <Button
              type="primary"
              size="small"
              icon={<ShoppingOutlined />}
              className="!rounded-lg !text-xs"
            >
              购票入口
            </Button>
          </a>
        )}
        <a
          href={`https://uri.amap.com/navigation?to=${stop.amapPoiId}`}
          target="_blank"
          rel="noreferrer"
        >
          <Button size="small" icon={<AimOutlined />} className="!rounded-lg !text-xs">
            导航前往
          </Button>
        </a>
      </div>
    </div>
  );
}
