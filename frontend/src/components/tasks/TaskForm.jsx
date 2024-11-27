import React, { useEffect, useState } from "react";
import api from "../../services/api";

const TaskForm = ({ task, projects, userRole, onSave, onCancel }) => {
  const [form, setForm] = useState({
    name: '',
    description: '',
    status: 'TO_DO',
    projectId: '',
    deadline: '',
    deleted: false,
    assignments: []
  });
  const [users, setUsers] = useState([]);
  const [selectedUsers, setSelectedUsers] = useState([]);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    if (task) {
      setForm({
        id: task.id,
        name: task.name || '',
        description: task.description || '',
        status: task.status || 'TO_DO',
        projectId: task.projectId || '',
        deadline: task.deadline || '',
        deleted: task.deleted || false,
        assignments: task.assignments || []
      });
      // Extract user IDs from existing assignments
      if (task.assignments) {
        setSelectedUsers(task.assignments.filter(a => !a.deleted).map(a => a.user?.id).filter(Boolean));
      }
    }
    loadUsers();
  }, [task]);

  const loadUsers = async () => {
    try {
      const data = await api.get('/users');
      setUsers(data.filter(u => !u.deleted));
    } catch (error) {
      console.error('Failed to load users:', error);
    }
  };

  const handleUserSelect = (userId) => {
    const id = parseInt(userId);
    if (selectedUsers.includes(id)) {
      setSelectedUsers(selectedUsers.filter(u => u !== id));
    } else {
      setSelectedUsers([...selectedUsers, id]);
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    try {
      // Build assignments array from selected users
      const assignments = selectedUsers.map(userId => ({
        user: { id: userId },
        deleted: false
      }));

      const payload = {
        ...form,
        assignments
      };

      if (task) {
        await api.put(`/tasks/${task.id}`, payload);
      } else {
        await api.post('/tasks', payload);
      }
      onSave();
    } catch (error) {
      console.error('Failed to save task:', error);
    }
    setLoading(false);
  };

  return (
    <form onSubmit={handleSubmit} className="form">
      <h2>{task ? 'Edit Task' : 'New Task'}</h2>

      <input
        type="text"
        placeholder="Task Name"
        value={form.name}
        onChange={(e) => setForm({ ...form, name: e.target.value })}
        required
        disabled={loading}
      />

      <textarea
        placeholder="Description"
        value={form.description}
        onChange={(e) => setForm({ ...form, description: e.target.value })}
        required
        disabled={loading}
        rows={3}
      />

      <select
        value={form.status}
        onChange={(e) => setForm({ ...form, status: e.target.value })}
        required
        disabled={loading}
      >
        <option value="TO_DO">To Do</option>
        <option value="IN_PROGRESS">In Progress</option>
        <option value="DONE">Done</option>
      </select>

      <select
        value={form.projectId}
        onChange={(e) => setForm({ ...form, projectId: parseInt(e.target.value) })}
        required
        disabled={loading}
      >
        <option value="">Select Project</option>
        {projects.filter(p => !p.deleted).map(project => (
          <option key={project.id} value={project.id}>{project.name}</option>
        ))}
      </select>

      <input
        type="date"
        value={form.deadline}
        onChange={(e) => setForm({ ...form, deadline: e.target.value })}
        required
        disabled={loading}
      />

      <div>
        <h3>Assign Users</h3>
        <div style={{ 
          maxHeight: '150px', 
          overflowY: 'auto', 
          border: '1px solid #ddd', 
          borderRadius: '4px',
          padding: '10px',
          marginBottom: '15px'
        }}>
          {users.length === 0 ? (
            <p style={{ color: '#7f8c8d', margin: 0 }}>No users available</p>
          ) : (
            users.map(user => (
              <label key={user.id} style={{ 
                display: 'flex', 
                alignItems: 'center', 
                gap: '8px',
                padding: '5px 0',
                cursor: 'pointer'
              }}>
                <input
                  type="checkbox"
                  checked={selectedUsers.includes(user.id)}
                  onChange={() => handleUserSelect(user.id)}
                  disabled={loading}
                />
                <span>{user.name} ({user.specialization})</span>
              </label>
            ))
          )}
        </div>
        {selectedUsers.length > 0 && (
          <p style={{ fontSize: '12px', color: '#7f8c8d' }}>
            Selected: {selectedUsers.length} user(s)
          </p>
        )}
      </div>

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

export default TaskForm;
