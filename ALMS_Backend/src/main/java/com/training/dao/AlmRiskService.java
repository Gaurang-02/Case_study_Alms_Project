package com.training.dao;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.training.model.Asset;
import com.training.model.Customer;
import com.training.model.InterestRate;
import com.training.model.Liability;
import com.training.repository.AssetRepository;
import com.training.repository.CustomerRepository;
import com.training.repository.LiabilityRepository;
import com.training.repository.ScenarioRepository;

@Service
@Transactional(readOnly = true)
public class AlmRiskService {

    private final AssetRepository assetRepository;
    private final LiabilityRepository liabilityRepository;
    private final CustomerRepository customerRepository;
    private final ScenarioRepository scenarioRepository;

    public AlmRiskService(AssetRepository assetRepository, LiabilityRepository liabilityRepository,
            CustomerRepository customerRepository,
            ScenarioRepository scenarioRepository) {
        this.assetRepository = assetRepository;
        this.liabilityRepository = liabilityRepository;
        this.customerRepository = customerRepository;
        this.scenarioRepository = scenarioRepository;
    }

    public Map<String, Object> getInterestRateRisk(double rateShock) {
        List<Asset> assets = assetRepository.findAll();
        List<Liability> liabilities = liabilityRepository.findAll();

        double assetIncome = assets.stream().mapToDouble(a -> a.getPrincipal() * a.getInterestRate() / 100).sum();
        double liabilityExpense = liabilities.stream().mapToDouble(l -> l.getAmount() * l.getInterestRate() / 100).sum();
        double rateSensitiveAssets = assets.stream().filter(a -> isFloatingRate(a.getInterestRateDefinition()))
                .mapToDouble(Asset::getPrincipal).sum();
        double rateSensitiveLiabilities = liabilities.stream().filter(l -> isFloatingRate(l.getInterestRateDefinition()))
                .mapToDouble(Liability::getAmount).sum();

        double currentNii = assetIncome - liabilityExpense;
        double shockedAssetIncome = assetIncome + (rateSensitiveAssets * rateShock / 100);
        double shockedLiabilityExpense = liabilityExpense + (rateSensitiveLiabilities * rateShock / 100);
        double shockedNii = shockedAssetIncome - shockedLiabilityExpense;
        double niiImpact = shockedNii - currentNii;

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("shockPercent", rateShock);
        result.put("assetCount", assets.size());
        result.put("liabilityCount", liabilities.size());
        result.put("currentAssetInterestIncome", round(assetIncome));
        result.put("currentLiabilityInterestExpense", round(liabilityExpense));
        result.put("currentNetInterestIncome", round(currentNii));
        result.put("shockedAssetInterestIncome", round(shockedAssetIncome));
        result.put("shockedLiabilityInterestExpense", round(shockedLiabilityExpense));
        result.put("shockedNetInterestIncome", round(shockedNii));
        result.put("netInterestIncomeImpact", round(niiImpact));
        result.put("riskLevel", niiImpact < 0 ? "HIGH" : "LOW");
        return result;
    }

    public Map<String, Object> getLiquidityRisk() {
        LocalDate horizon = LocalDate.now().plusDays(90);
        List<Asset> assets = assetRepository.findAll();
        List<Liability> liabilities = liabilityRepository.findAll();
        double totalAssets = assets.stream().mapToDouble(Asset::getPrincipal).sum();
        double totalLiabilities = liabilities.stream().mapToDouble(Liability::getAmount).sum();
        double liquidAssets = assets.stream().filter(a -> isLiquid(a, horizon))
                .mapToDouble(Asset::getPrincipal).sum();
        double shortTermLiabilities = liabilities.stream().filter(l -> isShortTermObligation(l, horizon))
                .mapToDouble(Liability::getAmount).sum();
        double ratio = shortTermLiabilities == 0 ? 0 : liquidAssets / shortTermLiabilities;

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("assessmentHorizonDays", 90);
        result.put("totalAssets", round(totalAssets));
        result.put("totalLiabilities", round(totalLiabilities));
        result.put("liquidAssets", round(liquidAssets));
        result.put("shortTermLiabilities", round(shortTermLiabilities));
        result.put("liquidityCoverageRatio", round(ratio));
        result.put("liquidityCoveragePercent", round(ratio * 100));
        result.put("fundingGap", round(liquidAssets - shortTermLiabilities));
        result.put("riskLevel", ratio >= 1 ? "LOW" : ratio >= 0.75 ? "MEDIUM" : "HIGH");
        return result;
    }

    public Map<String, Object> getCreditRisk() {
        List<Customer> customers = customerRepository.findAll();
        long highRiskCustomers = customers.stream().filter(c -> c.getCreditScore() < 650).count();
        long mediumRiskCustomers = customers.stream().filter(c -> c.getCreditScore() >= 650 && c.getCreditScore() < 750).count();
        long lowRiskCustomers = customers.stream().filter(c -> c.getCreditScore() >= 750).count();
        double totalCreditExposure = assetRepository.findAll().stream().mapToDouble(Asset::getPrincipal).sum();
        double highRiskExposure = assetRepository.findAll().stream().filter(this::belongsToHighRiskCustomer)
                .mapToDouble(Asset::getPrincipal).sum();
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("totalCustomers", customers.size());
        result.put("averageCreditScore", round(customers.stream().mapToInt(Customer::getCreditScore).average().orElse(0)));
        result.put("highRiskCustomers", highRiskCustomers);
        result.put("mediumRiskCustomers", mediumRiskCustomers);
        result.put("lowRiskCustomers", lowRiskCustomers);
        result.put("totalCreditExposure", round(totalCreditExposure));
        result.put("highRiskExposure", round(highRiskExposure));
        result.put("highRiskExposurePercent", round(totalCreditExposure == 0 ? 0 : highRiskExposure * 100 / totalCreditExposure));
        result.put("riskLevel", highRiskExposure > 0 ? "HIGH" : "LOW");
        return result;
    }

    public Map<String, Object> getDataQualityReport() {
        List<Asset> assets = assetRepository.findAll();
        List<Liability> liabilities = liabilityRepository.findAll();
        List<Customer> customers = customerRepository.findAll();
        long invalidAssets = assets.stream().filter(a -> a.getPrincipal() <= 0 || a.getMaturityDate() == null).count();
        long invalidLiabilities = liabilities.stream().filter(l -> l.getAmount() <= 0 || l.getMaturityDate() == null).count();
        long invalidCustomers = customers.stream()
                .filter(c -> isBlank(c.getFullName()) || isBlank(c.getEmail()) || c.getCreditScore() <= 0).count();
        long totalRecords = (long) assets.size() + liabilities.size() + customers.size();
        long invalidRecords = invalidAssets + invalidLiabilities + invalidCustomers;

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("assetRecords", assets.size());
        result.put("liabilityRecords", liabilities.size());
        result.put("customerRecords", customers.size());
        result.put("totalRecords", totalRecords);
        result.put("invalidAssetRecords", invalidAssets);
        result.put("invalidLiabilityRecords", invalidLiabilities);
        result.put("invalidCustomerRecords", invalidCustomers);
        result.put("invalidRecords", invalidRecords);
        result.put("completenessPercent", round(totalRecords == 0 ? 0 : (totalRecords - invalidRecords) * 100.0 / totalRecords));
        result.put("qualityStatus", invalidRecords == 0 ? "VALID" : "REVIEW_REQUIRED");
        return result;
    }

    public Optional<Map<String, Object>> getScenarioAnalysis(int scenarioId) {
        return scenarioRepository.findById(scenarioId).map(scenario -> {
            Map<String, Object> result = new LinkedHashMap<>();
            result.put("scenarioId", scenario.getScenarioId());
            result.put("scenarioName", scenario.getScenarioName());
            result.put("description", scenario.getDescription());
            result.put("createdBy", scenario.getCreatedBy().getUsername());
            result.put("interestRateRisk", getInterestRateRisk(scenario.getRateChange()));
            result.put("liquidityRisk", getLiquidityRisk());
            result.put("creditRisk", getCreditRisk());
            return result;
        });
    }

    public Map<String, Object> getDashboard() {
        List<Asset> assets = assetRepository.findAll();
        List<Liability> liabilities = liabilityRepository.findAll();

        double totalAssets = assets.stream().mapToDouble(Asset::getPrincipal).sum();
        double totalLiabilities = liabilities.stream().mapToDouble(Liability::getAmount).sum();
        double assetIncome = assets.stream()
                .mapToDouble(asset -> asset.getPrincipal() * asset.getInterestRate() / 100)
                .sum();
        double liabilityExpense = liabilities.stream()
                .mapToDouble(liability -> liability.getAmount() * liability.getInterestRate() / 100)
                .sum();
        double weightedAssetYield = totalAssets == 0 ? 0 : assets.stream()
                .mapToDouble(asset -> asset.getPrincipal() * asset.getInterestRate())
                .sum() / totalAssets;
        double weightedLiabilityCost = totalLiabilities == 0 ? 0 : liabilities.stream()
                .mapToDouble(liability -> liability.getAmount() * liability.getInterestRate())
                .sum() / totalLiabilities;

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("totalAssets", round(totalAssets));
        result.put("totalLiabilities", round(totalLiabilities));
        result.put("netPosition", round(totalAssets - totalLiabilities));
        result.put("assetInterestIncome", round(assetIncome));
        result.put("liabilityInterestExpense", round(liabilityExpense));
        result.put("netInterestIncome", round(assetIncome - liabilityExpense));
        result.put("weightedAssetYield", round(weightedAssetYield));
        result.put("weightedLiabilityCost", round(weightedLiabilityCost));
        result.put("interestRateSpread", round(weightedAssetYield - weightedLiabilityCost));
        result.put("interestRateRisk", getInterestRateRisk(1.0));
        result.put("liquidityRisk", getLiquidityRisk());
        result.put("creditRisk", getCreditRisk());
        result.put("dataQuality", getDataQualityReport());
        return result;
    }

    private boolean isFloatingRate(InterestRate interestRate) {
        return interestRate != null && "FLOATING".equalsIgnoreCase(interestRate.getRateType());
    }

    private boolean belongsToHighRiskCustomer(Asset asset) {
        return asset.getAccount() != null && asset.getAccount().getCustomer() != null
                && asset.getAccount().getCustomer().getCreditScore() < 650;
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private List<Map<String, Object>> getLoanInterestDetails(List<Asset> assets) {
        List<Map<String, Object>> details = new ArrayList<>();
        for (Asset asset : assets) {
            Map<String, Object> loan = new LinkedHashMap<>();
            loan.put("assetId", asset.getAssetId());
            loan.put("loanName", asset.getAssetName());
            loan.put("customer", asset.getAccount().getCustomer().getFullName());
            loan.put("loanPrincipal", round(asset.getPrincipal()));
            loan.put("interestRatePercent", asset.getInterestRate());
            loan.put("rateType", getRateType(asset.getInterestRateDefinition()));
            loan.put("annualInterestIncome", round(asset.getPrincipal() * asset.getInterestRate() / 100));
            details.add(loan);
        }
        return details;
    }

    private List<Map<String, Object>> getDepositInterestDetails(List<Liability> liabilities) {
        List<Map<String, Object>> details = new ArrayList<>();
        for (Liability liability : liabilities) {
            Map<String, Object> deposit = new LinkedHashMap<>();
            deposit.put("liabilityId", liability.getLiabilityId());
            deposit.put("depositName", liability.getLiabilityName());
            deposit.put("customer", liability.getAccount().getCustomer().getFullName());
            deposit.put("depositAmount", round(liability.getAmount()));
            deposit.put("interestRatePercent", liability.getInterestRate());
            deposit.put("rateType", getRateType(liability.getInterestRateDefinition()));
            deposit.put("annualInterestExpense", round(liability.getAmount() * liability.getInterestRate() / 100));
            details.add(deposit);
        }
        return details;
    }

    private String getRateType(InterestRate interestRate) {
        return interestRate == null ? "NOT_CONFIGURED" : interestRate.getRateType();
    }

    private boolean isLiquid(Asset asset, LocalDate horizon) {
        String type = asset.getType() == null ? "" : asset.getType().toUpperCase(Locale.ROOT);
        return type.contains("CASH") || type.contains("BOND") || type.contains("TREASURY")
                || (asset.getMaturityDate() != null && !asset.getMaturityDate().isAfter(horizon));
    }

    private boolean isShortTermObligation(Liability liability, LocalDate horizon) {
        String type = liability.getType() == null ? "" : liability.getType().toUpperCase(Locale.ROOT);
        return type.contains("SAVINGS")
                || (liability.getMaturityDate() != null && !liability.getMaturityDate().isAfter(horizon));
    }

    private double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
