define([
  'knockout',
  'services/routerService',
  'services/authService'
], function (ko, routerService, authService) {
  'use strict';

  function HomeViewModel() {
    var self = this;

    self.flashMessage = ko.observable('');
    self.currentUser = ko.observable(authService.getCurrentUser());
    self.isAuthenticated = ko.pureComputed(function () {
      return Boolean(self.currentUser());
    });

    window.addEventListener(authService.AUTH_EVENT, function (event) {
      self.currentUser(event.detail || null);
    });

    function preventDefault(event) {
      if (event && typeof event.preventDefault === 'function') {
        event.preventDefault();
      }
    }

    function go(path, event) {
      preventDefault(event);
      routerService.go(path);
      return false;
    }

    self.goToLogin = function (data, event) {
      return go('login', event);
    };

    self.goToSignup = function (data, event) {
      return go('signup', event);
    };

    self.scrollToFeatures = function (data, event) {
      preventDefault(event);
      var target = document.getElementById('features');
      if (target) {
        var reducedMotion = window.matchMedia && window.matchMedia('(prefers-reduced-motion: reduce)').matches;
        target.scrollIntoView({ behavior: reducedMotion ? 'auto' : 'smooth', block: 'start' });
      }
      return false;
    };

    self.connected = function () {
      var flash = window.sessionStorage.getItem('almSuite.flashMessage');
      if (flash) {
        self.flashMessage(flash);
        window.sessionStorage.removeItem('almSuite.flashMessage');
        window.setTimeout(function () {
          self.flashMessage('');
        }, 4500);
      }
    };
  }

  return HomeViewModel;
});
