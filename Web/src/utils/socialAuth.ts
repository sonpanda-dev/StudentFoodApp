// Trợ giúp đăng nhập mạng xã hội (Google Identity Services OAuth2 & Facebook JS SDK)
// Không cần thêm thư viện npm nặng, tự động nạp script chính thức khi người dùng bấm nút.

const DEFAULT_GOOGLE_CLIENT_ID =
  '673634504452-kd6tmn2ijqlugsnml59bftqpp39adsrb.apps.googleusercontent.com';

export const GOOGLE_CLIENT_ID = (
  import.meta.env.VITE_GOOGLE_CLIENT_ID || DEFAULT_GOOGLE_CLIENT_ID
).trim();

export const FACEBOOK_APP_ID = (import.meta.env.VITE_FACEBOOK_APP_ID || '').trim();

declare global {
  interface Window {
    google?: {
      accounts?: {
        oauth2?: {
          initTokenClient: (config: {
            client_id: string;
            scope: string;
            callback: (response: {
              access_token?: string;
              error?: string;
              error_description?: string;
            }) => void;
            error_callback?: (err: { type?: string; message?: string }) => void;
          }) => {
            requestAccessToken: (overrideConfig?: { prompt?: string }) => void;
          };
        };
      };
    };
    FB?: {
      init: (params: {
        appId: string;
        cookie?: boolean;
        xfbml?: boolean;
        version: string;
      }) => void;
      login: (
        callback: (response: {
          status?: string;
          authResponse?: { accessToken?: string };
        }) => void,
        options?: { scope?: string }
      ) => void;
    };
    fbAsyncInit?: () => void;
  }
}

function loadScriptOnce(id: string, src: string): Promise<void> {
  return new Promise((resolve, reject) => {
    const existing = document.getElementById(id) as HTMLScriptElement | null;
    if (existing) {
      if (existing.dataset.loaded === 'true') {
        resolve();
        return;
      }
      existing.addEventListener('load', () => resolve(), { once: true });
      existing.addEventListener(
        'error',
        () => reject(new Error('Không thể tải SDK đăng nhập. Vui lòng kiểm tra mạng.')),
        { once: true }
      );
      return;
    }

    const script = document.createElement('script');
    script.id = id;
    script.src = src;
    script.async = true;
    script.defer = true;
    script.onload = () => {
      script.dataset.loaded = 'true';
      resolve();
    };
    script.onerror = () => {
      script.remove();
      reject(new Error('Không thể tải SDK đăng nhập. Vui lòng kiểm tra kết nối mạng.'));
    };
    document.head.appendChild(script);
  });
}

/**
 * Mở popup chọn tài khoản Google (Google Identity Services OAuth 2.0) và trả về accessToken.
 */
export async function requestGoogleAccessToken(): Promise<string> {
  if (!GOOGLE_CLIENT_ID) {
    throw new Error('Chưa cấu hình Google Client ID cho ứng dụng Web.');
  }

  await loadScriptOnce('sfood-google-gsi-sdk', 'https://accounts.google.com/gsi/client');

  const oauth2 = window.google?.accounts?.oauth2;
  if (!oauth2) {
    throw new Error('Không thể khởi tạo Google Sign-In. Vui lòng thử lại.');
  }

  return new Promise<string>((resolve, reject) => {
    let settled = false;
    const finish = (fn: () => void) => {
      if (settled) return;
      settled = true;
      fn();
    };

    const client = oauth2.initTokenClient({
      client_id: GOOGLE_CLIENT_ID,
      scope: 'openid email profile',
      callback: (resp) => {
        if (resp.error) {
          finish(() =>
            reject(
              new Error(
                resp.error === 'access_denied'
                  ? 'Bạn đã hủy đăng nhập Google.'
                  : resp.error_description || `Đăng nhập Google thất bại (${resp.error}).`
              )
            )
          );
          return;
        }
        if (!resp.access_token) {
          finish(() => reject(new Error('Google không trả về mã xác thực. Vui lòng thử lại.')));
          return;
        }
        finish(() => resolve(resp.access_token!));
      },
      error_callback: (err) => {
        if (err?.type === 'popup_closed') {
          finish(() => reject(new Error('Đã đóng cửa sổ đăng nhập Google.')));
        } else if (err?.type === 'popup_failed_to_open') {
          finish(() =>
            reject(
              new Error('Trình duyệt đang chặn cửa sổ bật lên (popup). Hãy cho phép popup rồi thử lại.')
            )
          );
        } else {
          finish(() =>
            reject(
              new Error(
                err?.message ||
                  'Không thể mở Google Sign-In. Kiểm tra Authorized JavaScript Origins trên Google Cloud.'
              )
            )
          );
        }
      },
    });

    client.requestAccessToken({ prompt: 'select_account' });
  });
}

let fbInitialized = false;

/**
 * Mở popup đăng nhập Facebook (Facebook JS SDK) và trả về accessToken.
 */
export async function requestFacebookAccessToken(): Promise<string> {
  if (!FACEBOOK_APP_ID) {
    throw new Error(
      'Đăng nhập bằng Facebook cần cấu hình VITE_FACEBOOK_APP_ID trên máy chủ Web. Bạn có thể dùng Google hoặc Email ngay lúc này.'
    );
  }

  await loadScriptOnce('sfood-facebook-jssdk', 'https://connect.facebook.net/vi_VN/sdk.js');

  const FB = window.FB;
  if (!FB) {
    throw new Error('Không thể khởi tạo Facebook SDK. Vui lòng thử lại.');
  }

  if (!fbInitialized) {
    FB.init({
      appId: FACEBOOK_APP_ID,
      cookie: true,
      xfbml: false,
      version: 'v19.0',
    });
    fbInitialized = true;
  }

  return new Promise<string>((resolve, reject) => {
    FB.login(
      (response) => {
        const token = response?.authResponse?.accessToken;
        if (response?.status === 'connected' && token) {
          resolve(token);
        } else {
          reject(new Error('Bạn đã hủy đăng nhập Facebook hoặc chưa cấp quyền.'));
        }
      },
      { scope: 'public_profile,email' }
    );
  });
}
