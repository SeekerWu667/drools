package com.wqx.drools.service;

import com.wqx.drools.domain.DroolsRule;
import com.wqx.drools.repository.DroolsRuleRepository;
import jakarta.annotation.Resource;
import org.kie.api.KieBase;
import org.kie.api.KieServices;
import org.kie.api.builder.KieBuilder;
import org.kie.api.builder.KieFileSystem;
import org.kie.api.builder.Message;
import org.kie.api.builder.Results;
import org.kie.api.runtime.KieContainer;
import org.kie.api.runtime.KieSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @ClassName DatabaseRuleLoader
 * @Description TODO
 * @Author xueqin
 * @Date 2025/8/27 14:06
 * @Version 1.0
 */
@Service
public class DatabaseRuleLoader {
    private KieBase kieBase;
    @Resource
    private DroolsRuleRepository ruleRepo;

    public synchronized void reloadRules() {
        KieServices kieServices = KieServices.Factory.get();
        KieFileSystem kieFileSystem = kieServices.newKieFileSystem();

        // 从数据库加载所有规则
        List<DroolsRule> rules = ruleRepo.findAll();
        for (DroolsRule rule : rules) {
            String drlContent = rule.getRuleContent();
            // 生成唯一资源路径（避免冲突）
            String resourcePath = "src/main/resources/db-rules/" + rule.getRuleName() + ".drl";
            kieFileSystem.write(resourcePath, drlContent);
        }

        // 构建规则容器
        KieBuilder kieBuilder = kieServices.newKieBuilder(kieFileSystem).buildAll();
        Results results = kieBuilder.getResults();
        if (results.hasMessages(Message.Level.ERROR)) {
            throw new RuntimeException("规则编译错误: " + results.toString());
        }

        KieContainer kieContainer = kieServices.newKieContainer(kieServices.getRepository().getDefaultReleaseId());
        this.kieBase = kieContainer.getKieBase();
    }

    public KieSession newSession() {
        if(kieBase == null) {
            reloadRules();
        }
        return kieBase.newKieSession();
    }
}
