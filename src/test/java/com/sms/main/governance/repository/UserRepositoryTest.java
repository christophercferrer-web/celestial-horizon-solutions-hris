package com.sms.main.governance.repository;

import com.sms.main.governance.entity.Roles;
import com.sms.main.governance.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    private User createUser(String email, String userKey, String firstName, String lastName) {
        User user = new User();
        user.setEmail(email);
        user.setUserKey(userKey);
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setPassword("secret");
        user.setRole(Roles.GUARDIAN);
        user.setAddress("123 Street");
        user.setPhone("1234567890");
        user.setGender("Male");
        return userRepository.save(user);
    }

    @Test
    void testFindUserByEmail() {
        createUser("john@example.com", "user123", "John", "Doe");

        Optional<User> userOpt = userRepository.findUserByEmail("john@example.com");
        assertThat(userOpt).isPresent();
        assertThat(userOpt.get().getFirstName()).isEqualTo("John");
        assertThat(userOpt.get().getLastName()).isEqualTo("Doe");
    }

    @Test
    void testExistsByEmail() {
        createUser("jane@example.com", "user456", "Jane", "Doe");

        boolean exists = userRepository.existsByEmail("jane@example.com");
        assertThat(exists).isTrue();

        boolean notExists = userRepository.existsByEmail("nobody@example.com");
        assertThat(notExists).isFalse();
    }

    @Test
    void testFindByUserKey() {
        createUser("bob@example.com", "user789", "Bob", "Smith");

        Optional<User> userOpt = userRepository.findByUserKey("user789");
        assertThat(userOpt).isPresent();
        assertThat(userOpt.get().getEmail()).isEqualTo("bob@example.com");
    }

    @Test
    void testFindByVerificationToken() {
        User user = createUser("alice@example.com", "user999", "Alice", "Wonderland");
        user.setVerificationToken("token123");
        userRepository.save(user);

        Optional<User> userOpt = userRepository.findByVerificationToken("token123");
        assertThat(userOpt).isPresent();
        assertThat(userOpt.get().getEmail()).isEqualTo("alice@example.com");

        Optional<User> notFound = userRepository.findByVerificationToken("wrongToken");
        assertThat(notFound).isNotPresent();
    }

        @Test
        void testSearchByEmailOrNameIgnoreCase() {
        createUser("christopher@example.com", "user-search", "Christopher", "Ferrer");

        assertThat(userRepository.searchByEmailOrNameIgnoreCase("CHRISTOPHER", PageRequest.of(0, 10)))
            .extracting(User::getEmail)
            .containsExactly("christopher@example.com");
        assertThat(userRepository.searchByEmailOrNameIgnoreCase("fErReR", PageRequest.of(0, 10)))
            .extracting(User::getEmail)
            .containsExactly("christopher@example.com");
        assertThat(userRepository.searchByEmailOrNameIgnoreCase("FERRER CHRISTOPHER", PageRequest.of(0, 10)))
            .extracting(User::getEmail)
            .containsExactly("christopher@example.com");
        assertThat(userRepository.searchByEmailOrNameIgnoreCase("EXAMPLE.COM", PageRequest.of(0, 10)))
            .extracting(User::getEmail)
            .containsExactly("christopher@example.com");
        }

    @Test
    void testDeletedUsersAreExcludedFromListsAndSearch() {
        User active = createUser("active@example.com", "active-key", "Active", "User");
        User deleted = createUser("deleted@example.com", "deleted-key", "Deleted", "User");
        deleted.setStatus("DELETED");
        userRepository.save(deleted);

        List<User> listedUsers = userRepository.findAllNotDeleted();

        assertThat(listedUsers).extracting(User::getEmail)
                .contains(active.getEmail())
                .doesNotContain(deleted.getEmail());
        assertThat(userRepository.findAllNotDeleted(PageRequest.of(0, 10)))
                .extracting(User::getEmail)
                .contains(active.getEmail())
                .doesNotContain(deleted.getEmail());
        assertThat(userRepository.searchByEmailOrNameIgnoreCase("deleted", PageRequest.of(0, 10)))
                .isEmpty();
    }
    
}