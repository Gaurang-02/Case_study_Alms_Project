/**
 * Central router access for view models loaded through oj-module.
 */
define([], function () {
  'use strict';

  var routerInstance = null;

  function configure(router) {
    routerInstance = router;
  }

  function requireRouter() {
    if (!routerInstance) {
      throw new Error('The application router has not been configured.');
    }
    return routerInstance;
  }

  function go(path, params) {
    return requireRouter().go({
      path: path,
      params: params || {}
    });
  }

  function getCurrentPath() {
    var router = requireRouter();
    return router._activeState ? router._activeState.path : '';
  }

  return {
    configure: configure,
    go: go,
    getCurrentPath: getCurrentPath
  };
});
