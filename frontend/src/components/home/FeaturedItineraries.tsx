'use client';

import { Card, Tag, Skeleton } from 'antd';
import { EnvironmentOutlined, CalendarOutlined, EyeOutlined } from '@ant-design/icons';
import { useQuery } from '@tanstack/react-query';
import { getPublicItineraries } from '@/lib/api';
import Link from 'next/link';

export default function FeaturedItineraries() {
  const { data, isLoading } = useQuery({
    queryKey: ['publicItineraries'],
    queryFn: () => getPublicItineraries(1, 6),
  });

  const itineraries = data?.data?.records ?? [];

  return (
    <section className="max-w-7xl mx-auto px-6 py-20">
      <div className="text-center mb-12">
        <h2 className="text-3xl font-bold text-[#2d3436] mb-3">精选行程</h2>
        <p className="text-gray-500">看看其他人的精彩旅程，获取灵感</p>
      </div>

      {isLoading ? (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
          {[1, 2, 3].map((i) => (
            <Card key={i} className="!rounded-xl">
              <Skeleton.Image active className="!w-full !h-48" />
              <Skeleton active paragraph={{ rows: 2 }} className="mt-3" />
            </Card>
          ))}
        </div>
      ) : itineraries.length > 0 ? (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
          {itineraries.map((item: any) => (
            <Link href={`/itinerary/${item.id}`} key={item.id} className="no-underline">
              <Card
                hoverable
                className="!rounded-xl overflow-hidden h-full"
                cover={
                  <div className="h-48 bg-gradient-to-br from-[#667eea] to-[#764ba2] flex items-center justify-center">
                    {item.coverImageUrl ? (
                      <img src={item.coverImageUrl} alt={item.title} className="w-full h-full object-cover" />
                    ) : (
                      <span className="text-6xl opacity-20">🏔️</span>
                    )}
                  </div>
                }
              >
                <Card.Meta
                  title={<span className="text-base font-semibold">{item.title || `${item.destination}之旅`}</span>}
                  description={
                    <div className="flex flex-col gap-2 mt-1">
                      <div className="flex items-center gap-3 text-xs text-gray-500">
                        <span className="flex items-center gap-1">
                          <EnvironmentOutlined /> {item.destination}
                        </span>
                        <span className="flex items-center gap-1">
                          <CalendarOutlined /> {item.startDate?.split('T')[0]}
                        </span>
                      </div>
                      <div className="flex items-center gap-2">
                        <Tag color="purple" className="!text-xs">自由行</Tag>
                        <span className="text-xs text-gray-400 flex items-center gap-1 ml-auto">
                          <EyeOutlined /> {item.viewCount ?? 0}
                        </span>
                      </div>
                    </div>
                  }
                />
              </Card>
            </Link>
          ))}
        </div>
      ) : (
        <div className="text-center py-12 text-gray-400">
          <p className="text-4xl mb-4">🏔️</p>
          <p>还没有公开行程，成为第一个分享者吧！</p>
          <Link href="/create" className="text-[#6c5ce7] font-semibold mt-2 inline-block hover:underline">
            开始定制 →
          </Link>
        </div>
      )}

      <div className="text-center mt-10">
        <Link href="/explore" className="text-[#6c5ce7] font-semibold hover:underline">
          浏览更多行程 →
        </Link>
      </div>
    </section>
  );
}
