import React, { useEffect, useId, useRef, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import {
  Bot,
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
import { AccessibleModal, ConfirmDialog, useToast } from '../UiPrimitives';

interface ChatBubble {
  id: string;
  role: 'user' | 'assistant';
  content: string;
  recommendations?: AiPlaceRecommendation[];
}

const DEFAULT_PROMPTS = [
  'Tôi có 30K, ăn gì gần trường?',
  'Trời mưa nên ăn món gì ấm bụng?',
  'Tìm quán ăn cho nhóm 4 người chia bill rẻ',
  'Quán nào mở khuya sau 22h?',
  'Gợi ý quán đang có ưu đãi sinh viên',
];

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

  const [messages, setMessages] = useState<ChatBubble[]>([]);
  const [prompts, setPrompts] = useState<string[]>(DEFAULT_PROMPTS);
  const [input, setInput] = useState('');
  const [sessionId, setSessionId] = useState<string | undefined>(undefined);
  const [sending, setSending] = useState(false);
  const [loadingHistory, setLoadingHistory] = useState(false);
  const [confirmClear, setConfirmClear] = useState(false);
  const [errorMsg, setErrorMsg] = useState('');

  const listEndRef = useRef<HTMLDivElement | null>(null);
  const inputId = useId();

  useEffect(() => {
    if (!aiOpen) return;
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
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [aiOpen, isAuthenticated]);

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
          content: res?.message || 'Mình đã tìm được vài gợi ý ngon - bổ - rẻ cho bạn nè!',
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
      showSuccess('Đã xóa lịch sử trò chuyện với Trợ lý AI.');
    } catch (err) {
      showError(extractErrorMessage(err));
    }
  };

  const handleOpenPlace = (placeId: string) => {
    closeAi();
    navigate(`/student/place/${placeId}`);
  };

  return (
    <>
      <AccessibleModal
        open={aiOpen}
        onClose={closeAi}
        ariaLabel="Trợ lý Ẩm thực AI SFood"
        maxWidthClass="max-w-2xl"
        panelClassName="p-0 overflow-hidden flex flex-col h-[84dvh] max-h-[720px]"
      >
        {/* Header */}
        <div className="px-5 py-4 border-b border-sf-outline-variant/70 flex items-center justify-between gap-3 bg-sf-surface shrink-0">
          <div className="flex items-center gap-3 min-w-0">
            <div className="w-10 h-10 rounded-2xl sf-gradient-btn text-white flex items-center justify-center shrink-0">
              <Sparkles aria-hidden="true" className="w-5 h-5" />
            </div>
            <div className="min-w-0">
              <h2 className="text-sm font-bold text-sf-on-surface truncate">
                Trợ lý Ẩm thực AI SFood
              </h2>
              <p className="text-[11px] text-sf-on-surface-variant truncate">
                {selectedUniversity
                  ? `Gợi ý quanh ${selectedUniversity.shortName || selectedUniversity.name}`
                  : 'Hỏi bất cứ điều gì về quán ngon giá sinh viên'}
              </p>
            </div>
          </div>
          <div className="flex items-center gap-1.5 shrink-0">
            {messages.length > 0 && (
              <button
                type="button"
                aria-label="Xóa lịch sử trò chuyện"
                title="Xóa lịch sử"
                onClick={() => setConfirmClear(true)}
                className="p-2 rounded-full text-sf-on-surface-variant hover:text-sf-status-closed hover:bg-sf-status-closed-container/50 transition"
              >
                <Trash2 aria-hidden="true" className="w-4 h-4" />
              </button>
            )}
            <button
              type="button"
              aria-label="Đóng trợ lý AI"
              onClick={closeAi}
              className="p-2 rounded-full text-sf-on-surface-variant hover:bg-sf-surface-variant transition"
            >
              <X aria-hidden="true" className="w-4 h-4" />
            </button>
          </div>
        </div>

        {/* Messages body */}
        <div className="flex-1 overflow-y-auto px-4 sm:px-5 py-4 space-y-4 bg-sf-bg/60">
          {loadingHistory ? (
            <div className="py-12 flex items-center justify-center gap-2 text-xs text-sf-on-surface-variant">
              <Loader2 aria-hidden="true" className="w-4 h-4 animate-spin text-sf-primary" />
              Đang tải cuộc trò chuyện trước...
            </div>
          ) : messages.length === 0 ? (
            <div className="py-6 space-y-5 text-center">
              <div className="w-14 h-14 rounded-3xl bg-sf-primary-container text-sf-on-primary-container flex items-center justify-center mx-auto">
                <Bot aria-hidden="true" className="w-7 h-7" />
              </div>
              <div className="space-y-1 max-w-md mx-auto">
                <p className="text-sm font-bold text-sf-on-surface">
                  Hôm nay bạn muốn ăn gì?
                </p>
                <p className="text-xs text-sf-on-surface-variant">
                  Nhập ngân sách, khẩu vị, thời tiết hoặc chọn nhanh câu hỏi bên dưới để AI chọn quán phù hợp nhất.
                </p>
              </div>
              <div className="flex flex-wrap justify-center gap-2 max-w-lg mx-auto">
                {prompts.map((p, idx) => (
                  <button
                    key={idx}
                    type="button"
                    onClick={() => sendMessage(p)}
                    className="px-3.5 py-2 rounded-full bg-sf-surface border border-sf-card-border text-xs font-semibold text-sf-on-surface hover:border-sf-primary hover:text-sf-primary transition text-left"
                  >
                    {p}
                  </button>
                ))}
              </div>
            </div>
          ) : (
            messages.map((m) => (
              <div
                key={m.id}
                className={`flex flex-col ${m.role === 'user' ? 'items-end' : 'items-start'} gap-2`}
              >
                <div
                  className={`max-w-[85%] rounded-2xl px-4 py-2.5 text-sm leading-relaxed whitespace-pre-wrap ${
                    m.role === 'user'
                      ? 'bg-sf-primary text-sf-on-primary rounded-br-md'
                      : 'bg-sf-surface border border-sf-card-border text-sf-on-surface rounded-bl-md'
                  }`}
                >
                  {m.content}
                </div>

                {/* Recommended place cards */}
                {m.recommendations && m.recommendations.length > 0 && (
                  <div className="w-full max-w-[92%] grid grid-cols-1 sm:grid-cols-2 gap-2.5">
                    {m.recommendations.map((rec) => (
                      <button
                        key={rec.placeId}
                        type="button"
                        onClick={() => handleOpenPlace(rec.placeId)}
                        className="flex items-center gap-3 p-2.5 rounded-2xl bg-sf-surface border border-sf-card-border hover:border-sf-primary/60 text-left transition group"
                      >
                        {rec.imageUrl ? (
                          <img
                            src={rec.imageUrl}
                            alt={rec.placeName}
                            loading="lazy"
                            className="w-14 h-14 rounded-xl object-cover shrink-0 border border-sf-outline-variant/60"
                          />
                        ) : (
                          <div className="w-14 h-14 rounded-xl bg-sf-soft text-sf-primary flex items-center justify-center shrink-0">
                            <MapPin aria-hidden="true" className="w-5 h-5" />
                          </div>
                        )}
                        <div className="min-w-0 flex-1">
                          <p className="text-xs font-bold text-sf-on-surface group-hover:text-sf-primary truncate">
                            {rec.placeName}
                          </p>
                          <div className="flex items-center gap-2 mt-0.5 text-[11px]">
                            {rec.rating != null && (
                              <span className="inline-flex items-center gap-0.5 font-bold text-amber-700 dark:text-amber-400 tabular-nums">
                                <Star
                                  aria-hidden="true"
                                  className="w-3 h-3 fill-amber-400 text-amber-500"
                                />
                                {Number(rec.rating).toFixed(1)}
                              </span>
                            )}
                            {rec.priceRange && (
                              <span className="text-sf-primary font-semibold truncate">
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
                          className="w-4 h-4 text-sf-on-surface-variant group-hover:text-sf-primary shrink-0"
                        />
                      </button>
                    ))}
                  </div>
                )}
              </div>
            ))
          )}

          {sending && (
            <div className="flex items-center gap-2 text-xs text-sf-on-surface-variant px-2">
              <Loader2 aria-hidden="true" className="w-4 h-4 animate-spin text-sf-primary" />
              <span>AI SFood đang tìm quán ngon cho bạn...</span>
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
          <div ref={listEndRef} />
        </div>

        {/* Input bar */}
        <form
          onSubmit={(e) => {
            e.preventDefault();
            sendMessage();
          }}
          className="px-4 py-3 border-t border-sf-outline-variant/70 bg-sf-surface flex items-center gap-2 shrink-0"
        >
          <label htmlFor={inputId} className="sr-only">
            Nhập câu hỏi cho trợ lý AI
          </label>
          <input
            id={inputId}
            value={input}
            onChange={(e) => setInput(e.target.value)}
            placeholder="VD: 35K ăn bún hoặc cơm gần cổng trường..."
            className="flex-1 px-4 py-2.5 text-base sm:text-sm rounded-full border border-sf-outline-variant bg-sf-bg text-sf-on-surface focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-sf-primary/35 focus:border-sf-primary transition"
          />
          <button
            type="submit"
            disabled={sending || !input.trim()}
            aria-label="Gửi tin nhắn cho AI"
            className="w-10 h-10 rounded-full sf-gradient-btn text-white flex items-center justify-center shrink-0 disabled:opacity-50 transition"
          >
            {sending ? (
              <Loader2 aria-hidden="true" className="w-4 h-4 animate-spin" />
            ) : (
              <Send aria-hidden="true" className="w-4 h-4" />
            )}
          </button>
        </form>
      </AccessibleModal>

      <ConfirmDialog
        open={confirmClear}
        title="Xóa lịch sử trò chuyện AI?"
        message="Toàn bộ tin nhắn trong cuộc trò chuyện hiện tại với Trợ lý Ẩm thực AI sẽ bị xóa."
        confirmLabel="Xóa lịch sử"
        variant="danger"
        onConfirm={handleClearHistory}
        onCancel={() => setConfirmClear(false)}
      />
    </>
  );
};
