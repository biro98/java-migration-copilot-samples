package org.sample.azure.student.coreft.service;

import com.azure.identity.DefaultAzureCredentialBuilder;
import com.azure.security.keyvault.secrets.SecretClient;
import com.azure.security.keyvault.secrets.SecretClientBuilder;

/**
 * Provides secrets stored in Azure Key Vault using Managed Identity
 * (DefaultAzureCredential) for passwordless authentication.
 *
 * <p>The Key Vault URI is read from the {@code AZURE_KEYVAULT_URI} environment variable.
 * The following secrets must be stored in the vault before the application starts:
 * <ul>
 *   <li>{@code keystore-password}          — Liberty keystore password</li>
 *   <li>{@code trusted-keystore-password}  — Liberty trusted-keystore password</li>
 *   <li>{@code ltpa-key-password-sfa}      — Liberty LTPA key password</li>
 * </ul>
 *
 * <p>A single {@link SecretClient} is created once and reused for all lookups.
 */
public class KeyVaultSecretProvider {

    private final SecretClient secretClient;

    public KeyVaultSecretProvider() {
        String keyVaultUri = System.getenv("AZURE_KEYVAULT_URI");
        if (keyVaultUri == null || keyVaultUri.isEmpty()) {
            throw new IllegalStateException(
                    "AZURE_KEYVAULT_URI environment variable is not set. "
                    + "Set it to the URI of your Azure Key Vault instance, "
                    + "e.g. https://<vault-name>.vault.azure.net");
        }
        this.secretClient = new SecretClientBuilder()
                .vaultUrl(keyVaultUri)
                .credential(new DefaultAzureCredentialBuilder().build())
                .buildClient();
    }

    /**
     * Retrieves the value of the named secret from Azure Key Vault.
     *
     * @param secretName the name of the secret in Key Vault (e.g. {@code "keystore-password"})
     * @return the secret value
     */
    public String getSecret(String secretName) {
        return secretClient.getSecret(secretName).getValue();
    }

    /**
     * Convenience accessor for the Liberty keystore password.
     * Key Vault secret name: {@code keystore-password}.
     */
    public String getKeystorePassword() {
        return getSecret("keystore-password");
    }

    /**
     * Convenience accessor for the Liberty trusted-keystore password.
     * Key Vault secret name: {@code trusted-keystore-password}.
     */
    public String getTrustedKeystorePassword() {
        return getSecret("trusted-keystore-password");
    }

    /**
     * Convenience accessor for the Liberty LTPA key password.
     * Key Vault secret name: {@code ltpa-key-password-sfa}.
     */
    public String getLtpaKeyPassword() {
        return getSecret("ltpa-key-password-sfa");
    }
}
