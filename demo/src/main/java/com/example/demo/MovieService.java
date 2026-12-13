package com.example.demo;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import com.example.demo.Model.Movie;
import com.example.demo.Model.MovieData;
import com.example.demo.Model.MovieMatch;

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

    public List<MovieData> getAllMovies() {
        List<MovieData> movies = new ArrayList<>(moviesEmbedding.size());
        for (Movie movie : moviesEmbedding) {
            movies.add(new MovieData(movie.getTitle(), movie.getDescription()));
        }
        return movies;
    }

    private Movie findMovie(String title) {
        for (Movie movie : moviesEmbedding) {
            if (movie.getTitle().equalsIgnoreCase(title)) {
                return movie;
            }
        }

        throw new IllegalArgumentException(
                "Movie not found: " + title);
    }

    public List<MovieMatch> search(String query) {
        float[] userQuery = embeddingModel.embed(query);

        List<MovieMatch> matchs = new ArrayList<>();

        for (Movie movie : moviesEmbedding) {
            double similarity = cosine(userQuery, movie.getEmbedding());

            MovieMatch match = new MovieMatch(movie.getTitle(), movie.getDescription(), similarity);

            matchs.add(match);

        }

        sortBySimilarity(matchs);

        return topKMatches(matchs, 3);
    }

    public List<MovieMatch> similarMovies(String title) {
        Movie selectedMovie = findMovie(title);
        List<MovieMatch> matches = new ArrayList<>();

        for (Movie movie : moviesEmbedding) {
            if (movie.getTitle().equalsIgnoreCase(title)) {
                continue;
            }

            double similarity = cosine(
                    selectedMovie.getEmbedding(),
                    movie.getEmbedding());

            MovieMatch match = new MovieMatch(
                    movie.getTitle(),
                    movie.getDescription(),
                    similarity);

            matches.add(match);
        }
        sortBySimilarity(matches);
        return topKMatches(matches, 3);
    }

    private double cosine(float[] a, float[] b) {
        double dotProduct = 0.0;
        double normA = 0.0;
        double normB = 0.0;

        for (int i = 0; i < a.length; i++) {
            dotProduct += (a[i] * b[i]);
            normA += (a[i] * a[i]);
            normB += (b[i] * b[i]);
        }

        if (normA == 0 || normB == 0) {
            return 0.0;
        }

        return dotProduct / (Math.sqrt(normA) * Math.sqrt(normB));
    }

    private void sortBySimilarity(List<MovieMatch> matches) {
        Collections.sort(matches,
                (first, second) -> Double.compare(
                        second.getMatch(),
                        first.getMatch()));
    }

    private List<MovieMatch> topKMatches(
            List<MovieMatch> matches, int limit) {

        List<MovieMatch> topMatches = new ArrayList<>();

        int numberOfMatches = Math.min(limit, matches.size());

        for (int i = 0; i < numberOfMatches; i++) {
            topMatches.add(matches.get(i));
        }

        return topMatches;
    }

}
