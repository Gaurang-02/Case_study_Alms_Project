/**
 * Top-level application bootstrap.
 */
require([
  'ojs/ojbootstrap',
  'knockout',
  './appController',
  'ojs/ojlogger',
  'ojs/ojknockout',
  'ojs/ojmodule'
], function (Bootstrap, ko, app, Logger) {
  'use strict';

  Bootstrap.whenDocumentReady().then(function () {
    function init() {
      ko.applyBindings(app, document.getElementById('globalBody'));
    }

    if (document.body.classList.contains('oj-hybrid')) {
      document.addEventListener('deviceready', init);
    } else {
      init();
    }
  }).catch(function (error) {
    Logger.error('Application bootstrap failed.', error);
  });
});
