package com.tanishka.notification.service;

import com.tanishka.notification.domain.Inquiry;
import com.tanishka.notification.repo.InquiryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Captures inquiries / "add my school" leads. Exposed to other modules as a service. */
@Service
public class InquiryService {

    private final InquiryRepository repo;

    public InquiryService(InquiryRepository repo) {
        this.repo = repo;
    }

    @Transactional
    public Long captureSchoolRequest(String name, String phone, String schoolName, String village, String message) {
        Inquiry saved = repo.save(Inquiry.schoolRequest(name, phone, schoolName, village, message));
        return saved.getId();
    }
}
