/**
 * Application shell and router configuration.
 */
define([
  'knockout',
  'ojs/ojcontext',
  'ojs/ojcorerouter',
  'ojs/ojmodulerouter-adapter',
  'ojs/ojurlparamadapter',
  'services/routerService',
  'services/authService',
  'ojs/ojmodule-element',
  'ojs/ojknockout'
], function (
  ko,
  Context,
  CoreRouter,
  ModuleRouterAdapter,
  UrlParamAdapter,
  routerService,
  authService
) {
  'use strict';

  function ControllerViewModel() {
    var self = this;

    self.manner = ko.observable('polite');
    self.message = ko.observable('');
    self.mobileNavOpen = ko.observable(false);
    self.currentRoute = ko.observable('home');
    self.currentUser = ko.observable(authService.getCurrentUser());
    self.currentYear = new Date().getFullYear();

    self.isAuthenticated = ko.pureComputed(function () {
      return Boolean(self.currentUser());
    });

    self.currentUserName = ko.pureComputed(function () {
      var user = self.currentUser();
      if (!user || !user.fullName) {
        return 'Signed in';
      }
      return user.fullName.split(/\s+/)[0];
    });

    self.isHomeRoute = ko.pureComputed(function () {
      return self.currentRoute() === 'home';
    });

    var routeConfig = [
      { path: '', redirect: 'home' },
      { path: 'home', detail: { module: 'home', title: 'ALM Suite | Asset Liability Management' } },
      { path: 'dashboard', detail: { module: 'dashboard', title: 'Dashboard | ALM Suite' } },
      { path: 'assets', detail: { module: 'assets', title: 'Assets | ALM Suite' } },
      { path: 'liabilities', detail: { module: 'liabilities', title: 'Liabilities | ALM Suite' } },
      { path: 'risk-management', detail: { module: 'risk-management', title: 'Risk Management | ALM Suite' } },
      { path: 'scenarios', detail: { module: 'scenarios', title: 'Scenario Analysis | ALM Suite' } },
      { path: 'login', detail: { module: 'login', title: 'Log in | ALM Suite' } },
      { path: 'signup', detail: { module: 'signup', title: 'Create account | ALM Suite' } },
      { path: 'not-found', detail: { module: 'not-found', title: 'Page not found | ALM Suite' } },
      { path: /.*/, detail: { module: 'not-found', title: 'Page not found | ALM Suite' } }
    ];

    var router = new CoreRouter(routeConfig, {
      urlAdapter: new UrlParamAdapter()
    });

    routerService.configure(router);

    self.moduleAdapter = new ModuleRouterAdapter(router, {
      pathKey: 'module'
    });

    function announce(message, manner) {
      self.message('');
      self.manner(manner || 'polite');
      window.setTimeout(function () {
        self.message(message);
      }, 0);
    }

    var announceElement = document.getElementById('globalBody');
    if (announceElement) {
      announceElement.addEventListener('announce', function (event) {
        announce(event.detail.message, event.detail.manner);
      }, false);
    }

    router.currentState.subscribe(function (args) {
      // CoreRouter emits an initial notification before a route state exists.
      // Ignore that notification; otherwise reading state.path stops the app
      // before Knockout can bind the shell or oj-module can load a page.
      if (!args || !args.state) {
        return;
      }

      var state = args.state;
      self.currentRoute(state.path || 'home');
      self.mobileNavOpen(false);
      document.title = state.detail && state.detail.title ? state.detail.title : 'ALM Suite';

      if (['dashboard','assets','liabilities','risk-management','scenarios'].indexOf(state.path) >= 0 && !self.currentUser()) {
        authService.restoreSession().then(function (user) {
          self.currentUser(user);
          if (!user) {
            window.sessionStorage.setItem('almSuite.authMessage', 'Sign in to view your dashboard.');
            return routerService.go('login');
          }
          return null;
        }).catch(function () {
          window.sessionStorage.setItem('almSuite.authMessage', 'Unable to restore your session. Please sign in again.');
          return routerService.go('login');
        });
      }

      window.requestAnimationFrame(function () {
        var main = document.getElementById('main-content');
        if (main) {
          main.focus({ preventScroll: true });
        }
        window.scrollTo(0, 0);
      });
    });

    function preventDefault(event) {
      if (event && typeof event.preventDefault === 'function') {
        event.preventDefault();
      }
    }

    function prefersReducedMotion() {
      return window.matchMedia && window.matchMedia('(prefers-reduced-motion: reduce)').matches;
    }

    function scrollToSection(sectionId) {
      var target = document.getElementById(sectionId);
      if (!target) {
        return false;
      }
      target.scrollIntoView({
        behavior: prefersReducedMotion() ? 'auto' : 'smooth',
        block: 'start'
      });
      return true;
    }

    async function navigate(path) {
      self.mobileNavOpen(false);
      try {
        await routerService.go(path);
      } catch (error) {
        await routerService.go('not-found');
      }
    }

    async function navigateToSection(sectionId, event) {
      preventDefault(event);
      self.mobileNavOpen(false);

      if (self.isHomeRoute() && scrollToSection(sectionId)) {
        return false;
      }

      await navigate('home');
      window.setTimeout(function () {
        scrollToSection(sectionId);
      }, 80);
      return false;
    }

    self.toggleMobileNav = function () {
      self.mobileNavOpen(!self.mobileNavOpen());
    };

    self.goHome = function (data, event) {
      preventDefault(event);
      if (self.isHomeRoute()) {
        window.scrollTo({
          top: 0,
          behavior: prefersReducedMotion() ? 'auto' : 'smooth'
        });
      } else {
        navigate('home');
      }
      return false;
    };

    self.goBrand = function (data, event) {
      preventDefault(event);
      self.mobileNavOpen(false);
      return self.isAuthenticated() ? navigate('dashboard') : self.goHome();
    };

    self.goFeatures = function (data, event) {
      return navigateToSection('features', event);
    };

    self.goHowItWorks = function (data, event) {
      return navigateToSection('how-it-works', event);
    };

    self.goAbout = function (data, event) {
      return navigateToSection('about', event);
    };

    self.goContact = function (data, event) {
      return navigateToSection('contact', event);
    };

    self.goToLogin = function (data, event) {
      preventDefault(event);
      navigate('login');
      return false;
    };

    self.goToSignup = function (data, event) {
      preventDefault(event);
      navigate('signup');
      return false;
    };


    self.goDashboard=function(d,e){preventDefault(e);navigate('dashboard');return false;};
    self.goAssets=function(d,e){preventDefault(e);navigate('assets');return false;};
    self.goLiabilities=function(d,e){preventDefault(e);navigate('liabilities');return false;};
    self.goRisk=function(d,e){preventDefault(e);navigate('risk-management');return false;};
    self.goScenarios=function(d,e){preventDefault(e);navigate('scenarios');return false;};

    self.signOut = function () {
      authService.signOut().finally(function () {
        self.currentUser(null);
        announce('You have been signed out.', 'polite');
        navigate('home');
      });
    };

    window.addEventListener(authService.AUTH_EVENT, function (event) {
      self.currentUser(event.detail || null);
    });

    authService.restoreSession().catch(function () {
      return null;
    }).then(function (user) {
      self.currentUser(user);
      return router.sync();
    }).catch(function () {
      return routerService.go('not-found');
    }).finally(function () {
      Context.getPageContext().getBusyContext().applicationBootstrapComplete();
    });
  }

  return new ControllerViewModel();
});
