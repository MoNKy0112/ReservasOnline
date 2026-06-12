export interface CreateReservationRequest {
  resourceId: string;
  date: string;
  startTime: string;
  endTime: string;
}

export interface ReservationResponse {
  id: string;
  resourceId: string;
  resourceName: string | null;
  userId: string;
  date: string;
  startTime: string;
  endTime: string;
  status: string;
  totalPrice: MoneyResponse;
  expiresAt: string;
  createdAt: string;
}

export interface MoneyResponse {
  amount: number;
  currency: string;
}
