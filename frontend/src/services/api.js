import axios from 'axios';

const api = axios.create({
  baseURL: 'http://localhost:8080/api',
});

export const resumeService = {
  uploadPdf: async (formData) => {
    const response = await api.post('/resumes/upload', formData, {
      headers: {
        'Content-Type': 'multipart/form-data',
      },
    });
    return response.data;
  },

  getAllResumes: async () => {
    const response = await api.get('/resumes');
    return response.data;
  },

  getResumeById: async (id) => {
    const response = await api.get(`/resumes/${id}`);
    return response.data;
  },

  getScore: async (id) => {
    const response = await api.get(`/resumes/${id}/score`);
    return response.data;
  },

  getAnalytics: async () => {
    const response = await api.get('/analytics');
    return response.data;
  }
};
