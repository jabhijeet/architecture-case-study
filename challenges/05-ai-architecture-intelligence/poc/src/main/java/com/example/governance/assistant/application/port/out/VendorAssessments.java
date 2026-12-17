package com.example.governance.assistant.application.port.out;

import java.util.Optional;

/** Driven port: risk assessment status of a vendor in the vendor register (mocked); empty if not registered. */
public interface VendorAssessments {
    Optional<String> assessmentStatus(String vendorId);
}
