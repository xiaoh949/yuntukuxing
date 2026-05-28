'use client';

import { Radio, Slider, Tag } from 'antd';
import {
  WalletOutlined,
  RocketOutlined,
  TeamOutlined,
  CarOutlined,
} from '@ant-design/icons';
import {
  BUDGET_LABELS,
  PACE_LABELS,
  COMPANION_LABELS,
  INTEREST_TAGS,
  TRANSPORT_LABELS,
} from '@/lib/types';

interface Props {
  budgetLevel: string;
  pace: string;
  interests: string[];
  companions: string;
  transport: string;
  onBudgetChange: (v: any) => void;
  onPaceChange: (v: any) => void;
  onInterestsChange: (v: string[]) => void;
  onCompanionsChange: (v: any) => void;
  onTransportChange: (v: any) => void;
}

const paceMarks: Record<number, string> = {
  0: 'RELAXED',
  50: 'MODERATE',
  100: 'INTENSIVE',
};

export default function StyleStep({
  budgetLevel,
  pace,
  interests,
  companions,
  transport,
  onBudgetChange,
  onPaceChange,
  onInterestsChange,
  onCompanionsChange,
  onTransportChange,
}: Props) {
  const toggleInterest = (tag: string) => {
    if (interests.includes(tag)) {
      onInterestsChange(interests.filter((t) => t !== tag));
    } else {
      onInterestsChange([...interests, tag]);
    }
  };

  return (
    <div>
      <h2 className="text-xl font-bold text-[#2d3436] mb-2">你的旅行风格</h2>
      <p className="text-gray-500 text-sm mb-8">告诉 AI 你的偏好，生成更精准的行程</p>

      {/* Budget */}
      <div className="mb-8">
        <div className="flex items-center gap-2 mb-3">
          <WalletOutlined className="text-[#6c5ce7]" />
          <span className="font-semibold text-[#2d3436]">预算水平</span>
        </div>
        <Radio.Group
          value={budgetLevel}
          onChange={(e) => onBudgetChange(e.target.value)}
          buttonStyle="solid"
          size="large"
        >
          {Object.entries(BUDGET_LABELS).map(([key, label]) => (
            <Radio.Button key={key} value={key} className="!rounded-lg !mr-2">
              {label}
            </Radio.Button>
          ))}
        </Radio.Group>
      </div>

      {/* Pace */}
      <div className="mb-8">
        <div className="flex items-center gap-2 mb-3">
          <RocketOutlined className="text-[#6c5ce7]" />
          <span className="font-semibold text-[#2d3436]">旅行节奏</span>
        </div>
        <Slider
          value={pace === 'RELAXED' ? 0 : pace === 'MODERATE' ? 50 : 100}
          onChange={(v) => {
            const p = v === 0 ? 'RELAXED' : v === 50 ? 'MODERATE' : 'INTENSIVE';
            onPaceChange(p);
          }}
          marks={paceMarks}
          step={null}
          tooltip={{ formatter: (v) => PACE_LABELS[paceMarks[v || 50]] }}
        />
      </div>

      {/* Interests */}
      <div className="mb-8">
        <div className="flex items-center gap-2 mb-3">
          <span className="font-semibold text-[#2d3436]">兴趣标签</span>
          <span className="text-xs text-gray-400">（可多选）</span>
        </div>
        <div className="flex flex-wrap gap-2">
          {INTEREST_TAGS.map((tag) => (
            <Tag
              key={tag}
              className={`!px-4 !py-2 !rounded-full !text-sm cursor-pointer transition-all ${
                interests.includes(tag)
                  ? '!bg-[#6c5ce7] !text-white !border-[#6c5ce7]'
                  : '!bg-white !text-gray-600 !border-gray-200 hover:!border-[#6c5ce7]'
              }`}
              onClick={() => toggleInterest(tag)}
            >
              {tag}
            </Tag>
          ))}
        </div>
      </div>

      {/* Companions */}
      <div className="mb-8">
        <div className="flex items-center gap-2 mb-3">
          <TeamOutlined className="text-[#6c5ce7]" />
          <span className="font-semibold text-[#2d3436]">同行人</span>
        </div>
        <Radio.Group
          value={companions}
          onChange={(e) => onCompanionsChange(e.target.value)}
          buttonStyle="solid"
          size="large"
        >
          {Object.entries(COMPANION_LABELS).map(([key, label]) => (
            <Radio.Button key={key} value={key} className="!rounded-lg !mr-2">
              {label}
            </Radio.Button>
          ))}
        </Radio.Group>
      </div>

      {/* Transport */}
      <div>
        <div className="flex items-center gap-2 mb-3">
          <CarOutlined className="text-[#6c5ce7]" />
          <span className="font-semibold text-[#2d3436]">交通方式</span>
        </div>
        <Radio.Group
          value={transport}
          onChange={(e) => onTransportChange(e.target.value)}
          buttonStyle="solid"
          size="large"
        >
          {Object.entries(TRANSPORT_LABELS).map(([key, label]) => (
            <Radio.Button key={key} value={key} className="!rounded-lg !mr-2">
              {label}
            </Radio.Button>
          ))}
        </Radio.Group>
      </div>
    </div>
  );
}
