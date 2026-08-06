define([], function () {
  'use strict';

  function getApiBase() {
    return String(window.ALM_API_BASE || 'http://localhost:9090/api').replace(/\/$/, '');
  }

  function request(path, options) {
    var settings = options || {};
    var headers = Object.assign({ Accept: 'application/json' }, settings.headers || {});
    var requestOptions = {
      method: settings.method || 'GET',
      credentials: 'include',
      cache: 'no-store',
      headers: headers
    };

    if (settings.body !== undefined) {
      headers['Content-Type'] = 'application/json';
      requestOptions.body = JSON.stringify(settings.body);
    }

    return window.fetch(getApiBase() + path, requestOptions).then(function (response) {
      return response.text().then(function (text) {
        var payload = null;
        if (text) {
          try {
            payload = JSON.parse(text);
          } catch (error) {
            if (response.ok) {
              var parseError = new Error('The ALM service returned an invalid JSON response.');
              parseError.status = response.status;
              throw parseError;
            }
          }
        }
        if (!response.ok) {
          var fallbackMessages = {
            400: 'The request data is invalid.',
            401: 'Your session has expired. Please sign in again.',
            403: 'You are not permitted to access this resource.',
            404: 'The requested ALM resource was not found.',
            406: 'The ALM service could not provide JSON for this request.',
            500: 'The ALM service encountered an unexpected error.'
          };
          var apiError = new Error((payload && payload.message) || fallbackMessages[response.status] || 'The request could not be completed.');
          apiError.status = response.status;
          apiError.code = payload && payload.code;
          apiError.fieldErrors = payload && payload.fieldErrors;
          throw apiError;
        }
        return response.status === 204 ? null : payload;
      });
    }).catch(function (error) {
      if (error && error.status) { throw error; }
      var networkError = new Error('Unable to reach the ALM service. Check that the backend is running.');
      networkError.status = 0;
      throw networkError;
    });
  }

  return { getApiBase:getApiBase, request:request, get:function(path){return request(path);}, post:function(path,body){return request(path,{method:'POST',body:body});}, put:function(path,body){return request(path,{method:'PUT',body:body});}, remove:function(path){return request(path,{method:'DELETE'});} };
});
