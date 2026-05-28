'use client';

import { Progress, Steps } from 'antd';
import { LoadingOutlined, CheckCircleOutlined, CloseCircleOutlined } from '@ant-design/icons';
import { STEP_LABELS } from '@/lib/types';
import type { GenerationStatus } from '@/lib/types';

interface Props {
  status: GenerationStatus;
}

const STEP_ORDER = [
  'queued',
  'searching_pois',
  'fetching_weather',
  'searching_images',
  'ai_generating',
  'rendering',
  'completed',
];

export default function GenerationProgress({ status }: Props) {
  const currentIndex = STEP_ORDER.indexOf(status.currentStep);

  const items = STEP_ORDER.slice(1).map((step, i) => ({
    title: STEP_LABELS[step] || step,
    status:
      status.status === 'FAILED'
        ? 'error' as const
        : i < currentIndex
          ? 'finish' as const
          : i === currentIndex
            ? 'process' as const
            : 'wait' as const,
  }));

  const isComplete = status.status === 'COMPLETED';
  const isFailed = status.status === 'FAILED';

  return (
    <div className="bg-white rounded-2xl p-8 shadow-sm mb-8">
      <div className="flex items-center gap-3 mb-6">
        {isComplete ? (
          <CheckCircleOutlined className="text-green-500 text-2xl" />
        ) : isFailed ? (
          <CloseCircleOutlined className="text-red-500 text-2xl" />
        ) : (
          <LoadingOutlined className="text-[#6c5ce7] text-2xl animate-spin" />
        )}
        <span className="text-lg font-semibold">
          {isComplete ? '行程已生成' : isFailed ? '生成失败' : status.message || '正在生成行程...'}
        </span>
      </div>

      <Progress
        percent={status.progressPercent}
        status={isComplete ? 'success' : isFailed ? 'exception' : 'active'}
        strokeColor={{
          from: '#6c5ce7',
          to: '#a29bfe',
        }}
      />

      {!isComplete && !isFailed && (
        <div className="mt-6">
          <Steps
            current={Math.max(0, currentIndex)}
            items={items}
            orientation="vertical"
            size="small"
          />
        </div>
      )}

      {isFailed && status.errorMessage && (
        <p className="mt-4 text-red-500 text-sm">{status.errorMessage}</p>
      )}
    </div>
  );
}
