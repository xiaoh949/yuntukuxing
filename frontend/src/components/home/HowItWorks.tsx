'use client';

import { FormOutlined, RobotOutlined, EyeOutlined } from '@ant-design/icons';

const steps = [
  {
    icon: <FormOutlined style={{ fontSize: 32, color: '#6c5ce7' }} />,
    title: '勾选偏好',
    desc: '选目的地、日期、旅行风格，像选电影座位一样简单',
  },
  {
    icon: <RobotOutlined style={{ fontSize: 32, color: '#6c5ce7' }} />,
    title: 'AI 智能生成',
    desc: '结合天气、地理、门票数据，AI 编排最优行程路线',
  },
  {
    icon: <EyeOutlined style={{ fontSize: 32, color: '#6c5ce7' }} />,
    title: '精美行程呈现',
    desc: '图文并茂、带购票导航链接，一键下载或分享',
  },
];

export default function HowItWorks() {
  return (
    <section className="max-w-5xl mx-auto px-6 py-20">
      <div className="text-center mb-14">
        <h2 className="text-3xl font-bold text-[#2d3436] mb-3">三步搞定自由行</h2>
        <p className="text-gray-500 text-lg">不用再翻几十篇攻略，AI 帮你一站式搞定</p>
      </div>
      <div className="grid grid-cols-1 md:grid-cols-3 gap-8">
        {steps.map((step, i) => (
          <div
            key={step.title}
            className="text-center p-8 rounded-2xl bg-white border border-gray-100 hover:shadow-lg transition-shadow"
          >
            <div className="w-16 h-16 mx-auto mb-5 rounded-xl bg-[#f0edff] flex items-center justify-center">
              {step.icon}
            </div>
            <div className="inline-block bg-[#f0edff] text-[#6c5ce7] text-xs font-semibold px-3 py-1 rounded-full mb-3">
              Step {i + 1}
            </div>
            <h3 className="text-lg font-semibold text-[#2d3436] mb-2">{step.title}</h3>
            <p className="text-gray-500 text-sm leading-relaxed">{step.desc}</p>
          </div>
        ))}
      </div>
    </section>
  );
}
