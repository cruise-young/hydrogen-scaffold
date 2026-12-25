package com.hydrogen.core.infrastructure.context;

import java.util.Objects;
import java.util.Optional;

public final class ClientRequestContextHolder {

    private static final ThreadLocal<ClientRequestContext> CONTEXT = new ThreadLocal<>();

    private ClientRequestContextHolder() {
    }

    public static Optional<ClientRequestContext> get() {
        return Optional.ofNullable(CONTEXT.get());
    }

    public static void set(ClientRequestContext context) {
        CONTEXT.set(Objects.requireNonNull(context));
    }

    public static void clear() {
        CONTEXT.remove();
    }
}
