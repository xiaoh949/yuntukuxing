'use client';

import { useState } from 'react';
import { Form, Input, Button, message, Tabs } from 'antd';
import { PhoneOutlined, LockOutlined } from '@ant-design/icons';
import { useRouter, useSearchParams } from 'next/navigation';
import { Suspense } from 'react';
import { Spin } from 'antd';
import { phoneLogin, register } from '@/lib/api';

function LoginForm() {
  const [loading, setLoading] = useState(false);
  const router = useRouter();
  const searchParams = useSearchParams();
  const returnUrl = searchParams.get('returnUrl') || '/dashboard';
  const [tab, setTab] = useState('login');

  const onFinish = async (values: { phone: string; smsCode: string }) => {
    setLoading(true);
    try {
      const fn = tab === 'register' ? register : phoneLogin;
      const res = await fn(values.phone, values.smsCode);
      if (res.code === 200) {
        message.success(tab === 'register' ? '注册成功' : '登录成功');
        window.location.href = returnUrl;
      } else {
        message.error(res.message || '操作失败');
        setLoading(false);
      }
    } catch {
      message.error('网络错误，请稍后再试');
      setLoading(false);
    }
  };

  return (
    <div className="min-h-[80vh] flex items-center justify-center">
      <div className="w-full max-w-sm">
        <div className="text-center mb-8">
          <div className="w-16 h-16 rounded-2xl bg-gradient-to-br from-[#667eea] to-[#764ba2] flex items-center justify-center text-white font-bold text-2xl mx-auto mb-4">T</div>
          <h1 className="text-2xl font-bold text-[#2d3436]">云图酷行</h1>
        </div>

        <Tabs activeKey={tab} onChange={setTab} centered items={[
          { key: 'login', label: '登录' },
          { key: 'register', label: '注册' },
        ]} />

        <Form onFinish={onFinish} layout="vertical" size="large">
          <Form.Item name="phone" rules={[
            { required: true, message: '请输入手机号' },
            { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号' },
          ]}>
            <Input prefix={<PhoneOutlined className="text-gray-400" />} placeholder="手机号" />
          </Form.Item>
          <Form.Item name="smsCode" rules={[{ required: true, message: '请输入验证码' }]}>
            <Input prefix={<LockOutlined className="text-gray-400" />} placeholder="验证码（任意值）" />
          </Form.Item>
          <Form.Item>
            <Button type="primary" htmlType="submit" loading={loading} block className="!h-12 !rounded-xl !text-base !font-semibold">
              {tab === 'register' ? '注册' : '登录'}
            </Button>
          </Form.Item>
        </Form>
      </div>
    </div>
  );
}

export default function LoginPage() {
  return (
    <Suspense fallback={<div className="flex justify-center py-20"><Spin size="large" /></div>}>
      <LoginForm />
    </Suspense>
  );
}
