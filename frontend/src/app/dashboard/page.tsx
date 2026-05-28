'use client';

import { Table, Tag, Button, Space, Empty } from 'antd';
import { EyeOutlined, PlusOutlined } from '@ant-design/icons';
import { useQuery } from '@tanstack/react-query';
import { getMyItineraries } from '@/lib/api';
import Link from 'next/link';
import type { ColumnsType } from 'antd/es/table';
import type { ItineraryEntity } from '@/lib/types';

const statusColor: Record<string, string> = {
  DRAFT: 'default', GENERATING: 'processing', COMPLETED: 'success', FAILED: 'error',
};
const statusLabel: Record<string, string> = {
  DRAFT: '草稿', GENERATING: '生成中', COMPLETED: '已完成', FAILED: '失败',
};

export default function DashboardPage() {
  const { data, isLoading } = useQuery({
    queryKey: ['myItineraries'],
    queryFn: () => getMyItineraries(1, 20),
  });

  const itineraries = data?.data?.records ?? [];

  const columns: ColumnsType<ItineraryEntity> = [
    {
      title: '行程标题', dataIndex: 'title', key: 'title',
      render: (text: string, r: any) => (
        <Link href={`/itinerary/${r.id}`} className="text-[#2d3436] font-medium hover:text-[#6c5ce7]">
          {text || `${r.destination} ${r.startDate?.split('T')[0]}`}
        </Link>
      ),
    },
    { title: '目的地', dataIndex: 'destination', key: 'destination' },
    {
      title: '日期', key: 'dates',
      render: (_: any, r: any) => (
        <span className="text-sm text-gray-500">{r.startDate?.split('T')[0]} ~ {r.endDate?.split('T')[0]}</span>
      ),
    },
    {
      title: '状态', dataIndex: 'status', key: 'status', width: 100,
      render: (s: string) => <Tag color={statusColor[s] || 'default'}>{statusLabel[s] || s}</Tag>,
    },
    {
      title: '操作', key: 'actions', width: 100,
      render: (_: any, r: any) => (
        <Link href={`/itinerary/${r.id}`}>
          <Button type="link" size="small" icon={<EyeOutlined />}>查看</Button>
        </Link>
      ),
    },
  ];

  return (
    <div className="max-w-6xl mx-auto px-6 py-12">
      <div className="flex items-center justify-between mb-8">
        <div>
          <h1 className="text-2xl font-bold text-[#2d3436]">我的行程</h1>
          <p className="text-gray-500 text-sm mt-1">管理你的所有定制行程</p>
        </div>
        <Link href="/create">
          <Button type="primary" size="large" icon={<PlusOutlined />} className="!rounded-xl">新建行程</Button>
        </Link>
      </div>
      {itineraries.length === 0 && !isLoading ? (
        <Empty description="还没有行程，快来定制你的第一次旅行吧！" className="py-20">
          <Link href="/create"><Button type="primary">开始定制</Button></Link>
        </Empty>
      ) : (
        <Table
          columns={columns}
          dataSource={itineraries}
          rowKey="id"
          loading={isLoading}
          pagination={{ pageSize: 10 }}
          className="!rounded-xl overflow-hidden"
        />
      )}
    </div>
  );
}
