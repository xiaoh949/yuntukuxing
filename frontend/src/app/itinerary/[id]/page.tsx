'use client';

import { useState } from 'react';
import axios from 'axios';
import { useQuery, useQueryClient } from '@tanstack/react-query';
import { getItinerary, getGenerationStatus, retryItinerary, favoriteItinerary, unfavoriteItinerary, getFavoriteStatus, setPublic, deleteItinerary } from '@/lib/api';
import { useParams } from 'next/navigation';
import ItineraryHero from '@/components/itinerary/ItineraryHero';
import DayTimeline from '@/components/itinerary/DayTimeline';
import RouteMap from '@/components/itinerary/RouteMap';
import GenerationProgress from '@/components/itinerary/GenerationProgress';
import BudgetChart from '@/components/itinerary/BudgetChart';
import { Spin, Button, message, Skeleton, Switch, Modal } from 'antd';
import { DownloadOutlined, ShareAltOutlined, ReloadOutlined, HeartOutlined, HeartFilled, DeleteOutlined, ExclamationCircleOutlined } from '@ant-design/icons';
import type { TravelItinerary } from '@/lib/types';

const weatherEmoji: Record<string, string> = {
  '晴': '☀️', 'Sunny': '☀️',
  '多云': '⛅', 'Cloudy': '⛅',
  '阴': '☁️', 'Overcast': '☁️',
  '雨': '🌧️', 'Rain': '🌧️',
  '雪': '❄️', 'Snow': '❄️',
};

export default function ItineraryDetailPage() {
  const params = useParams();
  const id = Number(params.id);
  const queryClient = useQueryClient();
  const [retrying, setRetrying] = useState(false);
  const [publicChecked, setPublicChecked] = useState<boolean | null>(null);

  const { data: itineraryData, isLoading, error } = useQuery({
    queryKey: ['itinerary', id],
    queryFn: () => getItinerary(id),
    enabled: !!id,
  });

  const { data: statusData } = useQuery({
    queryKey: ['generationStatus', id],
    queryFn: () => getGenerationStatus(id),
    enabled: !!id && itineraryData?.data?.status === 'GENERATING',
    refetchInterval: 2000,
  });

  const { data: favData } = useQuery({
    queryKey: ['favoriteStatus', id],
    queryFn: () => getFavoriteStatus(id),
    enabled: !!id,
  });

  if (isLoading) {
    return (
      <div className="max-w-4xl mx-auto px-6 py-12">
        <Skeleton.Image active className="!w-full !h-64 !rounded-2xl" />
        <Skeleton active paragraph={{ rows: 6 }} className="mt-6" />
      </div>
    );
  }

  const itinerary = itineraryData?.data;
  // Sync initial public state
  if (publicChecked === null && itinerary) {
    setPublicChecked(itinerary.isPublic ?? false);
  }
  const rawPlan = itinerary?.planJson;
  const plan: TravelItinerary | null =
    typeof rawPlan === 'string' ? JSON.parse(rawPlan) : rawPlan || null;
  const isGenerating = itinerary?.status === 'GENERATING';
  const isFailed = itinerary?.status === 'FAILED';
  const isFav = favData?.data?.favorited ?? false;

  const handleRetry = async () => {
    setRetrying(true);
    try {
      const res = await retryItinerary(id);
      if (res.code === 200 && res.data) {
        message.success('已重新生成');
        queryClient.setQueryData(['itinerary', id], res);
      } else {
        message.error(res.message || '重试失败');
      }
    } catch {
      message.error('重试失败');
    } finally {
      setRetrying(false);
    }
  };

  const handleFavorite = async () => {
    try {
      if (isFav) {
        await unfavoriteItinerary(id);
        message.success('已取消收藏');
      } else {
        await favoriteItinerary(id);
        message.success('已收藏');
      }
      queryClient.invalidateQueries({ queryKey: ['favoriteStatus', id] });
    } catch {
      message.error('操作失败');
    }
  };

  const handleCopyLink = () => {
    navigator.clipboard.writeText(window.location.href);
    message.success('链接已复制');
  };

  const handleDelete = () => {
    Modal.confirm({
      title: '确认删除',
      icon: <ExclamationCircleOutlined />,
      content: '删除后无法恢复，确定要删除这个行程吗？',
      okText: '确认删除',
      okType: 'danger',
      cancelText: '取消',
      onOk: async () => {
        try {
          await deleteItinerary(id);
          message.success('已删除');
          window.location.href = '/dashboard';
        } catch {
          message.error('删除失败');
        }
      },
    });
  };

  const handleSetPublic = async (checked: boolean) => {
    setPublicChecked(checked);
    try {
      await setPublic(id, checked);
      message.success(checked ? '已设为公开' : '已设为私密');
    } catch {
      setPublicChecked(!checked); // revert on failure
      message.error('设置失败');
    }
  };

  const weather = itinerary?.weatherSummary;
  const weatherList = typeof weather === 'string' ? JSON.parse(weather || '[]') : (weather || []);

  return (
    <div>
      {isGenerating ? (
        <div className="max-w-2xl mx-auto px-6 py-20">
          <h1 className="text-2xl font-bold text-center text-[#2d3436] mb-2">正在为你定制专属行程</h1>
          <p className="text-center text-gray-500 mb-8">AI 正在分析目的地、天气和景点数据...</p>
          {statusData?.data ? <GenerationProgress status={statusData.data} /> : <div className="flex justify-center py-8"><Spin size="large" /></div>}
        </div>
      ) : isFailed ? (
        <div className="max-w-xl mx-auto px-6 py-20 text-center">
          <p className="text-5xl mb-6">⚠️</p>
          <h2 className="text-2xl font-bold text-[#2d3436] mb-3">行程生成失败</h2>
          <p className="text-gray-500 mb-2">{itinerary?.errorMessage || '未知错误'}</p>
          <p className="text-xs text-gray-400 mb-8">目的地: {itinerary?.destination} | {itinerary?.startDate?.split('T')[0]} ~ {itinerary?.endDate?.split('T')[0]}</p>
          <Button type="primary" size="large" icon={<ReloadOutlined />} loading={retrying} onClick={handleRetry} className="!rounded-xl !px-8">
            重新生成
          </Button>
        </div>
      ) : plan && plan.title ? (
        <>
          <ItineraryHero title={plan.title} summary={plan.summary} destination={itinerary?.destination || ''} totalDays={plan.days?.length || 0} budgetEstimate={plan.budgetEstimate} coverImageUrl={itinerary?.coverImageUrl || null} />

          {/* Weather strip */}
          {Array.isArray(weatherList) && weatherList.length > 0 && (
            <div className="max-w-4xl mx-auto px-6 -mt-4 relative z-10">
              <div className="flex gap-3 overflow-x-auto bg-white rounded-xl p-4 shadow-sm">
                {weatherList.map((w: any, i: number) => {
                  const cond = w.condition || '';
                  const emoji = weatherEmoji[cond] || '🌤️';
                  return (
                    <div key={i} className="flex-shrink-0 text-center min-w-[64px]">
                      <div className="text-xs text-gray-400">{w.date?.slice(5) || ''}</div>
                      <div className="text-xl my-1">{emoji}</div>
                      <div className="text-xs font-semibold">{w.tempHigh}°</div>
                      <div className="text-xs text-gray-400">{w.tempLow}°</div>
                    </div>
                  );
                })}
              </div>
            </div>
          )}

          <div className="max-w-4xl mx-auto px-6 py-8">
            {/* Action bar */}
            <div className="flex flex-wrap gap-3 mb-6 items-center">
              {itinerary?.pdfUrl && (
                <a href={`${process.env.NEXT_PUBLIC_API_URL || 'http://localhost:8080/v1'}/itineraries/${id}/pdf`} target="_blank" rel="noreferrer">
                  <Button icon={<DownloadOutlined />} className="!rounded-lg">下载 PDF</Button>
                </a>
              )}
              <Button icon={<ShareAltOutlined />} className="!rounded-lg" onClick={handleCopyLink}>分享行程</Button>
              <Button icon={isFav ? <HeartFilled style={{ color: '#e74c3c' }} /> : <HeartOutlined />} className="!rounded-lg" onClick={handleFavorite}>
                {isFav ? '已收藏' : '收藏'}
              </Button>
              <Button icon={<DeleteOutlined />} className="!rounded-lg !text-red-500" onClick={handleDelete}>
                删除
              </Button>
              <div className="flex items-center gap-2 ml-auto">
                <span className="text-xs text-gray-400">公开</span>
                <Switch size="small" checked={publicChecked ?? itinerary?.isPublic ?? false} onChange={handleSetPublic} />
              </div>
            </div>

            <DayTimeline days={plan.days || []} />

            {plan.budgetEstimate && <BudgetChart budget={plan.budgetEstimate} />}

            <RouteMap days={plan.days || []} />

            {plan.travelTips?.length > 0 && (
              <section className="mt-8 bg-white rounded-2xl p-8 shadow-sm">
                <h3 className="text-xl font-bold mb-4">旅行贴士</h3>
                {plan.travelTips.map((tip: string, i: number) => (
                  <div key={i} className="flex gap-3 py-2 text-gray-600"><span className="text-[#6c5ce7] font-bold">✦</span><span>{tip}</span></div>
                ))}
              </section>
            )}

            {plan.packingList?.length > 0 && (
              <section className="mt-6 bg-white rounded-2xl p-8 shadow-sm">
                <h3 className="text-xl font-bold mb-4">建议携带</h3>
                <div className="flex flex-wrap gap-2">
                  {plan.packingList.map((item: string, i: number) => (
                    <span key={i} className="bg-[#f0edff] text-[#6c5ce7] px-4 py-1 rounded-full text-sm">{item}</span>
                  ))}
                </div>
              </section>
            )}
          </div>
        </>
      ) : (
        <div className="text-center py-20 text-gray-500">
          <p className="text-4xl mb-4">🗺️</p>
          <p className="text-lg">{error ? (axios.isAxiosError(error) && error.response?.data?.message) || '加载失败' : '行程不存在或加载失败'}</p>
          {error && <p className="text-xs text-gray-400 mt-2">状态码: {(error as any)?.response?.status}</p>}
        </div>
      )}
    </div>
  );
}
