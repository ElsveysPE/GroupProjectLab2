import React from 'react';

const ProjectList = ({ projects, showDeleted, userRole, onEdit, onDelete, onRestore }) => {
  const filteredProjects = showDeleted ? projects : projects.filter(p => !p.deleted);

  return (
    <table className="data-table">
      <thead>
        <tr>
          <th>Name</th>
          <th>Description</th>
          <th>Status</th>
          <th>Deadline</th>
          <th>Team Lead</th>
          <th>Actions</th>
        </tr>
      </thead>
      <tbody>
        {filteredProjects.length === 0 ? (
          <tr>
            <td colSpan="6" style={{ textAlign: 'center', color: '#7f8c8d' }}>
              No projects found
            </td>
          </tr>
        ) : (
          filteredProjects.map(project => (
            <tr key={project.id} style={project.deleted ? { opacity: 0.5 } : {}}>
              <td>{project.name}</td>
              <td>{project.description}</td>
              <td>
                <span className={`status ${project.statusProject?.toLowerCase()}`}>
                  {project.statusProject}
                </span>
              </td>
              <td>{project.deadline}</td>
              <td>{project.teamlead?.username || 'N/A'}</td>
              <td>
                {!project.deleted && (
                  <>
                    <button
                      onClick={() => onEdit(project)}
                      className="btn-edit"
                    >
                      Edit
                    </button>
                    <button
                      onClick={() => onDelete(project.id)}
                      className="btn-delete"
                    >
                      Delete
                    </button>
                  </>
                )}
                {project.deleted && userRole === 'ADMIN' && (
                  <button
                    onClick={() => onRestore(project.id)}
                    className="btn-restore"
                  >
                    Restore
                  </button>
                )}
              </td>
            </tr>
          ))
        )}
      </tbody>
    </table>
  );
};

export default ProjectList;
