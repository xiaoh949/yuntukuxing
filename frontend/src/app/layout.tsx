import type { Metadata } from "next";
import { AntdRegistry } from "@ant-design/nextjs-registry";
import ClientProviders from "@/components/common/ClientProviders";
import Header from "@/components/common/Header";
import Footer from "@/components/common/Footer";
import "./globals.css";

export const metadata: Metadata = {
  title: "云图酷行 - AI 智能旅行定制",
  description: "基于 AI 算法，为你生成高颜值、图文并茂的专属旅行行程。",
};

export default function RootLayout({
  children,
}: Readonly<{ children: React.ReactNode }>) {
  return (
    <html lang="zh-CN">
      <body className="min-h-screen flex flex-col bg-[#fafbfc]">
        <AntdRegistry>
          <ClientProviders>
            <Header />
            <main className="flex-1">{children}</main>
            <Footer />
          </ClientProviders>
        </AntdRegistry>
      </body>
    </html>
  );
}
