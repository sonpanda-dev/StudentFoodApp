import { apiClient } from './client';
import { ApiResponse } from '../types/api';

export interface AiHistoryItem {
  role: 'user' | 'assistant';
  content: string;
}

export interface AiPlaceRecommendation {
  placeId: string;
  placeName: string;
  shortDescription?: string;
  imageUrl?: string;
  rating?: number;
  totalReviews?: number;
  priceRange?: string;
  cuisine?: string;
  address?: string;
  reason?: string;
  latitude?: number;
  longitude?: number;
}

export interface AiChatResponse {
  sessionId?: string;
  message: string;
  recommendations?: AiPlaceRecommendation[];
}

export interface AiChatHistoryRecord {
  id?: string;
  messageType?: string;
  role?: string;
  content?: string;
  message?: string;
  createdAt?: string;
  sessionId?: string;
}

export const aiApi = {
  chat: async (payload: {
    message: string;
    sessionId?: string;
    history?: AiHistoryItem[];
  }): Promise<AiChatResponse> => {
    const res = await apiClient.post<ApiResponse<AiChatResponse>>('/api/v1/ai/chat', payload);
    return res.data.data;
  },

  getPrompts: async (): Promise<string[]> => {
    const res = await apiClient.get<ApiResponse<string[]>>('/api/v1/ai/prompts');
    return res.data.data || [];
  },

  getHistory: async (sessionId?: string): Promise<AiChatHistoryRecord[]> => {
    const res = await apiClient.get<ApiResponse<AiChatHistoryRecord[]>>('/api/v1/ai/chat/history', {
      params: sessionId ? { sessionId } : undefined,
    });
    return res.data.data || [];
  },

  clearHistory: async (): Promise<void> => {
    await apiClient.delete('/api/v1/ai/chat/history');
  },
};
