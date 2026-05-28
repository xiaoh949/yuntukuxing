'use client';

import { Card, Input, Tag, Empty, Pagination } from 'antd';
import { SearchOutlined, EnvironmentOutlined, CalendarOutlined, EyeOutlined } from '@ant-design/icons';
import { useQuery } from '@tanstack/react-query';
import { getPublicItineraries } from '@/lib/api';
import Link from 'next/link';
import { useState } from 'react';

export default function ExplorePage() {
  const [page, setPage] = useState(1);
  const [search, setSearch] = useState('');

  const { data, isLoading } = useQuery({
    queryKey: ['publicItineraries', page],
    queryFn: () => getPublicItineraries(page, 12),
  });

  const itineraries = data?.data?.records ?? [];
  const total = data?.data?.total ?? 0;

  const filtered = search
    ? itineraries.filter((i: any) => i.title?.includes(search) || i.destination?.includes(search))
    : itineraries;

  return (
    <div className="max-w-7xl mx-auto px-6 py-12">
      <div className="text-center mb-10">
        <h1 className="text-3xl font-bold text-[#2d3436] mb-3">行程广场</h1>
        <p className="text-gray-500">发现精彩的旅行行程，寻找你的下一站灵感</p>
      </div>

      <div className="max-w-md mx-auto mb-10">
        <Input
          size="large"
          placeholder="搜索目的地或行程关键词..."
          prefix={<SearchOutlined className="text-gray-400" />}
          value={search}
          onChange={(e) => setSearch(e.target.value)}
          className="!rounded-xl"
          allowClear
        />
      </div>

      {isLoading ? (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
          {[1, 2, 3, 4, 5, 6].map((i) => (
            <Card key={i} loading className="!rounded-xl" />
          ))}
        </div>
      ) : filtered.length === 0 ? (
        <Empty description={search ? '没有匹配的行程' : '暂无公开行程'} className="py-20" />
      ) : (
        <>
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
            {filtered.map((item: any) => (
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
                          <span className="flex items-center gap-1"><EnvironmentOutlined /> {item.destination}</span>
                          <span className="flex items-center gap-1"><CalendarOutlined /> {item.startDate?.split('T')[0]}</span>
                        </div>
                        <div className="flex items-center gap-2">
                          <Tag color="purple" className="!text-xs">自由行</Tag>
                          <span className="text-xs text-gray-400 flex items-center gap-1 ml-auto"><EyeOutlined /> {item.viewCount ?? 0}</span>
                        </div>
                      </div>
                    }
                  />
                </Card>
              </Link>
            ))}
          </div>
          {total > 12 && (
            <div className="text-center mt-10">
              <Pagination current={page} total={total} pageSize={12} onChange={setPage} />
            </div>
          )}
        </>
      )}
    </div>
  );
}
