import React, { useState, useEffect } from 'react';
import api from '../services/api';

const Profile = () => {
  const [profile, setProfile] = useState(null);
  const [editing, setEditing] = useState(false);
  const [changingPassword, setChangingPassword] = useState(false);
  const [form, setForm] = useState({});
  const [passwordForm, setPasswordForm] = useState({
    currentPassword: '', newPassword: ''
  });
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  useEffect(() => {
    loadProfile();
  }, []);

  const loadProfile = async () => {
    try {
      const data = await api.get('/profile/me');
      setProfile(data);
      setForm({...data, currentPassword: ''});
    } catch (error) {
      setError('Failed to load profile');
    }
  };

  const updateProfile = async (e) => {
    e.preventDefault();
    try {
      const url = `/profile/me?currentPassword=${encodeURIComponent(form.currentPassword)}`;
      await api.put(url, form);
      setProfile(form);
      setEditing(false);
      setSuccess('Profile updated successfully');
      setError('');
    } catch (error) {
      setError('Failed to update profile');
    }
  };

  const updatePassword = async (e) => {
    e.preventDefault();
    try {
      const url = `/profile/me/password?currentPassword=${encodeURIComponent(passwordForm.currentPassword)}&newPassword=${encodeURIComponent(passwordForm.newPassword)}`;
      await api.put(url);
      setChangingPassword(false);
      setPasswordForm({ currentPassword: '', newPassword: '' });
      setSuccess('Password updated successfully');
      setError('');
    } catch (error) {
      setError('Failed to update password');
    }
  };

  if (!profile) return <div className="loading">Loading profile...</div>;

  return (
    <div>
      <h1>Profile</h1>

      {error && <div className="error">{error}</div>}
      {success && <div className="success">{success}</div>}

      {!editing && !changingPassword && (
        <div className="profile-view">
          <p><strong>Alias:</strong> {profile.alias}</p>
          <p><strong>Username:</strong> {profile.username}</p>
          <p><strong>Email:</strong> {profile.email}</p>
          <p><strong>Specialization:</strong> {profile.specialization}</p>
          <p><strong>Role:</strong> {profile.role}</p>

          <div style={{marginTop: '20px'}}>
            <button onClick={() => setEditing(true)} className="btn">Edit Profile</button>
            <button onClick={() => setChangingPassword(true)} className="btn">Change Password</button>
          </div>
        </div>
      )}

      {editing && (
        <form onSubmit={updateProfile} className="form">
          <h2>Edit Profile</h2>
          <input
            type="text"
            placeholder="Alias"
            value={form.alias}
            onChange={(e) => setForm({...form, alias: e.target.value})}
            required
          />
          <input
            type="text"
            placeholder="Username"
            value={form.username}
            onChange={(e) => setForm({...form, username: e.target.value})}
            required
          />
          <input
            type="email"
            placeholder="Email"
            value={form.email}
            onChange={(e) => setForm({...form, email: e.target.value})}
            required
          />
          <input
            type="text"
            placeholder="Specialization"
            value={form.specialization}
            onChange={(e) => setForm({...form, specialization: e.target.value})}
            required
          />
          <input
            type="password"
            placeholder="Current Password (required)"
            value={form.currentPassword}
            onChange={(e) => setForm({...form, currentPassword: e.target.value})}
            required
          />
          <div>
            <button type="submit" className="btn">Save</button>
            <button type="button" onClick={() => setEditing(false)} className="btn-cancel">Cancel</button>
          </div>
        </form>
      )}

      {changingPassword && (
        <form onSubmit={updatePassword} className="form">
          <h2>Change Password</h2>
          <input
            type="password"
            placeholder="Current Password"
            value={passwordForm.currentPassword}
            onChange={(e) => setPasswordForm({...passwordForm, currentPassword: e.target.value})}
            required
          />
          <input
            type="password"
            placeholder="New Password"
            value={passwordForm.newPassword}
            onChange={(e) => setPasswordForm({...passwordForm, newPassword: e.target.value})}
            required
          />
          <div>
            <button type="submit" className="btn">Update Password</button>
            <button type="button" onClick={() => setChangingPassword(false)} className="btn-cancel">Cancel</button>
          </div>
        </form>
      )}
    </div>
  );
};

export default Profile;
