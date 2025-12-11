import React, { useEffect, useState } from 'react';
import './App.css';
import Login from './components/Login';
import Register from './components/Register';
import MainApp from './components/MainApp';
import { setAuthToken, clearAuthToken } from './apiClient';

function App() {
  const [isAuthenticated, setIsAuthenticated] = useState(false);
  const [showRegister, setShowRegister] = useState(false);
  const [user, setUser] = useState(null);

  useEffect(() => {
    const saved = localStorage.getItem('authToken');
    const username = localStorage.getItem('authUsername');
    if (saved) {
      setAuthToken(saved);
      setIsAuthenticated(true);
      setUser(username || 'user');
    }
  }, []);

  const handleLogin = (credentials) => {
    if (credentials?.token) {
      localStorage.setItem('authToken', credentials.token);
      localStorage.setItem('authUsername', credentials.username);
      setAuthToken(credentials.token);
      setUser(credentials.username || 'user');
      setIsAuthenticated(true);
    }
  };

  const handleRegister = (userData) => {
    if (userData?.token) {
      localStorage.setItem('authToken', userData.token);
      localStorage.setItem('authUsername', userData.username);
      setAuthToken(userData.token);
      setUser(userData.username || 'user');
      setIsAuthenticated(true);
    }
  };

  const handleLogout = () => {
    localStorage.removeItem('authToken');
    localStorage.removeItem('authUsername');
    clearAuthToken();
    setUser(null);
    setIsAuthenticated(false);
  };

  if (isAuthenticated) {
    return (
      <div className="App">
        <MainApp username={user} onLogout={handleLogout} />
      </div>
    );
  }

  return (
    <div className="App">
      {showRegister ? (
        <Register
          onRegister={handleRegister}
          onSwitchToLogin={() => setShowRegister(false)}
        />
      ) : (
        <Login
          onLogin={handleLogin}
          onSwitchToRegister={() => setShowRegister(true)}
        />
      )}
    </div>
  );
}

export default App;

