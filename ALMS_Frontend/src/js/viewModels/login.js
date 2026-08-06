define([
  'knockout',
  'services/routerService',
  'services/authService',
  'ojs/ojinputtext'
], function (ko, routerService, authService) {
  'use strict';

  var EMAIL_PATTERN = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

  function LoginViewModel() {
    var self = this;

    self.email = ko.observable(window.sessionStorage.getItem('almSuite.prefillEmail') || '');
    self.password = ko.observable('');
    self.rememberMe = ko.observable(false);
    self.emailTouched = ko.observable(Boolean(self.email()));
    self.passwordTouched = ko.observable(false);
    self.submitted = ko.observable(false);
    self.isBusy = ko.observable(false);
    self.statusMessage = ko.observable('');
    self.statusType = ko.observable('error');

    window.sessionStorage.removeItem('almSuite.prefillEmail');

    self.emailError = ko.pureComputed(function () {
      if (!self.emailTouched() && !self.submitted()) {
        return '';
      }
      var value = String(self.email() || '').trim();
      if (!value) {
        return 'Enter your email address.';
      }
      if (!EMAIL_PATTERN.test(value)) {
        return 'Enter a valid email address, such as name@company.com.';
      }
      return '';
    });

    self.passwordError = ko.pureComputed(function () {
      if (!self.passwordTouched() && !self.submitted()) {
        return '';
      }
      if (!self.password()) {
        return 'Enter your password.';
      }
      return '';
    });

    self.canSubmit = ko.pureComputed(function () {
      return Boolean(
        String(self.email() || '').trim() &&
        self.password() &&
        !self.emailError() &&
        !self.passwordError()
      );
    });

    self.submitDisabled = ko.pureComputed(function () {
      return self.isBusy() || !self.canSubmit();
    });

    self.touchEmail = function () {
      self.emailTouched(true);
    };

    self.touchPassword = function () {
      self.passwordTouched(true);
    };

     // ===============DASHBOARD ROUTING======================

      self.login = async function () {
      self.submitted(true);
      self.emailTouched(true);
      self.passwordTouched(true);
      self.statusMessage('');

      if (!self.canSubmit() || self.isBusy()) {
        return false;
      }

      self.isBusy(true);
      try {
        var user = await authService.signIn({
          email: self.email(),
          password: self.password(),
          rememberMe: self.rememberMe()
        });
        window.sessionStorage.setItem('almSuite.flashMessage', 'Welcome back, ' + user.fullName.split(/\s+/)[0] + '.');
        await routerService.go('dashboard');
      } catch (error) {
        self.statusType('error');
        self.statusMessage(error && error.message ? error.message : 'Unable to sign in. Please try again.');
      } finally {
        self.isBusy(false);
      }
      return false;
    };
  
    //==============================================================

    self.forgotPassword = function () {
      self.statusType('info');
      self.statusMessage('Password reset requires a connected authentication service. Please contact your system administrator.');
    };

    self.goHome = function (data, event) {
      if (event) {
        event.preventDefault();
      }
      routerService.go('home');
      return false;
    };

    self.goToSignup = function (data, event) {
      if (event) {
        event.preventDefault();
      }
      routerService.go('signup');
      return false;
    };

    self.connected = function () {
      var flash = window.sessionStorage.getItem('almSuite.authMessage');
      if (flash) {
        self.statusType('info');
        self.statusMessage(flash);
        window.sessionStorage.removeItem('almSuite.authMessage');
      }
      window.setTimeout(function () {
        var emailField = document.getElementById('login-email');
        if (emailField) {
          emailField.focus();
        }
      }, 0);
    };
  }

  return LoginViewModel;
});
