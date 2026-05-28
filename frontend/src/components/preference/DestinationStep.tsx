'use client';

import { Input, AutoComplete } from 'antd';
import { EnvironmentOutlined } from '@ant-design/icons';
import { useState, useCallback } from 'react';
import { searchPoi } from '@/lib/api';

interface Props {
  destination: string;
  cityCode: string;
  onDestinationChange: (val: string) => void;
  onCityCodeChange: (val: string) => void;
}

export default function DestinationStep({
  destination,
  onDestinationChange,
}: Props) {
  const [suggestions, setSuggestions] = useState<{ value: string; label: string }[]>([]);
  const [searching, setSearching] = useState(false);

  const handleSearch = useCallback(async (keyword: string) => {
    if (keyword.length < 2) {
      setSuggestions([]);
      return;
    }
    setSearching(true);
    try {
      const res = await searchPoi(keyword, '全国', 5);
      if (res.code === 200 && Array.isArray(res.data)) {
        const list = res.data.map((item: any) => ({
          value: item.name || '',
          label: `${item.name || ''} - ${item.address || item.cityname || ''}`,
        }));
        setSuggestions(list);
      }
    } catch {
      // Silently fail autocomplete
    } finally {
      setSearching(false);
    }
  }, []);

  return (
    <div>
      <h2 className="text-xl font-bold text-[#2d3436] mb-2">你想去哪里？</h2>
      <p className="text-gray-500 text-sm mb-8">输入城市或景点名称，AI 会帮你探索周边</p>

      <AutoComplete
        options={suggestions}
        onSearch={handleSearch}
        onSelect={(val) => onDestinationChange(val)}
        value={destination}
        onChange={onDestinationChange}
        className="w-full"
        notFoundContent={searching ? '搜索中...' : '输入城市或景点名称搜索'}
      >
        <Input
          size="large"
          placeholder="如「云南大理」「四川成都」「日本东京」"
          prefix={<EnvironmentOutlined className="text-gray-400" />}
          className="!rounded-xl !h-14 !text-lg"
        />
      </AutoComplete>

      {destination && (
        <div className="mt-8 p-5 bg-[#f0edff] rounded-xl">
          <div className="text-sm text-[#6c5ce7] font-semibold mb-1">已选目的地</div>
          <div className="text-lg font-bold text-[#2d3436]">{destination}</div>
          <div className="text-xs text-gray-500 mt-2">
            我们将根据这个目的地搜索周边景点、美食和天气信息
          </div>
        </div>
      )}

      {/* Popular destinations */}
      <div className="mt-8">
        <div className="text-sm text-gray-400 mb-3">热门目的地</div>
        <div className="flex flex-wrap gap-2">
          {['云南大理', '四川成都', '北京', '浙江杭州', '福建厦门', '陕西西安', '广西桂林'].map(
            (city) => (
              <button
                key={city}
                onClick={() => onDestinationChange(city)}
                className={`px-4 py-2 rounded-full text-sm transition-all ${
                  destination === city
                    ? 'bg-[#6c5ce7] text-white'
                    : 'bg-white border border-gray-200 text-gray-600 hover:border-[#6c5ce7] hover:text-[#6c5ce7]'
                }`}
              >
                {city}
              </button>
            )
          )}
        </div>
      </div>
    </div>
  );
}
