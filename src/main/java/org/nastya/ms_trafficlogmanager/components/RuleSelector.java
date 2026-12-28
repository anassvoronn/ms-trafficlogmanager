package org.nastya.ms_trafficlogmanager.components;

import org.nastya.ms_trafficlogmanager.entity.Rule;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.random.RandomGenerator;

@Component
public class RuleSelector {

    public Rule select(List<Rule> rules, RandomGenerator random) {
        if (rules == null || rules.isEmpty()) {
            throw new IllegalArgumentException("Device must have at least one assigned rule");
        }
        return rules.get(random.nextInt(rules.size()));
    }
}