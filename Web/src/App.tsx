import React from 'react';
import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';
import { AuthProvider, useAuth } from './context/AuthContext';
import { ThemeProvider } from './context/ThemeContext';
import { ThemeColorPickerModal } from './components/ThemeColorPickerModal';
import { AdminLayout } from './components/AdminLayout';
import { OwnerLayout } from './components/OwnerLayout';
import { LoginPage } from './pages/LoginPage';
import { DashboardPage } from './pages/DashboardPage';
import { SuggestionsPage } from './pages/SuggestionsPage';
import { ClaimsPage } from './pages/ClaimsPage';
import { ReportsPage } from './pages/ReportsPage';
import { PromotionsPage } from './pages/PromotionsPage';
import { UsersPage } from './pages/UsersPage';
import { PlacesPage } from './pages/PlacesPage';
import { ReviewsPage } from './pages/ReviewsPage';
import { CommunityPage } from './pages/CommunityPage';
import { MasterDataPage } from './pages/MasterDataPage';
import { NotificationsPage } from './pages/NotificationsPage';
import { OwnerDashboardPage } from './pages/owner/OwnerDashboardPage';
import { OwnerPlacePage } from './pages/owner/OwnerPlacePage';
import { OwnerMenuPage } from './pages/owner/OwnerMenuPage';
import { OwnerPromotionsPage } from './pages/owner/OwnerPromotionsPage';
import { OwnerReviewsPage } from './pages/owner/OwnerReviewsPage';
import { OwnerClaimsProfilePage } from './pages/owner/OwnerClaimsProfilePage';
import { LoadingSpinner } from './components/UiPrimitives';

const AuthGuard: React.FC<{ children: React.ReactNode; requireAdmin?: boolean }> = ({
  children,
  requireAdmin = false,
}) => {
  const { isAuthenticated, isLoading, isAdmin, isOwner } = useAuth();
  if (isLoading) {
    return (
      <div className="min-h-screen flex items-center justify-center sf-ambient-bg">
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
  const { isAuthenticated, isAdmin, isOwner } = useAuth();
  if (!isAuthenticated) return <Navigate to="/login" replace />;
  if (isAdmin) return <Navigate to="/" replace />;
  return <Navigate to={isOwner ? '/owner' : '/owner/claims'} replace />;
};

export function App() {
  return (
    <ThemeProvider>
      <AuthProvider>
        <BrowserRouter>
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
              <Route index element={<DashboardPage />} />
              <Route path="suggestions" element={<SuggestionsPage />} />
              <Route path="claims" element={<ClaimsPage />} />
              <Route path="reports" element={<ReportsPage />} />
              <Route path="promotions" element={<PromotionsPage />} />
              <Route path="users" element={<UsersPage />} />
              <Route path="places" element={<PlacesPage />} />
              <Route path="reviews" element={<ReviewsPage />} />
              <Route path="community" element={<CommunityPage />} />
              <Route path="master-data" element={<MasterDataPage />} />
              <Route path="notifications" element={<NotificationsPage />} />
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
              <Route index element={<OwnerDashboardPage />} />
              <Route path="place" element={<OwnerPlacePage />} />
              <Route path="menu" element={<OwnerMenuPage />} />
              <Route path="promotions" element={<OwnerPromotionsPage />} />
              <Route path="reviews" element={<OwnerReviewsPage />} />
              <Route path="claims" element={<OwnerClaimsProfilePage />} />
            </Route>

            <Route path="*" element={<FallbackRedirect />} />
          </Routes>
          <ThemeColorPickerModal />
        </BrowserRouter>
      </AuthProvider>
    </ThemeProvider>
  );
}

export default App;
