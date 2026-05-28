import { Suspense } from 'react';
import { Spin } from 'antd';
import CreateForm from './CreateForm';

export default function CreatePage() {
  return (
    <Suspense fallback={<div className="flex justify-center py-20"><Spin size="large" /></div>}>
      <CreateForm />
    </Suspense>
  );
}
