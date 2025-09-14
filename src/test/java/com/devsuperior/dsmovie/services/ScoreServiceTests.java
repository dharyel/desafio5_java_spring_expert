package com.devsuperior.dsmovie.services;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import com.devsuperior.dsmovie.dto.MovieDTO;
import com.devsuperior.dsmovie.dto.ScoreDTO;
import com.devsuperior.dsmovie.entities.MovieEntity;
import com.devsuperior.dsmovie.entities.ScoreEntity;
import com.devsuperior.dsmovie.entities.UserEntity;
import com.devsuperior.dsmovie.repositories.MovieRepository;
import com.devsuperior.dsmovie.repositories.ScoreRepository;
import com.devsuperior.dsmovie.services.exceptions.ResourceNotFoundException;
import com.devsuperior.dsmovie.tests.MovieFactory;
import com.devsuperior.dsmovie.tests.UserFactory;

@ExtendWith(SpringExtension.class)
public class ScoreServiceTests {

	@InjectMocks
	private ScoreService service;

	@Mock
	private UserService userService;

	@Mock
	private MovieRepository movieRepository;

	@Mock
	private ScoreRepository repository;

	private ScoreEntity scoreEntity;
	private ScoreDTO scoreDTO;
	private Double scoreRating;
	private MovieEntity existingMovieEntity;
	private UserEntity userEntity;

	@BeforeEach
	void setup() {
		this.userEntity = UserFactory.createUserEntity();
		this.existingMovieEntity = MovieFactory.createMovieEntity();
		this.scoreRating = 4d;
		this.scoreEntity = new ScoreEntity();
		this.scoreEntity.setMovie(existingMovieEntity);
		this.scoreEntity.setValue(scoreRating);
		this.scoreDTO = new ScoreDTO(scoreEntity);
	}

	@Test
	public void saveScoreShouldReturnMovieDTO() {
		when(userService.authenticated()).thenReturn(userEntity);
		when(movieRepository.findById(existingMovieEntity.getId())).thenReturn(Optional.of(existingMovieEntity));
		when(repository.saveAndFlush(any(ScoreEntity.class))).thenAnswer(invocation -> {
			ScoreEntity s = invocation.getArgument(0);
			existingMovieEntity.getScores().add(s);
			return s;
		});
		when(movieRepository.save(any(MovieEntity.class))).thenReturn(existingMovieEntity);

		MovieDTO result = service.saveScore(scoreDTO);

		Assertions.assertNotNull(result);
		Assertions.assertEquals(existingMovieEntity.getId(), result.getId());
		Assertions.assertEquals(4.0, result.getScore());
		Assertions.assertEquals(1, result.getCount());
	}

	@Test
	public void saveScoreShouldThrowResourceNotFoundExceptionWhenNonExistingMovieId() {
		when(userService.authenticated()).thenReturn(userEntity);
		when(movieRepository.findById(999L)).thenReturn(Optional.empty());
		ScoreEntity nonExistingScoreEntity = scoreEntity;
		nonExistingScoreEntity.setMovie(new MovieEntity(1000L, null, scoreRating, null, null));
		ScoreDTO nonExistingScoreDTO = new ScoreDTO(nonExistingScoreEntity);

		Assertions.assertThrows(ResourceNotFoundException.class, () -> {
			service.saveScore(nonExistingScoreDTO);
		});
	}
}
