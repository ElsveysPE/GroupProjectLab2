import React, { useState, useEffect } from 'react';
import api from './services/api';
import Login from './components/auth/Login';
import Register from './components/auth/Register';
import Dashboard from './pages/Dashboard';
import Profile from './pages/Profile';
import Projects from './pages/Projects';
import Tasks from './pages/Tasks';
import Users from './pages/Users';
import './App.css';

const App = () => {
  const [currentPage, setCurrentPage] = useState('login');
  const [token, setToken] = useState(localStorage.getItem('token'));
  const [userRole, setUserRole] = useState('');
  const [userProfile, setUserProfile] = useState(null);
  const [error, setError] = useState('');

  useEffect(() => {
    if (token) {
      try {
        const payload = JSON.parse(atob(token.split('.')[1]));
        setUserRole(payload.role);
        setCurrentPage('dashboard');
        loadUserProfile();
      } catch (err) {
        logout();
      }
    }
  }, [token]);

  const loadUserProfile = async () => {
    try {
      const data = await api.get('/profile/me');
      setUserProfile(data);
    } catch (error) {
      console.error('Failed to load profile:', error);
    }
  };

  const handleLogin = (newToken, loginError) => {
    if (newToken) {
      setToken(newToken);
      setError('');
    } else {
      setError(loginError || 'Login failed');
    }
  };

  const logout = () => {
    localStorage.removeItem('token');
    setToken(null);
    setCurrentPage('login');
    setUserRole('');
    setUserProfile(null);
  };

  const getMenuItems = () => {
    const items = [
      { key: 'dashboard', label: 'Dashboard', roles: ['ADMIN', 'TEAMLEAD', 'USER'] },
      { key: 'profile', label: 'Profile', roles: ['ADMIN', 'TEAMLEAD', 'USER'] },
      { key: 'projects', label: 'Projects', roles: ['ADMIN', 'TEAMLEAD'] },
      { key: 'tasks', label: 'Tasks', roles: ['ADMIN', 'TEAMLEAD', 'USER'] },
      { key: 'users', label: 'Users', roles: ['ADMIN'] }
    ];

    return items.filter(item => item.roles.includes(userRole));
  };

  if (!token) {
    return currentPage === 'login' ? (
      <Login
        onSuccess={handleLogin}
        onRegister={() => setCurrentPage('register')}
        error={error}
      />
    ) : (
      <Register
        onLogin={(message) => {
          setCurrentPage('login');
          setError(message);
        }}
        error={error}
      />
    );
  }

  return (
    <div className="app">
      <nav className="sidebar">
        <h2>Task Manager</h2>
        <ul>
          {getMenuItems().map(item => (
            <li
              key={item.key}
              className={currentPage === item.key ? 'active' : ''}
              onClick={() => setCurrentPage(item.key)}
            >
              {item.label}
            </li>
          ))}
          <li onClick={logout}>Logout</li>
        </ul>
      </nav>

      <main className="main-content">
        {currentPage === 'dashboard' && <Dashboard userRole={userRole} userProfile={userProfile} />}
        {currentPage === 'profile' && <Profile />}
        {currentPage === 'projects' && <Projects userRole={userRole} />}
        {currentPage === 'tasks' && <Tasks userRole={userRole} userProfile={userProfile} />}
        {currentPage === 'users' && <Users />}
      </main>
    </div>
  );
};

export default App;
