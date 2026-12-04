package com.example.governance.assistant.application.port.out;

/** Driven port: the enterprise vendor register (mocked), used to cross-check vendors named in a document. */
public interface VendorRegister {
    boolean isRegistered(String vendorId);
}
