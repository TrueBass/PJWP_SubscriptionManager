package com.yurtar.subman.model;

// Logged in user. Password isn't kept in the UI, it will be checked by the database later.
public record Account(
        String username,
        String email
) {}
