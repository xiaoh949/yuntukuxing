'use client';

import { Button, Input, AutoComplete } from 'antd';
import { SearchOutlined, ThunderboltOutlined } from '@ant-design/icons';
import { useRouter } from 'next/navigation';
import { useState } from 'react';

export default function HeroSection() {
  const router = useRouter();
  const [destination, setDestination] = useState('');

  const handleSearch = () => {
    if (destination.trim()) {
      router.push(`/create?dest=${encodeURIComponent(destination.trim())}`);
    } else {
      router.push('/create');
    }
  };

  return (
    <section className="relative overflow-hidden">
      {/* Background gradient */}
      <div className="absolute inset-0 bg-gradient-to-br from-[#667eea] via-[#764ba2] to-[#5b3cc4] z-0" />
      {/* Pattern overlay */}
      <div
        className="absolute inset-0 z-0 opacity-10"
        style={{
          backgroundImage: `url("data:image/svg+xml,%3Csvg width='60' height='60' viewBox='0 0 60 60' xmlns='http://www.w3.org/2000/svg'%3E%3Cg fill='none' fill-rule='evenodd'%3E%3Cg fill='%23ffffff'%3E%3Cpath d='M36 34v-4h-2v4h-4v2h4v4h2v-4h4v-2h-4zm0-30V0h-2v4h-4v2h4v4h2V6h4V4h-4zM6 34v-4H4v4H0v2h4v4h2v-4h4v-2H6zM6 4V0H4v4H0v2h4v4h2V6h4V4H6z'/%3E%3C/g%3E%3C/g%3E%3C/svg%3E")`,
        }}
      />

      <div className="relative z-10 max-w-4xl mx-auto px-6 py-32 text-center">
        {/* Badge */}
        <div className="inline-flex items-center gap-2 bg-white/20 backdrop-blur-sm px-5 py-2 rounded-full text-white/90 text-sm mb-6">
          <ThunderboltOutlined />
          AI 智能旅行规划
        </div>

        <h1 className="text-5xl md:text-6xl font-bold text-white mb-4 leading-tight">
          告别繁琐攻略
          <br />
          <span className="text-transparent bg-clip-text bg-gradient-to-r from-[#fdcb6e] to-[#fd79a8]">
            AI 为你定制专属旅程
          </span>
        </h1>
        <p className="text-lg text-white/70 mb-10 max-w-xl mx-auto leading-relaxed">
          勾选出行条件，3 分钟生成图文并茂、带购票导航的专属行程。
          自由行，从未如此简单优雅。
        </p>

        {/* Search bar */}
        <div className="max-w-lg mx-auto flex gap-3">
          <Input
            size="large"
            placeholder="输入目的地，如「云南大理」"
            prefix={<SearchOutlined className="text-gray-400" />}
            value={destination}
            onChange={(e) => setDestination(e.target.value)}
            onPressEnter={handleSearch}
            className="flex-1 !rounded-xl"
          />
          <Button
            type="primary"
            size="large"
            onClick={handleSearch}
            className="!rounded-xl !px-8 !text-base !font-semibold !h-12"
          >
            开始定制
          </Button>
        </div>

        {/* Stats */}
        <div className="flex justify-center gap-12 mt-12 text-white/80 text-sm">
          <div>
            <div className="text-2xl font-bold text-white">2,000+</div>
            <div>精选景点</div>
          </div>
          <div>
            <div className="text-2xl font-bold text-white">50+</div>
            <div>目的地覆盖</div>
          </div>
          <div>
            <div className="text-2xl font-bold text-white">3 分钟</div>
            <div>生成行程</div>
          </div>
        </div>
      </div>

      {/* Wave bottom */}
      <div className="relative z-10 h-16 bg-gradient-to-b from-transparent to-white/10" />
    </section>
  );
}
