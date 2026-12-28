import React, { useEffect, useId, useRef, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import {
  ChevronRight,
  Loader2,
  MapPin,
  Send,
  Sparkles,
  Star,
  Trash2,
  X,
} from 'lucide-react';
import { studentApi } from '../../api/studentApi';
import { extractErrorMessage } from '../../api/client';
import { useStudent } from '../../context/StudentContext';
import { useAuth } from '../../context/AuthContext';
import type { AiPlaceRecommendation } from '../../types/student';
import { ConfirmDialog, useToast } from '../UiPrimitives';

interface ChatBubble {
  id: string;
  role: 'user' | 'assistant';
  content: string;
  time?: string;
  recommendations?: AiPlaceRecommendation[];
}

const DEFAULT_PROMPTS = [
  'Tôi có 30K, ăn gì no bụng gần trường?',
  'Trời mưa nên ăn gì?',
  'Tìm quán mở cửa sau 22h',
  'Quán ăn cho nhóm 4 người',
  'Gợi ý quán có ưu đãi SV',
];

function nowTimeStr() {
  const d = new Date();
  return `${String(d.getHours()).padStart(2, '0')}:${String(d.getMinutes()).padStart(2, '0')}`;
}

function useIsDesktopLg() {
  const [isDesktop, setIsDesktop] = useState(() =>
    typeof window !== 'undefined' ? window.matchMedia('(min-width: 1024px)').matches : true
  );

  useEffect(() => {
    const mq = window.matchMedia('(min-width: 1024px)');
    const handler = (e: MediaQueryListEvent) => setIsDesktop(e.matches);
    setIsDesktop(mq.matches);
    mq.addEventListener('change', handler);
    return () => mq.removeEventListener('change', handler);
  }, []);

  return isDesktop;
}

export const AiAssistantModal: React.FC = () => {
  const {
    aiOpen,
    closeAi,
    aiInitialPrompt,
    clearAiInitialPrompt,
    selectedUniversity,
  } = useStudent();
  const { isAuthenticated } = useAuth();
  const { showSuccess, showError } = useToast();
  const navigate = useNavigate();
  const isDesktop = useIsDesktopLg();

  const [messages, setMessages] = useState<ChatBubble[]>([]);
  const [prompts, setPrompts] = useState<string[]>(DEFAULT_PROMPTS);
  const [input, setInput] = useState('');
  const [sessionId, setSessionId] = useState<string | undefined>(undefined);
  const [sending, setSending] = useState(false);
  const [loadingHistory, setLoadingHistory] = useState(false);
  const [confirmClear, setConfirmClear] = useState(false);
  const [errorMsg, setErrorMsg] = useState('');

  const listEndRef = useRef<HTMLDivElement | null>(null);
  const panelRef = useRef<HTMLElement | null>(null);
  const inputId = useId();

  useEffect(() => {
    if (!aiOpen) return;
    const previouslyFocused = document.activeElement as HTMLElement | null;
    const prevOverflow = document.body.style.overflow;

    // Chỉ khóa scroll trang khi mở dạng bottom-sheet trên mobile (< lg)
    if (!isDesktop) {
      document.body.style.overflow = 'hidden';
    }

    const FOCUSABLE =
      'a[href], button:not([disabled]), input:not([disabled]), select:not([disabled]), textarea:not([disabled]), [tabindex]:not([tabindex="-1"])';

    const focusFrame = window.requestAnimationFrame(() => {
      const panel = panelRef.current;
      if (!panel) return;
      const inputEl = panel.querySelector<HTMLElement>(`#${CSS.escape(inputId)}`);
      if (inputEl) inputEl.focus();
      else panel.focus();
    });

    const onKey = (e: KeyboardEvent) => {
      if (e.key === 'Escape') {
        e.preventDefault();
        closeAi();
        return;
      }
      // Chỉ giữ focus trap khi ở dạng modal/sheet trên mobile; trên desktop là right sidebar song song
      if (!isDesktop && e.key === 'Tab') {
        const panel = panelRef.current;
        if (!panel) return;
        const focusables = Array.from(panel.querySelectorAll<HTMLElement>(FOCUSABLE));
        if (focusables.length === 0) {
          e.preventDefault();
          panel.focus();
          return;
        }
        const first = focusables[0];
        const last = focusables[focusables.length - 1];
        if (e.shiftKey) {
          if (document.activeElement === first || !panel.contains(document.activeElement)) {
            e.preventDefault();
            last.focus();
          }
        } else if (document.activeElement === last || !panel.contains(document.activeElement)) {
          e.preventDefault();
          first.focus();
        }
      }
    };
    window.addEventListener('keydown', onKey);

    studentApi
      .getAiPrompts()
      .then((list) => {
        if (list.length > 0) setPrompts(list);
      })
      .catch(() => {});

    if (isAuthenticated && messages.length === 0) {
      setLoadingHistory(true);
      studentApi
        .getAiChatHistory()
        .then((hist) => {
          if (hist.length > 0) {
            setMessages(
              hist.map((h, i) => ({
                id: `hist-${i}`,
                role: h.role === 'user' ? 'user' : 'assistant',
                content: h.content,
                recommendations: h.recommendations,
              }))
            );
          }
        })
        .catch(() => {})
        .finally(() => setLoadingHistory(false));
    }

    return () => {
      window.cancelAnimationFrame(focusFrame);
      if (!isDesktop) {
        document.body.style.overflow = prevOverflow;
      }
      window.removeEventListener('keydown', onKey);
      if (!isDesktop && previouslyFocused && typeof previouslyFocused.focus === 'function') {
        previouslyFocused.focus();
      }
    };
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [aiOpen, isAuthenticated, isDesktop]);

  useEffect(() => {
    if (aiOpen && aiInitialPrompt) {
      const promptToSend = aiInitialPrompt;
      clearAiInitialPrompt();
      sendMessage(promptToSend);
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [aiOpen, aiInitialPrompt]);

  useEffect(() => {
    if (aiOpen) {
      listEndRef.current?.scrollIntoView({ behavior: 'smooth' });
    }
  }, [messages, sending, aiOpen]);

  const sendMessage = async (textOverride?: string) => {
    const text = (textOverride ?? input).trim();
    if (!text || sending) return;
    setErrorMsg('');
    if (!textOverride) setInput('');

    const userMsg: ChatBubble = {
      id: `u-${Date.now()}`,
      role: 'user',
      content: text,
      time: nowTimeStr(),
    };
    const nextHistory = [...messages, userMsg];
    setMessages(nextHistory);
    setSending(true);

    try {
      const res = await studentApi.sendAiChat({
        message: text,
        universityId: selectedUniversity?.id,
        sessionId,
        conversationHistory: nextHistory.slice(-8).map((m) => ({
          messageType: m.role === 'user' ? 'USER' : 'AI',
          content: m.content,
        })),
      });
      if (res?.sessionId) setSessionId(res.sessionId);
      setMessages((prev) => [
        ...prev,
        {
          id: `a-${Date.now()}`,
          role: 'assistant',
          content: res?.message || 'Mình đã tìm được vài gợi ý phù hợp cho bạn!',
          time: nowTimeStr(),
          recommendations: res?.recommendations || [],
        },
      ]);
    } catch (err) {
      const msg = extractErrorMessage(err);
      setErrorMsg(msg);
      showError(msg);
    } finally {
      setSending(false);
    }
  };

  const handleClearHistory = async () => {
    try {
      if (isAuthenticated) {
        await studentApi.clearAiChatHistory();
      }
      setMessages([]);
      setSessionId(undefined);
      setConfirmClear(false);
      showSuccess('Đã xóa lịch sử trò chuyện AI.');
    } catch (err) {
      showError(extractErrorMessage(err));
    }
  };

  const handleOpenPlace = (placeId: string) => {
    // Trên desktop giữ nguyên right sidebar để sinh viên dễ so sánh nhiều quán AI gợi ý
    if (!isDesktop) {
      closeAi();
    }
    navigate(`/student/place/${placeId}`);
  };

  if (!aiOpen) return null;

  const panelBody = (
    <>
      {/* Drag Handle (mobile sheet only) */}
      {!isDesktop && (
        <div className="pt-2.5 pb-1 flex justify-center bg-sf-surface shrink-0">
          <span className="w-10 h-1 rounded-full bg-sf-outline-variant" />
        </div>
      )}

      {/* Header matching chatbot.png + compact desktop right-panel header */}
      <div className="px-4 h-16 lg:h-14 border-b border-sf-outline-variant/60 flex items-center justify-between gap-3 bg-sf-surface shrink-0">
        <div className="flex items-center gap-3 min-w-0">
          <div className="w-10 h-10 rounded-full bg-sf-soft text-sf-primary flex items-center justify-center shrink-0">
            <Sparkles aria-hidden="true" className="w-5 h-5" />
          </div>
          <div className="min-w-0">
            <h2 className="text-sm lg:text-[15px] font-extrabold text-sf-on-surface leading-tight truncate">
              Trợ lý AI StudentFood
            </h2>
            <p className="text-xs text-sf-on-surface-variant truncate">
              Gợi ý quán ngon chuẩn gu sinh viên
            </p>
          </div>
        </div>
        <div className="flex items-center gap-1 shrink-0">
          {messages.length > 0 && (
            <button
              type="button"
              aria-label="Xóa lịch sử trò chuyện"
              title="Xóa lịch sử trò chuyện"
              onClick={() => setConfirmClear(true)}
              className="p-2 rounded-full text-sf-on-surface hover:bg-sf-surface-variant transition"
            >
              <Trash2 aria-hidden="true" className="w-4 h-4 lg:w-[18px] lg:h-[18px]" />
            </button>
          )}
          <button
            type="button"
            aria-label="Đóng trợ lý AI"
            title="Đóng trợ lý AI (Esc)"
            onClick={closeAi}
            className="p-2 rounded-full text-sf-on-surface hover:bg-sf-surface-variant transition"
          >
            <X aria-hidden="true" className="w-5 h-5" />
          </button>
        </div>
      </div>

      {/* Messages Feed */}
      <div className="flex-1 overflow-y-auto px-4 py-4 space-y-3.5">
        {loadingHistory ? (
          <div className="py-10 flex items-center justify-center gap-2 text-xs text-sf-on-surface-variant">
            <Loader2 aria-hidden="true" className="w-4 h-4 animate-spin text-sf-primary" />
            Đang tải cuộc trò chuyện...
          </div>
        ) : (
          <>
            {/* Welcome Bubble matching chatbot.png */}
            <div className="max-w-[90%] space-y-1">
              <div className="rounded-[20px] rounded-tl-md bg-sf-surface border border-sf-outline-variant/70 px-4 py-3.5 text-[13.5px] text-sf-on-surface leading-relaxed space-y-2">
                <p>Xin chào! Mình là trợ lý AI của StudentFood.</p>
                <div className="space-y-1 text-[13px]">
                  <p>Mình có thể giúp bạn:</p>
                  <p>• Gợi ý quán theo ngân sách (VD: &ldquo;Tôi có 30K, ăn gì gần trường?&rdquo;)</p>
                  <p>• Tìm quán mở cửa sau 22h, quán ăn vặt, quán có ưu đãi SV</p>
                  <p>• Gợi ý món theo thời tiết, theo nhóm bạn</p>
                  <p>• So sánh các quán ăn với nhau</p>
                </div>
                <p>Bạn đang muốn ăn gì hôm nay?</p>
              </div>
              <p className="text-[11px] text-sf-on-surface-variant ml-1 tabular-nums">
                {nowTimeStr()}
              </p>
            </div>

            {messages.map((m) => (
              <div
                key={m.id}
                className={`flex flex-col ${m.role === 'user' ? 'items-end' : 'items-start'} gap-2`}
              >
                <div
                  className={`max-w-[88%] rounded-[20px] px-4 py-2.5 text-[13.5px] leading-relaxed whitespace-pre-wrap ${
                    m.role === 'user'
                      ? 'sf-gradient-btn text-white rounded-br-md'
                      : 'bg-sf-surface border border-sf-outline-variant/70 text-sf-on-surface rounded-bl-md'
                  }`}
                >
                  {m.content}
                </div>
                {m.time && (
                  <span className="text-[10px] text-sf-on-surface-variant mx-1 tabular-nums">
                    {m.time}
                  </span>
                )}

                {m.recommendations && m.recommendations.length > 0 && (
                  <div className="w-full space-y-2">
                    {m.recommendations.map((rec) => (
                      <button
                        key={rec.placeId}
                        type="button"
                        onClick={() => handleOpenPlace(rec.placeId)}
                        className="w-full flex items-center gap-3 p-2.5 rounded-2xl bg-sf-surface border border-sf-outline-variant/75 hover:border-sf-primary/50 text-left transition"
                      >
                        {rec.imageUrl ? (
                          <img
                            src={rec.imageUrl}
                            alt={rec.placeName}
                            loading="lazy"
                            className="w-14 h-14 rounded-xl object-cover shrink-0"
                          />
                        ) : (
                          <div className="w-14 h-14 rounded-xl bg-sf-soft text-sf-primary flex items-center justify-center shrink-0">
                            <MapPin aria-hidden="true" className="w-5 h-5" />
                          </div>
                        )}
                        <div className="min-w-0 flex-1">
                          <p className="text-xs font-extrabold text-sf-on-surface truncate">
                            {rec.placeName}
                          </p>
                          <div className="flex items-center gap-2 mt-0.5 text-[11px] tabular-nums">
                            {rec.rating != null && (
                              <span className="inline-flex items-center gap-0.5 font-bold text-sf-on-surface">
                                <Star
                                  aria-hidden="true"
                                  className="w-3 h-3 fill-amber-400 text-amber-500"
                                />
                                {Number(rec.rating).toFixed(1)}
                              </span>
                            )}
                            {rec.priceRange && (
                              <span className="font-bold text-sf-primary truncate">
                                {rec.priceRange}
                              </span>
                            )}
                          </div>
                          {(rec.reason || rec.address) && (
                            <p className="text-[11px] text-sf-on-surface-variant line-clamp-1 mt-0.5">
                              {rec.reason || rec.address}
                            </p>
                          )}
                        </div>
                        <ChevronRight
                          aria-hidden="true"
                          className="w-4 h-4 text-sf-on-surface-variant shrink-0"
                        />
                      </button>
                    ))}
                  </div>
                )}
              </div>
            ))}

            {sending && (
              <div className="flex items-center gap-2 text-xs text-sf-on-surface-variant px-2">
                <Loader2 aria-hidden="true" className="w-4 h-4 animate-spin text-sf-primary" />
                <span>AI đang tìm quán ngon cho bạn...</span>
              </div>
            )}

            {errorMsg && (
              <p
                role="alert"
                className="text-xs font-semibold px-3 py-2 rounded-xl"
                style={{
                  backgroundColor: 'var(--sf-status-closed-container)',
                  color: 'var(--sf-status-closed)',
                }}
              >
                {errorMsg}
              </p>
            )}
          </>
        )}
        <div ref={listEndRef} />
      </div>

      {/* Horizontal Quick Prompt Pills right above input bar */}
      <div className="px-3 pt-2 pb-1.5 flex items-center gap-2 overflow-x-auto no-scrollbar bg-sf-bg border-t border-sf-outline-variant/40 shrink-0">
        {prompts.map((p, i) => (
          <button
            key={i}
            type="button"
            onClick={() => sendMessage(p)}
            className="shrink-0 px-3.5 py-2 rounded-full bg-sf-surface border border-sf-outline-variant/85 text-xs font-bold text-sf-on-surface hover:border-sf-primary hover:text-sf-primary transition"
          >
            {p}
          </button>
        ))}
      </div>

      {/* Bottom Pill Input Bar */}
      <form
        onSubmit={(e) => {
          e.preventDefault();
          sendMessage();
        }}
        className="px-3 pt-1.5 pb-[max(12px,env(safe-area-inset-bottom))] bg-sf-bg flex items-center gap-2 shrink-0"
      >
        <label htmlFor={inputId} className="sr-only">
          Hỏi AI gợi ý món ăn
        </label>
        <input
          id={inputId}
          value={input}
          onChange={(e) => setInput(e.target.value)}
          placeholder="Hỏi AI gợi ý món ăn..."
          className="flex-1 px-4 py-3 text-base sm:text-sm rounded-full border border-sf-outline-variant/85 bg-sf-surface text-sf-on-surface placeholder:text-sf-on-surface-variant/75 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-sf-primary/30"
        />
        <button
          type="submit"
          disabled={sending || !input.trim()}
          aria-label="Gửi tin nhắn cho AI"
          className={`w-11 h-11 rounded-full flex items-center justify-center shrink-0 transition ${
            input.trim()
              ? 'sf-gradient-btn text-white'
              : 'bg-sf-surface-variant text-sf-on-surface-variant'
          }`}
        >
          {sending ? (
            <Loader2 aria-hidden="true" className="w-5 h-5 animate-spin" />
          ) : (
            <Send aria-hidden="true" className="w-5 h-5" />
          )}
        </button>
      </form>
    </>
  );

  return (
    <>
      {isDesktop ? (
        /* Desktop Web: Docked Right Sidebar below 72px full-width header */
        <aside
          ref={(el) => {
            panelRef.current = el;
          }}
          role="complementary"
          aria-label="Trợ lý AI StudentFood"
          tabIndex={-1}
          className="hidden lg:flex w-[380px] xl:w-[400px] shrink-0 sticky top-[72px] h-[calc(100dvh-72px)] bg-sf-bg border-l border-sf-outline-variant/80 shadow-[-4px_0_24px_-12px_rgba(0,0,0,0.12)] flex-col overflow-hidden focus:outline-none z-sticky sf-theme-transition"
        >
          {panelBody}
        </aside>
      ) : (
        /* Mobile Web: Native Android Bottom-Sheet style */
        <div
          className="fixed inset-0 z-modal flex items-end justify-center bg-black/45 backdrop-blur-[1px] lg:hidden"
          onClick={closeAi}
        >
          <div
            ref={(el) => {
              panelRef.current = el;
            }}
            role="dialog"
            aria-modal="true"
            aria-label="Trợ lý AI StudentFood"
            tabIndex={-1}
            onClick={(e) => e.stopPropagation()}
            className="w-full h-[88dvh] rounded-t-[28px] bg-sf-bg border-t border-sf-outline-variant shadow-2xl flex flex-col overflow-hidden focus:outline-none"
          >
            {panelBody}
          </div>
        </div>
      )}

      <ConfirmDialog
        open={confirmClear}
        title="Xóa lịch sử trò chuyện AI?"
        message="Toàn bộ tin nhắn với Trợ lý AI StudentFood sẽ bị xóa."
        confirmLabel="Xóa lịch sử"
        variant="danger"
        onConfirm={handleClearHistory}
        onCancel={() => setConfirmClear(false)}
      />
    </>
  );
};
