export default function Footer() {
  return (
    <footer className="text-center py-8 text-sm text-gray-400 border-t border-gray-100 mt-16">
      <p>由 云图酷行 AI 生成 · 仅供参考，实际出行请以当天情况为准</p>
      <p className="mt-1">&copy; {new Date().getFullYear()} CloudTuku. All rights reserved.</p>
    </footer>
  );
}
