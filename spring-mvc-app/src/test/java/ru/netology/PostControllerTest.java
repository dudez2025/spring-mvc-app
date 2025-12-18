package ru.netology;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.web.server.LocalServerPort;
import org.springframework.http.*;
import ru.netology.model.Post;
import ru.netology.repository.PostRepository;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class PostControllerTest {
    
    @LocalServerPort
    private int port;
    
    @Autowired
    private TestRestTemplate restTemplate;
    
    @Autowired
    private PostRepository repository;
    
    @BeforeEach
    void setUp() {
        // Очищаем репозиторий перед каждым тестом
        // В реальном приложении лучше использовать тестовую БД
    }
    
    private String getBaseUrl() {
        return "http://localhost:" + port + "/api/posts";
    }
    
    @Test
    void testCreateAndGetPost() {
        // Создаем пост
        Post newPost = new Post();
        newPost.setContent("Test content");
        
        ResponseEntity<Post> createResponse = restTemplate.postForEntity(
            getBaseUrl(), newPost, Post.class);
        
        assertEquals(HttpStatus.OK, createResponse.getStatusCode());
        assertNotNull(createResponse.getBody());
        assertTrue(createResponse.getBody().getId() > 0);
        assertEquals("Test content", createResponse.getBody().getContent());
        
        // Получаем пост по ID
        Post createdPost = createResponse.getBody();
        ResponseEntity<Post> getResponse = restTemplate.getForEntity(
            getBaseUrl() + "/" + createdPost.getId(), Post.class);
        
        assertEquals(HttpStatus.OK, getResponse.getStatusCode());
        assertEquals(createdPost.getId(), getResponse.getBody().getId());
        assertEquals(createdPost.getContent(), getResponse.getBody().getContent());
    }
    
    @Test
    void testGetAllPosts() {
        // Создаем несколько постов
        Post post1 = new Post();
        post1.setContent("Post 1");
        restTemplate.postForEntity(getBaseUrl(), post1, Post.class);
        
        Post post2 = new Post();
        post2.setContent("Post 2");
        restTemplate.postForEntity(getBaseUrl(), post2, Post.class);
        
        // Получаем все посты
        ResponseEntity<Post[]> response = restTemplate.getForEntity(
            getBaseUrl(), Post[].class);
        
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().length >= 2);
    }
    
    @Test
    void testUpdatePost() {
        // Создаем пост
        Post newPost = new Post();
        newPost.setContent("Original content");
        ResponseEntity<Post> createResponse = restTemplate.postForEntity(
            getBaseUrl(), newPost, Post.class);
        Post createdPost = createResponse.getBody();
        
        // Обновляем пост
        createdPost.setContent("Updated content");
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Post> requestEntity = new HttpEntity<>(createdPost, headers);
        
        ResponseEntity<Post> updateResponse = restTemplate.exchange(
            getBaseUrl(), HttpMethod.POST, requestEntity, Post.class);
        
        assertEquals(HttpStatus.OK, updateResponse.getStatusCode());
        assertEquals("Updated content", updateResponse.getBody().getContent());
    }
    
    @Test
    void testDeletePost() {
        // Создаем пост
        Post newPost = new Post();
        newPost.setContent("To be deleted");
        ResponseEntity<Post> createResponse = restTemplate.postForEntity(
            getBaseUrl(), newPost, Post.class);
        Post createdPost = createResponse.getBody();
        
        // Удаляем пост
        restTemplate.delete(getBaseUrl() + "/" + createdPost.getId());
        
        // Проверяем, что пост удален
        ResponseEntity<Post> getResponse = restTemplate.getForEntity(
            getBaseUrl() + "/" + createdPost.getId(), Post.class);
        
        assertEquals(HttpStatus.NOT_FOUND, getResponse.getStatusCode());
    }
    
    @Test
    void testGetNonExistentPost() {
        ResponseEntity<Post> response = restTemplate.getForEntity(
            getBaseUrl() + "/999999", Post.class);
        
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }
}