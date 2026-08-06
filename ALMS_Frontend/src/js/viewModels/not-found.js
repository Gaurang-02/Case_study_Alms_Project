define(['services/routerService'], function (routerService) {
  'use strict';

  function NotFoundViewModel() {
    this.goHome = function (data, event) {
      if (event) {
        event.preventDefault();
      }
      routerService.go('home');
      return false;
    };

    this.goBack = function () {
      if (window.history.length > 1) {
        window.history.back();
      } else {
        routerService.go('home');
      }
    };
  }

  return NotFoundViewModel;
});
