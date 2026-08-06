define([
  'knockout',
  'services/routerService',
  'services/authService',
  'ojs/ojinputtext'
], function (ko, routerService, authService) {
  'use strict';

  var EMAIL_PATTERN = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
  var PASSWORD_PATTERN = /^(?=.*[A-Za-z])(?=.*\d).{8,}$/;

  function SignupViewModel() {
    var self = this;

    self.department=ko.observable('Asset Liability Management');
    self.fullName = ko.observable('');
    self.email = ko.observable('');
    self.password = ko.observable('');
    self.confirmPassword = ko.observable('');
    self.termsAccepted = ko.observable(false);

    self.nameTouched = ko.observable(false);
    self.emailTouched = ko.observable(false);
    self.passwordTouched = ko.observable(false);
    self.confirmTouched = ko.observable(false);
    self.termsTouched = ko.observable(false);
    self.submitted = ko.observable(false);
    self.isBusy = ko.observable(false);
    self.statusMessage = ko.observable('');
    self.statusType = ko.observable('error');

    self.fullNameError = ko.pureComputed(function () {
      if (!self.nameTouched() && !self.submitted()) {
        return '';
      }
      var name = String(self.fullName() || '').trim();
      if (!name) {
        return 'Enter your full name.';
      }
      if (name.length < 2) {
        return 'Your name must contain at least two characters.';
      }
      return '';
    });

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
        return 'Create a password.';
      }
      if (!PASSWORD_PATTERN.test(self.password())) {
        return 'Use at least 8 characters with one letter and one number.';
      }
      return '';
    });

    self.confirmPasswordError = ko.pureComputed(function () {
      if (!self.confirmTouched() && !self.submitted()) {
        return '';
      }
      if (!self.confirmPassword()) {
        return 'Confirm your password.';
      }
      if (self.password() !== self.confirmPassword()) {
        return 'The passwords do not match.';
      }
      return '';
    });

    self.termsError = ko.pureComputed(function () {
      if (!self.termsTouched() && !self.submitted()) {
        return '';
      }
      return self.termsAccepted() ? '' : 'Accept the agreement to create an account.';
    });

    self.canSubmit = ko.pureComputed(function () {
      return Boolean(
        String(self.fullName() || '').trim() &&
        String(self.email() || '').trim() &&
        self.password() &&
        self.confirmPassword() &&
        self.termsAccepted() &&
        !self.fullNameError() &&
        !self.emailError() &&
        !self.passwordError() &&
        !self.confirmPasswordError() &&
        !self.termsError()
      );
    });

    self.submitDisabled = ko.pureComputed(function () {
      return self.isBusy() || !self.canSubmit();
    });

    self.touchName = function () { self.nameTouched(true); };
    self.touchEmail = function () { self.emailTouched(true); };
    self.touchPassword = function () { self.passwordTouched(true); };
    self.touchConfirmPassword = function () { self.confirmTouched(true); };
    self.touchTerms = function () { self.termsTouched(true); };

    self.signup = async function () {
      self.submitted(true);
      self.nameTouched(true);
      self.emailTouched(true);
      self.passwordTouched(true);
      self.confirmTouched(true);
      self.termsTouched(true);
      self.statusMessage('');

      if (!self.canSubmit() || self.isBusy()) {
        return false;
      }

      self.isBusy(true);
      try {
        await authService.register({
          department:self.department(), fullName: self.fullName(),
          email: self.email(),
          password: self.password()
        });

        self.statusType('success');
        self.statusMessage('Your account is ready. Taking you to log in…');
        window.sessionStorage.setItem('almSuite.prefillEmail', String(self.email()).trim().toLowerCase());
        window.sessionStorage.setItem('almSuite.authMessage', 'Account created successfully. Enter your password to continue.');
        window.setTimeout(function () {
          routerService.go('login');
        }, 650);
      } catch (error) {
        self.statusType('error');
        self.statusMessage(error && error.message ? error.message : 'Unable to create the account. Please try again.');
      } finally {
        self.isBusy(false);
      }
      return false;
    };

    self.goHome = function (data, event) {
      if (event) {
        event.preventDefault();
      }
      routerService.go('home');
      return false;
    };

    self.goToLogin = function (data, event) {
      if (event) {
        event.preventDefault();
      }
      routerService.go('login');
      return false;
    };

    self.connected = function () {
      window.setTimeout(function () {
        var nameField = document.getElementById('signup-name');
        if (nameField) {
          nameField.focus();
        }
      }, 0);
    };
  }

  return SignupViewModel;
});
