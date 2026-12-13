package com.example.demo;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import com.example.demo.Model.Movie;
import com.example.demo.Model.MovieData;

import jakarta.annotation.PostConstruct;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

@Service
public class MovieService {

    private final EmbeddingModel embeddingModel;
    private final JsonMapper jsonMapper;

    private final List<Movie> moviesEmbedding = new ArrayList<>();

    public MovieService(EmbeddingModel embeddingModel, JsonMapper jsonMapper) {
        this.embeddingModel = embeddingModel;
        this.jsonMapper = jsonMapper;
    }

    @PostConstruct
    public void initialize() throws IOException {

        ClassPathResource resource = new ClassPathResource("movies.json");

        List<MovieData> movieDataList;
        try (InputStream inputStream = resource.getInputStream()) {
            movieDataList = jsonMapper.readValue(
                    inputStream, new TypeReference<>() {
                    });
        }

        for (MovieData movieData : movieDataList) {
            float[] embedding = embeddingModel.embed(movieData.getDescription());

            Movie movie = new Movie(movieData.getTitle(), movieData.getDescription(), embedding);

            moviesEmbedding.add(movie);
        }

        System.out.println(
                moviesEmbedding.size() + " movies loaded with embeddings.");

        for (Movie movie : moviesEmbedding) {
            System.out.println(Arrays.toString(movie.getEmbedding()));
        }

    }

}
