'use client';

import ReactECharts from 'echarts-for-react';
import type { BudgetEstimate } from '@/lib/types';

interface Props {
  budget: BudgetEstimate;
}

export default function BudgetChart({ budget }: Props) {
  const breakdown = budget.breakdown;
  if (!breakdown) return null;

  const data = [
    { value: breakdown.transportation || 0, name: '交通' },
    { value: breakdown.accommodation || 0, name: '住宿' },
    { value: breakdown.tickets || 0, name: '门票' },
    { value: breakdown.food || 0, name: '餐饮' },
    { value: breakdown.other || 0, name: '其他' },
  ].filter(d => d.value > 0);

  const option = {
    tooltip: { trigger: 'item' as const, formatter: '{b}: ¥{c} ({d}%)' },
    legend: { bottom: 0, textStyle: { fontSize: 12 } },
    series: [{
      type: 'pie',
      radius: ['50%', '75%'],
      center: ['50%', '45%'],
      avoidLabelOverlap: false,
      itemStyle: { borderRadius: 6, borderColor: '#fff', borderWidth: 2 },
      label: { show: false },
      emphasis: { label: { show: true, fontSize: 16, fontWeight: 'bold' } },
      data,
      color: ['#6c5ce7', '#a29bfe', '#fd79a8', '#fdcb6e', '#00b894'],
    }],
  };

  return (
    <div className="bg-white rounded-2xl p-6 shadow-sm mt-6">
      <h3 className="text-lg font-bold mb-2">预算分布</h3>
      <p className="text-sm text-gray-500 mb-3">
        总计 ¥{budget.totalMin} - ¥{budget.totalMax}
      </p>
      <ReactECharts option={option} style={{ height: 280 }} />
    </div>
  );
}
