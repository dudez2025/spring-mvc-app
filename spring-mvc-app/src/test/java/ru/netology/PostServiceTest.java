package ru.netology;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.netology.exception.NotFoundException;
import ru.netology.model.Post;
import ru.netology.repository.PostRepository;
import ru.netology.service.PostService;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PostServiceTest {
    
    @Mock
    private PostRepository repository;
    
    @InjectMocks
    private PostService service;
    
    private Post post1;
    private Post post2;
    
    @BeforeEach
    void setUp() {
        post1 = new Post(1L, "First post");
        post2 = new Post(2L, "Second post");
    }
    
    @Test
    void testGetAllPosts() {
        // Arrange
        List<Post> expectedPosts = Arrays.asList(post1, post2);
        when(repository.all()).thenReturn(expectedPosts);
        
        // Act
        List<Post> actualPosts = service.all();
        
        // Assert
        assertEquals(2, actualPosts.size());
        assertEquals("First post", actualPosts.get(0).getContent());
        assertEquals("Second post", actualPosts.get(1).getContent());
        verify(repository, times(1)).all();
    }
    
    @Test
    void testGetPostById() {
        // Arrange
        when(repository.getById(1L)).thenReturn(Optional.of(post1));
        
        // Act
        Post actualPost = service.getById(1L);
        
        // Assert
        assertEquals(1L, actualPost.getId());
        assertEquals("First post", actualPost.getContent());
        verify(repository, times(1)).getById(1L);
    }
    
    @Test
    void testGetPostByIdNotFound() {
        // Arrange
        when(repository.getById(999L)).thenReturn(Optional.empty());
        
        // Act & Assert
        assertThrows(NotFoundException.class, () -> service.getById(999L));
        verify(repository, times(1)).getById(999L);
    }
    
    @Test
    void testCreatePost() {
        // Arrange
        Post newPost = new Post(0L, "New post");
        Post savedPost = new Post(3L, "New post");
        when(repository.save(newPost)).thenReturn(savedPost);
        
        // Act
        Post result = service.save(newPost);
        
        // Assert
        assertEquals(3L, result.getId());
        assertEquals("New post", result.getContent());
        verify(repository, times(1)).save(newPost);
    }
    
    @Test
    void testUpdatePost() {
        // Arrange
        Post updatedPost = new Post(1L, "Updated content");
        when(repository.save(updatedPost)).thenReturn(updatedPost);
        
        // Act
        Post result = service.save(updatedPost);
        
        // Assert
        assertEquals(1L, result.getId());
        assertEquals("Updated content", result.getContent());
        verify(repository, times(1)).save(updatedPost);
    }
    
    @Test
    void testUpdatePostNotFound() {
        // Arrange
        Post nonExistentPost = new Post(999L, "Non-existent");
        when(repository.save(nonExistentPost)).thenReturn(null);
        
        // Act & Assert
        assertThrows(NotFoundException.class, () -> service.save(nonExistentPost));
        verify(repository, times(1)).save(nonExistentPost);
    }
    
    @Test
    void testDeletePost() {
        // Act
        service.removeById(1L);
        
        // Assert
        verify(repository, times(1)).removeById(1L);
    }
}