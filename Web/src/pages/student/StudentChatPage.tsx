import React, { useEffect, useId, useRef, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import {
  ArrowLeft,
  ImagePlus,
  Loader2,
  MessageCircle,
  Send,
  Trash2,
  Users,
} from 'lucide-react';
import { studentApi } from '../../api/studentApi';
import { extractErrorMessage } from '../../api/client';
import { useAuth } from '../../context/AuthContext';
import type { ChatMessage, ChatPreview, FoodBuddyChatInfo } from '../../types/student';
import {
  AdminCard,
  AdminErrorBanner,
  ConfirmDialog,
  EmptyState,
  formatDateTime,
  LoadingSpinner,
  useToast,
} from '../../components/UiPrimitives';
import { StudentGuestLoginCard } from '../../components/student/PlaceCard';

const BUDDY_STARTERS = [
  'Chốt quán nào đây mọi người?',
  'Mấy giờ tập trung nhỉ?',
  'Mình đang qua rồi nhé!',
  'Chia đều bill hay gọi riêng?',
];

export const StudentChatPage: React.FC = () => {
  const { user, isAuthenticated } = useAuth();
  const { showSuccess, showError } = useToast();
  const [searchParams, setSearchParams] = useSearchParams();

  const userParam = searchParams.get('user');
  const squadParam = searchParams.get('squad');
  const squadNameParam = searchParams.get('squadName') || 'Chat Hội nhóm';
  const buddyParam = searchParams.get('buddy');

  const [conversations, setConversations] = useState<ChatPreview[]>([]);
  const [activeConv, setActiveConv] = useState<ChatPreview | null>(null);
  const [buddyInfo, setBuddyInfo] = useState<FoodBuddyChatInfo | null>(null);
  const [messages, setMessages] = useState<ChatMessage[]>([]);

  const [loadingList, setLoadingList] = useState(true);
  const [loadingMsgs, setLoadingMsgs] = useState(false);
  const [error, setError] = useState('');
  const [text, setText] = useState('');
  const [sending, setSending] = useState(false);
  const [uploading, setUploading] = useState(false);
  const [deleteConvTarget, setDeleteConvTarget] = useState<ChatPreview | null>(null);

  const endRef = useRef<HTMLDivElement | null>(null);
  const imgUploadId = useId();
  const inputId = useId();

  const mode: 'buddy' | 'squad' | 'dm' = buddyParam ? 'buddy' : squadParam ? 'squad' : 'dm';

  const loadConversations = async () => {
    if (!isAuthenticated) {
      setLoadingList(false);
      return;
    }
    setLoadingList(true);
    try {
      const list = await studentApi.getConversations();
      setConversations(list);
      if (userParam) {
        const existing = list.find((c) => c.partnerId === userParam);
        if (existing) {
          setActiveConv(existing);
        } else {
          const created = await studentApi.createOrGetConversation(userParam);
          if (created) {
            setActiveConv(created);
            setConversations((prev) => [created, ...prev]);
          }
        }
      } else if (!activeConv && list.length > 0 && mode === 'dm') {
        setActiveConv(list[0]);
      }
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setLoadingList(false);
    }
  };

  useEffect(() => {
    loadConversations();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [isAuthenticated, userParam]);

  const loadMessages = async (silent = false) => {
    if (!isAuthenticated) return;
    if (!silent) setLoadingMsgs(true);
    try {
      if (mode === 'buddy' && buddyParam) {
        const [info, msgPage] = await Promise.all([
          studentApi.getFoodBuddyChatInfo(buddyParam).catch(() => null),
          studentApi.getFoodBuddyChatMessages(buddyParam, 0, 60),
        ]);
        if (info) setBuddyInfo(info);
        setMessages([...(msgPage?.content || [])].reverse());
      } else if (mode === 'squad' && squadParam) {
        const msgPage = await studentApi.getSquadMessages(squadParam, 0, 60);
        setMessages([...(msgPage?.content || [])].reverse());
      } else if (mode === 'dm' && activeConv) {
        const msgPage = await studentApi.getConversationMessages(activeConv.conversationId, 0, 60);
        setMessages([...(msgPage?.content || [])].reverse());
        studentApi.markConversationRead(activeConv.conversationId).catch(() => {});
      } else {
        setMessages([]);
      }
    } catch (err) {
      if (!silent) setError(extractErrorMessage(err));
    } finally {
      if (!silent) setLoadingMsgs(false);
    }
  };

  useEffect(() => {
    loadMessages(false);
    const timer = window.setInterval(() => loadMessages(true), 6000);
    return () => window.clearInterval(timer);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [mode, buddyParam, squadParam, activeConv?.conversationId, isAuthenticated]);

  useEffect(() => {
    endRef.current?.scrollIntoView({ behavior: 'smooth' });
  }, [messages.length]);

  const sendMessage = async (contentOverride?: string, msgType: 'TEXT' | 'IMAGE' = 'TEXT') => {
    const body = (contentOverride ?? text).trim();
    if (!body || sending) return;
    setSending(true);
    try {
      if (mode === 'buddy' && buddyParam) {
        await studentApi.sendFoodBuddyChatMessage(buddyParam, body, msgType);
      } else if (mode === 'squad' && squadParam) {
        await studentApi.sendSquadMessage(squadParam, body, msgType);
      } else if (mode === 'dm' && activeConv) {
        await studentApi.sendConversationMessage(activeConv.conversationId, body, msgType);
      } else {
        return;
      }
      if (!contentOverride) setText('');
      await loadMessages(true);
    } catch (err) {
      showError(extractErrorMessage(err));
    } finally {
      setSending(false);
    }
  };

  const handleUploadImageMsg = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;
    setUploading(true);
    try {
      const url = await studentApi.uploadMedia(file, 'chat');
      await sendMessage(url, 'IMAGE');
    } catch (err) {
      showError(extractErrorMessage(err));
    } finally {
      setUploading(false);
      e.target.value = '';
    }
  };

  const handleDeleteConv = async () => {
    if (!deleteConvTarget) return;
    try {
      await studentApi.deleteConversation(deleteConvTarget.conversationId);
      setConversations((prev) =>
        prev.filter((c) => c.conversationId !== deleteConvTarget.conversationId)
      );
      if (activeConv?.conversationId === deleteConvTarget.conversationId) {
        setActiveConv(null);
        setMessages([]);
      }
      setDeleteConvTarget(null);
      showSuccess('Đã xóa cuộc trò chuyện.');
    } catch (err) {
      showError(extractErrorMessage(err));
    }
  };

  if (!isAuthenticated) {
    return (
      <StudentGuestLoginCard
        title="Đăng nhập để sử dụng Tin nhắn & Chat nhóm"
        description="Nhắn tin 1-1 với bạn bè, chat hội nhóm ẩm thực và chat chốt kèo Food Buddy."
        redirect="/student/chat"
      />
    );
  }

  const activeThreadTitle =
    mode === 'buddy'
      ? buddyInfo?.title || 'Chat Rủ bạn đi ăn cùng'
      : mode === 'squad'
      ? squadNameParam
      : activeConv?.partnerName || 'Chọn cuộc trò chuyện';

  const hasActiveThread = Boolean(
    (mode === 'buddy' && buddyParam) ||
      (mode === 'squad' && squadParam) ||
      (mode === 'dm' && activeConv)
  );

  return (
    <div className="space-y-4">
      <div className="flex items-center justify-between gap-3">
        <div>
          <h1 className="text-xl sm:text-2xl font-extrabold text-sf-on-surface">
            Tin nhắn &amp; Chat nhóm
          </h1>
          <p className="text-xs text-sf-on-surface-variant">
            Trò chuyện 1-1, Chat Hội nhóm và Chat kèo Food Buddy
          </p>
        </div>
        {(buddyParam || squadParam) && (
          <button
            type="button"
            onClick={() => setSearchParams({}, { replace: true })}
            className="inline-flex items-center gap-1.5 px-3.5 py-2 rounded-full bg-sf-soft border border-sf-card-border text-xs font-bold text-sf-primary"
          >
            <ArrowLeft aria-hidden="true" className="w-3.5 h-3.5" /> Về danh sách DM
          </button>
        )}
      </div>

      {error && <AdminErrorBanner message={error} onRetry={() => loadMessages(false)} />}

      <div className="grid grid-cols-1 lg:grid-cols-12 gap-4">
        {/* Left: Conversation List */}
        <AdminCard className="lg:col-span-4 overflow-hidden flex flex-col max-h-[620px]">
          <div className="px-4 py-3 border-b border-sf-outline-variant/60 flex items-center justify-between">
            <span className="text-xs font-bold text-sf-on-surface">
              Hội thoại 1-1 ({conversations.length})
            </span>
          </div>
          {loadingList ? (
            <LoadingSpinner />
          ) : conversations.length === 0 ? (
            <EmptyState
              title="Chưa có tin nhắn nào"
              subtitle="Vào trang cá nhân bạn bè trong Cộng đồng để bắt đầu nhắn tin."
            />
          ) : (
            <div className="divide-y divide-sf-outline-variant/50 overflow-y-auto flex-1">
              {conversations.map((c) => {
                const selected = mode === 'dm' && activeConv?.conversationId === c.conversationId;
                return (
                  <div
                    key={c.conversationId}
                    className={`p-3.5 flex items-center justify-between gap-2.5 cursor-pointer transition ${
                      selected ? 'bg-sf-primary-container/35' : 'hover:bg-sf-soft/50'
                    }`}
                    onClick={() => {
                      if (buddyParam || squadParam) setSearchParams({}, { replace: true });
                      setActiveConv(c);
                    }}
                  >
                    <div className="flex items-center gap-2.5 min-w-0">
                      {c.partnerAvatar ? (
                        <img
                          src={c.partnerAvatar}
                          alt={c.partnerName}
                          loading="lazy"
                          className="w-10 h-10 rounded-full object-cover shrink-0"
                        />
                      ) : (
                        <div className="w-10 h-10 rounded-full bg-sf-primary-container text-sf-on-primary-container font-bold text-xs flex items-center justify-center shrink-0">
                          {(c.partnerName || 'U').charAt(0).toUpperCase()}
                        </div>
                      )}
                      <div className="min-w-0">
                        <p className="text-xs font-bold text-sf-on-surface truncate">
                          {c.partnerName}
                        </p>
                        <p className="text-[11px] text-sf-on-surface-variant truncate">
                          {c.lastMessage || 'Bắt đầu trò chuyện...'}
                        </p>
                      </div>
                    </div>
                    <div className="flex items-center gap-1.5 shrink-0">
                      {c.unreadCount ? (
                        <span className="min-w-[18px] h-[18px] px-1 rounded-full bg-red-600 text-white text-[10px] font-bold flex items-center justify-center tabular-nums">
                          {c.unreadCount}
                        </span>
                      ) : null}
                      <button
                        type="button"
                        aria-label={`Xóa hội thoại với ${c.partnerName}`}
                        onClick={(e) => {
                          e.stopPropagation();
                          setDeleteConvTarget(c);
                        }}
                        className="p-1.5 rounded-full text-sf-on-surface-variant hover:text-sf-status-closed"
                      >
                        <Trash2 aria-hidden="true" className="w-3.5 h-3.5" />
                      </button>
                    </div>
                  </div>
                );
              })}
            </div>
          )}
        </AdminCard>

        {/* Right: Active Chat Thread */}
        <AdminCard className="lg:col-span-8 flex flex-col h-[560px] sm:h-[620px] overflow-hidden">
          {/* Header */}
          <div className="px-4 py-3.5 border-b border-sf-outline-variant/60 flex items-center justify-between gap-3 bg-sf-surface">
            <div className="flex items-center gap-2.5 min-w-0">
              <div className="w-9 h-9 rounded-xl bg-sf-primary-container text-sf-on-primary-container flex items-center justify-center shrink-0">
                {mode === 'dm' ? (
                  <MessageCircle aria-hidden="true" className="w-4 h-4" />
                ) : (
                  <Users aria-hidden="true" className="w-4 h-4" />
                )}
              </div>
              <div className="min-w-0">
                <h2 className="text-sm font-bold text-sf-on-surface truncate">
                  {activeThreadTitle}
                </h2>
                {mode === 'buddy' && buddyInfo && (
                  <p className="text-[11px] text-sf-on-surface-variant truncate">
                    {buddyInfo.memberCount || buddyInfo.members?.length || 1} thành viên ·{' '}
                    {buddyInfo.location || 'Kèo đi ăn sinh viên'}
                  </p>
                )}
              </div>
            </div>
          </div>

          {/* Messages area */}
          <div className="flex-1 overflow-y-auto p-4 space-y-3 bg-sf-bg/50">
            {!hasActiveThread ? (
              <div className="h-full flex items-center justify-center text-xs text-sf-on-surface-variant">
                Chọn một cuộc trò chuyện ở danh sách bên trái để nhắn tin.
              </div>
            ) : loadingMsgs ? (
              <LoadingSpinner label="Đang tải tin nhắn..." />
            ) : messages.length === 0 ? (
              <div className="h-full flex flex-col items-center justify-center gap-3 text-center">
                <p className="text-xs text-sf-on-surface-variant">
                  Chưa có tin nhắn nào. Hãy gửi lời chào đầu tiên!
                </p>
                {mode === 'buddy' && (
                  <div className="flex flex-wrap justify-center gap-1.5 max-w-md">
                    {BUDDY_STARTERS.map((s) => (
                      <button
                        key={s}
                        type="button"
                        onClick={() => sendMessage(s)}
                        className="px-3 py-1.5 rounded-full bg-sf-surface border border-sf-card-border text-xs font-semibold text-sf-primary hover:bg-sf-soft"
                      >
                        {s}
                      </button>
                    ))}
                  </div>
                )}
              </div>
            ) : (
              messages.map((m) => {
                const isMine = user?.userId && m.senderId === user.userId;
                const isImg = m.type === 'IMAGE' || /^https?:\/\/.+\.(png|jpe?g|webp|gif)/i.test(m.content);
                return (
                  <div
                    key={m.messageId}
                    className={`flex flex-col ${isMine ? 'items-end' : 'items-start'}`}
                  >
                    {!isMine && m.senderName && (
                      <span className="text-[10px] font-bold text-sf-on-surface-variant mb-0.5 ml-1">
                        {m.senderName}
                      </span>
                    )}
                    <div
                      className={`max-w-[80%] rounded-2xl px-3.5 py-2 text-sm leading-relaxed ${
                        isMine
                          ? 'bg-sf-primary text-sf-on-primary rounded-br-md'
                          : 'bg-sf-surface border border-sf-card-border text-sf-on-surface rounded-bl-md'
                      }`}
                    >
                      {isImg ? (
                        <img
                          src={m.content}
                          alt="Ảnh trong tin nhắn"
                          loading="lazy"
                          className="max-w-[240px] max-h-60 rounded-xl object-cover"
                        />
                      ) : (
                        <span className="whitespace-pre-wrap">{m.content}</span>
                      )}
                    </div>
                    <span className="text-[10px] text-sf-on-surface-variant/75 mt-0.5 mx-1 tabular-nums">
                      {formatDateTime(m.createdAt)}
                    </span>
                  </div>
                );
              })
            )}
            <div ref={endRef} />
          </div>

          {/* Buddy quick starters strip */}
          {mode === 'buddy' && hasActiveThread && messages.length > 0 && (
            <div className="px-3 py-2 border-t border-sf-outline-variant/50 flex gap-1.5 overflow-x-auto bg-sf-surface">
              {BUDDY_STARTERS.map((s) => (
                <button
                  key={s}
                  type="button"
                  onClick={() => sendMessage(s)}
                  className="shrink-0 px-2.5 py-1 rounded-full bg-sf-soft text-sf-primary text-[11px] font-semibold hover:opacity-85"
                >
                  {s}
                </button>
              ))}
            </div>
          )}

          {/* Composer */}
          {hasActiveThread && (
            <form
              onSubmit={(e) => {
                e.preventDefault();
                sendMessage();
              }}
              className="px-3 py-2.5 border-t border-sf-outline-variant/60 bg-sf-surface flex items-center gap-2"
            >
              <label
                htmlFor={imgUploadId}
                aria-label="Gửi hình ảnh"
                className="p-2 rounded-full text-sf-on-surface-variant hover:bg-sf-soft hover:text-sf-primary cursor-pointer transition shrink-0"
              >
                {uploading ? (
                  <Loader2 aria-hidden="true" className="w-4 h-4 animate-spin text-sf-primary" />
                ) : (
                  <ImagePlus aria-hidden="true" className="w-4 h-4" />
                )}
                <input
                  id={imgUploadId}
                  type="file"
                  accept="image/*"
                  disabled={uploading}
                  onChange={handleUploadImageMsg}
                  className="sr-only"
                />
              </label>

              <label htmlFor={inputId} className="sr-only">
                Nhập tin nhắn
              </label>
              <input
                id={inputId}
                value={text}
                onChange={(e) => setText(e.target.value)}
                placeholder="Nhập tin nhắn..."
                className="flex-1 px-4 py-2 text-base sm:text-sm rounded-full border border-sf-outline-variant bg-sf-bg text-sf-on-surface focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-sf-primary/35"
              />

              <button
                type="submit"
                disabled={sending || !text.trim()}
                aria-label="Gửi tin nhắn"
                className="w-10 h-10 rounded-full sf-gradient-btn text-white flex items-center justify-center shrink-0 disabled:opacity-50"
              >
                {sending ? (
                  <Loader2 aria-hidden="true" className="w-4 h-4 animate-spin" />
                ) : (
                  <Send aria-hidden="true" className="w-4 h-4" />
                )}
              </button>
            </form>
          )}
        </AdminCard>
      </div>

      <ConfirmDialog
        open={Boolean(deleteConvTarget)}
        title="Xóa cuộc trò chuyện?"
        message={
          deleteConvTarget
            ? `Xóa lịch sử nhắn tin với "${deleteConvTarget.partnerName}"?`
            : ''
        }
        confirmLabel="Xóa"
        variant="danger"
        onConfirm={handleDeleteConv}
        onCancel={() => setDeleteConvTarget(null)}
      />
    </div>
  );
};
