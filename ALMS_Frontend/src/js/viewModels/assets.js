define(['knockout', 'services/crudService'], function (ko, crud) {
  'use strict';

  function VM() {
    var self = this;
    self.items = ko.observableArray([]);
    self.accounts = ko.observableArray([]);
    self.rates = ko.observableArray([]);
    self.loanTypes = [
      { value: 'HOME_LOAN', label: 'Home loan' },
      { value: 'VEHICLE_LOAN', label: 'Vehicle loan' },
      { value: 'EDUCATION_LOAN', label: 'Education loan' },
      { value: 'OTHER_LOAN', label: 'Other loan' }
    ];
    self.busy = ko.observable(false);
    self.message = ko.observable('');
    self.editing = ko.observable(false);
    self.form = {
      assetId: ko.observable(''), accountNo: ko.observable(''), rateId: ko.observable(''),
      assetName: ko.observable(''), principal: ko.observable(''), interestRate: ko.observable(''),
      maturityDate: ko.observable(''), currency: ko.observable('INR'), type: ko.observable('')
    };
    var populatingForm = false;

    function accountLabel(account) {
      var customer = account.customer || {};
      var name = customer.fullName || customer.email || 'Customer name unavailable';
      return account.accountNo + ' — ' + name;
    }

    self.load = async function () {
      self.busy(true);
      try {
        var result = await Promise.all([crud.list('assets'), crud.accounts(), crud.rates()]);
        self.items(result[0] || []);
        self.accounts((result[1] || []).map(function (account) {
          var customer = account.customer || {};
          return {
            accountNo: account.accountNo,
            customerName: customer.fullName || customer.email || '',
            label: accountLabel(account)
          };
        }));
        self.rates(result[2] || []);
      } catch (error) {
        self.message(error.message);
      } finally {
        self.busy(false);
      }
    };

    self.reset = function () {
      populatingForm = true;
      Object.keys(self.form).forEach(function (key) { self.form[key](key === 'currency' ? 'INR' : ''); });
      populatingForm = false;
      self.editing(false);
    };
    self.edit = function (asset) {
      self.editing(true);
      populatingForm = true;
      self.form.assetId(asset.assetId);
      self.form.accountNo(asset.account && asset.account.accountNo);
      self.form.rateId(asset.interestRateDefinition && asset.interestRateDefinition.rateId);
      self.form.assetName(asset.assetName);
      self.form.principal(asset.principal);
      var rate = self.rates().find(function (item) {
        return String(item.rateId) === String(asset.interestRateDefinition && asset.interestRateDefinition.rateId);
      });
      self.form.interestRate(rate ? rate.baseRate : asset.interestRate);
      self.form.maturityDate(asset.maturityDate);
      self.form.currency(asset.currency);
      self.form.type(asset.type);
      populatingForm = false;
      window.scrollTo(0, 0);
    };
    self.form.accountNo.subscribe(function (accountNo) {
      if (populatingForm) return;
      var account = self.accounts().find(function (item) {
        return String(item.accountNo) === String(accountNo);
      });
      if (account && account.customerName) self.form.assetName(account.customerName);
    });
    self.form.rateId.subscribe(function (rateId) {
      if (populatingForm) return;
      var rate = self.rates().find(function (item) {
        return String(item.rateId) === String(rateId);
      });
      if (rate) self.form.interestRate(rate.baseRate);
    });
    self.save = async function () {
      var data = {
        assetId: self.form.assetId() ? Number(self.form.assetId()) : null,
        accountNo: Number(self.form.accountNo()), rateId: Number(self.form.rateId()),
        assetName: self.form.assetName(), principal: Number(self.form.principal()),
        interestRate: Number(self.form.interestRate()), maturityDate: self.form.maturityDate(),
        currency: self.form.currency(), type: self.form.type()
      };
      if (!data.accountNo || !data.rateId || !data.assetName || !data.principal || !data.maturityDate || !data.type) {
        self.message('Complete all required fields.');
        return;
      }
      self.busy(true);
      try {
        if (self.editing()) await crud.update('assets', data.assetId, data);
        else await crud.create('assets', data);
        self.message('Asset saved successfully.');
        self.reset();
        await self.load();
      } catch (error) {
        self.message(error.message);
      } finally {
        self.busy(false);
      }
    };
    self.remove = async function (asset) {
      if (!confirm('Delete ' + asset.assetName + '?')) return;
      try {
        await crud.remove('assets', asset.assetId);
        await self.load();
      } catch (error) {
        self.message(error.message);
      }
    };
    self.connected = self.load;
  }

  return VM;
});
