package com.devsuperior.dsmovie.services;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import com.devsuperior.dsmovie.entities.UserEntity;
import com.devsuperior.dsmovie.projections.UserDetailsProjection;
import com.devsuperior.dsmovie.repositories.UserRepository;
import com.devsuperior.dsmovie.tests.UserDetailsFactory;
import com.devsuperior.dsmovie.tests.UserFactory;
import com.devsuperior.dsmovie.utils.CustomUserUtil;

@ExtendWith(SpringExtension.class)
@ContextConfiguration
public class UserServiceTests {

	@InjectMocks
	private UserService service;

	@Mock
	private UserRepository repository;

	@Mock
	private CustomUserUtil customUserUtil;

	private UserEntity user;

	private List<UserDetailsProjection> userDetails;

	private String existingUsername, nonExistingUsername;

	@BeforeEach
	void setup() {
		this.existingUsername = "Usuário";
		this.nonExistingUsername = null;
		this.userDetails = UserDetailsFactory.createCustomClientUser(existingUsername);
		this.user = UserFactory.createUserEntity();
	}

	@Test
	public void authenticatedShouldReturnUserEntityWhenUserExists() {
		when(customUserUtil.getLoggedUsername()).thenReturn(user.getName());
		when(repository.findByUsername(user.getName())).thenReturn(Optional.of(user));

		UserEntity result = service.authenticated();

		Assertions.assertNotNull(result);
		Assertions.assertEquals(user.getName(), result.getName());
	}

	@Test
	public void authenticatedShouldThrowUsernameNotFoundExceptionWhenUserDoesNotExists() {
		when(customUserUtil.getLoggedUsername()).thenReturn(null);
		when(repository.findByUsername(anyString())).thenReturn(Optional.empty());

		Assertions.assertThrows(UsernameNotFoundException.class, () -> {
			service.authenticated();
		});
	}

	@Test
	public void loadUserByUsernameShouldReturnUserDetailsWhenUserExists() {
		when(repository.searchUserAndRolesByUsername(existingUsername)).thenReturn(userDetails);

		UserDetails result = service.loadUserByUsername(existingUsername);

		Assertions.assertNotNull(result);
		Assertions.assertEquals(result.getUsername(), existingUsername);
	}

	@Test
	public void loadUserByUsernameShouldThrowUsernameNotFoundExceptionWhenUserDoesNotExists() {
		when(repository.searchUserAndRolesByUsername(nonExistingUsername))
				.thenReturn(List.of());

		Assertions.assertThrows(UsernameNotFoundException.class, () -> {
			service.loadUserByUsername(nonExistingUsername);
		});
	}
}
