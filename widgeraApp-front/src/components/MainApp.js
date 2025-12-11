import React, { useEffect, useState } from 'react';
import './MainApp.css';
import { apiRequest } from '../apiClient';

function MainApp({ username, onLogout }) {
  const [prompt, setPrompt] = useState('');
  const [fields, setFields] = useState([
    { name: 'inventorFullName', type: 'string' },
    { name: 'inventorBirthYear', type: 'number' }
  ]);
  const [imageFile, setImageFile] = useState(null);
  const [imageUrl, setImageUrl] = useState(null);
  const [hashing, setHashing] = useState(false);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [output, setOutput] = useState(null);
  const [history, setHistory] = useState([]);

  useEffect(() => {
    loadHistory();
  }, []);

  const loadHistory = async () => {
    try {
      const res = await apiRequest('/runs', { method: 'GET' });
      setHistory(res || []);
    } catch (err) {
      console.error('Failed to load history:', err);
    }
  };

  const handleFieldChange = (idx, key, value) => {
    const next = [...fields];
    next[idx][key] = value;
    setFields(next);
  };

  const addField = () => {
    setFields([...fields, { name: '', type: 'string' }]);
  };

  const removeField = (idx) => {
    setFields(fields.filter((_, i) => i !== idx));
  };

  const handleFileChange = (e) => {
    const file = e.target.files?.[0];
    if (file) {
      setImageFile(file);
      setImageUrl(null);
    }
  };

  const fileToBase64 = (file) =>
    new Promise((resolve, reject) => {
      const reader = new FileReader();
      reader.onload = () => resolve(reader.result.split(',')[1]);
      reader.onerror = reject;
      reader.readAsDataURL(file);
    });

  const ensureUpload = async () => {
    if (!imageFile) return null;
    setHashing(true);
    try {
      const base64 = await fileToBase64(imageFile);
      const mime = imageFile.type || 'application/octet-stream';
      const dataUrl = `data:${mime};base64,${base64}`;
      setImageUrl(dataUrl);
      return dataUrl;
    } finally {
      setHashing(false);
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setOutput(null);
    setLoading(true);

    try {
      const finalUrl = await ensureUpload();
      const res = await apiRequest('/runs', {
        method: 'POST',
        body: JSON.stringify({
          prompt,
          fields,
          imageUrl: finalUrl
        })
      });
      setOutput(res.output);
      await loadHistory();
    } catch (err) {
      setError(err.body?.message || err.message || 'Request failed');
    } finally {
      setLoading(false);
    }
  };

  const formatDate = (dateString) => {
    if (!dateString) return '';
    const date = new Date(dateString);
    return date.toLocaleString();
  };

  return (
    <div className="main-app-container">
      <div className="main-app-header">
        <h1 className="app-title">Example User Experience</h1>
        <button className="logout-btn" onClick={onLogout}>
          Logout
        </button>
      </div>
      <div className="main-app-content">
        <form className="main-form" onSubmit={handleSubmit}>
          <div className="form-section">
            <label className="section-label">Prompt</label>
            <textarea
              value={prompt}
              onChange={(e) => setPrompt(e.target.value)}
              placeholder="Enter your prompt..."
              rows={6}
              className="prompt-textarea"
            />
          </div>

          <div className="form-section">
            <label className="section-label">Image (optional)</label>
            <div className="file-input-wrapper">
              <input
                type="file"
                id="image-input"
                accept="image/*"
                onChange={handleFileChange}
                className="file-input"
              />
              <label htmlFor="image-input" className="file-input-label">
                Choose File
              </label>
              {imageFile && (
                <span className="file-name">
                  {imageFile.name}
                  {hashing && ' • preparing…'}
                </span>
              )}
            </div>
          </div>

          <div className="form-section">
            <div className="response-structure-header">
              <label className="section-label">Response Structure</label>
              <button type="button" className="add-field-btn" onClick={addField}>
                + Add Field
              </button>
            </div>
            <div className="fields-list">
              {fields.map((f, idx) => (
                <div className="field-item" key={idx}>
                  <input
                    type="text"
                    value={f.name}
                    onChange={(e) => handleFieldChange(idx, 'name', e.target.value)}
                    placeholder="fieldName"
                    className="field-name-input"
                  />
                  <select
                    value={f.type}
                    onChange={(e) => handleFieldChange(idx, 'type', e.target.value)}
                    className="field-type-select"
                  >
                    <option value="string">String</option>
                    <option value="number">Number</option>
                  </select>
                  <button
                    type="button"
                    className="remove-field-btn"
                    onClick={() => removeField(idx)}
                    title="Remove field"
                  >
                    ×
                  </button>
                </div>
              ))}
            </div>
          </div>

          {error && (
            <div className="error-message">
              {error}
            </div>
          )}

          <button
            type="submit"
            className="submit-btn"
            disabled={loading || hashing}
          >
            {loading ? 'Processing...' : 'Submit'}
          </button>
        </form>

        <div className="output-section">
          <h2 className="output-title">Structured Output</h2>
          {output ? (
            <div className="output-content">
              {Object.entries(output).map(([key, value]) => (
                <div key={key} className="output-item">
                  <span className="output-key">{key}:</span>
                  <span className="output-value">{String(value)}</span>
                </div>
              ))}
            </div>
          ) : (
            <p className="output-empty">No output yet</p>
          )}
        </div>

        <div className="history-section">
          <h2 className="history-title">History</h2>
          {history.length === 0 ? (
            <p className="history-empty">No runs yet</p>
          ) : (
            <div className="history-list">
              {history.map((run) => (
                <div key={run.id} className="history-item">
                  <div className="history-header">
                    <span className={`history-status history-status-${run.status?.toLowerCase()}`}>
                      {run.status}
                    </span>
                    <span className="history-date">{formatDate(run.createdAt)}</span>
                  </div>
                  <div className="history-prompt">{run.prompt}</div>
                  {run.imageUrl && (
                    <div className="history-image">
                      <span className="history-image-label">Image:</span>
                      <span className="history-image-value">Uploaded</span>
                    </div>
                  )}
                  {run.output && (
                    <div className="history-output">
                      <div className="history-output-title">Output:</div>
                      <div className="history-output-content">
                        {Object.entries(run.output).map(([key, value]) => (
                          <div key={key} className="history-output-item">
                            <span className="history-output-key">{key}:</span>
                            <span className="history-output-value">{String(value)}</span>
                          </div>
                        ))}
                      </div>
                    </div>
                  )}
                  {run.error && (
                    <div className="history-error">
                      <span className="history-error-label">Error:</span>
                      <span className="history-error-message">{run.error}</span>
                    </div>
                  )}
                </div>
              ))}
            </div>
          )}
        </div>
      </div>
    </div>
  );
}

export default MainApp;
