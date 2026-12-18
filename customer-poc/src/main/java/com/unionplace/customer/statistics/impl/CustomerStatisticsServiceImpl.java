package com.unionplace.customer.statistics.impl;

import com.unionplace.customer.management.spec.Customer;
import com.unionplace.customer.management.spec.CustomerRepository;
import com.unionplace.customer.management.spec.CustomerStatus;
import com.unionplace.customer.statistics.spec.CustomerStatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.Period;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CustomerStatisticsServiceImpl implements CustomerStatisticsService {

    private final CustomerRepository customerRepository;

    @Override
    @Transactional(readOnly = true)
    public long countByStatus(CustomerStatus status) {
        return customerRepository.countByStatus(status);
    }

    @Override
    @Transactional(readOnly = true)
    public double averageAge() {
        List<Customer> all = customerRepository.findAll();
        if (all.isEmpty()) {
            return 0.0;
        }
        LocalDate today = LocalDate.now();
        int sum = 0;
        for (Customer c : all) {
            sum += Period.between(c.getBirthDate(), today).getYears();
        }
        return (double) sum / all.size();
    }

    private final Map<String, Integer> channelCountCache = new HashMap<>();

    @Override
    public void incrementChannelCount(String channelCode) {
        Integer current = channelCountCache.get(channelCode);
        if (current == null) {
            channelCountCache.put(channelCode, 1);
        } else {
            channelCountCache.put(channelCode, current + 1);
        }
    }
}
