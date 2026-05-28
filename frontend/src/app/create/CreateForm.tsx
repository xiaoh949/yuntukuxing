'use client';

import { useState } from 'react';
import { Steps, Button, message } from 'antd';
import { useRouter, useSearchParams } from 'next/navigation';
import DestinationStep from '@/components/preference/DestinationStep';
import DateStep from '@/components/preference/DateStep';
import StyleStep from '@/components/preference/StyleStep';
import ReviewStep from '@/components/preference/ReviewStep';
import { generateItinerary } from '@/lib/api';
import type { GenerationRequest } from '@/lib/types';

export default function CreateForm() {
  const router = useRouter();
  const searchParams = useSearchParams();
  const prefillDest = searchParams.get('dest') || '';

  const [current, setCurrent] = useState(0);
  const [loading, setLoading] = useState(false);

  // Form state
  const [destination, setDestination] = useState(prefillDest);
  const [cityCode, setCityCode] = useState('');
  const [dates, setDates] = useState<[string, string] | null>(null);
  const [budgetLevel, setBudgetLevel] = useState<'ECONOMY' | 'STANDARD' | 'LUXURY'>('STANDARD');
  const [pace, setPace] = useState<'RELAXED' | 'MODERATE' | 'INTENSIVE'>('MODERATE');
  const [interests, setInterests] = useState<string[]>([]);
  const [companions, setCompanions] = useState<'SOLO' | 'COUPLE' | 'FAMILY_KIDS' | 'FAMILY_ELDERS'>('SOLO');
  const [transport, setTransport] = useState<'CAR' | 'PUBLIC' | 'MIXED'>('MIXED');

  const steps = [
    { title: '目的地' },
    { title: '日期' },
    { title: '风格' },
    { title: '确认' },
  ];

  const next = () => setCurrent((c) => Math.min(c + 1, 3));
  const prev = () => setCurrent((c) => Math.max(c - 1, 0));

  const canNext = () => {
    if (current === 0) return !!destination.trim();
    if (current === 1) return !!dates;
    return true;
  };

  const handleSubmit = async () => {
    if (!destination || !dates) {
      message.error('请完善目的地和日期');
      return;
    }

    const request: GenerationRequest = {
      destination,
      cityCode: cityCode || undefined,
      startDate: dates[0],
      endDate: dates[1],
      budgetLevel,
      pace,
      interests,
      companions,
      transport,
    };

    setLoading(true);
    try {
      const res = await generateItinerary(request);
      if (res.code === 200 && res.data) {
        message.success('行程生成已启动！');
        router.push(`/itinerary/${res.data.id}`);
      } else {
        message.error(res.message || '提交失败');
      }
    } catch {
      message.error('网络错误，请稍后再试');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="max-w-2xl mx-auto px-6 py-12">
      <div className="text-center mb-10">
        <h1 className="text-2xl font-bold text-[#2d3436]">定制专属旅行</h1>
        <p className="text-gray-500 mt-2">勾选你的偏好，AI 为你生成完美行程</p>
      </div>

      <Steps current={current} items={steps} className="mb-10" />

      <div className="bg-white rounded-2xl p-8 shadow-sm border border-gray-100 min-h-[300px]">
        {current === 0 && (
          <DestinationStep
            destination={destination}
            cityCode={cityCode}
            onDestinationChange={setDestination}
            onCityCodeChange={setCityCode}
          />
        )}
        {current === 1 && (
          <DateStep dates={dates} onDatesChange={setDates} />
        )}
        {current === 2 && (
          <StyleStep
            budgetLevel={budgetLevel}
            pace={pace}
            interests={interests}
            companions={companions}
            transport={transport}
            onBudgetChange={setBudgetLevel}
            onPaceChange={setPace}
            onInterestsChange={setInterests}
            onCompanionsChange={setCompanions}
            onTransportChange={setTransport}
          />
        )}
        {current === 3 && (
          <ReviewStep
            destination={destination}
            dates={dates}
            budgetLevel={budgetLevel}
            pace={pace}
            interests={interests}
            companions={companions}
            transport={transport}
          />
        )}
      </div>

      <div className="flex justify-between mt-8">
        <Button size="large" disabled={current === 0} onClick={prev} className="!rounded-xl">
          上一步
        </Button>
        {current < 3 ? (
          <Button type="primary" size="large" disabled={!canNext()} onClick={next} className="!rounded-xl !px-8">
            下一步
          </Button>
        ) : (
          <Button type="primary" size="large" loading={loading} onClick={handleSubmit} className="!rounded-xl !px-8 !h-12">
            开始生成行程
          </Button>
        )}
      </div>
    </div>
  );
}
