export const APP_NAME = 'Snip';
export const SHORT_PREFIX_LABEL = 'snip/';
export const REDIRECT_BASE_URL =
    import.meta.env.VITE_REDIRECT_BASE_URL || 'http://localhost:8085/r/';
export const API_BASE_URL = import.meta.env.VITE_API_URL || '';
export const TOKEN_STORAGE_KEY = 'short_jwt_token';
export const USER_STORAGE_KEY = 'short_auth_user';