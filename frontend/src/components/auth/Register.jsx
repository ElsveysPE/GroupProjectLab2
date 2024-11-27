import React, { useState } from 'react';
import api from '../../services/api';

const Register = ({ onLogin, error }) => {
  const [form, setForm] = useState({
    username: '', email: '', alias: '', password: '', specialization: ''
  });
  const [loading, setLoading] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    try {
      await api.post('/auth/register', form);
      onLogin('Registration successful! Please login.');
    } catch (err) {
      onLogin('Registration failed');
    }
    setLoading(false);
  };

  return (
    <div className="auth-container">
      <form className="auth-form" onSubmit={handleSubmit}>
        <h2>Register</h2>
        {error && <div className="error">{error}</div>}
        <input
          type="text"
          placeholder="Username"
          value={form.username}
          onChange={(e) => setForm({...form, username: e.target.value})}
          required
          disabled={loading}
        />
        <input
          type="email"
          placeholder="Email"
          value={form.email}
          onChange={(e) => setForm({...form, email: e.target.value})}
          required
          disabled={loading}
        />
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
        <input
          type="text"
          placeholder="Specialization"
          value={form.specialization}
          onChange={(e) => setForm({...form, specialization: e.target.value})}
          required
          disabled={loading}
        />
        <button type="submit" disabled={loading}>
          {loading ? 'Registering...' : 'Register'}
        </button>
        <p>Already have an account? <span onClick={() => onLogin('')}>Login</span></p>
      </form>
    </div>
  );
};

export default Register;
