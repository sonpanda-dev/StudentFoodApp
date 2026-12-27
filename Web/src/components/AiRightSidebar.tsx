import React, { useEffect, useRef, useState } from 'react';
import {
  AlertCircle,
  Loader2,
  MapPin,
  RotateCcw,
  Send,
  Sparkles,
  Star,
  Store,
  Trash2,
  X,
} from 'lucide-react';
import {
  aiApi,
  AiHistoryItem,
  AiPlaceRecommendation,
} from '../api/aiApi';

interface ChatItem {
  id: string;
  role: 'user' | 'assistant';
  content: string;
  recommendations?: AiPlaceRecommendation[];
  createdAt: string;
  isError?: boolean;
}

interface AiRightSidebarProps {
  open: boolean;
  onClose: () => void;
  portal: 'admin' | 'owner';
}

const DEFAULT_PROMPTS: Record<'admin' | 'owner', string[]> = {
  owner: [
    'Gợi ý cách viết mô tả quán thu hút sinh viên',
    'Cách đặt tên món và combo sinh viên bán chạy',
    'Gợi ý mẫu phản hồi lịch sự khi khách đánh giá 3 sao',
    'Món ăn nào sinh viên hay tìm vào buổi tối và trời mưa?',
  ],
  admin: [
    'Gợi ý quán ăn sinh viên ngon rẻ đang nổi bật',
    'Quán ăn nào mở khuya sau 22h phù hợp sinh viên?',
    'Xu hướng món ăn sinh viên hay tìm quanh khu đại học',
    'Tiêu chí kiểm duyệt quán ăn mới và đánh giá chất lượng',
  ],
};

function formatTime(date = new Date()): string {
  return date.toLocaleTimeString('vi-VN', { hour: '2-digit', minute: '2-digit' });
}

function renderFormattedText(text: string): React.ReactNode {
  const lines = text.split('\n');
  return lines.map((line, lineIdx) => {
    const parts = line.split(/(\*\*[^*]+\*\*)/g);
    return (
      <React.Fragment key={lineIdx}>
        {parts.map((part, idx) => {
          if (part.startsWith('**') && part.endsWith('**') && part.length > 4) {
            return (
              <strong key={idx} className="font-semibold text-sf-on-surface">
                {part.slice(2, -2)}
              </strong>
            );
          }
          return <React.Fragment key={idx}>{part}</React.Fragment>;
        })}
        {lineIdx < lines.length - 1 && <br />}
      </React.Fragment>
    );
  });
}

export const AiRightSidebar: React.FC<AiRightSidebarProps> = ({ open, onClose, portal }) => {
  const [messages, setMessages] = useState<ChatItem[]>([]);
  const [prompts, setPrompts] = useState<string[]>(DEFAULT_PROMPTS[portal]);
  const [input, setInput] = useState('');
  const [sessionId, setSessionId] = useState<string | undefined>(undefined);
  const [isLoading, setIsLoading] = useState(false);
  const [isLoadingHistory, setIsLoadingHistory] = useState(false);
  const [historyLoaded, setHistoryLoaded] = useState(false);
  const [lastFailedPrompt, setLastFailedPrompt] = useState<string | null>(null);

  const listEndRef = useRef<HTMLDivElement | null>(null);
  const inputRef = useRef<HTMLTextAreaElement | null>(null);

  // Load history & quick prompts once when sidebar opens
  useEffect(() => {
    if (!open || historyLoaded) return;
    let active = true;
    setIsLoadingHistory(true);

    Promise.allSettled([aiApi.getHistory(), aiApi.getPrompts()])
      .then(([histRes, promptsRes]) => {
        if (!active) return;

        if (histRes.status === 'fulfilled' && Array.isArray(histRes.value) && histRes.value.length > 0) {
          const mapped: ChatItem[] = histRes.value
            .map((rec, idx) => {
              const rawRole = (rec.role || rec.messageType || '').toUpperCase();
              const role: 'user' | 'assistant' =
                rawRole === 'USER' ? 'user' : 'assistant';
              const content = (rec.content || rec.message || '').trim();
              if (!content) return null;
              if (rec.sessionId) setSessionId(rec.sessionId);
              return {
                id: rec.id || `hist-${idx}`,
                role,
                content,
                createdAt: rec.createdAt
                  ? formatTime(new Date(rec.createdAt))
                  : '',
              };
            })
            .filter(Boolean) as ChatItem[];
          if (mapped.length > 0) setMessages(mapped);
        }

        if (promptsRes.status === 'fulfilled' && Array.isArray(promptsRes.value) && promptsRes.value.length > 0) {
          const merged = [...DEFAULT_PROMPTS[portal]];
          promptsRes.value.slice(0, 3).forEach((p) => {
            if (p && !merged.includes(p)) merged.push(p);
          });
          setPrompts(merged.slice(0, 5));
        }
      })
      .finally(() => {
        if (active) {
          setIsLoadingHistory(false);
          setHistoryLoaded(true);
        }
      });

    return () => {
      active = false;
    };
  }, [open, historyLoaded, portal]);

  // Auto-scroll to latest message
  useEffect(() => {
    if (open) {
      listEndRef.current?.scrollIntoView({ behavior: 'smooth' });
    }
  }, [messages, isLoading, open]);

  // Focus input when opened
  useEffect(() => {
    if (open) {
      const timer = setTimeout(() => inputRef.current?.focus(), 180);
      return () => clearTimeout(timer);
    }
  }, [open]);

  // Escape key closes sidebar
  useEffect(() => {
    if (!open) return;
    const onKeyDown = (e: KeyboardEvent) => {
      if (e.key === 'Escape') onClose();
    };
    window.addEventListener('keydown', onKeyDown);
    return () => window.removeEventListener('keydown', onKeyDown);
  }, [open, onClose]);

  const sendMessage = async (rawText?: string) => {
    const text = (rawText ?? input).trim();
    if (!text || isLoading) return;

    setInput('');
    setLastFailedPrompt(null);

    const userMsg: ChatItem = {
      id: `user-${Date.now()}`,
      role: 'user',
      content: text,
      createdAt: formatTime(),
    };

    const historyPayload: AiHistoryItem[] = messages
      .filter((m) => !m.isError)
      .slice(-10)
      .map((m) => ({ role: m.role, content: m.content }));

    setMessages((prev) => [...prev, userMsg]);
    setIsLoading(true);

    try {
      const res = await aiApi.chat({
        message: text,
        sessionId,
        history: historyPayload,
      });
      if (res?.sessionId) {
        setSessionId(res.sessionId);
      }
      const aiMsg: ChatItem = {
        id: `ai-${Date.now()}`,
        role: 'assistant',
        content: res?.message?.trim() || 'Mình đã nhận câu hỏi nhưng chưa có nội dung trả lời.',
        recommendations: res?.recommendations || [],
        createdAt: formatTime(),
      };
      setMessages((prev) => [...prev, aiMsg]);
    } catch (err: unknown) {
      const msg =
        (err as { response?: { data?: { message?: string } }; message?: string })?.response?.data
          ?.message ||
        (err as { message?: string })?.message ||
        'Không thể kết nối Panda AI lúc này. Vui lòng thử lại.';
      setLastFailedPrompt(text);
      setMessages((prev) => [
        ...prev,
        {
          id: `err-${Date.now()}`,
          role: 'assistant',
          content: msg,
          createdAt: formatTime(),
          isError: true,
        },
      ]);
    } finally {
      setIsLoading(false);
    }
  };

  const handleClearChat = async () => {
    if (isLoading) return;
    setMessages([]);
    setSessionId(undefined);
    setLastFailedPrompt(null);
    try {
      await aiApi.clearHistory();
    } catch {
      // Keep UI cleared even if server had no saved history
    }
  };

  if (!open) return null;

  const PanelContent = (
    <div className="flex flex-col h-full bg-sf-surface border-l border-sf-outline-variant/80 sf-theme-transition">
      {/* Header matching AdminLayout / OwnerLayout 64px topbar */}
      <div className="h-16 px-4 flex items-center justify-between gap-2 border-b border-sf-outline-variant/60 shrink-0">
        <div className="flex items-center gap-2.5 min-w-0">
          <div className="w-9 h-9 rounded-full bg-sf-primary text-sf-on-primary flex items-center justify-center shrink-0 shadow-sm">
            <Sparkles className="w-4 h-4" />
          </div>
          <div className="min-w-0">
            <div className="flex items-center gap-1.5">
              <h2 className="text-sm font-bold text-sf-on-surface truncate">Panda AI</h2>
              <span className="px-1.5 py-0.5 rounded-full bg-sf-primary-container text-sf-on-primary-container text-[10px] font-bold">
                Gemini
              </span>
            </div>
            <p className="text-[11px] text-sf-on-surface-variant truncate">
              {portal === 'owner' ? 'Trợ lý quản lý quán SFood' : 'Trợ lý thông minh SFood'}
            </p>
          </div>
        </div>

        <div className="flex items-center gap-1">
          {messages.length > 0 && (
            <button
              type="button"
              onClick={handleClearChat}
              disabled={isLoading}
              title="Làm mới hội thoại"
              className="p-2 rounded-full text-sf-on-surface-variant hover:text-rose-600 hover:bg-sf-surface-variant transition disabled:opacity-40"
            >
              <Trash2 className="w-4 h-4" />
            </button>
          )}
          <button
            type="button"
            onClick={onClose}
            title="Đóng trợ lý AI (Esc)"
            className="p-2 rounded-full text-sf-on-surface-variant hover:text-sf-on-surface hover:bg-sf-surface-variant transition"
          >
            <X className="w-4 h-4" />
          </button>
        </div>
      </div>

      {/* Chat message area */}
      <div className="flex-1 overflow-y-auto px-4 py-4 space-y-3.5 sf-ambient-bg">
        {isLoadingHistory ? (
          <div className="flex flex-col items-center justify-center h-40 text-sf-on-surface-variant gap-2">
            <Loader2 className="w-5 h-5 animate-spin text-sf-primary" />
            <span className="text-xs">Đang tải hội thoại...</span>
          </div>
        ) : messages.length === 0 ? (
          <div className="py-4 space-y-4">
            <div className="rounded-2xl bg-sf-soft/85 border border-sf-card-border p-4 space-y-2">
              <div className="inline-flex items-center gap-1.5 text-xs font-bold text-sf-primary">
                <Sparkles className="w-3.5 h-3.5" />
                <span>Xin chào! Mình là Panda AI</span>
              </div>
              <p className="text-xs leading-relaxed text-sf-on-surface-variant">
                {portal === 'owner'
                  ? 'Hỏi mình về cách tối ưu thực đơn, viết mô tả hấp dẫn, trả lời đánh giá khách hàng hoặc tìm hiểu xu hướng ăn uống của sinh viên quanh trường.'
                  : 'Hỏi mình về dữ liệu quán ăn sinh viên, gợi ý món ngon quanh trường, khung giờ ăn khuya hoặc hỗ trợ nhanh khi quản trị.'}
              </p>
            </div>

            <div className="space-y-2">
              <p className="text-[11px] font-bold uppercase tracking-wider text-sf-on-surface-variant px-1">
                Gợi ý nhanh
              </p>
              <div className="flex flex-col gap-1.5">
                {prompts.map((prompt) => (
                  <button
                    key={prompt}
                    type="button"
                    onClick={() => sendMessage(prompt)}
                    className="text-left px-3.5 py-2.5 rounded-xl bg-sf-surface border border-sf-outline-variant/80 hover:border-sf-primary/60 hover:bg-sf-soft/60 text-xs font-medium text-sf-on-surface transition"
                  >
                    {prompt}
                  </button>
                ))}
              </div>
            </div>
          </div>
        ) : (
          messages.map((msg) => {
            const isUser = msg.role === 'user';
            return (
              <div
                key={msg.id}
                className={`flex flex-col ${isUser ? 'items-end' : 'items-start'} gap-1.5`}
              >
                <div
                  className={`max-w-[88%] rounded-2xl px-3.5 py-2.5 text-[13px] leading-relaxed ${
                    isUser
                      ? 'bg-sf-primary text-sf-on-primary rounded-br-md shadow-sm'
                      : msg.isError
                      ? 'bg-rose-500/10 border border-rose-500/30 text-rose-700 dark:text-rose-300 rounded-bl-md'
                      : 'bg-sf-surface border border-sf-outline-variant/80 text-sf-on-surface rounded-bl-md shadow-xs'
                  }`}
                >
                  {msg.isError && (
                    <div className="flex items-center gap-1.5 font-semibold text-xs mb-1">
                      <AlertCircle className="w-3.5 h-3.5 shrink-0" />
                      <span>Lỗi phản hồi</span>
                    </div>
                  )}
                  <div className="break-words">{renderFormattedText(msg.content)}</div>
                  {msg.isError && lastFailedPrompt && (
                    <button
                      type="button"
                      onClick={() => sendMessage(lastFailedPrompt)}
                      className="mt-2 inline-flex items-center gap-1 text-xs font-semibold text-sf-primary hover:underline"
                    >
                      <RotateCcw className="w-3 h-3" />
                      Thử gửi lại
                    </button>
                  )}
                </div>

                {/* Inline AI Place Recommendation cards */}
                {!isUser && msg.recommendations && msg.recommendations.length > 0 && (
                  <div className="w-full space-y-2 pt-0.5">
                    {msg.recommendations.map((place, pIdx) => (
                      <div
                        key={place.placeId || `rec-${pIdx}`}
                        className="flex gap-2.5 p-2.5 rounded-xl bg-sf-surface border border-sf-outline-variant/80 hover:border-sf-primary/50 transition"
                      >
                        <div className="w-14 h-14 rounded-lg bg-sf-surface-variant overflow-hidden shrink-0 flex items-center justify-center">
                          {place.imageUrl ? (
                            <img
                              src={place.imageUrl}
                              alt={place.placeName}
                              className="w-full h-full object-cover"
                            />
                          ) : (
                            <Store className="w-5 h-5 text-sf-on-surface-variant" />
                          )}
                        </div>
                        <div className="min-w-0 flex-1 space-y-0.5">
                          <p className="text-xs font-bold text-sf-on-surface truncate">
                            {place.placeName}
                          </p>
                          <div className="flex items-center flex-wrap gap-x-2 gap-y-0.5 text-[11px] text-sf-on-surface-variant">
                            {typeof place.rating === 'number' && place.rating > 0 && (
                              <span className="inline-flex items-center gap-0.5 font-semibold text-sf-on-surface">
                                <Star className="w-3 h-3 fill-amber-400 text-amber-400" />
                                {place.rating.toFixed(1)}
                              </span>
                            )}
                            {place.priceRange && (
                              <span className="text-sf-primary font-semibold">
                                {place.priceRange}
                              </span>
                            )}
                          </div>
                          {place.address && (
                            <p className="text-[11px] text-sf-on-surface-variant flex items-center gap-1 truncate">
                              <MapPin className="w-3 h-3 shrink-0" />
                              <span className="truncate">{place.address}</span>
                            </p>
                          )}
                          {place.reason && (
                            <p className="text-[11px] text-sf-on-surface-variant line-clamp-2 pt-0.5">
                              {place.reason}
                            </p>
                          )}
                        </div>
                      </div>
                    ))}
                  </div>
                )}

                {msg.createdAt && (
                  <span className="text-[10px] text-sf-on-surface-variant px-1">
                    {msg.createdAt}
                  </span>
                )}
              </div>
            );
          })
        )}

        {isLoading && (
          <div className="flex items-start">
            <div className="inline-flex items-center gap-2 px-3.5 py-2.5 rounded-2xl rounded-bl-md bg-sf-surface border border-sf-outline-variant/80 text-xs text-sf-on-surface-variant">
              <Loader2 className="w-3.5 h-3.5 animate-spin text-sf-primary" />
              <span>Panda AI đang suy nghĩ...</span>
            </div>
          </div>
        )}
        <div ref={listEndRef} />
      </div>

      {/* Input composer */}
      <div className="p-3 border-t border-sf-outline-variant/60 bg-sf-surface shrink-0">
        <form
          onSubmit={(e) => {
            e.preventDefault();
            sendMessage();
          }}
          className="flex items-end gap-2 rounded-2xl bg-sf-surface-variant/70 border border-sf-outline-variant/80 focus-within:border-sf-primary px-3 py-2 transition"
        >
          <textarea
            ref={inputRef}
            rows={1}
            maxLength={1000}
            value={input}
            onChange={(e) => setInput(e.target.value)}
            onKeyDown={(e) => {
              if (e.key === 'Enter' && !e.shiftKey) {
                e.preventDefault();
                sendMessage();
              }
            }}
            placeholder="Hỏi Panda AI..."
            disabled={isLoading}
            className="flex-1 bg-transparent text-[13px] text-sf-on-surface placeholder:text-sf-on-surface-variant resize-none focus:outline-none max-h-28 py-0.5"
          />
          <button
            type="submit"
            disabled={!input.trim() || isLoading}
            title="Gửi câu hỏi"
            className="w-8 h-8 rounded-full bg-sf-primary text-sf-on-primary flex items-center justify-center shrink-0 hover:opacity-90 transition disabled:opacity-40"
          >
            <Send className="w-3.5 h-3.5" />
          </button>
        </form>
        <p className="text-[10px] text-sf-on-surface-variant text-center mt-1.5">
          Nhấn Enter để gửi • Shift + Enter xuống dòng
        </p>
      </div>
    </div>
  );

  return (
    <>
      {/* Desktop docked Right Sidebar (pushed side-by-side next to main content) */}
      <aside className="hidden lg:block w-[370px] xl:w-[400px] shrink-0 sticky top-0 h-screen z-30">
        {PanelContent}
      </aside>

      {/* Mobile / Tablet slide-over Right Drawer */}
      <div className="fixed inset-0 z-50 lg:hidden flex justify-end">
        <div
          className="fixed inset-0 bg-black/45 backdrop-blur-[2px]"
          onClick={onClose}
        />
        <aside className="relative w-[360px] max-w-[92vw] h-full z-10 shadow-2xl">
          {PanelContent}
        </aside>
      </div>
    </>
  );
};
