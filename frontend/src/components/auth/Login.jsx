import React, { useState } from 'react';
import api from '../../services/api';

const Login = ({ onSuccess, onRegister, error }) => {
  const [form, setForm] = useState({ alias: '', password: '' });
  const [loading, setLoading] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    try {
      const response = await api.post('/auth/login', form);
      localStorage.setItem('token', response.token);
      onSuccess(response.token);
    } catch (err) {
      onSuccess(null, 'Invalid credentials');
    }
    setLoading(false);
  };

  return (
    <div className="auth-container">
      <form className="auth-form" onSubmit={handleSubmit}>
        <h2>Login</h2>
        {error && <div className="error">{error}</div>}
        <input
          type="text"
          placeholder="Alias"
          value={form.alias}
          onChange={(e) => setForm({...form, alias: e.target.value})}
          required
          disabled={loading}
        />
        <input
          type="password"
          placeholder="Password"
          value={form.password}
          onChange={(e) => setForm({...form, password: e.target.value})}
          required
          disabled={loading}
        />
        <button type="submit" disabled={loading}>
          {loading ? 'Logging in...' : 'Login'}
        </button>
        <p>Don't have an account? <span onClick={onRegister}>Register</span></p>
      </form>
    </div>
  );
};

export default Login;
