import React from "react";

const TaskList = ({ tasks, projects, showDeleted, userRole, onEdit, onDelete, onRestore }) => {
  const filteredTasks = showDeleted ? tasks : tasks.filter(t => !t.deleted);

  return (
    <table className="data-table">
      <thead>
        <tr>
          <th>Name</th>
          <th>Description</th>
          <th>Status</th>
          <th>Project</th>
          <th>Deadline</th>
          <th>Assigned To</th>
          <th>Actions</th>
        </tr>
      </thead>
      <tbody>
        {filteredTasks.length === 0 ? (
          <tr>
            <td colSpan="7" style={{ textAlign: 'center', color: '#7f8c8d' }}>
              No tasks found
            </td>
          </tr>
        ) : (
          filteredTasks.map(task => (
            <tr key={task.id} style={task.deleted ? { opacity: 0.5 } : {}}>
              <td>{task.name}</td>
              <td>{task.description}</td>
              <td>
                <span className={`status ${task.status?.toLowerCase().replace('_', '-')}`}>
                  {task.status?.replace('_', ' ')}
                </span>
              </td>
              <td>
                {projects.find(p => p.id === task.projectId)?.name || 'N/A'}
              </td>
              <td>{task.deadline || 'No deadline'}</td>
              <td>
                {task.assignments && task.assignments.length > 0
                  ? task.assignments
                      .filter(a => !a.deleted && a.user)
                      .map(a => a.user.username || a.user.name)
                      .join(', ') || 'No active assignments'
                  : 'Unassigned'}
              </td>
              <td>
                {!task.deleted && (userRole === 'ADMIN' || userRole === 'TEAMLEAD') && (
                  <>
                    <button
                      onClick={() => onEdit(task)}
                      className="btn-edit"
                    >
                      Edit
                    </button>
                    <button
                      onClick={() => onDelete(task.id)}
                      className="btn-delete"
                    >
                      Delete
                    </button>
                  </>
                )}
                {task.deleted && userRole === 'ADMIN' && (
                  <button
                    onClick={() => onRestore(task.id)}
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

export default TaskList;
