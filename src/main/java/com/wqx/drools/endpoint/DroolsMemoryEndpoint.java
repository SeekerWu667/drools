package com.wqx.drools.endpoint;

import org.kie.api.runtime.KieContainer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.actuate.endpoint.annotation.Endpoint;
import org.springframework.boot.actuate.endpoint.annotation.ReadOperation;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * @ClassName DroolsMemoryEndpoint
 * @Description TODO
 * @Author xueqin
 * @Date 2025/8/27 17:31
 * @Version 1.0
 */
@Component
@Endpoint(id = "drools-memory")
public class DroolsMemoryEndpoint {
    @Autowired
    private KieContainer kieContainer;

    @ReadOperation
    public Map<String, Object> memoryStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("activeSessions", kieContainer.getKieBase().getKieSessions().size());
        stats.put("rulesLoaded", kieContainer.getKieBase().getKiePackages().size());
        return stats;
    }
}
