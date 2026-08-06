define(['knockout', 'services/crudService'], function (ko, crud) {
  'use strict';

  function VM() {
    var self = this;
    self.items = ko.observableArray([]);
    self.accounts = ko.observableArray([]);
    self.rates = ko.observableArray([]);
    self.liabilityTypes = [
      { value: 'FIXED_DEPOSIT', label: 'Fixed deposit' },
      { value: 'SAVINGS_DEPOSIT', label: 'Savings deposit' },
      { value: 'RECURRING_DEPOSIT', label: 'Recurring deposit' },
      { value: 'OTHER_LIABILITY', label: 'Other liability' }
    ];
    self.busy = ko.observable(false);
    self.message = ko.observable('');
    self.editing = ko.observable(false);
    self.form = {
      liabilityId: ko.observable(''), accountNo: ko.observable(''), rateId: ko.observable(''),
      liabilityName: ko.observable(''), amount: ko.observable(''), interestRate: ko.observable(''),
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
        var result = await Promise.all([crud.list('liabilities'), crud.accounts(), crud.rates()]);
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
    self.edit = function (liability) {
      self.editing(true);
      populatingForm = true;
      self.form.liabilityId(liability.liabilityId);
      self.form.accountNo(liability.account && liability.account.accountNo);
      self.form.rateId(liability.interestRateDefinition && liability.interestRateDefinition.rateId);
      self.form.liabilityName(liability.liabilityName);
      self.form.amount(liability.amount);
      var rate = self.rates().find(function (item) {
        return String(item.rateId) === String(liability.interestRateDefinition && liability.interestRateDefinition.rateId);
      });
      self.form.interestRate(rate ? rate.baseRate : liability.interestRate);
      self.form.maturityDate(liability.maturityDate);
      self.form.currency(liability.currency);
      self.form.type(liability.type);
      populatingForm = false;
      window.scrollTo(0, 0);
    };
    self.form.accountNo.subscribe(function (accountNo) {
      if (populatingForm) return;
      var account = self.accounts().find(function (item) {
        return String(item.accountNo) === String(accountNo);
      });
      if (account && account.customerName) self.form.liabilityName(account.customerName);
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
        liabilityId: self.form.liabilityId() ? Number(self.form.liabilityId()) : null,
        accountNo: Number(self.form.accountNo()), rateId: Number(self.form.rateId()),
        liabilityName: self.form.liabilityName(), amount: Number(self.form.amount()),
        interestRate: Number(self.form.interestRate()), maturityDate: self.form.maturityDate(),
        currency: self.form.currency(), type: self.form.type()
      };
      if (!data.accountNo || !data.rateId || !data.liabilityName || !data.amount || !data.maturityDate || !data.type) {
        self.message('Complete all required fields.');
        return;
      }
      self.busy(true);
      try {
        if (self.editing()) await crud.update('liabilities', data.liabilityId, data);
        else await crud.create('liabilities', data);
        self.message('Liability saved successfully.');
        self.reset();
        await self.load();
      } catch (error) {
        self.message(error.message);
      } finally {
        self.busy(false);
      }
    };
    self.remove = async function (liability) {
      if (!confirm('Delete ' + liability.liabilityName + '?')) return;
      try {
        await crud.remove('liabilities', liability.liabilityId);
        await self.load();
      } catch (error) {
        self.message(error.message);
      }
    };
    self.connected = self.load;
  }

  return VM;
});
