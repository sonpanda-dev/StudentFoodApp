import React from 'react';
import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';
import { AuthProvider, useAuth } from './context/AuthContext';
import { ThemeProvider } from './context/ThemeContext';
import { ThemeColorPickerModal } from './components/ThemeColorPickerModal';
import { AdminLayout } from './components/AdminLayout';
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
import { LoadingSpinner } from './components/UiPrimitives';

const ProtectedRoute: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const { isAuthenticated, isLoading } = useAuth();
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
  return <>{children}</>;
};

export function App() {
  return (
    <ThemeProvider>
      <AuthProvider>
        <BrowserRouter>
          <Routes>
            <Route path="/login" element={<LoginPage />} />
            <Route
              path="/"
              element={
                <ProtectedRoute>
                  <AdminLayout />
                </ProtectedRoute>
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
            <Route path="*" element={<Navigate to="/" replace />} />
          </Routes>
          <ThemeColorPickerModal />
        </BrowserRouter>
      </AuthProvider>
    </ThemeProvider>
  );
}

export default App;
