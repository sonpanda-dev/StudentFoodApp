import React, { lazy, Suspense } from 'react';
import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';
import { AuthProvider, useAuth } from './context/AuthContext';
import { ThemeProvider } from './context/ThemeContext';
import { ThemeColorPickerModal } from './components/ThemeColorPickerModal';
import { AdminLayout } from './components/AdminLayout';
import { OwnerLayout } from './components/OwnerLayout';
import { AdminCard, LoadingSpinner, ToastProvider } from './components/UiPrimitives';

// Route-level code splitting (keeps Recharts & Leaflet out of initial chunk)
const LoginPage = lazy(() => import('./pages/LoginPage').then((m) => ({ default: m.LoginPage })));
const DashboardPage = lazy(() =>
  import('./pages/DashboardPage').then((m) => ({ default: m.DashboardPage }))
);
const SuggestionsPage = lazy(() =>
  import('./pages/SuggestionsPage').then((m) => ({ default: m.SuggestionsPage }))
);
const ClaimsPage = lazy(() =>
  import('./pages/ClaimsPage').then((m) => ({ default: m.ClaimsPage }))
);
const ReportsPage = lazy(() =>
  import('./pages/ReportsPage').then((m) => ({ default: m.ReportsPage }))
);
const PromotionsPage = lazy(() =>
  import('./pages/PromotionsPage').then((m) => ({ default: m.PromotionsPage }))
);
const UsersPage = lazy(() => import('./pages/UsersPage').then((m) => ({ default: m.UsersPage })));
const PlacesPage = lazy(() =>
  import('./pages/PlacesPage').then((m) => ({ default: m.PlacesPage }))
);
const ReviewsPage = lazy(() =>
  import('./pages/ReviewsPage').then((m) => ({ default: m.ReviewsPage }))
);
const CommunityPage = lazy(() =>
  import('./pages/CommunityPage').then((m) => ({ default: m.CommunityPage }))
);
const MasterDataPage = lazy(() =>
  import('./pages/MasterDataPage').then((m) => ({ default: m.MasterDataPage }))
);
const NotificationsPage = lazy(() =>
  import('./pages/NotificationsPage').then((m) => ({ default: m.NotificationsPage }))
);

const OwnerDashboardPage = lazy(() =>
  import('./pages/owner/OwnerDashboardPage').then((m) => ({ default: m.OwnerDashboardPage }))
);
const OwnerPlacePage = lazy(() =>
  import('./pages/owner/OwnerPlacePage').then((m) => ({ default: m.OwnerPlacePage }))
);
const OwnerMenuPage = lazy(() =>
  import('./pages/owner/OwnerMenuPage').then((m) => ({ default: m.OwnerMenuPage }))
);
const OwnerPromotionsPage = lazy(() =>
  import('./pages/owner/OwnerPromotionsPage').then((m) => ({ default: m.OwnerPromotionsPage }))
);
const OwnerReviewsPage = lazy(() =>
  import('./pages/owner/OwnerReviewsPage').then((m) => ({ default: m.OwnerReviewsPage }))
);
const OwnerClaimsProfilePage = lazy(() =>
  import('./pages/owner/OwnerClaimsProfilePage').then((m) => ({
    default: m.OwnerClaimsProfilePage,
  }))
);

class AppErrorBoundary extends React.Component<
  { children: React.ReactNode },
  { hasError: boolean; message: string }
> {
  constructor(props: { children: React.ReactNode }) {
    super(props);
    this.state = { hasError: false, message: '' };
  }

  static getDerivedStateFromError(error: Error) {
    return {
      hasError: true,
      message: error?.message || 'Đã xảy ra lỗi không mong muốn trên giao diện.',
    };
  }

  render() {
    if (this.state.hasError) {
      return (
        <div className="min-h-dvh flex items-center justify-center p-4 sf-ambient-bg">
          <AdminCard className="max-w-md w-full p-6 text-center space-y-4">
            <h1 className="text-lg font-bold text-sf-on-surface">Đã xảy ra sự cố hiển thị</h1>
            <p className="text-xs text-sf-on-surface-variant leading-relaxed">
              {this.state.message}
            </p>
            <button
              type="button"
              onClick={() => window.location.reload()}
              className="px-5 py-2.5 rounded-full bg-sf-primary text-sf-on-primary text-xs font-bold hover:opacity-90 transition"
            >
              Tải lại trang
            </button>
          </AdminCard>
        </div>
      );
    }
    return this.props.children;
  }
}

const RouteFallback: React.FC = () => (
  <div className="py-12">
    <LoadingSpinner label="Đang tải trang..." />
  </div>
);

const AuthGuard: React.FC<{ children: React.ReactNode; requireAdmin?: boolean }> = ({
  children,
  requireAdmin = false,
}) => {
  const { isAuthenticated, isLoading, isAdmin, isOwner } = useAuth();
  if (isLoading) {
    return (
      <div className="min-h-dvh flex items-center justify-center sf-ambient-bg">
        <LoadingSpinner label="Đang xác thực phiên đăng nhập..." />
      </div>
    );
  }
  if (!isAuthenticated) {
    return <Navigate to="/login" replace />;
  }
  if (requireAdmin && !isAdmin) {
    return <Navigate to={isOwner ? '/owner' : '/owner/claims'} replace />;
  }
  return <>{children}</>;
};

const FallbackRedirect: React.FC = () => {
  const { isAuthenticated, isLoading, isAdmin, isOwner } = useAuth();
  if (isLoading) {
    return (
      <div className="min-h-dvh flex items-center justify-center sf-ambient-bg">
        <LoadingSpinner label="Đang xác thực phiên đăng nhập..." />
      </div>
    );
  }
  if (!isAuthenticated) return <Navigate to="/login" replace />;
  if (isAdmin) return <Navigate to="/" replace />;
  return <Navigate to={isOwner ? '/owner' : '/owner/claims'} replace />;
};

export function App() {
  return (
    <ThemeProvider>
      <ToastProvider>
        <AppErrorBoundary>
          <AuthProvider>
            <BrowserRouter>
              <Suspense
                fallback={
                  <div className="min-h-dvh flex items-center justify-center sf-ambient-bg">
                    <LoadingSpinner label="Đang tải ứng dụng..." />
                  </div>
                }
              >
                <Routes>
                  <Route path="/login" element={<LoginPage />} />

                  {/* Cổng Quản Trị Admin */}
                  <Route
                    path="/"
                    element={
                      <AuthGuard requireAdmin>
                        <AdminLayout />
                      </AuthGuard>
                    }
                  >
                    <Route
                      index
                      element={
                        <Suspense fallback={<RouteFallback />}>
                          <DashboardPage />
                        </Suspense>
                      }
                    />
                    <Route
                      path="suggestions"
                      element={
                        <Suspense fallback={<RouteFallback />}>
                          <SuggestionsPage />
                        </Suspense>
                      }
                    />
                    <Route
                      path="claims"
                      element={
                        <Suspense fallback={<RouteFallback />}>
                          <ClaimsPage />
                        </Suspense>
                      }
                    />
                    <Route
                      path="reports"
                      element={
                        <Suspense fallback={<RouteFallback />}>
                          <ReportsPage />
                        </Suspense>
                      }
                    />
                    <Route
                      path="promotions"
                      element={
                        <Suspense fallback={<RouteFallback />}>
                          <PromotionsPage />
                        </Suspense>
                      }
                    />
                    <Route
                      path="users"
                      element={
                        <Suspense fallback={<RouteFallback />}>
                          <UsersPage />
                        </Suspense>
                      }
                    />
                    <Route
                      path="places"
                      element={
                        <Suspense fallback={<RouteFallback />}>
                          <PlacesPage />
                        </Suspense>
                      }
                    />
                    <Route
                      path="reviews"
                      element={
                        <Suspense fallback={<RouteFallback />}>
                          <ReviewsPage />
                        </Suspense>
                      }
                    />
                    <Route
                      path="community"
                      element={
                        <Suspense fallback={<RouteFallback />}>
                          <CommunityPage />
                        </Suspense>
                      }
                    />
                    <Route
                      path="master-data"
                      element={
                        <Suspense fallback={<RouteFallback />}>
                          <MasterDataPage />
                        </Suspense>
                      }
                    />
                    <Route
                      path="notifications"
                      element={
                        <Suspense fallback={<RouteFallback />}>
                          <NotificationsPage />
                        </Suspense>
                      }
                    />
                  </Route>

                  {/* Cổng Chủ Quán (Owner Portal) */}
                  <Route
                    path="/owner"
                    element={
                      <AuthGuard>
                        <OwnerLayout />
                      </AuthGuard>
                    }
                  >
                    <Route
                      index
                      element={
                        <Suspense fallback={<RouteFallback />}>
                          <OwnerDashboardPage />
                        </Suspense>
                      }
                    />
                    <Route
                      path="place"
                      element={
                        <Suspense fallback={<RouteFallback />}>
                          <OwnerPlacePage />
                        </Suspense>
                      }
                    />
                    <Route
                      path="menu"
                      element={
                        <Suspense fallback={<RouteFallback />}>
                          <OwnerMenuPage />
                        </Suspense>
                      }
                    />
                    <Route
                      path="promotions"
                      element={
                        <Suspense fallback={<RouteFallback />}>
                          <OwnerPromotionsPage />
                        </Suspense>
                      }
                    />
                    <Route
                      path="reviews"
                      element={
                        <Suspense fallback={<RouteFallback />}>
                          <OwnerReviewsPage />
                        </Suspense>
                      }
                    />
                    <Route
                      path="claims"
                      element={
                        <Suspense fallback={<RouteFallback />}>
                          <OwnerClaimsProfilePage />
                        </Suspense>
                      }
                    />
                  </Route>

                  <Route path="*" element={<FallbackRedirect />} />
                </Routes>
              </Suspense>
              <ThemeColorPickerModal />
            </BrowserRouter>
          </AuthProvider>
        </AppErrorBoundary>
      </ToastProvider>
    </ThemeProvider>
  );
}

export default App;
