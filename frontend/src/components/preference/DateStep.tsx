'use client';

import { DatePicker } from 'antd';
import dayjs from 'dayjs';

const { RangePicker } = DatePicker;

interface Props {
  dates: [string, string] | null;
  onDatesChange: (dates: [string, string] | null) => void;
}

export default function DateStep({ dates, onDatesChange }: Props) {
  const dayCount = dates
    ? dayjs(dates[1]).diff(dayjs(dates[0]), 'day')
    : 0;

  return (
    <div>
      <h2 className="text-xl font-bold text-[#2d3436] mb-2">选择出行日期</h2>
      <p className="text-gray-500 text-sm mb-8">AI 将根据你选择的日期查询天气预报</p>

      <RangePicker
        size="large"
        value={dates ? [dayjs(dates[0]), dayjs(dates[1])] : null}
        onChange={(_, dateStrings) => {
          if (dateStrings[0] && dateStrings[1]) {
            onDatesChange([dateStrings[0], dateStrings[1]]);
          } else {
            onDatesChange(null);
          }
        }}
        disabledDate={(current) => current && current.isBefore(dayjs().subtract(1, 'day'))}
        className="!rounded-xl !h-14 w-full"
        placeholder={['出发日期', '结束日期']}
      />

      {dates && dayCount > 0 && (
        <div className="mt-8 p-5 bg-[#f0edff] rounded-xl">
          <div className="text-sm text-[#6c5ce7] font-semibold mb-1">行程概览</div>
          <div className="text-lg font-bold text-[#2d3436]">
            {dates[0]} ~ {dates[1]} · 共 {dayCount} 天
          </div>
          <div className="text-xs text-gray-500 mt-2">
            {dayCount <= 3
              ? '短途旅行，AI 会聚焦精华景点'
              : dayCount <= 7
                ? '中等时长，AI 会合理安排节奏'
                : '长途旅行，AI 会规划深度体验路线'}
          </div>
        </div>
      )}
    </div>
  );
}
