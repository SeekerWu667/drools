package com.wqx.drools.controller;

import com.wqx.drools.domain.DroolsRule;
import com.wqx.drools.service.DatabaseRuleLoader;
import com.wqx.drools.service.RuleService;
import jakarta.annotation.Resource;
import jakarta.websocket.server.PathParam;
import org.kie.api.runtime.KieSession;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @ClassName RuleController
 * @Description TODO
 * @Author xueqin
 * @Date 2025/8/27 17:24
 * @Version 1.0
 */
@RestController
@RequestMapping("/rule")
public class RuleController {
    @Resource
    private DatabaseRuleLoader databaseRuleLoader;
    @Resource
    private RuleService ruleService;
    @GetMapping("/refresh")
    public String refresh() {
        databaseRuleLoader.reloadRules();
        return "刷新成功";
    }
    @GetMapping("/getSession")
    public String getSession() {
        KieSession kieSession = databaseRuleLoader.newSession();
        return "获取成功";
    }

    @GetMapping("/add")
    public String addRule(@PathParam("name") String name, @PathParam("content") String content) {
        DroolsRule droolsRule = new DroolsRule();
        droolsRule.setRuleName(name);
        String packageName = "package rules" + "\n";
        String importStr = "import com.wqx.drools.model.Order\nimport com.wqx.drools.model.User;";
        String ruleStr = "rule \"" + name + "\"\n" + "when\n" + " $order: Order(amount < 100)\n" + " $user: User(vip)\n" + "then\n" + " $order.addScore(10);\n" +
                "        System.out.println(\"Vip 规则1触发：订单金额 < 100，积分=0\");\n" + "end\n";

        ruleStr = ruleStr + "rule \"" + name + "1" + "\"\n" + "when\n" + " $order: Order(amount >= 100 && amount < 500)\n" + " $user: User(vip)\n" + "then\n" + " $order.addScore(50);\n" +
                "        System.out.println(\"Vip 规则2触发：100 ≤ 订单金额 < 500，积分=100\");\n" + "end\n";

        ruleStr = ruleStr + "rule \"" + name + "2" + "\"\n" + "when\n" + " $order: Order(amount >= 500)\n" + " $user: User(vip)\n" + "then\n" + " $order.addScore(100);\n" +
                "        System.out.println(\"Vip 规则3触发：订单金额 ≥ 500，积分=500\");\n" + "end\n";

        droolsRule.setRuleContent(packageName + importStr + ruleStr);
        ruleService.addDroolsRule(droolsRule);
        return "添加成功";
    }
}
