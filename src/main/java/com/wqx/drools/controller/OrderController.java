package com.wqx.drools.controller;

import com.wqx.drools.domain.DroolsRule;
import com.wqx.drools.model.Order;
import com.wqx.drools.model.User;
import com.wqx.drools.service.DatabaseRuleLoader;
import com.wqx.drools.service.RuleService;
import jakarta.annotation.Resource;
import jakarta.websocket.server.PathParam;
import org.kie.api.runtime.KieSession;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @ClassName OrderController
 * @Description TODO
 * @Author xueqin
 * @Date 2025/8/27 11:11
 * @Version 1.0
 */
@RestController
@RequestMapping("/order")
public class OrderController {

    @Resource
    private DatabaseRuleLoader databaseRuleLoader;

    @GetMapping("/getScore")
    public String getScore(@PathParam("id") Long id, @PathParam("amount") double amount, @PathParam("userId") Long userId, @PathParam("name") String name, @PathParam("vip") boolean vip) {
        System.out.println("id:" + id + " amount:" + amount + " userId:" + userId);
        User user = new User(userId, name);
        user.setVip(vip);
        Order order = new Order(id, amount, 0, user);
        KieSession kieSession = databaseRuleLoader.newSession();
        kieSession.insert(order);
        kieSession.insert(order.getUser());
        kieSession.fireAllRules();
        kieSession.dispose();
        return "订单积分:" + order.getScore() + ": 用户积分" + user.getPoints();
    }
}
