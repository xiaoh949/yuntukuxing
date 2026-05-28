// ============================================
// CloudTuku Frontend Type Definitions
// ============================================

export interface TravelItinerary {
  title: string;
  summary: string;
  budgetEstimate: BudgetEstimate | null;
  days: ItineraryDay[];
  travelTips: string[];
  packingList: string[];
}

export interface BudgetEstimate {
  totalMin: number;
  totalMax: number;
  breakdown: BudgetBreakdown | null;
}

export interface BudgetBreakdown {
  transportation: number;
  accommodation: number;
  tickets: number;
  food: number;
  other: number;
}

export interface ItineraryDay {
  dayNumber: number;
  theme: string | null;
  stops: Stop[];
  meals: Meal[];
}

export interface Stop {
  amapPoiId: string;
  name: string;
  description: string;
  suggestedDuration: number;
  startTime: string;
  transportFromPrevious: string | null;
  routeDistanceKm: number;
  routeDurationMin: number;
  ticketUrl: string | null;
  imageUrls?: string[] | null;
  latitude?: number | null;
  longitude?: number | null;
}

export interface Meal {
  type: 'breakfast' | 'lunch' | 'dinner';
  restaurantName: string;
  amapPoiId: string;
  suggestedDishes: string[] | null;
  estimatedCostPerPerson: number | null;
}

export interface GenerationRequest {
  destination: string;
  cityCode?: string;
  startDate: string;
  endDate: string;
  budgetLevel: 'ECONOMY' | 'STANDARD' | 'LUXURY';
  pace: 'RELAXED' | 'MODERATE' | 'INTENSIVE';
  interests: string[];
  avoid?: string[];
  mustSee?: string[];
  companions: 'SOLO' | 'COUPLE' | 'FAMILY_KIDS' | 'FAMILY_ELDERS';
  transport: 'CAR' | 'PUBLIC' | 'MIXED';
  specialReqs?: string;
}

export interface GenerationStatus {
  status: string;
  progressPercent: number;
  currentStep: string;
  message: string;
  errorMessage?: string;
}

export interface ItineraryEntity {
  id: number;
  title: string;
  destination: string;
  startDate: string;
  endDate: string;
  budgetEstimate: number;
  coverImageUrl: string | null;
  htmlUrl: string | null;
  pdfUrl: string | null;
  status: string;
  isPublic: boolean;
  viewCount: number;
  planJson: TravelItinerary | null;
  weatherSummary: any;
  errorMessage: string | null;
  createdAt: string;
}

export interface AttractionEntity {
  id: number;
  amapPoiId: string;
  name: string;
  category: string;
  level: string;
  province: string;
  city: string;
  district: string;
  latitude: number;
  longitude: number;
  address: string;
  imageUrls: string[];
  description: string;
  tags: string[];
}

// API Response wrapper
export interface ApiResponse<T> {
  code: number;
  message: string;
  data: T;
  timestamp: number;
}

// Page result
export interface PageResult<T> {
  records: T[];
  total: number;
  size: number;
  current: number;
  pages: number;
}

// Step labels for generation progress
export const STEP_LABELS: Record<string, string> = {
  queued: '排队中',
  searching_pois: '搜索景点',
  fetching_weather: '获取天气',
  searching_images: '搜索图片',
  ai_generating: 'AI 生成行程',
  rendering: '渲染页面',
  completed: '生成完成',
};

// Budget level labels
export const BUDGET_LABELS: Record<string, string> = {
  ECONOMY: '经济实惠',
  STANDARD: '标准舒适',
  LUXURY: '奢华享受',
};

// Pace labels
export const PACE_LABELS: Record<string, string> = {
  RELAXED: '轻松悠闲',
  MODERATE: '适中节奏',
  INTENSIVE: '紧凑充实',
};

// Companion labels
export const COMPANION_LABELS: Record<string, string> = {
  SOLO: '独自旅行',
  COUPLE: '情侣出游',
  FAMILY_KIDS: '亲子家庭',
  FAMILY_ELDERS: '带父母',
};

// Interest tags
export const INTEREST_TAGS = [
  '历史文化', '自然风光', '美食探索', '摄影打卡',
  '户外运动', '古镇民俗', '博物馆', '购物',
  '温泉养生', '演出赛事', '亲子乐园', '小众秘境',
];

// Transport labels
export const TRANSPORT_LABELS: Record<string, string> = {
  CAR: '自驾',
  PUBLIC: '公共交通',
  MIXED: '混合出行',
};
