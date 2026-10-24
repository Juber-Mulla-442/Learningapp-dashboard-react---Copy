import React, { Suspense, lazy } from 'react';
import { Routes, Route, Navigate } from 'react-router-dom';
import Navbar from '../components/common/Navbar';
import AuthenticatedLayout from '../components/common/AuthenticatedLayout';
import AuthenticatedSectionPage from '../components/common/AuthenticatedSectionPage';
import AdminRoute from '../components/common/AdminRoute';
import RouteFallback from '../components/common/RouteFallback';
import HomePage from '../components/public/HomePage';

// The route screens are fetched the first time they are visited, so the first
// paint of the application only carries the code the landing page needs. The
// home page itself is kept in the main bundle on purpose: it is the first
// thing a visitor sees, and a loading spinner in place of it would be a
// regression rather than an improvement.
//
// The layout pieces (the navigation bar, the protected-route wrapper and the
// small shared section page) stay in the main bundle as well. They are needed
// on almost every screen, so splitting them off would only add a round trip.
const CourseList = lazy(() => import('../components/courses/CourseList'));
const LessonPlayer = lazy(() => import('../components/lessons/LessonPlayer'));
const Dashboard = lazy(() => import('../components/dashboard/Dashboard'));
const Login = lazy(() => import('../components/auth/Login'));
const Register = lazy(() => import('../components/auth/Register'));
const ForgotPassword = lazy(() => import('../components/auth/ForgotPassword'));
const ResetPassword = lazy(() => import('../components/auth/ResetPassword'));
const Profile = lazy(() => import('../components/profile/Profile'));
const LearnPage = lazy(() => import('../components/learn/LearnPage'));
const NooraniQaidaPage = lazy(() => import('../components/learn/NooraniQaidaPage'));
const QaidaLessonPage = lazy(() => import('../components/learn/QaidaLessonPage'));
const AdminQaidaPage = lazy(() => import('../components/admin/AdminQaidaPage'));
const AboutPage = lazy(() => import('../components/public/AboutPage'));

const AppRoutes = () => {
  return (
    <>
      <Navbar />
      {/* One boundary around the routes covers every lazily loaded screen,
          including the ones nested inside `AuthenticatedLayout`. The navigation
          bar sits outside it, so it stays on screen while a screen loads. */}
      <Suspense fallback={<RouteFallback />}>
        <Routes>
          <Route path="/" element={<HomePage />} />
          <Route path="/learn" element={<AuthenticatedLayout><LearnPage /></AuthenticatedLayout>} />
          <Route path="/learn/noorani-qaida" element={<AuthenticatedLayout><NooraniQaidaPage /></AuthenticatedLayout>} />
          <Route path="/learn/noorani-qaida/:sectionId" element={<AuthenticatedLayout><NooraniQaidaPage /></AuthenticatedLayout>} />
          <Route path="/learn/noorani-qaida/:sectionId/lesson/:lessonId" element={<AuthenticatedLayout><QaidaLessonPage /></AuthenticatedLayout>} />
          <Route path="/courses" element={<AuthenticatedLayout><CourseList /></AuthenticatedLayout>} />
          <Route path="/login" element={<Login />} />
          <Route path="/register" element={<Register />} />
          <Route path="/forgot-password" element={<ForgotPassword />} />
          <Route path="/reset-password" element={<ResetPassword />} />
          <Route path="/dashboard" element={<AuthenticatedLayout><Dashboard /></AuthenticatedLayout>} />
          <Route path="/lesson" element={<AuthenticatedLayout><LessonPlayer /></AuthenticatedLayout>} />
          <Route path="/about" element={<AboutPage />} />
          <Route path="/profile" element={<AuthenticatedLayout><Profile /></AuthenticatedLayout>} />
          <Route path="/coach" element={<AuthenticatedLayout><AuthenticatedSectionPage title="Coach" /></AuthenticatedLayout>} />
          <Route path="/discover" element={<AuthenticatedLayout><AuthenticatedSectionPage title="Discover" /></AuthenticatedLayout>} />
          <Route path="/progress" element={<AuthenticatedLayout><AuthenticatedSectionPage title="Progress" /></AuthenticatedLayout>} />
          <Route path="/admin/qaida" element={<AuthenticatedLayout><AdminRoute><AdminQaidaPage /></AdminRoute></AuthenticatedLayout>} />
          <Route path="*" element={<Navigate to="/dashboard" replace />} />
        </Routes>
      </Suspense>
    </>
  );
};

export default AppRoutes;
