package com.training.dao;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.training.dto.*;
import com.training.exception.ResourceNotFoundException;
import com.training.model.*;
import com.training.repository.*;

@Service
public class PositionCrudService {
 private final AssetRepository assets; private final LiabilityRepository liabilities; private final AccountRepository accounts; private final InterestRateRepository rates; private final ScenarioRepository scenarios;
 public PositionCrudService(AssetRepository a, LiabilityRepository l, AccountRepository ac, InterestRateRepository r, ScenarioRepository s){assets=a;liabilities=l;accounts=ac;rates=r;scenarios=s;}
  @Transactional public Asset saveAsset(int id, AssetRequest r){ Asset a=assets.findById(id).orElse(new Asset()); a.setAssetId(id); a.setAccount(accounts.findById(r.accountNo()).orElseThrow(()->new ResourceNotFoundException("Account not found."))); InterestRate rate=rates.findById(r.rateId()).orElseThrow(()->new ResourceNotFoundException("Interest rate not found.")); a.setInterestRateDefinition(rate); a.setAssetName(r.assetName()); a.setPrincipal(r.principal()); a.setInterestRate(rate.getBaseRate()); a.setMaturityDate(r.maturityDate()); a.setCurrency(r.currency()); a.setType(AssetType.from(r.type()).name()); return assets.save(a); }
 @Transactional public Liability saveLiability(int id, LiabilityRequest r){ Liability a=liabilities.findById(id).orElse(new Liability()); a.setLiabilityId(id); a.setAccount(accounts.findById(r.accountNo()).orElseThrow(()->new ResourceNotFoundException("Account not found."))); InterestRate rate=rates.findById(r.rateId()).orElseThrow(()->new ResourceNotFoundException("Interest rate not found.")); a.setInterestRateDefinition(rate); a.setLiabilityName(r.liabilityName()); a.setAmount(r.amount()); a.setInterestRate(rate.getBaseRate()); a.setMaturityDate(r.maturityDate()); a.setCurrency(r.currency()); a.setType(LiabilityType.from(r.type()).name()); return liabilities.save(a); }
 @Transactional public Scenario saveScenario(int id, ScenarioRequest r, User creator){ Scenario s=scenarios.findById(id).orElse(new Scenario()); s.setScenarioId(id); s.setCreatedBy(creator); s.setScenarioName(r.scenarioName()); s.setRateChange(r.rateChange()); s.setDescription(r.description()); return scenarios.save(s); }
}
