package com.wqx.drools.service;

import com.wqx.drools.domain.DroolsRule;
import com.wqx.drools.repository.DroolsRuleRepository;
import jakarta.annotation.Resource;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.kie.api.KieServices;
import org.kie.api.event.rule.ObjectDeletedEvent;
import org.kie.api.event.rule.ObjectInsertedEvent;
import org.kie.api.event.rule.ObjectUpdatedEvent;
import org.kie.api.event.rule.RuleRuntimeEventListener;
import org.kie.api.runtime.KieContainer;
import org.kie.api.runtime.KieSession;
import org.kie.api.runtime.StatelessKieSession;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import com.wqx.drools.model.Order;

import java.util.ArrayList;
import java.util.List;


/**
 * @author xueqin
 */
@Service
@RequiredArgsConstructor
public class RuleService {
    private final KieContainer kieContainer;
    private final ApplicationEventPublisher eventPublisher;
    private final DroolsRuleRepository droolsRuleRepository;

    /**
     * 执行有状态规则（适合复杂会话场景）
     */
    public <T> RuleExecutionResult executeStatefulRules(T fact, String sessionName) {
        KieSession session = kieContainer.newKieSession(sessionName);
        RuleExecutionResult result = new RuleExecutionResult();

        try {
            session.setGlobal("result", result);
            session.insert(fact);
            session.addEventListener(new RuleRuntimeEventListener() {
                @Override
                public void objectInserted(ObjectInsertedEvent event) {
                    eventPublisher.publishEvent(event.getObject());
                }

                @Override
                public void objectUpdated(ObjectUpdatedEvent event) {
                    eventPublisher.publishEvent(event.getObject());
                }

                @Override
                public void objectDeleted(ObjectDeletedEvent event) {
                }
            });

            int fired = session.fireAllRules();
            result.setFiredRulesCount(fired);
        } finally {
            session.dispose();
        }
        return result;
    }

    /**
     * 执行无状态规则（适合简单校验场景）
     */
    public <T> RuleExecutionResult executeStatelessRules(T fact) {
        StatelessKieSession session = kieContainer.newStatelessKieSession();
        RuleExecutionResult result = new RuleExecutionResult();
        session.setGlobal("result", result);
        session.execute(fact);
        return result;
    }

    /**
     * 动态更新规则
     */
    public void updateRules(String drlContent) {
        KieServices kieServices = KieServices.get();
        kieContainer.updateToVersion(
                kieServices.newReleaseId("com.mes", "dynamic-rules", "1.0." + System.currentTimeMillis())
        );
    }

    @Data
    public static class RuleExecutionResult {
        private boolean success = true;
        private List<String> messages = new ArrayList<>();
        private int firedRulesCount;
    }

    public void executeRules(Order order) {
        KieSession kieSession = kieContainer.newKieSession();
        kieSession.insert(order);
        kieSession.insert(order.getUser());
        kieSession.fireAllRules();
        kieSession.dispose();
    }
    public void addDroolsRule(DroolsRule droolsRule){
       droolsRuleRepository.save(droolsRule);
    }
}