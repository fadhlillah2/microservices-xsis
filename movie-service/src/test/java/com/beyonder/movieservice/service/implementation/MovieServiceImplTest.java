package com.beyonder.movieservice.service.implementation;

import com.beyonder.movieservice.entity.MovieEntity;
import com.beyonder.movieservice.exception.MovieNotFoundException;
import com.beyonder.movieservice.repository.MovieRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class MovieServiceImplTest {

    @InjectMocks
    private MovieServiceImpl bookServiceImpl;

    @Mock
    private MovieRepository movieRepository;

    @Test
    void getAllTest(){
        //arrange
        MovieEntity movieEntity1 = new MovieEntity(1, "Alice", "Alice", 7.3f, "", "2023-03-26T10:00:00","2023-03-26T10:00:00");
        MovieEntity movieEntity2 = new MovieEntity(2, "Bob", "Bob", 8.3f, "", "2023-03-26T10:00:00","2023-03-26T10:00:00");
        List<MovieEntity> expected = List.of(movieEntity1, movieEntity2);
        //
        when(movieRepository.findAll()).thenReturn(expected);

        //assert
        List<MovieEntity> actual = bookServiceImpl.getAll();
        Assertions.assertEquals(expected, actual);

    }

    @Test
    void createTest(){
        //arrange
        MovieEntity movieEntity1 = new MovieEntity(1, "Alice", "Alice", 7.3f, "", "2023-03-26T10:00:00","2023-03-26T10:00:00");
        MovieEntity expected = movieEntity1;
        when(movieRepository.save(movieEntity1)).thenReturn(expected);

        //assert
        MovieEntity actual = bookServiceImpl.create(movieEntity1);
        Assertions.assertEquals(expected, actual);

    }

    @Test
    void createIgnoresClientIdTest(){
        //arrange
        MovieEntity request = new MovieEntity(1, "Alice", "Alice", 7.3f, "", "2023-03-26T10:00:00","2023-03-26T10:00:00");
        MovieEntity withoutId = new MovieEntity(null, "Alice", "Alice", 7.3f, "", "2023-03-26T10:00:00","2023-03-26T10:00:00");

        bookServiceImpl.create(request);

        //assert
        verify(movieRepository).save(withoutId);
    }

    @Test
    void updateKeepsFieldsThatAreNotSentTest(){
        //arrange
        MovieEntity stored = new MovieEntity(1, "Alice", "Old description", 7.3f, "old.jpg", "2023-03-26T10:00:00","2023-03-26T10:00:00");
        when(movieRepository.findById(1)).thenReturn(Optional.of(stored));
        when(movieRepository.save(any(MovieEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        //assert
        MovieEntity onlyRating = new MovieEntity();
        onlyRating.setRating(9.1f);
        Assertions.assertEquals(
                new MovieEntity(1, "Alice", "Old description", 9.1f, "old.jpg", "2023-03-26T10:00:00","2023-03-26T10:00:00"),
                bookServiceImpl.update(onlyRating, 1));

        MovieEntity everythingElse = new MovieEntity(2, "Bob", "", null, "", "2024-01-01T00:00:00","2024-01-01T00:00:00");
        Assertions.assertEquals(
                new MovieEntity(1, "Bob", "", 9.1f, "", "2023-03-26T10:00:00","2023-03-26T10:00:00"),
                bookServiceImpl.update(everythingElse, 1));
    }

    @Test
    void updateUnknownIdThrowsNotFoundTest(){
        when(movieRepository.findById(9999)).thenReturn(Optional.empty());

        Assertions.assertThrows(MovieNotFoundException.class, () -> bookServiceImpl.update(new MovieEntity(), 9999));
        verify(movieRepository, never()).save(any());
    }

    @Test
    void deleteRemovesTheMovieTest(){
        MovieEntity stored = new MovieEntity(1, "Alice", "Alice", 7.3f, "", "2023-03-26T10:00:00","2023-03-26T10:00:00");
        when(movieRepository.findById(1)).thenReturn(Optional.of(stored));

        bookServiceImpl.deleteById(1);

        verify(movieRepository).delete(stored);
    }

    @Test
    void deleteUnknownIdThrowsNotFoundTest(){
        when(movieRepository.findById(9999)).thenReturn(Optional.empty());

        Assertions.assertThrows(MovieNotFoundException.class, () -> bookServiceImpl.deleteById(9999));
        verify(movieRepository, never()).delete(any());
        verify(movieRepository, never()).deleteById(any());
    }

}
