export const baseURL = import.meta.env.VITE_API_URL;
export const basicAuthUsername = import.meta.env.VITE_BASIC_AUTH_USERNAME;
export const basicAuthPassword = import.meta.env.VITE_BASIC_AUTH_PASSWORD;
export const version = import.meta.env.VITE_VERSION;
export const mode = import.meta.env.VITE_MODE;

export const isDev = mode === 'DEV';

export const tokenKey = 'token';
