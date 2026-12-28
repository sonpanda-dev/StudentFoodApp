import React, { Suspense, lazy } from 'react';
import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';
import { AuthProvider, useAuth } from './context/AuthContext';
import { ThemeProvider } from './context/ThemeContext';
import { StudentProvider } from './context/StudentContext';
import { AdminLayout } from './components/AdminLayout';
import { OwnerLayout } from './components/OwnerLayout';
import { StudentLayout } from './components/student/StudentLayout';
import { ThemeColorPickerModal } from './components/ThemeColorPickerModal';
import { AdminCard, LoadingSpinner, ToastProvider } from './components/UiPrimitives';

// Lazy-loaded pages for optimal route-level code splitting
const LoginPage = lazy(() =>
  import('./pages/LoginPage').then((m) => ({ default: m.LoginPage }))
);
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
const UsersPage = lazy(() =>
  import('./pages/UsersPage').then((m) => ({ default: m.UsersPage }))
);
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

// Owner Portal Pages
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

// Student Web App Pages
const StudentHomePage = lazy(() =>
  import('./pages/student/StudentHomePage').then((m) => ({ default: m.StudentHomePage }))
);
const StudentExplorePage = lazy(() =>
  import('./pages/student/StudentExplorePage').then((m) => ({ default: m.StudentExplorePage }))
);
const StudentComparePage = lazy(() =>
  import('./pages/student/StudentComparePage').then((m) => ({ default: m.StudentComparePage }))
);
const StudentNearbyPage = lazy(() =>
  import('./pages/student/StudentNearbyPage').then((m) => ({ default: m.StudentNearbyPage }))
);
const StudentPlaceDetailPage = lazy(() =>
  import('./pages/student/StudentPlaceDetailPage').then((m) => ({
    default: m.StudentPlaceDetailPage,
  }))
);
const StudentWeatherPage = lazy(() =>
  import('./pages/student/StudentWeatherPage').then((m) => ({ default: m.StudentWeatherPage }))
);
const StudentLeaderboardPage = lazy(() =>
  import('./pages/student/StudentLeaderboardPage').then((m) => ({
    default: m.StudentLeaderboardPage,
  }))
);
const StudentCommunityPage = lazy(() =>
  import('./pages/student/StudentCommunityPage').then((m) => ({ default: m.StudentCommunityPage }))
);
const StudentChatPage = lazy(() =>
  import('./pages/student/StudentChatPage').then((m) => ({ default: m.StudentChatPage }))
);
const StudentSavedPage = lazy(() =>
  import('./pages/student/StudentSavedPage').then((m) => ({ default: m.StudentSavedPage }))
);
const StudentNotificationsPage = lazy(() =>
  import('./pages/student/StudentNotificationsPage').then((m) => ({
    default: m.StudentNotificationsPage,
  }))
);
const StudentProfilePage = lazy(() =>
  import('./pages/student/StudentProfilePage').then((m) => ({ default: m.StudentProfilePage }))
);
const StudentPublicProfilePage = lazy(() =>
  import('./pages/student/StudentPublicProfilePage').then((m) => ({
    default: m.StudentPublicProfilePage,
  }))
);
const StudentSuggestPlacePage = lazy(() =>
  import('./pages/student/StudentSuggestPlacePage').then((m) => ({
    default: m.StudentSuggestPlacePage,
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

const AuthGuard: React.FC<{
  children: React.ReactNode;
  requireAdmin?: boolean;
  requireOwner?: boolean;
}> = ({ children, requireAdmin = false, requireOwner = false }) => {
  const { isAuthenticated, isLoading, isAdmin, isOwner } = useAuth();
  if (isLoading) {
    return (
      <div className="min-h-dvh flex items-center justify-center sf-ambient-bg">
        <LoadingSpinner label="Đang xác thực phiên đăng nhập..." />
      </div>
    );
  }
  if (!isAuthenticated) {
    // Unauthenticated visitors opening "/" land directly on Student Web (Guest browsing)
    return <Navigate to={requireAdmin ? '/student' : '/login'} replace />;
  }
  if (requireAdmin && !isAdmin) {
    return <Navigate to={isOwner ? '/owner' : '/student'} replace />;
  }
  if (requireOwner && !isOwner && !isAdmin) {
    return <Navigate to="/student" replace />;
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
  if (!isAuthenticated) return <Navigate to="/student" replace />;
  if (isAdmin) return <Navigate to="/" replace />;
  if (isOwner) return <Navigate to="/owner" replace />;
  return <Navigate to="/student" replace />;
};

export function App() {
  return (
    <ThemeProvider>
      <ToastProvider>
        <AppErrorBoundary>
          <AuthProvider>
            <StudentProvider>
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

                    {/* Ứng dụng Web cho Sinh viên (Hỗ trợ cả Khách & Tài khoản) */}
                    <Route path="/student" element={<StudentLayout />}>
                      <Route
                        index
                        element={
                          <Suspense fallback={<RouteFallback />}>
                            <StudentHomePage />
                          </Suspense>
                        }
                      />
                      <Route
                        path="explore"
                        element={
                          <Suspense fallback={<RouteFallback />}>
                            <StudentExplorePage />
                          </Suspense>
                        }
                      />
                      <Route
                        path="nearby"
                        element={
                          <Suspense fallback={<RouteFallback />}>
                            <StudentNearbyPage />
                          </Suspense>
                        }
                      />
                      <Route
                        path="compare"
                        element={
                          <Suspense fallback={<RouteFallback />}>
                            <StudentComparePage />
                          </Suspense>
                        }
                      />
                      <Route
                        path="place/:placeId"
                        element={
                          <Suspense fallback={<RouteFallback />}>
                            <StudentPlaceDetailPage />
                          </Suspense>
                        }
                      />
                      <Route
                        path="weather"
                        element={
                          <Suspense fallback={<RouteFallback />}>
                            <StudentWeatherPage />
                          </Suspense>
                        }
                      />
                      <Route
                        path="leaderboard"
                        element={
                          <Suspense fallback={<RouteFallback />}>
                            <StudentLeaderboardPage />
                          </Suspense>
                        }
                      />
                      <Route
                        path="community"
                        element={
                          <Suspense fallback={<RouteFallback />}>
                            <StudentCommunityPage />
                          </Suspense>
                        }
                      />
                      <Route
                        path="chat"
                        element={
                          <Suspense fallback={<RouteFallback />}>
                            <StudentChatPage />
                          </Suspense>
                        }
                      />
                      <Route
                        path="saved"
                        element={
                          <Suspense fallback={<RouteFallback />}>
                            <StudentSavedPage />
                          </Suspense>
                        }
                      />
                      <Route
                        path="notifications"
                        element={
                          <Suspense fallback={<RouteFallback />}>
                            <StudentNotificationsPage />
                          </Suspense>
                        }
                      />
                      <Route
                        path="profile"
                        element={
                          <Suspense fallback={<RouteFallback />}>
                            <StudentProfilePage />
                          </Suspense>
                        }
                      />
                      <Route
                        path="user/:userId"
                        element={
                          <Suspense fallback={<RouteFallback />}>
                            <StudentPublicProfilePage />
                          </Suspense>
                        }
                      />
                      <Route
                        path="suggest-place"
                        element={
                          <Suspense fallback={<RouteFallback />}>
                            <StudentSuggestPlacePage />
                          </Suspense>
                        }
                      />
                    </Route>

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
                        <AuthGuard requireOwner>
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
            </StudentProvider>
          </AuthProvider>
        </AppErrorBoundary>
      </ToastProvider>
    </ThemeProvider>
  );
}

export default App;
