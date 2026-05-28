'use client';

import { useState } from 'react';
import type { ItineraryDay } from '@/lib/types';
import StopCard from './StopCard';
import MealCard from './MealCard';

interface Props {
  days: ItineraryDay[];
}

export default function DayTimeline({ days }: Props) {
  const [activeDay, setActiveDay] = useState(0);
  const day = days[activeDay];

  if (!day) return null;

  return (
    <div className="mt-4">
      {/* Day tabs */}
      <div className="flex gap-2 overflow-x-auto py-4">
        {days.map((d, i) => (
          <button
            key={d.dayNumber}
            onClick={() => setActiveDay(i)}
            className={`flex-shrink-0 px-5 py-3 rounded-xl text-sm font-medium transition-all ${
              i === activeDay
                ? 'bg-gradient-to-br from-[#6c5ce7] to-[#a29bfe] text-white shadow-md'
                : 'bg-white text-gray-600 hover:bg-gray-50 border border-gray-100'
            }`}
          >
            Day {d.dayNumber}
          </button>
        ))}
      </div>

      {/* Day header */}
      <div className="flex items-center gap-4 mb-6 mt-2">
        <div className="w-12 h-12 rounded-full bg-gradient-to-br from-[#6c5ce7] to-[#a29bfe] text-white flex items-center justify-center text-lg font-bold">
          D{day.dayNumber}
        </div>
        <div>
          <h3 className="text-xl font-bold text-[#2d3436]">
            {day.theme || `第 ${day.dayNumber} 天`}
          </h3>
        </div>
      </div>

      {/* Timeline */}
      <div className="relative pl-10">
        <div className="absolute left-[11px] top-0 bottom-0 w-0.5 bg-gradient-to-b from-[#dfe6e9] to-[#b2bec3] rounded" />

        {day.stops?.map((stop, i) => (
          <StopCard key={stop.amapPoiId || i} stop={stop} index={i} />
        ))}

        {day.meals?.map((meal, i) => (
          <MealCard key={`${meal.type}-${i}`} meal={meal} />
        ))}
      </div>
    </div>
  );
}
