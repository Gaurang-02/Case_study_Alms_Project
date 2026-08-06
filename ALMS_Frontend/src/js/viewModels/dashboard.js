define([
  'knockout',
  'ojs/ojarraydataprovider',
  'services/dashboardService',
  'services/authService',
  'services/routerService',
  'ojs/ojchart'
], function (
  ko,
  ArrayDataProvider,
  dashboardService,
  authService,
  routerService
) {
  'use strict';

  var LAKH = 100000;
  var DAY = 24 * 60 * 60 * 1000;

  var ASSET_COLORS = [
    '#0b4a8a',
    '#1d79b7',
    '#50a4d5',
    '#9fd1eb',
    '#d7ecf7'
  ];

  var LIABILITY_COLORS = [
    '#6b3fa0',
    '#8e5bb8',
    '#b384cc',
    '#d4b7e2',
    '#eadcf0'
  ];

  var MATURITY_COLORS = {
    Assets: '#1779ba',
    Liabilities: '#f59e0b'
  };

  function emptyProvider() {
    return new ArrayDataProvider([], {
      keyAttributes: 'id'
    });
  }

  function toNumber(value) {
    var number = Number(value);
    return Number.isFinite(number) ? number : 0;
  }

  function sum(items, selector) {
    return items.reduce(function (total, item) {
      return total + toNumber(selector(item));
    }, 0);
  }

  function formatCurrency(value) {
    var amount = toNumber(value);
    var absolute = Math.abs(amount);
    var prefix = amount < 0 ? '-₹' : '₹';

    if (absolute >= 10000000) {
      return prefix + (absolute / 10000000).toFixed(2) + ' Cr';
    }

    if (absolute >= LAKH) {
      return prefix + (absolute / LAKH).toFixed(2) + ' L';
    }

    return new Intl.NumberFormat('en-IN', {
      style: 'currency',
      currency: 'INR',
      maximumFractionDigits: 0
    }).format(amount);
  }

  function formatPercent(value, digits) {
    return (
      toNumber(value).toFixed(
        typeof digits === 'number' ? digits : 2
      ) + '%'
    );
  }

  function humanize(value) {
    return String(value || 'Not specified')
      .replace(/_/g, ' ')
      .toLowerCase()
      .replace(/\b\w/g, function (letter) {
        return letter.toUpperCase();
      });
  }

  function parseDate(value) {
    if (!value) {
      return null;
    }

    var text = String(value);

    var date = new Date(
      text.length === 10
        ? text + 'T00:00:00'
        : text
    );

    return Number.isNaN(date.getTime()) ? null : date;
  }

  function formatDate(value) {
    var date = parseDate(value);

    if (!date) {
      return 'Not set';
    }

    return new Intl.DateTimeFormat('en-IN', {
      day: '2-digit',
      month: 'short',
      year: 'numeric'
    }).format(date);
  }

  function interestUntilMaturity(principal, interestRate, maturity) {
    var maturityDate = parseDate(maturity);
    if (!maturityDate) return 0;

    var today = new Date();
    today.setHours(0, 0, 0, 0);
    maturityDate.setHours(0, 0, 0, 0);
    var remainingDays = Math.max(0, (maturityDate - today) / DAY);
    var timeInYears = remainingDays / 365;

    return toNumber(principal) * toNumber(interestRate) * timeInYears / 100;
  }

  function annualAssetIncome(assets) {
    return sum(assets, function (asset) {
      return (
        toNumber(asset.principal) *
        toNumber(asset.interestRate) /
        100
      );
    });
  }

  function annualLiabilityExpense(liabilities) {
    return sum(liabilities, function (liability) {
      return (
        toNumber(liability.amount) *
        toNumber(liability.interestRate) /
        100
      );
    });
  }

  function weightedRate(items, amountProperty) {
    var principal = sum(items, function (item) {
      return item[amountProperty];
    });

    if (!principal) {
      return 0;
    }

    return sum(items, function (item) {
      return (
        toNumber(item[amountProperty]) *
        toNumber(item.interestRate)
      );
    }) / principal;
  }

  /*
   * Simplified parallel-rate scenario calculation.
   * Replace this with the backend risk endpoint when the final
   * scenario-calculation API is available.
   */
  function scenarioNii(assets, liabilities, rateChange) {
    var assetIncome = sum(assets, function (asset) {
      var shockedRate = Math.max(
        0,
        toNumber(asset.interestRate) +
        toNumber(rateChange)
      );

      return (
        toNumber(asset.principal) *
        shockedRate /
        100
      );
    });

    var liabilityExpense = sum(
      liabilities,
      function (liability) {
        var shockedRate = Math.max(
          0,
          toNumber(liability.interestRate) +
          toNumber(rateChange)
        );

        return (
          toNumber(liability.amount) *
          shockedRate /
          100
        );
      }
    );

    return assetIncome - liabilityExpense;
  }

  function DashboardViewModel() {
    var self = this;
    var toastTimer = null;

    self.currentUser = ko.observable(
      authService.getCurrentUser()
    );

    self.isLoading = ko.observable(true);

    self.statusMessage = ko.observable('');
    self.statusType = ko.observable('info');

    self.dataSourceText = ko.observable(
      'Connecting to the ALM API'
    );

    self.lastUpdatedText = ko.observable('');
    self.toastMessage = ko.observable('');

    self.assets = ko.observableArray([]);
    self.liabilities = ko.observableArray([]);
    self.accounts = ko.observableArray([]);
    self.scenarios = ko.observableArray([]);

    self.assetRows = ko.observableArray([]);
    self.liabilityRows = ko.observableArray([]);
    self.riskAlerts = ko.observableArray([]);
    self.selectedAssetType = ko.observable('');
    self.selectedLiabilityType = ko.observable('');
    self.reportData = ko.observable({});

    self.totalAssets = ko.observable(0);
    self.totalLiabilities = ko.observable(0);
    self.netPosition = ko.observable(0);
    self.netInterestIncome = ko.observable(0);

    self.assetYield = ko.observable(0);
    self.liabilityCost = ko.observable(0);

    self.liquidityCoverage = ko.observable(null);
    self.liquidAssets = ko.observable(0);
    self.shortTermObligations = ko.observable(0);

    self.assetMixDataProvider = ko.observable(
      emptyProvider()
    );

    self.liabilityMixDataProvider = ko.observable(
      emptyProvider()
    );

    self.maturityDataProvider = ko.observable(
      emptyProvider()
    );

    self.scenarioDataProvider = ko.observable(
      emptyProvider()
    );

    self.scenarioOptions = ko.observableArray([]);
    self.selectedScenarioId = ko.observable('base');

    self.chartLegend = {
      position: 'bottom',
      rendered: 'on'
    };

    self.hiddenLegend = {
      rendered: 'off'
    };

    self.assetPieStyle = {
      colors: ASSET_COLORS,
      pieInnerRadius: 0.60
    };

    self.liabilityPieStyle = {
      colors: LIABILITY_COLORS,
      pieInnerRadius: 0.60
    };

    self.maturityChartStyle = {
      colors: [
        MATURITY_COLORS.Assets,
        MATURITY_COLORS.Liabilities
      ]
    };

    self.scenarioChartStyle = {
      colors: ['#0b4a8a']
    };

    self.userFirstName = ko.pureComputed(function () {
      var user = self.currentUser();

      if (!user || !user.fullName) {
        return 'User';
      }

      return user.fullName
        .trim()
        .split(/\s+/)[0];
    });

    self.userEmail = ko.pureComputed(function () {
      var user = self.currentUser();

      return user && user.email
        ? user.email
        : '';
    });

    self.statusClass = ko.pureComputed(function () {
      return (
        'dashboard-notice--' +
        self.statusType()
      );
    });

    self.totalAssetsText = ko.pureComputed(function () {
      return formatCurrency(self.totalAssets());
    });

    self.totalLiabilitiesText = ko.pureComputed(
      function () {
        return formatCurrency(
          self.totalLiabilities()
        );
      }
    );

    self.netPositionText = ko.pureComputed(function () {
      return formatCurrency(self.netPosition());
    });

    self.netInterestIncomeText = ko.pureComputed(
      function () {
        return formatCurrency(
          self.netInterestIncome()
        );
      }
    );

    self.assetYieldText = ko.pureComputed(function () {
      return formatPercent(self.assetYield());
    });

    self.liabilityCostText = ko.pureComputed(
      function () {
        return formatPercent(
          self.liabilityCost()
        );
      }
    );

    self.spreadText = ko.pureComputed(function () {
      var spread =
        self.assetYield() -
        self.liabilityCost();

      var sign = spread > 0 ? '+' : '';

      return (
        sign +
        spread.toFixed(2) +
        ' pts'
      );
    });

    self.liquidityCoverageText = ko.pureComputed(
      function () {
        var coverage =
          self.liquidityCoverage();

        return coverage === null
          ? 'N/A'
          : (coverage * 100).toFixed(0) + '%';
      }
    );

    self.liquidityCoverageCaption = ko.pureComputed(
      function () {
        if (self.liquidityCoverage() === null) {
          return (
            'No obligations mature within 90 days'
          );
        }

        return (
          formatCurrency(self.liquidAssets()) +
          ' liquid against ' +
          formatCurrency(
            self.shortTermObligations()
          ) +
          ' due'
        );
      }
    );

    self.netPositionClass = ko.pureComputed(
      function () {
        return self.netPosition() >= 0
          ? 'metric-card--positive'
          : 'metric-card--negative';
      }
    );

    self.niiClass = ko.pureComputed(function () {
      return self.netInterestIncome() >= 0
        ? 'metric-card--positive'
        : 'metric-card--negative';
    });

    self.hasAssets = ko.pureComputed(function () {
      return self.assets().length > 0;
    });

    self.assetTypeSummaries = ko.pureComputed(function () {
      var groups = {};
      self.assets().forEach(function (asset) {
        var type = asset.type || 'OTHER_LOAN';
        if (!groups[type]) groups[type] = { rawType: type, count: 0, principal: 0 };
        groups[type].count += 1;
        groups[type].principal += toNumber(asset.principal);
      });
      return Object.keys(groups).sort().map(function (type) {
        var group = groups[type];
        return {
          rawType: group.rawType,
          type: humanize(group.rawType),
          countText: group.count + (group.count === 1 ? ' asset' : ' assets'),
          principalText: formatCurrency(group.principal)
        };
      });
    });

    self.filteredAssetRows = ko.pureComputed(function () {
      var selectedType = self.selectedAssetType();
      return self.assetRows().filter(function (row) {
        return !selectedType || row.rawType === selectedType;
      });
    });

    self.filteredAssetRecordText = ko.pureComputed(function () {
      var count = self.filteredAssetRows().length;
      return count + (count === 1 ? ' asset' : ' assets');
    });

    self.liabilityTypeSummaries = ko.pureComputed(function () {
      var groups = {};
      self.liabilities().forEach(function (liability) {
        var type = liability.type || 'OTHER_LIABILITY';
        if (!groups[type]) groups[type] = { rawType: type, count: 0, amount: 0 };
        groups[type].count += 1;
        groups[type].amount += toNumber(liability.amount);
      });
      return Object.keys(groups).sort().map(function (type) {
        var group = groups[type];
        return {
          rawType: group.rawType,
          type: humanize(group.rawType),
          countText: group.count + (group.count === 1 ? ' liability' : ' liabilities'),
          amountText: formatCurrency(group.amount)
        };
      });
    });

    self.filteredLiabilityRows = ko.pureComputed(function () {
      var selectedType = self.selectedLiabilityType();
      return self.liabilityRows().filter(function (row) {
        return !selectedType || row.rawType === selectedType;
      });
    });

    self.filteredLiabilityRecordText = ko.pureComputed(function () {
      var count = self.filteredLiabilityRows().length;
      return count + (count === 1 ? ' liability' : ' liabilities');
    });

    self.selectAssetType = function (summary) {
      self.selectedAssetType(summary.rawType);
      window.setTimeout(function () {
        var details = document.getElementById('assets');
        if (details) details.scrollIntoView({ behavior: 'smooth', block: 'start' });
      }, 0);
    };

    self.clearAssetTypeFilter = function () {
      self.selectedAssetType('');
    };

    self.selectLiabilityType = function (summary) {
      self.selectedLiabilityType(summary.rawType);
      window.setTimeout(function () {
        var details = document.getElementById('liabilities');
        if (details) details.scrollIntoView({ behavior: 'smooth', block: 'start' });
      }, 0);
    };

    self.clearLiabilityTypeFilter = function () {
      self.selectedLiabilityType('');
    };

    self.hasLiabilities = ko.pureComputed(
      function () {
        return self.liabilities().length > 0;
      }
    );

    self.assetRecordText = ko.pureComputed(
      function () {
        var count = self.assets().length;

        return (
          count +
          (count === 1 ? ' asset' : ' assets')
        );
      }
    );

    self.liabilityRecordText = ko.pureComputed(
      function () {
        var count =
          self.liabilities().length;

        return (
          count +
          (
            count === 1
              ? ' liability'
              : ' liabilities'
          )
        );
      }
    );

    self.accountRecordText = ko.pureComputed(
      function () {
        var count = self.accounts().length;

        return (
          count +
          (
            count === 1
              ? ' account'
              : ' accounts'
          )
        );
      }
    );

    self.scenarioRecordText = ko.pureComputed(
      function () {
        var count =
          self.scenarioOptions().length;

        return (
          count +
          (
            count === 1
              ? ' scenario'
              : ' scenarios'
          )
        );
      }
    );

    self.selectedScenario = ko.pureComputed(
      function () {
        var selectedId = String(
          self.selectedScenarioId() || 'base'
        );

        return (
          self.scenarioOptions().find(
            function (scenario) {
              return (
                String(scenario.id) ===
                selectedId
              );
            }
          ) || null
        );
      }
    );

    self.selectedScenarioNiiText = ko.pureComputed(
      function () {
        var scenario =
          self.selectedScenario();

        return scenario
          ? formatCurrency(
              scenario.niiValue
            )
          : '—';
      }
    );

    self.scenarioImpactText = ko.pureComputed(
      function () {
        var scenario =
          self.selectedScenario();

        var base =
          self.scenarioOptions().find(
            function (item) {
              return item.id === 'base';
            }
          );

        if (!scenario || !base) {
          return '';
        }

        var difference =
          scenario.niiValue -
          base.niiValue;

        if (Math.abs(difference) < 0.01) {
          return 'Current-rate baseline';
        }

        return (
          formatCurrency(
            Math.abs(difference)
          ) +
          (
            difference > 0
              ? ' improvement'
              : ' decline'
          ) +
          ' versus base'
        );
      }
    );

    self.selectedScenarioClass = ko.pureComputed(
      function () {
        var scenario =
          self.selectedScenario();

        return scenario &&
          scenario.niiValue >= 0
          ? 'scenario-result--positive'
          : 'scenario-result--negative';
      }
    );

    function showToast(message) {
      window.clearTimeout(toastTimer);

      self.toastMessage(message);

      toastTimer = window.setTimeout(
        function () {
          self.toastMessage('');
        },
        3500
      );
    }

    function buildMix(
      items,
      amountProperty,
      typeProperty,
      groupName,
      colors
    ) {
      var grouped = {};

      items.forEach(function (item) {
        var label = humanize(
          item[typeProperty] ||
          item.assetName ||
          item.liabilityName
        );

        grouped[label] =
          (grouped[label] || 0) +
          toNumber(item[amountProperty]);
      });

      return Object.keys(grouped).map(
        function (label, index) {
          return {
            id:
              groupName.toLowerCase() +
              '-' +
              index,

            group: groupName,
            series: label,
            value: grouped[label],

            color:
              colors[
                index % colors.length
              ],

            shortDesc:
              label +
              ': ' +
              formatCurrency(
                grouped[label]
              )
          };
        }
      );
    }

    function maturityBucket(value) {
      var maturity = parseDate(value);

      if (!maturity) {
        return 'No maturity';
      }

      var years =
        (
          maturity.getTime() -
          Date.now()
        ) /
        (365.25 * DAY);

      if (years <= 1) {
        return '0–1 year';
      }

      if (years <= 3) {
        return '1–3 years';
      }

      if (years <= 5) {
        return '3–5 years';
      }

      if (years <= 10) {
        return '5–10 years';
      }

      return '10+ years';
    }

    function buildMaturityProfile(
      assets,
      liabilities
    ) {
      var buckets = [
        '0–1 year',
        '1–3 years',
        '3–5 years',
        '5–10 years',
        '10+ years',
        'No maturity'
      ];

      var totals = {};

      buckets.forEach(function (bucket) {
        totals[bucket] = {
          Assets: 0,
          Liabilities: 0
        };
      });

      assets.forEach(function (asset) {
        var bucket = maturityBucket(
          asset.maturityDate
        );

        totals[bucket].Assets +=
          toNumber(asset.principal);
      });

      liabilities.forEach(
        function (liability) {
          var bucket = maturityBucket(
            liability.maturityDate
          );

          totals[bucket].Liabilities +=
            toNumber(liability.amount);
        }
      );

      var rows = [];

      buckets.forEach(
        function (bucket, bucketIndex) {
          [
            'Assets',
            'Liabilities'
          ].forEach(function (series) {
            var rawAmount =
              totals[bucket][series];

            rows.push({
              id:
                'maturity-' +
                bucketIndex +
                '-' +
                series.toLowerCase(),

              group: bucket,
              series: series,
              value: rawAmount / LAKH,

              color:
                MATURITY_COLORS[series],

              shortDesc:
                series +
                ', ' +
                bucket +
                ': ' +
                formatCurrency(rawAmount)
            });
          });
        }
      );

      self.maturityDataProvider(
        new ArrayDataProvider(rows, {
          keyAttributes: 'id'
        })
      );

      return totals;
    }

    function buildScenarioOptions(
      rawScenarios,
      assets,
      liabilities
    ) {
      var base = {
        id: 'base',
        name: 'Base case',
        rateChange: 0,
        description:
          'Current asset and liability rates.'
      };

      var mapped = (
        Array.isArray(rawScenarios)
          ? rawScenarios
          : []
      ).map(function (scenario, index) {
        return {
          id:
            'scenario-' +
            String(
              scenario.scenarioId !== undefined
                ? scenario.scenarioId
                : index
            ),

          name:
            scenario.scenarioName ||
            'Scenario ' + (index + 1),

          rateChange:
            toNumber(
              scenario.rateChange
            ),

          description:
            scenario.description ||
            'Parallel interest-rate scenario.'
        };
      });

      if (!mapped.length) {
        mapped = [
          {
            id: 'rate-up-100',
            name: 'Rates +1.00%',
            rateChange: 1,
            description:
              'Parallel one-point rate increase.'
          },
          {
            id: 'rate-down-100',
            name: 'Rates -1.00%',
            rateChange: -1,
            description:
              'Parallel one-point rate decrease.'
          },
          {
            id: 'rate-up-200',
            name: 'Rates +2.00%',
            rateChange: 2,
            description:
              'Severe upward-rate scenario.'
          }
        ];
      }

      var options = [base]
        .concat(mapped)
        .map(function (scenario) {
          return {
            id: String(scenario.id),
            name: scenario.name,
            rateChange:
              scenario.rateChange,
            description:
              scenario.description,

            niiValue: scenarioNii(
              assets,
              liabilities,
              scenario.rateChange
            )
          };
        });

      var baseValue =
        options[0].niiValue;

      var rows = options.map(
        function (scenario, index) {
          var color = '#0b4a8a';

          if (
            index > 0 &&
            scenario.niiValue > baseValue
          ) {
            color = '#16805c';
          } else if (
            index > 0 &&
            scenario.niiValue < baseValue
          ) {
            color = '#c84c4c';
          }

          return {
            id:
              'scenario-chart-' +
              index,

            group: scenario.name,
            series: 'Annual NII',
            value:
              scenario.niiValue /
              LAKH,

            color: color,

            shortDesc:
              scenario.name +
              ': ' +
              formatCurrency(
                scenario.niiValue
              )
          };
        }
      );

      self.scenarioOptions(options);

      self.scenarioDataProvider(
        new ArrayDataProvider(rows, {
          keyAttributes: 'id'
        })
      );

      var selectedExists =
        options.some(function (scenario) {
          return (
            scenario.id ===
            String(
              self.selectedScenarioId()
            )
          );
        });

      if (!selectedExists) {
        self.selectedScenarioId('base');
      }
    }

    function calculateLiquidity(
      assets,
      liabilities
    ) {
      var horizon = new Date(
        Date.now() + 90 * DAY
      );

      var liquid = sum(
        assets.filter(function (asset) {
          var type = String(
            asset.type || ''
          ).toUpperCase();

          var maturity = parseDate(
            asset.maturityDate
          );

          return (
            type.indexOf('CASH') >= 0 ||
            type.indexOf('BOND') >= 0 ||
            type.indexOf('TREASURY') >= 0 ||
            (
              maturity &&
              maturity <= horizon
            )
          );
        }),
        function (asset) {
          return asset.principal;
        }
      );

      var shortTerm = sum(
        liabilities.filter(
          function (liability) {
            var type = String(
              liability.type || ''
            ).toUpperCase();

            var maturity = parseDate(
              liability.maturityDate
            );

            return (
              type.indexOf('SAVINGS') >= 0 ||
              (
                maturity &&
                maturity <= horizon
              )
            );
          }
        ),
        function (liability) {
          return liability.amount;
        }
      );

      self.liquidAssets(liquid);
      self.shortTermObligations(shortTerm);

      self.liquidityCoverage(
        shortTerm > 0
          ? liquid / shortTerm
          : null
      );
    }

    function buildTableRows(
      assets,
      liabilities
    ) {
      self.assetRows(
        assets.map(function (asset) {
          var totalInterest = interestUntilMaturity(asset.principal, asset.interestRate, asset.maturityDate);

          return {
            id: asset.assetId,

            name:
              asset.assetName ||
              'Unnamed asset',

            type: humanize(asset.type),
            rawType: asset.type || 'OTHER_LOAN',

            amountText:
              formatCurrency(
                asset.principal
              ),

            rateText:
              formatPercent(
                asset.interestRate
              ),

            maturityText:
              formatDate(
                asset.maturityDate
              ),

            incomeText:
              formatCurrency(
                totalInterest
              )
          };
        })
      );

      self.liabilityRows(
        liabilities.map(
          function (liability) {
            var totalInterest = interestUntilMaturity(
              liability.amount,
              liability.interestRate,
              liability.maturityDate
            );

            return {
              id:
                liability.liabilityId,

              name:
                liability.liabilityName ||
                'Unnamed liability',

              type:
                humanize(
                  liability.type
                ),
              rawType: liability.type || 'OTHER_LIABILITY',

              amountText:
                formatCurrency(
                  liability.amount
                ),

              rateText:
                formatPercent(
                  liability.interestRate
                ),

              maturityText:
                formatDate(
                  liability.maturityDate
                ),

              expenseText:
                formatCurrency(
                  totalInterest
                )
            };
          }
        )
      );
    }

    function buildRiskAlerts(
      data,
      maturityTotals
    ) {
      var alerts = [];

      var netPosition =
        self.netPosition();

      var annualNii =
        self.netInterestIncome();

      var coverage =
        self.liquidityCoverage();

      var spread =
        self.assetYield() -
        self.liabilityCost();

      if (netPosition < 0) {
        alerts.push({
          cssClass: 'risk-alert--high',
          level: 'High',

          title:
            'Negative balance-sheet gap',

          description:
            'Liabilities exceed assets by ' +
            formatCurrency(
              Math.abs(netPosition)
            ) +
            '.'
        });
      } else {
        alerts.push({
          cssClass: 'risk-alert--good',
          level: 'Stable',

          title:
            'Positive net position',

          description:
            'Assets exceed liabilities by ' +
            formatCurrency(netPosition) +
            '.'
        });
      }

      if (annualNii < 0) {
        alerts.push({
          cssClass: 'risk-alert--high',
          level: 'High',

          title:
            'Negative annual net interest income',

          description:
            'Estimated interest expense exceeds income by ' +
            formatCurrency(
              Math.abs(annualNii)
            ) +
            '.'
        });
      }

      if (spread < 0) {
        alerts.push({
          cssClass: 'risk-alert--medium',
          level: 'Review',

          title:
            'Negative interest spread',

          description:
            'Weighted liability cost is ' +
            Math.abs(spread).toFixed(2) +
            ' points above asset yield.'
        });
      }

      if (coverage === null) {
        alerts.push({
          cssClass: 'risk-alert--info',
          level: 'Info',

          title:
            'No near-term obligation detected',

          description:
            'No liability in the current data matures within the next 90 days.'
        });
      } else if (coverage < 1) {
        alerts.push({
          cssClass: 'risk-alert--high',
          level: 'High',

          title:
            'Liquidity coverage below 100%',

          description:
            'Liquid resources do not fully cover obligations due within 90 days.'
        });
      }

      var largestLiabilityBucket =
        Object.keys(
          maturityTotals
        ).reduce(
          function (largest, bucket) {
            var amount =
              maturityTotals[bucket]
                .Liabilities;

            return amount >
              largest.amount
              ? {
                  name: bucket,
                  amount: amount
                }
              : largest;
          },
          {
            name: '',
            amount: 0
          }
        );

      if (
        largestLiabilityBucket.amount >
        0
      ) {
        alerts.push({
          cssClass: 'risk-alert--info',
          level: 'Watch',

          title:
            'Largest maturity concentration',

          description:
            formatCurrency(
              largestLiabilityBucket.amount
            ) +
            ' of liabilities fall in the ' +
            largestLiabilityBucket.name +
            ' bucket.'
        });
      }

      if (data.source !== 'backend') {
        alerts.push({
          cssClass: 'risk-alert--medium',
          level: 'Data',

          title:
            'API connection requires attention',

          description:
            'At least one section is using the supplied project seed data.'
        });
      }

      self.riskAlerts(
        alerts.slice(0, 5)
      );
    }

    function updateDashboard(data) {
      self.reportData(data || {});
      var assets = Array.isArray(
        data.assets
      )
        ? data.assets
        : [];

      var liabilities = Array.isArray(
        data.liabilities
      )
        ? data.liabilities
        : [];

      var accounts = Array.isArray(
        data.accounts
      )
        ? data.accounts
        : [];

      var scenarios = Array.isArray(
        data.scenarios
      )
        ? data.scenarios
        : [];

      self.assets(assets);
      self.liabilities(liabilities);
      self.accounts(accounts);
      self.scenarios(scenarios);

      var summary = data.summary || {};
      var totalAssets = toNumber(summary.totalAssets);
      var totalLiabilities = toNumber(summary.totalLiabilities);
      var netPosition = toNumber(summary.netPosition);
      var netInterestIncome = toNumber(summary.netInterestIncome);

      self.totalAssets(totalAssets);

      self.totalLiabilities(
        totalLiabilities
      );

      self.netPosition(netPosition);
      self.netInterestIncome(netInterestIncome);
      self.assetYield(toNumber(summary.weightedAssetYield));
      self.liabilityCost(toNumber(summary.weightedLiabilityCost));

      calculateLiquidity(
        assets,
        liabilities
      );

      buildTableRows(
        assets,
        liabilities
      );

      var assetMix = buildMix(
        assets,
        'principal',
        'type',
        'Assets',
        ASSET_COLORS
      );

      var liabilityMix = buildMix(
        liabilities,
        'amount',
        'type',
        'Liabilities',
        LIABILITY_COLORS
      );

      self.assetMixDataProvider(
        new ArrayDataProvider(
          assetMix,
          {
            keyAttributes: 'id'
          }
        )
      );

      self.liabilityMixDataProvider(
        new ArrayDataProvider(
          liabilityMix,
          {
            keyAttributes: 'id'
          }
        )
      );

      var maturityTotals =
        buildMaturityProfile(
          assets,
          liabilities
        );

      buildScenarioOptions(
        scenarios,
        assets,
        liabilities
      );

      buildRiskAlerts(
        data,
        maturityTotals
      );

      self.lastUpdatedText(
        new Intl.DateTimeFormat(
          'en-IN',
          {
            day: '2-digit',
            month: 'short',
            year: 'numeric',
            hour: '2-digit',
            minute: '2-digit'
          }
        ).format(new Date())
      );
    }

    self.refreshData = async function () {
      if (self.isLoading()) {
        return;
      }

      self.isLoading(true);
      self.statusMessage('');

      try {
        var data =
          await dashboardService
            .loadDashboardData();

        updateDashboard(data);

        if (data.source === 'backend') {
          self.dataSourceText(
            'Live backend data'
          );

          self.statusType('success');

          self.statusMessage(
            'Dashboard data refreshed successfully.'
          );
        }
      } catch (error) {
        if (error && error.status === 401) {
          authService.signOut();
          window.sessionStorage.setItem('almSuite.authMessage', 'Your session has expired. Please sign in again.');
          routerService.go('login');
          return;
        }
        self.dataSourceText(
          'Data unavailable'
        );

        self.statusType('error');

        self.statusMessage(
          error && error.message
            ? error.message
            : 'Unable to load the dashboard.'
        );
      } finally {
        self.isLoading(false);

        window.setTimeout(
          function () {
            window.dispatchEvent(
              new Event('resize')
            );
          },
          50
        );
      }
    };

    self.exportCsv = function () {
      var rows = [];
      var report = self.reportData() || {};

      function addSection(title, headers, sectionRows) {
        rows.push([title]);
        if (headers && headers.length) rows.push(headers);
        sectionRows.forEach(function (row) { rows.push(row); });
        rows.push([]);
      }

      function readableKey(key) {
        return String(key).replace(/([A-Z])/g, ' $1').replace(/^./, function (letter) {
          return letter.toUpperCase();
        });
      }

      function keyValueRows(values) {
        return Object.keys(values || {}).map(function (key) {
          return [readableKey(key), values[key]];
        });
      }

      addSection('ALM FULL DASHBOARD REPORT', ['Report detail', 'Value'], [
        ['Generated at', new Date().toLocaleString('en-IN')],
        ['Data source', self.dataSourceText()]
      ]);
      addSection('OVERVIEW', ['Metric', 'Value (INR / %)'], [
        ['Total assets', self.totalAssets()],
        ['Total liabilities', self.totalLiabilities()],
        ['Net position', self.netPosition()],
        ['Annual net interest income', self.netInterestIncome()],
        ['Weighted asset yield (%)', self.assetYield()],
        ['Weighted liability cost (%)', self.liabilityCost()],
        ['Rate spread (points)', self.assetYield() - self.liabilityCost()],
        ['90-day liquid assets', self.liquidAssets()],
        ['90-day short-term liabilities', self.shortTermObligations()],
        ['90-day liquidity coverage (%)', self.liquidityCoverage() === null ? 'N/A' : self.liquidityCoverage() * 100]
      ]);

      addSection('ASSET DETAILS', ['Asset', 'Account number', 'Customer', 'Type', 'Principal (INR)', 'Rate (%)', 'Maturity date', 'Interest until maturity (INR)'],
        self.assets().map(function (asset) {
          return [
            asset.assetName || '', asset.account && asset.account.accountNo || '',
            asset.account && asset.account.customer && asset.account.customer.fullName || '',
            humanize(asset.type), toNumber(asset.principal), toNumber(asset.interestRate),
            asset.maturityDate || '', interestUntilMaturity(asset.principal, asset.interestRate, asset.maturityDate)
          ];
        })
      );

      addSection('LIABILITY DETAILS', ['Liability', 'Account number', 'Customer', 'Type', 'Amount (INR)', 'Rate (%)', 'Maturity date', 'Interest until maturity (INR)'],
        self.liabilities().map(function (liability) {
          return [
            liability.liabilityName || '', liability.account && liability.account.accountNo || '',
            liability.account && liability.account.customer && liability.account.customer.fullName || '',
            humanize(liability.type), toNumber(liability.amount), toNumber(liability.interestRate),
            liability.maturityDate || 'On demand', interestUntilMaturity(liability.amount, liability.interestRate, liability.maturityDate)
          ];
        })
      );

      addSection('ACCOUNT DETAILS', ['Account number', 'Customer', 'Account type', 'Balance (INR)', 'Currency', 'Open date', 'Status'],
        self.accounts().map(function (account) {
          return [account.accountNo || '', account.customer && account.customer.fullName || '', account.accountType || '', toNumber(account.balance), account.currency || '', account.openDate || '', account.status || ''];
        })
      );

      addSection('SCENARIO ANALYSIS', ['Scenario', 'Rate change (%)', 'Estimated annual NII (INR)', 'Impact vs base (INR)', 'Description'],
        self.scenarioOptions().map(function (scenario) {
          var base = self.scenarioOptions().find(function (item) { return item.id === 'base'; });
          return [scenario.name, scenario.rateChange, scenario.niiValue, base ? scenario.niiValue - base.niiValue : 0, scenario.description];
        })
      );

      addSection('INTEREST-RATE RISK', ['Metric', 'Value'], keyValueRows(report.interestRateRisk));
      addSection('LIQUIDITY RISK', ['Metric', 'Value'], keyValueRows(report.liquidityRisk));
      addSection('CREDIT RISK', ['Metric', 'Value'], keyValueRows(report.creditRisk));
      addSection('DATA QUALITY', ['Metric', 'Value'], keyValueRows(report.dataQuality));

      function escapeCsv(value) {
        var text = String(
          value === null ||
          value === undefined
            ? ''
            : value
        );

        return (
          '"' +
          text.replace(
            /"/g,
            '""'
          ) +
          '"'
        );
      }

      var csv = rows
        .map(function (row) {
          return row
            .map(escapeCsv)
            .join(',');
        })
        .join('\r\n');

      var blob = new Blob(
        [csv],
        {
          type:
            'text/csv;charset=utf-8'
        }
      );

      var url =
        URL.createObjectURL(blob);

      var link =
        document.createElement('a');

      link.href = url;

      link.download =
        'alm-position-' +
        new Date()
          .toISOString()
          .slice(0, 10) +
        '.csv';

      document.body.appendChild(link);
      link.click();
      link.remove();

      URL.revokeObjectURL(url);

      showToast(
        'The full ALM dashboard report has been exported.'
      );
    };

    self.announceScenario = function () {
      var scenario =
        self.selectedScenario();

      if (scenario) {
        showToast(
          scenario.name +
          ' selected. Estimated annual NII: ' +
          formatCurrency(
            scenario.niiValue
          ) +
          '.'
        );
      }
    };

    self.connected = function () {
      var user =
        authService.getCurrentUser();

      if (!user) {
        window.sessionStorage.setItem(
          'almSuite.authMessage',
          'Sign in to open the ALM dashboard.'
        );

        routerService.go('login');
        return;
      }

      self.currentUser(user);

      self.isLoading(false);
      self.refreshData();
    };

    self.disconnected = function () {
      window.clearTimeout(
        toastTimer
      );
    };
  }

  return DashboardViewModel;
});
