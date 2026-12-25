package com.hydrogen.core.system.service;

public interface CurrentUser {

    String id();

    String username();

    boolean hasPermission(String permission);
}

