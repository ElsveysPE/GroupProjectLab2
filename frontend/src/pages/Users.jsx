import React, { useState, useEffect } from 'react';
import api from '../services/api';
import UserList from '../components/users/UserList';
import UserForm from '../components/users/UserForm';

const Users = () => {
  const [users, setUsers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [showForm, setShowForm] = useState(false);
  const [editingUser, setEditingUser] = useState(null);
  const [showDeleted, setShowDeleted] = useState(false);

  useEffect(() => {
    loadUsers();
  }, []);

  const loadUsers = async () => {
    setLoading(true);
    try {
      const data = await api.get('/users');
      setUsers(data);
    } catch (error) {
      console.error('Failed to load users:', error);
    }
    setLoading(false);
  };

  const deleteUser = async (id) => {
    if (!confirm('Delete this user?')) return;
    try {
      await api.delete(`/users/${id}`);
      loadUsers();
    } catch (error) {
      console.error('Failed to delete user:', error);
    }
  };

  const restoreUser = async (id) => {
    try {
      await api.put(`/users/${id}/restore`);
      loadUsers();
    } catch (error) {
      console.error('Failed to restore user:', error);
    }
  };

  if (loading) return <div className="loading">Loading users...</div>;

  return (
    <div>
      <div className="page-header">
        <h1>Users</h1>
        <div>
          <label className="checkbox-label">
            <input
              type="checkbox"
              checked={showDeleted}
              onChange={(e) => setShowDeleted(e.target.checked)}
            />
            Show deleted
          </label>
          <button onClick={() => setShowForm(true)} className="btn">Edit User</button>
        </div>
      </div>

      {showForm && (
        <UserForm
          user={editingUser}
          onSave={() => {
            setShowForm(false);
            setEditingUser(null);
            loadUsers();
          }}
          onCancel={() => {
            setShowForm(false);
            setEditingUser(null);
          }}
        />
      )}

      <UserList
        users={users}
        showDeleted={showDeleted}
        userRole="ADMIN"
        onEdit={(user) => {
          setEditingUser(user);
          setShowForm(true);
        }}
        onDelete={deleteUser}
        onRestore={restoreUser}
      />
    </div>
  );
};

export default Users;
