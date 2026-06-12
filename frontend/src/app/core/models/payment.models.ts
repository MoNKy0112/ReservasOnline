export interface CreatePaymentRequest {
  reservationId: string;
  provider: 'EPAYCO' | 'PAYU';
  customerEmail: string;
}

export interface CreatePaymentResponse {
  sessionId: string;
  redirectUrl: string;
  test: boolean;
}

export interface PaymentResponse {
  id: string;
  reservationId: string;
  provider: string;
  providerReference: string;
  amount: MoneyResponse;
  status: string;
  paidAt: string | null;
  createdAt: string;
}

export interface MoneyResponse {
  amount: number;
  currency: string;
}
