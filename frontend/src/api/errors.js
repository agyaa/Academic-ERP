// Turns any Axios error into one readable sentence for the user.
// The backend always sends { message, fieldErrors? } (see ApiError.java).
export function getErrorMessage(error) {
  if (error?.response) {
    const data = error.response.data;
    if (data && typeof data.message === 'string') {
      const details = data.fieldErrors ? Object.values(data.fieldErrors).join(' ') : '';
      return details ? `${data.message} ${details}` : data.message;
    }
    return `The server returned an error (HTTP ${error.response.status}).`;
  }
  if (error?.request) {
    return 'Cannot reach the server. Please check that the backend is running.';
  }
  return 'Something went wrong. Please try again.';
}
