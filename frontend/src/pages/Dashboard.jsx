import React, { useState, useEffect } from 'react';
import api from '../services/api';

const Dashboard = ({ userRole, userProfile }) => {
  const [stats, setStats] = useState({});
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    loadDashboardData();
  }, [userRole]);

  const loadDashboardData = async () => {
    setLoading(true);
    try {
      const data = {};

      if (userRole === 'ADMIN') {
        const [users, projects, tasks] = await Promise.all([
          api.get('/users'),
          api.get('/projects'),
          api.get('/tasks')
        ]);
        data.totalUsers = users.filter(u => !u.deleted).length;
        data.totalProjects = projects.filter(p => !p.deleted).length;
        data.totalTasks = tasks.filter(t => !t.deleted).length;
        data.activeProjects = projects.filter(p => p.statusProject === 'ACTIVE' && !p.deleted).length;
      } else if (userRole === 'TEAMLEAD') {
        const projects = await api.get('/projects/mine');
        data.myProjects = projects.length;
        data.activeProjects = projects.filter(p => p.statusProject === 'ACTIVE').length;

        if (projects.length > 0) {
          const allTasks = await Promise.all(
            projects.map(p => api.get(`/tasks/project/${p.id}`))
          );
          const tasks = allTasks.flat();
          data.totalTasks = tasks.length;
          data.doneTasks = tasks.filter(t => t.status === 'DONE').length;
        } else {
          data.totalTasks = 0;
          data.doneTasks = 0;
        }
      } else {
        // USER - get their task count and profile data
        try {
          const [profileData, userTasks] = await Promise.all([
            api.get('/profile/me'),
            api.get('/profile/me/tasks')
          ]);
          data.myTasks = userTasks.length || 0;
          data.doneTasks = userTasks.filter(t => t.status === 'DONE').length || 0;
          data.specialization = profileData.specialization || 'N/A';
        } catch (error) {
          console.error('Failed to load user data:', error);
          data.myTasks = 0;
          data.doneTasks = 0;
          data.specialization = userProfile?.specialization || 'N/A';
        }
      }

      setStats(data);
    } catch (error) {
      console.error('Failed to load dashboard data:', error);
    }
    setLoading(false);
  };

  if (loading) return <div className="loading">Loading dashboard...</div>;

  return (
    <div>
      <h1>Dashboard</h1>
      <div className="stats">
        {userRole === 'ADMIN' && (
          <>
            <div className="stat-card">
              <h3>Total Users</h3>
              <div className="stat-number">{stats.totalUsers || 0}</div>
            </div>
            <div className="stat-card">
              <h3>Total Projects</h3>
              <div className="stat-number">{stats.totalProjects || 0}</div>
            </div>
            <div className="stat-card">
              <h3>Active Projects</h3>
              <div className="stat-number">{stats.activeProjects || 0}</div>
            </div>
            <div className="stat-card">
              <h3>Total Tasks</h3>
              <div className="stat-number">{stats.totalTasks || 0}</div>
            </div>
          </>
        )}

        {userRole === 'TEAMLEAD' && (
          <>
            <div className="stat-card">
              <h3>My Projects</h3>
              <div className="stat-number">{stats.myProjects || 0}</div>
            </div>
            <div className="stat-card">
              <h3>Active Projects</h3>
              <div className="stat-number">{stats.activeProjects || 0}</div>
            </div>
            <div className="stat-card">
              <h3>Total Tasks</h3>
              <div className="stat-number">{stats.totalTasks || 0}</div>
            </div>
            <div className="stat-card">
              <h3>Completed Tasks</h3>
              <div className="stat-number">{stats.doneTasks || 0}</div>
            </div>
          </>
        )}

        {userRole === 'USER' && (
          <>
            <div className="stat-card">
              <h3>My Tasks</h3>
              <div className="stat-number">{stats.myTasks || 0}</div>
            </div>
            <div className="stat-card">
              <h3>Completed</h3>
              <div className="stat-number">{stats.doneTasks || 0}</div>
            </div>
            <div className="stat-card">
              <h3>Specialization</h3>
              <div className="stat-text">{stats.specialization}</div>
            </div>
          </>
        )}
      </div>
    </div>
  );
};

export default Dashboard;
