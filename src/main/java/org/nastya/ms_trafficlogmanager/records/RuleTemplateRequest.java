package org.nastya.ms_trafficlogmanager.records;

import org.nastya.ms_trafficlogmanager.enums.Protocol;
import org.nastya.ms_trafficlogmanager.enums.RuleAction;

public record RuleTemplateRequest(String name,
                                  Protocol protocol,
                                  Integer port,
                                  RuleAction action,
                                  Integer source,
                                  Integer destination) {
}
