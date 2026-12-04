package com.example.governance.assistant.adapter.out.examples;

import com.example.governance.assistant.application.port.out.VendorRegister;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/** Mock of the enterprise vendor register, read from a JSON file. */
public class JsonVendorRegister implements VendorRegister {

    private final Set<String> vendorIds;

    public JsonVendorRegister(ExampleFiles files, ObjectMapper mapper) {
        RegisterFile register = mapper.readValue(files.vendorRegister(), RegisterFile.class);
        this.vendorIds = register.vendors().stream().map(Vendor::id).collect(Collectors.toUnmodifiableSet());
    }

    @Override
    public boolean isRegistered(String vendorId) {
        return vendorIds.contains(vendorId);
    }

    record RegisterFile(List<Vendor> vendors) {
    }

    record Vendor(String id, String name, String assessment_status) {
    }
}
