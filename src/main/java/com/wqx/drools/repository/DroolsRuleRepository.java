package com.wqx.drools.repository;

import com.wqx.drools.domain.DroolsRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DroolsRuleRepository extends JpaRepository<DroolsRule, Long> {
    DroolsRule findByRuleName(String ruleName);
}