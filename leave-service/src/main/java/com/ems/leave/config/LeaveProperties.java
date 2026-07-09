package com.ems.leave.config;

import com.ems.leave.entity.LeaveType;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.EnumMap;
import java.util.Map;

/**
 * Externalised leave configuration. Binds the {@code leave.entitlements}
 * block from application.yml, defining the annual entitlement (in days) per
 * leave type. Sensible defaults are provided if the property is absent.
 */
@Configuration
@ConfigurationProperties(prefix = "leave")
@Getter
@Setter
public class LeaveProperties {

    /** Annual entitlement (days) keyed by leave type. */
    private Map<LeaveType, Integer> entitlements = defaults();

    /**
     * Return the entitlement for a leave type, defaulting to 0 if unspecified.
     */
    public int entitlementFor(LeaveType type) {
        return entitlements.getOrDefault(type, 0);
    }

    private static Map<LeaveType, Integer> defaults() {
        Map<LeaveType, Integer> map = new EnumMap<>(LeaveType.class);
        map.put(LeaveType.CASUAL, 12);
        map.put(LeaveType.SICK, 10);
        map.put(LeaveType.EARNED, 15);
        map.put(LeaveType.MATERNITY, 182);
        map.put(LeaveType.UNPAID, 0);
        return map;
    }
}
