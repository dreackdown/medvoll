package dev.hugofaria.med.voll.api.infra.security;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TokenServiceTest {

    @ParameterizedTest
    @ValueSource(strings = {"", "12345678", "1234567890123456789012345678901"})
    @DisplayName("Nao aceita segredo vazio ou curto")
    void segredoFraco(String segredo) {
        assertThatThrownBy(() -> new TokenService(segredo))
                .isInstanceOf(IllegalStateException.class).hasMessageContaining("JWT_SECRET");
    }
}
