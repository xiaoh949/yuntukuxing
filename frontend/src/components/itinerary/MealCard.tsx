'use client';

import type { Meal } from '@/lib/types';

interface Props {
  meal: Meal;
}

const mealIcon: Record<string, string> = {
  breakfast: '🥐',
  lunch: '🍜',
  dinner: '🍽️',
};

const mealLabel: Record<string, string> = {
  breakfast: '早餐',
  lunch: '午餐',
  dinner: '晚餐',
};

export default function MealCard({ meal }: Props) {
  return (
    <div className="relative ml-0 mb-4 bg-[#fffbf2] rounded-xl p-4 flex items-center gap-4 border border-[#ffe0b2]">
      <div className="text-2xl flex-shrink-0">{mealIcon[meal.type] || '🍴'}</div>
      <div className="flex-1">
        <div className="text-xs text-orange-500 uppercase tracking-wide">{mealLabel[meal.type] || meal.type}</div>
        <div className="text-base font-semibold text-[#2d3436]">{meal.restaurantName}</div>
        {meal.suggestedDishes && meal.suggestedDishes.length > 0 && (
          <div className="text-xs text-gray-500 mt-1">
            推荐: {meal.suggestedDishes.join('、')}
          </div>
        )}
      </div>
      {meal.estimatedCostPerPerson != null && (
        <div className="text-sm text-[#e17055] font-semibold">
          ¥{meal.estimatedCostPerPerson}/人
        </div>
      )}
    </div>
  );
}
