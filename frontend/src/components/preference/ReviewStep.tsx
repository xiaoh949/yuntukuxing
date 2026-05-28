'use client';

import { Tag } from 'antd';
import { BUDGET_LABELS, PACE_LABELS, COMPANION_LABELS, TRANSPORT_LABELS } from '@/lib/types';

interface Props {
  destination: string;
  dates: [string, string] | null;
  budgetLevel: string;
  pace: string;
  interests: string[];
  companions: string;
  transport: string;
}

export default function ReviewStep({
  destination,
  dates,
  budgetLevel,
  pace,
  interests,
  companions,
  transport,
}: Props) {
  const dayCount = dates
    ? Math.ceil(
        (new Date(dates[1]).getTime() - new Date(dates[0]).getTime()) /
          (1000 * 60 * 60 * 24)
      )
    : 0;

  const rows = [
    { label: '目的地', value: destination },
    {
      label: '日期',
      value: dates
        ? `${dates[0]} ~ ${dates[1]} · 共 ${dayCount} 天`
        : '未选择',
    },
    { label: '预算', value: BUDGET_LABELS[budgetLevel] || budgetLevel },
    { label: '节奏', value: PACE_LABELS[pace] || pace },
    {
      label: '兴趣',
      value: interests.length > 0 ? interests.join('、') : '不限',
    },
    { label: '同行人', value: COMPANION_LABELS[companions] || companions },
    { label: '交通', value: TRANSPORT_LABELS[transport] || transport },
  ];

  return (
    <div>
      <h2 className="text-xl font-bold text-[#2d3436] mb-2">确认你的偏好</h2>
      <p className="text-gray-500 text-sm mb-8">确认无误后，AI 将开始为你生成专属行程</p>

      <div className="space-y-4">
        {rows.map((row) => (
          <div
            key={row.label}
            className="flex justify-between items-center py-3 border-b border-gray-100"
          >
            <span className="text-gray-500 text-sm">{row.label}</span>
            <span className="font-semibold text-[#2d3436] text-right max-w-[60%]">
              {row.value}
            </span>
          </div>
        ))}
      </div>

      <div className="mt-8 p-5 bg-gradient-to-r from-[#f0edff] to-[#e8e0ff] rounded-xl">
        <div className="flex items-center gap-2 mb-2">
          <span className="text-lg">✨</span>
          <span className="font-semibold text-[#2d3436]">AI 将会：</span>
        </div>
        <ul className="text-sm text-gray-600 space-y-1 pl-2">
          <li>· 搜索 {destination} 及周边的热门景点和美食</li>
          <li>· 查询行程期间的天气预报</li>
          <li>· 搜索景点高质量配图</li>
          <li>· 智能编排 {dayCount} 天最优路线</li>
          <li>· 生成图文并茂的精美行程页面</li>
        </ul>
      </div>
    </div>
  );
}
