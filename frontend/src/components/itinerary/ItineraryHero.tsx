'use client';

import type { BudgetEstimate } from '@/lib/types';

interface Props {
  title: string;
  summary: string;
  destination: string;
  totalDays: number;
  budgetEstimate: BudgetEstimate | null;
  coverImageUrl: string | null;
}

export default function ItineraryHero({
  title, summary, destination, totalDays, budgetEstimate, coverImageUrl,
}: Props) {
  return (
    <section className="relative overflow-hidden min-h-[320px]">
      {/* Cover image or gradient background */}
      {coverImageUrl ? (
        <>
          <div className="absolute inset-0 z-0">
            <img src={coverImageUrl} alt="" className="w-full h-full object-cover" />
          </div>
          <div className="absolute inset-0 bg-gradient-to-t from-black/70 via-black/40 to-black/30 z-[1]" />
        </>
      ) : (
        <>
          <div className="absolute inset-0 bg-gradient-to-br from-[#667eea] via-[#764ba2] to-[#5b3cc4] z-0" />
          <div className="absolute inset-0 bg-gradient-to-t from-black/60 to-transparent z-[1]" />
        </>
      )}

      <div className="relative z-10 max-w-4xl mx-auto px-6 pt-32 pb-16">
        <div className="inline-block bg-white/20 backdrop-blur-sm px-4 py-1.5 rounded-full text-white/90 text-xs mb-4">
          专属定制行程
        </div>
        <h1 className="text-4xl md:text-5xl font-bold text-white mb-3 leading-tight">{title}</h1>
        <p className="text-white/80 text-lg mb-6 max-w-2xl leading-relaxed">{summary}</p>
        <div className="flex flex-wrap gap-6 text-white/80 text-sm">
          <span>目的地: {destination}</span>
          <span>共 {totalDays} 天</span>
          {budgetEstimate && (
            <span>预算: ¥{budgetEstimate.totalMin} - ¥{budgetEstimate.totalMax}</span>
          )}
        </div>
      </div>
    </section>
  );
}
