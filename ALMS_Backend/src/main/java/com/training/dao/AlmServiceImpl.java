package com.training.dao;

import com.training.model.*;
import com.training.dao.AlmService;
import com.training.dao.AlmRiskService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@Transactional(readOnly = false)
public class AlmServiceImpl implements AlmService {

    private final AlmRiskService almRiskService;

    private final Map<Integer, Asset> assets = new LinkedHashMap<>();
    private final Map<Integer, Liability> liabilities = new LinkedHashMap<>();
    private final Map<Integer, Customer> customers = new LinkedHashMap<>();
    private final Map<Long, Account> accounts = new LinkedHashMap<>();
    private final Map<Integer, InterestRate> interestRates = new LinkedHashMap<>();
    private final Map<Integer, User> users = new LinkedHashMap<>();
    private final Map<Integer, Scenario> scenarios = new LinkedHashMap<>();

    @Override
    public void addAsset(Asset asset) { assets.put(asset.getAssetId(), asset); }

    @Override
    public void addLiability(Liability liability) { liabilities.put(liability.getLiabilityId(), liability); }

    @Override
    public void addCustomer(Customer customer) { customers.put(customer.getCustomerId(), customer); }

    @Override
    public void addAccount(Account account) { accounts.put(account.getAccountNo(), account); }

    @Override
    public void addInterestRate(InterestRate interestRate) { interestRates.put(interestRate.getRateId(), interestRate); }

    @Override
    public void addUser(User user) { users.put(user.getUserId(), user); }

    @Override
    public void addScenario(Scenario scenario) { scenarios.put(scenario.getScenarioId(), scenario); }

    @Override
    public List<Asset> getAssets() { return new ArrayList<>(assets.values()); }

    @Override
    public List<Liability> getLiabilities() { return new ArrayList<>(liabilities.values()); }

    @Override
    public List<Customer> getCustomers() { return new ArrayList<>(customers.values()); }

    @Override
    public List<Account> getAccounts() { return new ArrayList<>(accounts.values()); }

    @Override
    public List<InterestRate> getInterestRates() { return new ArrayList<>(interestRates.values()); }

    @Override
    public List<User> getUsers() { return new ArrayList<>(users.values()); }

    @Override
    public List<Scenario> getScenarios() { return new ArrayList<>(scenarios.values()); }

    @Override
    public Optional<Asset> findAssetById(int assetId) { return Optional.ofNullable(assets.get(assetId)); }

    @Override
    public Optional<Liability> findLiabilityById(int liabilityId) { return Optional.ofNullable(liabilities.get(liabilityId)); }

    @Override
    public Optional<Customer> findCustomerById(int customerId) { return Optional.ofNullable(customers.get(customerId)); }

    @Override
    public Optional<Account> findAccountByNo(long accountNo) { return Optional.ofNullable(accounts.get(accountNo)); }

    @Override
    public Optional<InterestRate> findInterestRateById(int rateId) { return Optional.ofNullable(interestRates.get(rateId)); }

    @Override
    public Optional<User> findUserById(int userId) { return Optional.ofNullable(users.get(userId)); }

    @Override
    public Optional<Scenario> findScenarioById(int scenarioId) { return Optional.ofNullable(scenarios.get(scenarioId)); }

    @Override
    public void updateAsset(Asset asset) { assets.put(asset.getAssetId(), asset); }

    @Override
    public void updateLiability(Liability liability) { liabilities.put(liability.getLiabilityId(), liability); }

    @Override
    public void updateCustomer(Customer customer) { customers.put(customer.getCustomerId(), customer); }

    @Override
    public void updateAccount(Account account) { accounts.put(account.getAccountNo(), account); }

    @Override
    public void updateInterestRate(InterestRate interestRate) { interestRates.put(interestRate.getRateId(), interestRate); }

    @Override
    public void updateUser(User user) { users.put(user.getUserId(), user); }

    @Override
    public void updateScenario(Scenario scenario) { scenarios.put(scenario.getScenarioId(), scenario); }

    @Override
    public void deleteAsset(int assetId) { assets.remove(assetId); }

    @Override
    public void deleteLiability(int liabilityId) { liabilities.remove(liabilityId); }

    @Override
    public void deleteCustomer(int customerId) { customers.remove(customerId); }

    @Override
    public void deleteAccount(long accountNo) { accounts.remove(accountNo); }

    @Override
    public void deleteInterestRate(int rateId) { interestRates.remove(rateId); }

    @Override
    public void deleteUser(int userId) { users.remove(userId); }

    @Override
    public void deleteScenario(int scenarioId) { scenarios.remove(scenarioId); }

    // Constructor for dependency injection
    public AlmServiceImpl(AlmRiskService almRiskService) {
        this.almRiskService = almRiskService;
    }

    @Override
    public String runScenarioAnalysis(int scenarioId) {
        // Delegates to AlmRiskService for scenario analysis if available
        return almRiskService.getScenarioAnalysis(scenarioId)
                .map(res -> "Scenario '" + res.get("scenarioName") + "' analysis completed.")
                .orElse("Scenario not found.");
    }

    @Override
    public java.util.Optional<java.util.Map<String, Object>> getScenarioAnalysis(int scenarioId) {
        // Directly delegate to the risk service which already provides this functionality
        return almRiskService.getScenarioAnalysis(scenarioId);
    }

    @Override
    public java.util.Map<String, Object> getInterestRateRisk(double rateShock) {
        return almRiskService.getInterestRateRisk(rateShock);
    }

    @Override
    public java.util.Map<String, Object> getLiquidityRisk() {
        return almRiskService.getLiquidityRisk();
    }

    @Override
    public java.util.Map<String, Object> getCreditRisk() {
        return almRiskService.getCreditRisk();
    }

    @Override
    public java.util.Map<String, Object> getDataQualityReport() {
        return almRiskService.getDataQualityReport();
    }

    @Override
    public java.util.Map<String, Object> getDashboard() {
        return almRiskService.getDashboard();
    }

    @Override
    public String generateSummaryReport() {
        return "ALM Summary Report" +
                "\nAssets: " + assets.size() +
                "\nLiabilities: " + liabilities.size() +
                "\nCustomers: " + customers.size() +
                "\nAccounts: " + accounts.size() +
                "\nInterest Rates: " + interestRates.size() +
                "\nUsers: " + users.size() +
                "\nScenarios: " + scenarios.size();
    }
}
