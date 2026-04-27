package com.readna.common.security.provider;

public enum AuthProvider {
    LOCAL("Local"),
    GOOGLE("Google");

    private final String providerName;

    AuthProvider(String providerName) {
        this.providerName = providerName;
    }

    public String getProviderName() {
        return providerName;
    }
}
