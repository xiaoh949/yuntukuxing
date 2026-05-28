'use client';

import Link from 'next/link';
import { Button, Dropdown } from 'antd';
import { UserOutlined, LogoutOutlined } from '@ant-design/icons';
import { usePathname, useRouter } from 'next/navigation';
import { useAuth } from '@/hooks/useAuth';
import { logout } from '@/lib/api';
import { message } from 'antd';

export default function Header() {
  const pathname = usePathname();
  const router = useRouter();
  const { isLogin, nickname, loading, refresh } = useAuth();

  const isActive = (path: string) => pathname === path;

  const handleLogout = async () => {
    await logout();
    message.success('已退出登录');
    refresh();
    router.push('/');
  };

  const userMenuItems = [
    {
      key: 'switch',
      icon: <UserOutlined />,
      label: '切换账号',
      onClick: () => router.push('/login'),
    },
    { type: 'divider' as const },
    {
      key: 'logout',
      icon: <LogoutOutlined />,
      label: '退出登录',
      onClick: handleLogout,
    },
  ];

  return (
    <header className="sticky top-0 z-50 bg-white/80 backdrop-blur-md border-b border-gray-100">
      <div className="max-w-7xl mx-auto px-6 h-16 flex items-center justify-between">
        <Link href="/" className="flex items-center gap-2 no-underline">
          <div className="w-8 h-8 rounded-lg bg-gradient-to-br from-[#667eea] to-[#764ba2] flex items-center justify-center text-white font-bold text-sm">
            T
          </div>
          <span className="text-lg font-bold text-[#2d3436]">云图酷行</span>
        </Link>

        <nav className="flex items-center gap-1">
          <Link href="/">
            <Button type={isActive('/') ? 'primary' : 'text'} size="middle">首页</Button>
          </Link>
          <Link href="/explore">
            <Button type={isActive('/explore') ? 'primary' : 'text'} size="middle">行程广场</Button>
          </Link>
          {isLogin && (
            <Link href="/dashboard">
              <Button type={isActive('/dashboard') ? 'primary' : 'text'} size="middle">我的行程</Button>
            </Link>
          )}
          <Link href="/create">
            <Button
              type={isActive('/create') ? 'primary' : 'default'}
              size="middle"
              style={isActive('/create') ? {} : {
                background: 'linear-gradient(135deg, #6c5ce7, #a29bfe)',
                color: '#fff',
                border: 'none',
              }}
            >
              定制行程
            </Button>
          </Link>
        </nav>

        <div className="flex items-center gap-2">
          {loading ? (
            <Button type="text" size="middle" disabled>...</Button>
          ) : isLogin ? (
            <Dropdown menu={{ items: userMenuItems }} placement="bottomRight">
              <Button type="text" icon={<UserOutlined />} className="flex items-center gap-1">
                {nickname || '用户'}
              </Button>
            </Dropdown>
          ) : (
            <Link href="/login">
              <Button type="primary" size="middle" ghost>登录</Button>
            </Link>
          )}
        </div>
      </div>
    </header>
  );
}
