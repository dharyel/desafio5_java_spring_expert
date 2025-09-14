package com.devsuperior.dsmovie.services;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import com.devsuperior.dsmovie.dto.MovieDTO;
import com.devsuperior.dsmovie.entities.MovieEntity;
import com.devsuperior.dsmovie.repositories.MovieRepository;
import com.devsuperior.dsmovie.services.exceptions.DatabaseException;
import com.devsuperior.dsmovie.services.exceptions.ResourceNotFoundException;
import com.devsuperior.dsmovie.tests.MovieFactory;

import jakarta.persistence.EntityNotFoundException;

@ExtendWith(SpringExtension.class)
public class MovieServiceTests {

	@InjectMocks
	private MovieService service;

	@Mock
	private MovieRepository repository;

	private MovieEntity movieEntity;
	private PageImpl<MovieEntity> page;

	@BeforeEach
	void setup() {
		movieEntity = MovieFactory.createMovieEntity();
		page = new PageImpl<>(List.of(movieEntity));
	}

	@Test
	public void findAllShouldReturnPagedMovieDTO() {
		when(repository.searchByTitle(any(), any(Pageable.class))).thenReturn(page);

		Page<MovieDTO> result = service.findAll("", PageRequest.of(0, 10));

		Assertions.assertNotNull(result);
		Assertions.assertFalse(result.isEmpty());
		Assertions.assertEquals(1, result.getTotalElements());
	}

	@Test
	public void findByIdShouldReturnMovieDTOWhenIdExists() {
		when(repository.findById(movieEntity.getId())).thenReturn(Optional.of(movieEntity));

		MovieDTO result = service.findById(movieEntity.getId());

		Assertions.assertNotNull(result);
		Assertions.assertEquals(movieEntity.getId(), result.getId());
	}

	@Test
	public void findByIdShouldThrowResourceNotFoundExceptionWhenIdDoesNotExist() {
		when(repository.findById(anyLong())).thenReturn(Optional.empty());

		Assertions.assertThrows(ResourceNotFoundException.class, () -> {
			service.findById(999L);
		});
	}

	@Test
	public void insertShouldReturnMovieDTO() {
		when(repository.save(any(MovieEntity.class))).thenReturn(movieEntity);

		MovieDTO dto = new MovieDTO(null, "Novo Filme", 5.0, 1, "img.png");

		MovieDTO result = service.insert(dto);

		Assertions.assertNotNull(result);
		Assertions.assertEquals(movieEntity.getId(), result.getId());
	}

	@Test
	public void updateShouldReturnMovieDTOWhenIdExists() {
		when(repository.getReferenceById(movieEntity.getId())).thenReturn(movieEntity);
		when(repository.save(any(MovieEntity.class))).thenReturn(movieEntity);

		MovieDTO dto = new MovieDTO(null, "Filme Atualizado", 4.5, 1, "img.png");

		MovieDTO result = service.update(movieEntity.getId(), dto);

		Assertions.assertNotNull(result);
		Assertions.assertEquals(movieEntity.getId(), result.getId());
	}

	@Test
	public void updateShouldThrowResourceNotFoundExceptionWhenIdDoesNotExist() {
		when(repository.getReferenceById(anyLong())).thenThrow(EntityNotFoundException.class);

		MovieDTO dto = new MovieDTO(999L, null, 1.0, 1, null);

		Assertions.assertThrows(ResourceNotFoundException.class, () -> {
			service.update(999L, dto);
		});
	}

	@Test
	public void deleteShouldDoNothingWhenIdExists() {
		when(repository.existsById(movieEntity.getId())).thenReturn(true);
		doNothing().when(repository).deleteById(movieEntity.getId());

		Assertions.assertDoesNotThrow(() -> {
			service.delete(movieEntity.getId());
		});
	}

	@Test
	public void deleteShouldThrowResourceNotFoundExceptionWhenIdDoesNotExist() {
		when(repository.existsById(anyLong())).thenReturn(false);

		Assertions.assertThrows(ResourceNotFoundException.class, () -> {
			service.delete(999L);
		});
	}

	@Test
	public void deleteShouldThrowDatabaseExceptionWhenDependentId() {
		when(repository.existsById(movieEntity.getId())).thenReturn(true);
		doThrow(DataIntegrityViolationException.class).when(repository).deleteById(movieEntity.getId());

		Assertions.assertThrows(DatabaseException.class, () -> {
			service.delete(movieEntity.getId());
		});
	}
}
