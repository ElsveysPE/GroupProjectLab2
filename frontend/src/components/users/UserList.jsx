import React from "react";

const UserList = ({ users, showDeleted, userRole, onEdit, onDelete, onRestore }) => {
  const filteredUsers = showDeleted ? users : users.filter(u => !u.deleted);

  return (
    <table className="data-table">
      <thead>
        <tr>
          <th>Name</th>
          <th>Email</th>
          <th>Role</th>
          <th>Specialization</th>
          <th>Tasks</th>
          <th>Actions</th>
        </tr>
      </thead>
      <tbody>
        {filteredUsers.length === 0 ? (
          <tr>
            <td colSpan="6" style={{ textAlign: 'center', color: '#7f8c8d' }}>
              No users found
            </td>
          </tr>
        ) : (
          filteredUsers.map(user => (
            <tr key={user.id} style={user.deleted ? { opacity: 0.5 } : {}}>
              <td>{user.name}</td>
              <td>{user.email}</td>
              <td>
                <span className={`status ${user.role?.toLowerCase()}`}>
                  {user.role}
                </span>
              </td>
              <td>{user.specialization}</td>
              <td>{user.tasks?.length || 0}</td>
              <td>
                {!user.deleted && userRole === 'ADMIN' && (
                  <>
                    <button
                      onClick={() => onEdit(user)}
                      className="btn-edit"
                    >
                      Edit
                    </button>
                    <button
                      onClick={() => onDelete(user.id)}
                      className="btn-delete"
                    >
                      Delete
                    </button>
                  </>
                )}
                {user.deleted && userRole === 'ADMIN' && (
                  <button
                    onClick={() => onRestore(user.id)}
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

export default UserList;
