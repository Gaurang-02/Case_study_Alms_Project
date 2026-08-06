define(['knockout', 'services/apiService', 'services/authService', 'services/routerService'],
  function (ko, apiService, authService, routerService) {
    'use strict';

    function RiskManagementViewModel() {
      var self = this;
      var currencyFormatter = new Intl.NumberFormat('en-IN', {
        style: 'currency', currency: 'INR', maximumFractionDigits: 2
      });
      var numberFormatter = new Intl.NumberFormat('en-IN', { maximumFractionDigits: 2 });

      self.isLoading = ko.observable(false);
      self.pageError = ko.observable('');
      self.interestRate = ko.observable(null);
      self.liquidity = ko.observable(null);
      self.credit = ko.observable(null);
      self.dataQuality = ko.observable(null);
      self.interestError = ko.observable('');
      self.liquidityError = ko.observable('');
      self.creditError = ko.observable('');
      self.qualityError = ko.observable('');
      self.lastUpdated = ko.observable('');
      var loadPromise = null;

      self.formatCurrency = function (value) {
        return currencyFormatter.format(Number(value) || 0);
      };
      self.formatNumber = function (value) {
        return numberFormatter.format(Number(value) || 0);
      };
      self.formatPercent = function (value) {
        return numberFormatter.format(Number(value) || 0) + '%';
      };
      self.riskClass = function (level) {
        return 'risk-status--' + String(level || 'unknown').toLowerCase().replace(/[^a-z]/g, '');
      };
      self.hasAnyData = ko.pureComputed(function () {
        return Boolean(self.interestRate() || self.liquidity() || self.credit() || self.dataQuality());
      });
      self.lastUpdatedText = ko.pureComputed(function () {
        return self.lastUpdated() ? 'Updated ' + self.lastUpdated() : '';
      });

      function clearErrors() {
        self.pageError('');
        self.interestError('');
        self.liquidityError('');
        self.creditError('');
        self.qualityError('');
      }

      function handleUnauthorized(error) {
        if (error && error.status === 401) {
          authService.signOut();
          window.sessionStorage.setItem('almSuite.authMessage', 'Your session has expired. Please sign in again.');
          routerService.go('login');
          return true;
        }
        return false;
      }

      self.refresh = function () {
        if (loadPromise) {
          return loadPromise;
        }
        self.isLoading(true);
        clearErrors();
        var requests = [
          { key: 'interest', request: apiService.get('/risk/interest-rate?shock=1.0'), target: self.interestRate, error: self.interestError },
          { key: 'liquidity', request: apiService.get('/risk/liquidity'), target: self.liquidity, error: self.liquidityError },
          { key: 'credit', request: apiService.get('/risk/credit'), target: self.credit, error: self.creditError },
          { key: 'quality', request: apiService.get('/risk/data-quality'), target: self.dataQuality, error: self.qualityError }
        ];

        loadPromise = Promise.allSettled(requests.map(function (item) { return item.request; }))
          .then(function (results) {
            var unauthorized = false;
            results.forEach(function (result, index) {
              var item = requests[index];
              if (result.status === 'fulfilled' && result.value) {
                item.target(result.value);
              } else if (result.status === 'rejected') {
                unauthorized = handleUnauthorized(result.reason) || unauthorized;
                item.error(result.reason && result.reason.message ? result.reason.message : 'This risk assessment could not be loaded.');
              } else {
                item.error('The service returned no data for this assessment.');
              }
            });
            if (!unauthorized && !self.hasAnyData()) {
              self.pageError('Risk assessments are currently unavailable. Review the card messages and try again.');
            }
            if (!unauthorized) {
              self.lastUpdated(new Intl.DateTimeFormat('en-IN', { dateStyle: 'medium', timeStyle: 'short' }).format(new Date()));
            }
          })
          .finally(function () {
            self.isLoading(false);
            loadPromise = null;
          });
        return loadPromise;
      };

      self.connected = function () {
        if (!authService.getCurrentUser()) {
          window.sessionStorage.setItem('almSuite.authMessage', 'Sign in to view Risk Management.');
          routerService.go('login');
          return;
        }
        self.refresh();
      };
    }

    return RiskManagementViewModel;
  });
