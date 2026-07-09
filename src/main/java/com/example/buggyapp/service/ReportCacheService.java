package com.example.buggyapp.service;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * Default bean scope for @Service is "singleton" - a single shared instance handles
 * requests from every concurrent HTTP thread.
 */
@Service
public class ReportCacheService {

    // BUG (#4): Mutable instance state (a plain HashMap) on a singleton bean, accessed by
    // multiple threads concurrently without synchronization. HashMap is not thread-safe:
    // concurrent put() calls from different request threads can corrupt its internal
    // structure (infinite loop on old JDKs, lost updates / silent data corruption on
    // newer ones). Should be a ConcurrentHashMap, or better, not held as mutable field
    // state on a singleton at all.
    private final Map<Long, Double> departmentSalaryReportCache = new HashMap<>();

    // BUG (#20): @Cacheable is used without a cache eviction strategy (no matching
    // @CacheEvict anywhere in the codebase) and without configuring a CacheManager with a
    // TTL/size limit. Once a department's total salary is computed once, it is cached
    // forever - even after salaries change - so the report silently goes stale.
    @Cacheable("departmentSalaryReport")
    public Double getCachedDepartmentSalary(Long departmentId, Double freshlyComputedValue) {
        departmentSalaryReportCache.put(departmentId, freshlyComputedValue);
        return departmentSalaryReportCache.get(departmentId);
    }
}
