import React, { useState, useEffect } from 'react';
import api from '../services/api';
import ProjectList from '../components/projects/ProjectList';
import ProjectForm from '../components/projects/ProjectForm';

const Projects = ({ userRole }) => {
  const [projects, setProjects] = useState([]);
  const [loading, setLoading] = useState(true);
  const [showForm, setShowForm] = useState(false);
  const [editingProject, setEditingProject] = useState(null);
  const [showDeleted, setShowDeleted] = useState(false);

  useEffect(() => {
    loadProjects();
  }, [userRole]);

  const loadProjects = async () => {
    try {
      const endpoint = userRole === 'ADMIN' ? '/projects' : '/projects/mine';
      const data = await api.get(endpoint);
      setProjects(data);
    } catch (error) {
      console.error('Failed to load projects:', error);
    }
    setLoading(false);
  };

  const deleteProject = async (id) => {
    if (!confirm('Delete this project?')) return;
    try {
      await api.delete(`/projects/${id}`);
      loadProjects();
    } catch (error) {
      console.error('Failed to delete project:', error);
    }
  };

  const restoreProject = async (id) => {
    try {
      await api.put(`/projects/${id}/restore`);
      loadProjects();
    } catch (error) {
      console.error('Failed to restore project:', error);
    }
  };

  if (loading) return <div className="loading">Loading projects...</div>;

  return (
    <div>
      <div className="page-header">
        <h1>Projects</h1>
        <div>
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
            <button onClick={() => setShowForm(true)} className="btn">New Project</button>
          )}
        </div>
      </div>

      {showForm && (
        <ProjectForm
          project={editingProject}
          userRole={userRole}
          onSave={() => {
            setShowForm(false);
            setEditingProject(null);
            loadProjects();
          }}
          onCancel={() => {
            setShowForm(false);
            setEditingProject(null);
          }}
        />
      )}

      <ProjectList
        projects={projects}
        showDeleted={showDeleted}
        userRole={userRole}
        onEdit={(project) => {
          setEditingProject(project);
          setShowForm(true);
        }}
        onDelete={deleteProject}
        onRestore={restoreProject}
      />
    </div>
  );
};

export default Projects;
