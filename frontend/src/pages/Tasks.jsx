import React, { useState, useEffect } from 'react';
import api from '../services/api';
import TaskList from '../components/tasks/TaskList';
import TaskForm from '../components/tasks/TaskForm';

const Tasks = ({ userRole, userProfile }) => {
  const [tasks, setTasks] = useState([]);
  const [projects, setProjects] = useState([]);
  const [loading, setLoading] = useState(true);
  const [showForm, setShowForm] = useState(false);
  const [editingTask, setEditingTask] = useState(null);
  const [showDeleted, setShowDeleted] = useState(false);
  const [filterProject, setFilterProject] = useState('');

  useEffect(() => {
    loadData();
  }, [userRole]);

  const loadData = async () => {
    setLoading(true);
    try {
      if (userRole === 'ADMIN') {
        const [tasksData, projectsData] = await Promise.all([
          api.get('/tasks'),
          api.get('/projects')
        ]);
        setTasks(tasksData);
        setProjects(projectsData);
      } else if (userRole === 'TEAMLEAD') {
        const projectsData = await api.get('/projects/mine');
        setProjects(projectsData);
        
        if (projectsData.length > 0) {
          const allTasks = await Promise.all(
            projectsData.map(p => api.get(`/tasks/project/${p.id}`))
          );
          setTasks(allTasks.flat());
        } else {
          setTasks([]);
        }
      } else {
        // USER - get their assigned tasks
        const tasksData = await api.get('/tasks/my-assignments');
        setTasks(tasksData);
        setProjects([]);
      }
    } catch (error) {
      console.error('Failed to load tasks:', error);
    }
    setLoading(false);
  };

  const deleteTask = async (id) => {
    if (!confirm('Delete this task?')) return;
    try {
      await api.delete(`/tasks/${id}`);
      loadData();
    } catch (error) {
      console.error('Failed to delete task:', error);
    }
  };

  const restoreTask = async (id) => {
    try {
      await api.put(`/tasks/${id}/restore`);
      loadData();
    } catch (error) {
      console.error('Failed to restore task:', error);
    }
  };

  const filteredTasks = filterProject 
    ? tasks.filter(t => t.projectId === parseInt(filterProject))
    : tasks;

  if (loading) return <div className="loading">Loading tasks...</div>;

  return (
    <div>
      <div className="page-header">
        <h1>Tasks</h1>
        <div>
          {projects.length > 0 && (
            <select 
              className="filter-select"
              value={filterProject} 
              onChange={(e) => setFilterProject(e.target.value)}
            >
              <option value="">All Projects</option>
              {projects.filter(p => !p.deleted).map(project => (
                <option key={project.id} value={project.id}>{project.name}</option>
              ))}
            </select>
          )}
          {userRole === 'ADMIN' && (
            <label className="checkbox-label">
              <input
                type="checkbox"
                checked={showDeleted}
                onChange={(e) => setShowDeleted(e.target.checked)}
              />
              Show deleted
            </label>
          )}
          {(userRole === 'ADMIN' || userRole === 'TEAMLEAD') && (
            <button onClick={() => setShowForm(true)} className="btn">New Task</button>
          )}
        </div>
      </div>

      {showForm && (
        <TaskForm
          task={editingTask}
          projects={projects}
          userRole={userRole}
          onSave={() => {
            setShowForm(false);
            setEditingTask(null);
            loadData();
          }}
          onCancel={() => {
            setShowForm(false);
            setEditingTask(null);
          }}
        />
      )}

      <TaskList
        tasks={filteredTasks}
        projects={projects}
        showDeleted={showDeleted}
        userRole={userRole}
        onEdit={(task) => {
          setEditingTask(task);
          setShowForm(true);
        }}
        onDelete={deleteTask}
        onRestore={restoreTask}
      />
    </div>
  );
};

export default Tasks;
