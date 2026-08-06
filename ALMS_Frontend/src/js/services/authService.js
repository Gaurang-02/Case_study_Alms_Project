define(['services/apiService'], function (apiService) {
  'use strict';
  var AUTH_EVENT = 'alm-auth-changed';
  var currentUser = null;

  function notify(user) {
    currentUser = user || null;
    window.dispatchEvent(new CustomEvent(AUTH_EVENT, { detail: currentUser }));
  }

  function register(account) {
    return apiService.request('/auth/signup', { method: 'POST', body: account });
  }

  function signIn(credentials) {
    return apiService.request('/auth/login', { method: 'POST', body: credentials }).then(function (user) {
      notify(user);
      return user;
    });
  }

  function restoreSession() {
    return apiService.get('/auth/me').then(function (user) {
      notify(user);
      return user;
    }).catch(function (error) {
      if (error.status === 401) { notify(null); return null; }
      throw error;
    });
  }

  function signOut() {
    return apiService.request('/auth/logout', { method: 'POST' }).catch(function () {
      return null;
    }).then(function () { notify(null); });
  }

  return { AUTH_EVENT: AUTH_EVENT, register: register, signIn: signIn, signOut: signOut, getCurrentUser: function () { return currentUser; }, restoreSession: restoreSession };
});
