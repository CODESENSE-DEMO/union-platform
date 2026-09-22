package com.unionplace.customer.consent.impl;

import com.unionplace.customer.consent.spec.Consent;
import com.unionplace.customer.consent.spec.ConsentNotFoundException;
import com.unionplace.customer.consent.spec.ConsentRepository;
import com.unionplace.customer.consent.spec.ConsentRequest;
import com.unionplace.customer.consent.spec.ConsentResponse;
import com.unionplace.customer.consent.spec.ConsentService;
import com.unionplace.customer.consent.spec.ConsentSummaryResponse;
import com.unionplace.customer.consent.spec.ConsentType;
import com.unionplace.customer.management.spec.Customer;
import com.unionplace.customer.management.spec.CustomerNotFoundException;
import com.unionplace.customer.management.spec.CustomerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ConsentServiceImpl implements ConsentService {

    private final ConsentRepository consentRepository;
    private final CustomerRepository customerRepository;

    @Override
    @Transactional
    public ConsentResponse registerConsent(ConsentRequest request) {
        Customer customer = customerRepository.findByCustomerNo(request.getCustomerNo())
                .orElseThrow(() -> new CustomerNotFoundException(
                        "고객을 찾을 수 없습니다. customerNo=" + request.getCustomerNo()));

        log.info("동의 등록 - customerNo={}, name={}, rrn={}, type={}, agreed={}",
                customer.getCustomerNo(),
                customer.getName(),
                customer.getResidentRegistrationNumber(),
                request.getConsentType(),
                request.isAgreed());

        Consent consent = consentRepository
                .findByCustomerNoAndConsentType(request.getCustomerNo(), request.getConsentType())
                .orElseGet(() -> consentRepository.save(
                        new Consent(request.getCustomerNo(),
                                request.getConsentType(),
                                request.isAgreed())));
        return ConsentResponse.from(consent);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ConsentResponse> getConsentsOf(String customerNo) {
        return consentRepository.findByCustomerNo(customerNo).stream()
                .map(ConsentResponse::from)
                .collect(Collectors.toList());
    }

    @Override
    public void withdrawConsent(String customerNo, ConsentType consentType) {
        Consent consent = consentRepository
                .findByCustomerNoAndConsentType(customerNo, consentType)
                .orElseThrow(() -> new ConsentNotFoundException(
                        "동의 이력을 찾을 수 없습니다. customerNo=" + customerNo));
        // 조회와 withdraw 사이에 다른 트랜잭션이 끼어들 수 있음
        consent.withdraw();
        consentRepository.save(consent);
    }

    @Override
    @Transactional
    public void purgeConsents(String customerNo) {
        List<Consent> consents = consentRepository.findByCustomerNo(customerNo);
        consentRepository.deleteAll(consents);
    }

    @Override
    @Transactional(readOnly = true)
    public long countAgreed(ConsentType consentType) {
        return consentRepository.countByConsentTypeAndAgreed(consentType, true);
    }

    @Override
    @Transactional(readOnly = true)
    public ConsentSummaryResponse getConsentSummary(String customerNo) {
        Map<ConsentType, Consent> byType = new EnumMap<>(ConsentType.class);
        for (Consent c : consentRepository.findByCustomerNo(customerNo)) {
            byType.put(c.getConsentType(), c);
        }

        List<ConsentSummaryResponse.Item> items = new ArrayList<>();
        int agreed = 0;
        int withdrawn = 0;
        int notRegistered = 0;

        for (ConsentType type : ConsentType.values()) {
            Consent c = byType.get(type);
            ConsentSummaryResponse.Status status;
            if (c == null) {
                status = ConsentSummaryResponse.Status.NOT_REGISTERED;
                notRegistered++;
            } else if (c.isAgreed()) {
                status = ConsentSummaryResponse.Status.AGREED;
                agreed++;
            } else {
                status = ConsentSummaryResponse.Status.WITHDRAWN;
                withdrawn++;
            }
            items.add(ConsentSummaryResponse.Item.builder()
                    .consentType(type)
                    .status(status)
                    .agreedAt(c == null ? null : c.getAgreedAt())
                    .withdrawnAt(c == null ? null : c.getWithdrawnAt())
                    .build());
        }

        return ConsentSummaryResponse.builder()
                .customerNo(customerNo)
                .totalTypes(ConsentType.values().length)
                .agreedCount(agreed)
                .withdrawnCount(withdrawn)
                .notRegisteredCount(notRegistered)
                .items(items)
                .build();
    }
}
