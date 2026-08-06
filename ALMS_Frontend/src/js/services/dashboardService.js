define(['services/apiService'], function (apiService) {
  'use strict';

  function loadDashboardData() {
    return Promise.all([
      apiService.get('/assets'),
      apiService.get('/liabilities'),
      apiService.get('/accounts'),
      apiService.get('/scenarios'),
      apiService.get('/dashboard/summary'),
      apiService.get('/risk/interest-rate?shock=1.0'),
      apiService.get('/risk/liquidity'),
      apiService.get('/risk/credit'),
      apiService.get('/risk/data-quality')
    ]).then(function (results) {
      return {
        assets: Array.isArray(results[0]) ? results[0] : [],
        liabilities: Array.isArray(results[1]) ? results[1] : [],
        accounts: Array.isArray(results[2]) ? results[2] : [],
        scenarios: Array.isArray(results[3]) ? results[3] : [],
        summary: results[4] || {},
        interestRateRisk: results[5] || {},
        liquidityRisk: results[6] || {},
        creditRisk: results[7] || {},
        dataQuality: results[8] || {},
        source: 'backend',
        apiBase: apiService.getApiBase(),
        errors: []
      };
    });
  }

  function runScenario(scenarioId) {
    return apiService.get('/risk/scenarios/' + encodeURIComponent(scenarioId));
  }

  return {
    getApiBase: apiService.getApiBase,
    loadDashboardData: loadDashboardData,
    runScenario: runScenario
  };
});
