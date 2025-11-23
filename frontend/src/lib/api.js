const API_BASE_URL = '';

// Helper function to get auth headers
const getAuthHeaders = () => {
    const token = localStorage.getItem('jwt');
    return {
        'Content-Type': 'application/json',
        ...(token && { 'Authorization': `Bearer ${token}` }),
    };
};

export const apiFetch = async (url, options = {}) => {
    const response = await fetch(`${API_BASE_URL}${url}`, {
        ...options,
        headers: {
            ...getAuthHeaders(),
            ...options.headers,
        },
    });

    if (response.status === 401) {
        localStorage.removeItem('jwt');
        window.location.href = '/login';
        throw new Error('Unauthorized');
    }

    return response;
};

export const isAuthenticated = () => {
    return !!localStorage.getItem('jwt');
};

export const logout = () => {
    localStorage.removeItem('jwt');
    window.location.href = '/login';
};