'use client';

import { useEffect, useRef } from 'react';
import type { ItineraryDay } from '@/lib/types';

interface Props {
  days: ItineraryDay[];
}

export default function RouteMap({ days }: Props) {
  const mapRef = useRef<HTMLDivElement>(null);
  const loadedRef = useRef(false);

  useEffect(() => {
    if (loadedRef.current || !mapRef.current || !days?.length) return;
    loadedRef.current = true;

    const loadAmap = async () => {
      const AMapLoader = (await import('@amap/amap-jsapi-loader')).default;
      const AMap = await AMapLoader.load({
        key: process.env.NEXT_PUBLIC_AMAP_JSAPI_KEY || '',
        version: '2.0',
      });

      if (!mapRef.current) return;

      // Collect real coordinates from stops
      const markers: any[] = [];
      let hasRealCoords = false;
      let defaultCenter: [number, number] = [116.397, 39.908];

      days.forEach((day, di) => {
        day.stops?.forEach((stop, si) => {
          let lng = stop.longitude;
          let lat = stop.latitude;

          if (lng != null && lat != null && !isNaN(lng) && !isNaN(lat)
              && Math.abs(lng) <= 180 && Math.abs(lat) <= 90) {
            if (di === 0 && si === 0) defaultCenter = [lng, lat];
            hasRealCoords = true;
          } else {
            // Fallback: approximate positions based on day/stop index
            lng = 104.0 + di * 0.03 + si * 0.01;
            lat = 30.5 + di * 0.02 + si * 0.005;
          }

          markers.push(new AMap.Marker({
            position: [lng, lat],
            title: stop.name,
            label: { content: String(si + 1), offset: { x: -8, y: -8 } },
          }));
        });
      });

      const map = new AMap.Map(mapRef.current, {
        zoom: hasRealCoords ? 12 : 5,
        center: defaultCenter,
      });
      if (markers.length > 0) {
        map.add(markers);
        if (hasRealCoords) map.setFitView(null, false, [60, 60, 60, 60]);
      }
    };

    loadAmap().catch(console.error);
  }, [days]);

  return (
    <div className="mt-8">
      <h3 className="text-xl font-bold mb-4">路线地图</h3>
      <div ref={mapRef} className="w-full h-96 rounded-xl border border-gray-200" />
      <p className="text-xs text-gray-400 mt-2">
        标记点对应每日行程停靠点。导航请使用各景点卡片中的「导航前往」按钮。
      </p>
    </div>
  );
}
