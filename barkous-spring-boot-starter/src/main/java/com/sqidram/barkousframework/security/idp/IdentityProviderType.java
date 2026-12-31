// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.security.idp;

/**
 * Ready-made claim settings for known identity providers.
 *
 * <p>Any other OpenID Connect provider (Okta, Auth0, Google...) works with {@link #GENERIC}, tuned
 * with {@code barkous.security.identity-provider.principal-claims} and {@code roles-claims}.
 */
public enum IdentityProviderType {
    /** Keycloak, the identity provider recommended by Sqidram. */
    KEYCLOAK,
    /** Microsoft Entra ID (formerly Azure AD). */
    ENTRA_ID,
    /** Any OpenID Connect provider, using standard claims. */
    GENERIC
}
