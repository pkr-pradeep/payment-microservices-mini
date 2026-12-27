package com.visaflow.network.config;

import java.util.List;

public record Issuer(String code, List<String> prefixes, String serviceUrl) {
}
