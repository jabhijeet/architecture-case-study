package com.example.governance.assistant.adapter.out.examples;

import com.example.governance.assistant.application.port.out.VendorAssessments;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/** Mock of the vendor register's assessment status, read from the same JSON file as {@link JsonVendorRegister}. */
public class JsonVendorAssessments implements VendorAssessments {

    private final Map<String, String> statusById;

    public JsonVendorAssessments(ExampleFiles files, ObjectMapper mapper) {
        RegisterFile register = mapper.readValue(files.vendorRegister(), RegisterFile.class);
        this.statusById = register.vendors().stream()
                .collect(Collectors.toUnmodifiableMap(Vendor::id, Vendor::assessment_status));
    }

    @Override
    public Optional<String> assessmentStatus(String vendorId) {
        return Optional.ofNullable(statusById.get(vendorId));
    }

    record RegisterFile(List<Vendor> vendors) {
    }

    record Vendor(String id, String name, String assessment_status) {
    }
}
