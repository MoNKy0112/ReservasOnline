export interface ResourceResponse {
  id: string;
  name: string;
  description: string;
  type: string;
  priceAmount: number;
  priceCurrency: string;
  isActive: boolean;
  config: ResourceConfigResponse | null;
  schedule: ScheduleResponse[] | null;
  createdAt: string;
  createdBy: string;
}

export interface ResourceConfigResponse {
  id: string;
  slotDurationMinutes: number;
  remainderPolicy: 'AVAILABLE' | 'BLOCKED';
}

export interface ScheduleResponse {
  dayOfWeek: string;
  openTime: string | null;
  closeTime: string | null;
  closed: boolean;
}

export interface SlotInfo {
  startTime: string;
  endTime: string;
  status: 'AVAILABLE' | 'OCCUPIED' | 'BLOCKED';
  reason: string | null;
}

export interface AvailabilityResponse {
  resourceId: string;
  date: string;
  slots: SlotInfo[];
}

export interface CreateResourceRequest {
  name: string;
  description?: string;
  type: 'COURT' | 'ROOM' | 'SERVICE';
  pricePerSlot: { amount: number; currency?: string };
  scheduleConfig?: {
    slotDurationMinutes: number;
    remainderPolicy: 'AVAILABLE' | 'BLOCKED';
    weeklySchedule: {
      dayOfWeek: string;
      openTime: string | null;
      closeTime: string | null;
      closed: boolean;
    }[];
  };
}
