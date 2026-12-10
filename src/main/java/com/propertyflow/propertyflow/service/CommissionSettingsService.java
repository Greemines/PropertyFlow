package com.propertyflow.propertyflow.service;

import com.propertyflow.propertyflow.model.CommissionRates;
import com.propertyflow.propertyflow.model.CommissionSettings;
import com.propertyflow.propertyflow.repository.CommissionSettingsRepository;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CommissionSettingsService {

    private final CommissionSettingsRepository repository;
    private final CommissionCalculator calculator;

    public CommissionSettingsService(CommissionSettingsRepository repository, CommissionCalculator calculator) {
        this.repository = repository;
        this.calculator = calculator;
    }

    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void loadSavedSettings() {
        CommissionSettings settings = repository.findById(CommissionSettings.SINGLETON_ID).orElse(null);
        if (settings == null) {
            CommissionRates rates = calculator.getRates();
            settings = repository.save(new CommissionSettings(rates.residential(), rates.commercial(),
                    rates.plot(), calculator.getAgentSharePercent()));
        }
        calculator.apply(settings.getResidentialRate(), settings.getCommercialRate(),
                settings.getPlotRate(), settings.getAgentSharePercent());
    }

    @Transactional(readOnly = true)
    public CommissionSettings current() {
        return repository.findById(CommissionSettings.SINGLETON_ID).orElseGet(() -> {
            CommissionRates rates = calculator.getRates();
            return new CommissionSettings(rates.residential(), rates.commercial(),
                    rates.plot(), calculator.getAgentSharePercent());
        });
    }

    @Transactional
    public CommissionSettings save(double residential, double commercial, double plot, double agentShare) {
        CommissionSettings settings = repository.findById(CommissionSettings.SINGLETON_ID)
                .orElseGet(() -> new CommissionSettings(residential, commercial, plot, agentShare));
        settings.update(residential, commercial, plot, agentShare);
        CommissionSettings saved = repository.save(settings);
        calculator.apply(residential, commercial, plot, agentShare);
        return saved;
    }
}