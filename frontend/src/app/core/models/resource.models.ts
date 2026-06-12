export interface ResourceResponse {
  id: string;
  name: string;
  description: string;
  type: string;
  pricePerSlot: number;
  currency: string;
  isActive: boolean;
  config: ResourceConfigResponse | null;
  createdAt: string;
}

export interface ResourceConfigResponse {
  id: string;
  minTime: string;
  maxTime: string;
  slotDurationMinutes: number;
  autoGenerateSlots: boolean;
  generateDaysAhead: number;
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
  config?: {
    minTime: string;
    maxTime: string;
    slotDurationMinutes?: number;
    autoGenerateSlots?: boolean;
    generateDaysAhead?: number;
  };
}
