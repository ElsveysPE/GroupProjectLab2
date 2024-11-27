import React, { useState, useEffect } from 'react';
import api from '../../services/api';

const UserForm = ({ user, onSave, onCancel }) => {
  const [form, setForm] = useState({
    name: '',
    email: '',
    role: 'USER',
    specialization: ''
  });
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    if (user) {
      setForm({
        id: user.id,
        name: user.name || '',
        email: user.email || '',
        role: user.role || 'USER',
        specialization: user.specialization || ''
      });
    }
  }, [user]);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    try {
      if (user) {
        await api.put(`/users/${user.id}`, form);
      }
      onSave();
    } catch (error) {
      console.error('Failed to save user:', error);
    }
    setLoading(false);
  };

  return (
    <form onSubmit={handleSubmit} className="form">
      <h2>{user ? 'Edit User' : 'New User'}</h2>

      <input
        type="text"
        placeholder="Name"
        value={form.name}
        onChange={(e) => setForm({ ...form, name: e.target.value })}
        required
        disabled={loading}
      />

      <input
        type="email"
        placeholder="Email"
        value={form.email}
        onChange={(e) => setForm({ ...form, email: e.target.value })}
        required
        disabled={loading}
      />

      <select
        value={form.role}
        onChange={(e) => setForm({ ...form, role: e.target.value })}
        required
        disabled={loading}
      >
        <option value="USER">User</option>
        <option value="TEAMLEAD">Team Lead</option>
        <option value="ADMIN">Admin</option>
      </select>

      <input
        type="text"
        placeholder="Specialization"
        value={form.specialization}
        onChange={(e) => setForm({ ...form, specialization: e.target.value })}
        required
        disabled={loading}
      />

      <div>
        <button type="submit" className="btn" disabled={loading}>
          {loading ? 'Saving...' : 'Save'}
        </button>
        <button type="button" onClick={onCancel} className="btn-cancel" disabled={loading}>
          Cancel
        </button>
      </div>
    </form>
  );
};

export default UserForm;
