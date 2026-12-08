let csrfToken = null;

async function recipeHubApi(path, options = {}) {
  const method = (options.method || 'GET').toUpperCase();
  const isSafeMethod = ['GET', 'HEAD', 'OPTIONS'].includes(method);
  if (!isSafeMethod && !csrfToken) {
    const tokenResponse = await fetch('api/auth', { credentials: 'same-origin' });
    csrfToken = tokenResponse.headers.get('X-CSRF-Token');
    if (!tokenResponse.ok || !csrfToken) {
      throw new Error('Could not establish a secure request token.');
    }
  }
  const headers = {
    ...(options.body ? { 'Content-Type': 'application/json' } : {}),
    ...options.headers
  };
  if (!isSafeMethod) headers['X-CSRF-Token'] = csrfToken;

  const response = await fetch(`api/${path}`, {
    credentials: 'same-origin',
    ...options,
    headers
  });
  csrfToken = response.headers.get('X-CSRF-Token') || csrfToken;
  if (method === 'DELETE' && path === 'auth') csrfToken = null;
  if (response.status === 204) return null;

  const responseText = await response.text();
  let payload = null;
  try {
    payload = responseText ? JSON.parse(responseText) : null;
  } catch {
    payload = null;
  }
  if (!response.ok) {
    const message = payload?.error || (response.status === 401
      ? 'Please sign in to continue.'
      : response.status === 403
        ? 'Sign in with an admin account to continue.'
        : response.status === 409
          ? 'An account with that email already exists.'
          : response.status === 422
            ? 'Check the required fields and try again.'
            : `Request failed (${response.status}).`);
    const error = new Error(message);
    error.status = response.status;
    throw error;
  }
  return payload;
}

window.recipeHubApi = recipeHubApi;
