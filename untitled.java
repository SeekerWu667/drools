package com.wqx.drools.service;

import org.kie.api.KieServices;
import org.kie.api.runtime.KieContainer;
import org.kie.api.runtime.KieSession;
import org.springframework.stereotype.Service;

@Service
public class RuleService {
    private final KieContainer kieContainer;
    
    public RuleService() {
        KieServices kieServices = KieServices.Factory.get();
        this.kieContainer = kieServices.getKieClasspathContainer();
    }
    
    public void executeRules(Order order) {
        KieSession kieSession = kieContainer.newKieSession();
        kieSession.insert(order);
        kieSession.insert(order.getUser());
        kieSession.fireAllRules();
        kieSession.dispose();
    }
}
