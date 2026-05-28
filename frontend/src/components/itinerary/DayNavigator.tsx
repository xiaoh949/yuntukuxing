'use client';

import { useState } from 'react';
import type { ItineraryDay } from '@/lib/types';

interface Props {
  days: ItineraryDay[];
  onDayChange?: (dayIndex: number) => void;
}

export default function DayNavigator({ days, onDayChange }: Props) {
  const [active, setActive] = useState(0);

  const handleChange = (index: number) => {
    setActive(index);
    onDayChange?.(index);
  };

  return (
    <div className="flex gap-2 overflow-x-auto py-4 -mx-2 px-2">
      {days.map((day, i) => (
        <button
          key={day.dayNumber}
          onClick={() => handleChange(i)}
          className={`flex-shrink-0 px-5 py-3 rounded-xl text-sm font-medium transition-all ${
            i === active
              ? 'bg-gradient-to-br from-[#6c5ce7] to-[#a29bfe] text-white shadow-md'
              : 'bg-white text-gray-600 hover:bg-gray-50 border border-gray-100'
          }`}
        >
          <div className="text-xs opacity-70">Day {day.dayNumber}</div>
          <div className="text-sm mt-0.5">{day.theme || `第${day.dayNumber}天`}</div>
        </button>
      ))}
    </div>
  );
}
