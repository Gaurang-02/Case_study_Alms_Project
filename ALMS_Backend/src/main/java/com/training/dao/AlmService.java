package com.training.dao;

import com.training.model.*;

import java.util.List;
import java.util.Optional;

public interface AlmService {

    void addAsset(Asset asset);
    void addLiability(Liability liability);
    void addCustomer(Customer customer);
    void addAccount(Account account);
    void addInterestRate(InterestRate interestRate);
    void addUser(User user);
    void addScenario(Scenario scenario);

    List<Asset> getAssets();
    List<Liability> getLiabilities();
    List<Customer> getCustomers();
    List<Account> getAccounts();
    List<InterestRate> getInterestRates();
    List<User> getUsers();
    List<Scenario> getScenarios();

    Optional<Asset> findAssetById(int assetId);
    Optional<Liability> findLiabilityById(int liabilityId);
    Optional<Customer> findCustomerById(int customerId);
    Optional<Account> findAccountByNo(long accountNo);
    Optional<InterestRate> findInterestRateById(int rateId);
    Optional<User> findUserById(int userId);
    Optional<Scenario> findScenarioById(int scenarioId);

    void updateAsset(Asset asset);
    void updateLiability(Liability liability);
    void updateCustomer(Customer customer);
    void updateAccount(Account account);
    void updateInterestRate(InterestRate interestRate);
    void updateUser(User user);
    void updateScenario(Scenario scenario);

    void deleteAsset(int assetId);
    void deleteLiability(int liabilityId);
    void deleteCustomer(int customerId);
    void deleteAccount(long accountNo);
    void deleteInterestRate(int rateId);
    void deleteUser(int userId);
    void deleteScenario(int scenarioId);

    String runScenarioAnalysis(int scenarioId);
    String generateSummaryReport();

    // ----- Risk Management methods -----
    /**
     * Returns a map containing the interest‑rate risk analysis for a given shock percentage.
     */
    java.util.Map<String, Object> getInterestRateRisk(double rateShock);

    /**
     * Returns liquidity risk metrics.
     */
    java.util.Map<String, Object> getLiquidityRisk();

    /**
     * Returns credit risk information.
     */
    java.util.Map<String, Object> getCreditRisk();

    /**
     * Returns a data‑quality report.
     */
    java.util.Map<String, Object> getDataQualityReport();

    /**
     * Returns a dashboard view combining several risk indicators.
     */
    java.util.Map<String, Object> getDashboard();

    /**
     * Runs scenario analysis for the given scenario id and returns the result map if present.
     */
    java.util.Optional<java.util.Map<String, Object>> getScenarioAnalysis(int scenarioId);
}
