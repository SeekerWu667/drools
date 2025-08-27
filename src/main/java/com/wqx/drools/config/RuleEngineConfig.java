package com.wqx.drools.config;

import org.kie.api.runtime.KieContainer;
import org.kie.api.runtime.KieSession;
import org.kie.api.runtime.StatelessKieSession;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @ClassName RuleEngineConfig
 * @Description TODO
 * @Author xueqin
 * @Date 2025/8/27 10:08
 * @Version 1.0
 */
@Configuration
public class RuleEngineConfig {

    @Bean
    public StatelessKieSession statelessKieSession(KieContainer kieContainer) {
        return kieContainer.newStatelessKieSession();
    }

    @Bean
    public KieSession kieSession(KieContainer kieContainer) {
        return kieContainer.newKieSession();
    }

}
