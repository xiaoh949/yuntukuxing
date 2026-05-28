'use client';

import { useQuery } from '@tanstack/react-query';
import { getItinerary } from '@/lib/api';
import { useParams } from 'next/navigation';
import ItineraryHero from '@/components/itinerary/ItineraryHero';
import DayTimeline from '@/components/itinerary/DayTimeline';
import { Spin, Skeleton } from 'antd';
import type { TravelItinerary } from '@/lib/types';

export default function ExploreDetailPage() {
  const params = useParams();
  const id = Number(params.id);

  const { data, isLoading } = useQuery({
    queryKey: ['itinerary', id],
    queryFn: () => getItinerary(id),
    enabled: !!id,
  });

  if (isLoading) {
    return (
      <div className="max-w-4xl mx-auto px-6 py-12">
        <Skeleton active paragraph={{ rows: 10 }} />
      </div>
    );
  }

  const itinerary = data?.data;
  const rawPlan = itinerary?.planJson;
  const plan: TravelItinerary | null =
    typeof rawPlan === 'string' ? JSON.parse(rawPlan) : rawPlan || null;

  if (!plan || !plan.title) {
    return (
      <div className="text-center py-20 text-gray-500">
        <p className="text-4xl mb-4">🗺️</p>
        <p className="text-lg">行程不存在</p>
      </div>
    );
  }

  return (
    <div>
      <ItineraryHero
        title={plan.title}
        summary={plan.summary}
        destination={itinerary?.destination || ''}
        totalDays={plan.days?.length || 0}
        budgetEstimate={plan.budgetEstimate}
        coverImageUrl={itinerary?.coverImageUrl || null}
      />
      <div className="max-w-4xl mx-auto px-6 py-8">
        <DayTimeline days={plan.days || []} />
        {plan.travelTips?.length > 0 && (
          <section className="mt-12 bg-white rounded-2xl p-8 shadow-sm">
            <h3 className="text-xl font-bold mb-4">旅行贴士</h3>
            {plan.travelTips.map((tip, i) => (
              <div key={i} className="flex gap-3 py-2 text-gray-600">
                <span className="text-[#6c5ce7] font-bold">✦</span><span>{tip}</span>
              </div>
            ))}
          </section>
        )}
      </div>
    </div>
  );
}
