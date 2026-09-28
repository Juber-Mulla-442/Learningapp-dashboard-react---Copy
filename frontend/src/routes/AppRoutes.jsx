import React from 'react';
import { Routes, Route, Navigate } from 'react-router-dom';
import CourseList from '../components/courses/CourseList';
import LessonPlayer from '../components/lessons/LessonPlayer';
import Dashboard from '../components/dashboard/Dashboard';
import Login from '../components/auth/Login';
import Register from '../components/auth/Register';
import Profile from '../components/profile/Profile';
import Navbar from '../components/common/Navbar';
import AuthenticatedLayout from '../components/common/AuthenticatedLayout';
import AuthenticatedSectionPage from '../components/common/AuthenticatedSectionPage';
import LearnPage from '../components/learn/LearnPage';
import NooraniQaidaPage from '../components/learn/NooraniQaidaPage';
import QaidaLessonPage from '../components/learn/QaidaLessonPage';
import AdminQaidaPage from '../components/admin/AdminQaidaPage';
import AdminRoute from '../components/common/AdminRoute';
import HomePage from '../components/public/HomePage';
import AboutPage from '../components/public/AboutPage';

const AppRoutes = () => {
  return (
    <>
      <Navbar />
      <Routes>
        <Route path="/" element={<HomePage />} />
        <Route path="/learn" element={<AuthenticatedLayout><LearnPage /></AuthenticatedLayout>} />
        <Route path="/learn/noorani-qaida" element={<AuthenticatedLayout><NooraniQaidaPage /></AuthenticatedLayout>} />
        <Route path="/learn/noorani-qaida/:sectionId" element={<AuthenticatedLayout><NooraniQaidaPage /></AuthenticatedLayout>} />
        <Route path="/learn/noorani-qaida/:sectionId/lesson/:lessonId" element={<AuthenticatedLayout><QaidaLessonPage /></AuthenticatedLayout>} />
        <Route path="/courses" element={<AuthenticatedLayout><CourseList /></AuthenticatedLayout>} />
        <Route path="/login" element={<Login />} />
        <Route path="/register" element={<Register />} />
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
    </>
  );
};

export default AppRoutes;
