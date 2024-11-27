import React, { useState, useEffect } from 'react';
import api from '../../services/api';

const ProjectForm = ({ project, userRole, onSave, onCancel }) => {
  const [form, setForm] = useState({
    name: '',
    description: '',
    statusProject: 'ACTIVE',
    deadline: '',
    teamlead: null
  });
  const [users, setUsers] = useState([]);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    if (project) {
      setForm({
        ...project,
        deadline: project.deadline || '',
        teamlead: project.teamlead || null
      });
    }
    if (userRole === 'ADMIN') {
      loadUsers();
    }
  }, [project, userRole]);

  const loadUsers = async () => {
    try {
      const data = await api.get('/users');
      setUsers(data.filter(u => (u.role === 'TEAMLEAD' || u.role === 'ADMIN') && !u.deleted));
    } catch (error) {
      console.error('Failed to load users:', error);
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    try {
      if (project) {
        await api.put(`/projects/${project.id}`, form);
      } else {
        await api.post('/projects', form);
      }
      onSave();
    } catch (error) {
      console.error('Failed to save project:', error);
    }
    setLoading(false);
  };

  return (
    <form onSubmit={handleSubmit} className="form">
      <h2>{project ? 'Edit Project' : 'New Project'}</h2>

      <input
        type="text"
        placeholder="Project Name"
        value={form.name}
        onChange={(e) => setForm({...form, name: e.target.value})}
        required
        disabled={loading}
      />

      <input
        type="text"
        placeholder="Description"
        value={form.description}
        onChange={(e) => setForm({...form, description: e.target.value})}
        required
        disabled={loading}
      />

      <select
        value={form.statusProject}
        onChange={(e) => setForm({...form, statusProject: e.target.value})}
        required
        disabled={loading}
      >
        <option value="ACTIVE">Active</option>
        <option value="COMPLETED">Completed</option>
      </select>

      <input
        type="date"
        value={form.deadline}
        onChange={(e) => setForm({...form, deadline: e.target.value})}
        required
        disabled={loading}
      />

      {userRole === 'ADMIN' && (
        <select
          value={form.teamlead?.id || ''}
          onChange={(e) => {
            const user = users.find(u => u.id === parseInt(e.target.value));
            setForm({...form, teamlead: user});
          }}
          required
          disabled={loading}
        >
          <option value="">Select Team Lead</option>
          {users.map(user => (
            <option key={user.id} value={user.id}>{user.name}</option>
          ))}
        </select>
      )}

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

export default ProjectForm;
