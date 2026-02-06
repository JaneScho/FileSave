package de.hsos.swa.filesave.gateway;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;

import org.junit.jupiter.api.Test;

import de.hsos.swa.filesave.gateway.database.UserRepository;
import de.hsos.swa.filesave.security.entity.UserEntity;
import io.quarkus.test.TestTransaction;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;

@QuarkusTest
public class UserRepositoryTest {

    @Inject
    UserRepository userRepository;

    @Test
    @TestTransaction
    void testCreateAndGetUser(){

        String username = "Merlin";
        UserEntity newUser = new UserEntity(username);

        Optional<UserEntity> createdUser = userRepository.createUser(newUser);

        assertTrue(createdUser.isPresent());
        assertEquals(newUser.getUsername(), createdUser.get().getUsername());

        Optional<UserEntity> existingUser = userRepository.getUser(username);
        assertTrue(existingUser.isPresent());
        assertEquals(createdUser.get().getUsername(), existingUser.get().getUsername());
    }

}
