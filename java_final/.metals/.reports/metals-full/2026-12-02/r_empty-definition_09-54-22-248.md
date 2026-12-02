error id: file://<WORKSPACE>/src/test/java/com/example/mediaportal/RegistrationIntegrationTest.java:_empty_/users#findAll#
file://<WORKSPACE>/src/test/java/com/example/mediaportal/RegistrationIntegrationTest.java
empty definition using pc, found symbol in pc: _empty_/users#findAll#
empty definition using semanticdb
empty definition using fallback
non-local guesses:

offset: 561
uri: file://<WORKSPACE>/src/test/java/com/example/mediaportal/RegistrationIntegrationTest.java
text:
```scala
package com.example.mediaportal;

import com.example.mediaportal.support.IntegrationTest;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class RegistrationIntegrationTest extends IntegrationTest {

    @Test
    void registersUserAndStoresEncodedPassword() throws Exception {
        var response = postJson("/api/auth/register", """
                {"username":" editor ","password":"password123"}
                """);

        assertThat(response.statusCode()).isEqualTo(201);
        var storedUsers = users.f@@indAll();
        assertThat(storedUsers).hasSize(1);
        var user = storedUsers.getFirst();
        assertThat(user.id()).isNotNull();
        assertThat(user.username()).isEqualTo("editor");
        assertThat(user.role()).isEqualTo("USER");
        assertThat(user.password()).isNotEqualTo("password123");
        assertThat(passwordEncoder.matches("password123", user.password())).isTrue();
    }

    @Test
    void rejectsExistingUsernameWithoutChangingUser() throws Exception {
        var existingUser = users.seed("existing", "existing-password");

        var response = postJson("/api/auth/register", """
                {"username":" existing ","password":"new-password"}
                """);

        assertThat(response.statusCode()).isEqualTo(409);
        assertThat(response.body()).contains("Username is already registered");
        assertThat(users.findAll()).containsExactly(existingUser);
    }

    @Test
    void rejectsBlankUsername() throws Exception {
        var response = postJson("/api/auth/register", """
                {"username":"   ","password":"password123"}
                """);

        assertThat(response.statusCode()).isEqualTo(400);
        assertThat(users.findAll()).isEmpty();
    }

    @Test
    void rejectsShortPassword() throws Exception {
        var response = postJson("/api/auth/register", """
                {"username":"new-user","password":"short"}
                """);

        assertThat(response.statusCode()).isEqualTo(400);
        assertThat(users.findAll()).isEmpty();
    }

    @Test
    void rejectsMalformedJson() throws Exception {
        var response = postJson("/api/auth/register", "{");

        assertThat(response.statusCode()).isEqualTo(400);
        assertThat(users.findAll()).isEmpty();
    }
}

```


#### Short summary: 

empty definition using pc, found symbol in pc: _empty_/users#findAll#