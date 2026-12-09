// Defines the frontend service package
package com.cg.frontend.service;

// Imports the Author DTO
import com.cg.frontend.dto.AuthorDto;

// Imports the Associated Books DTO
import com.cg.frontend.dto.AssociatedBooksDto;

// Imports JSON tree handling
import com.fasterxml.jackson.databind.JsonNode;

// Imports JSON conversion functionality
import com.fasterxml.jackson.databind.ObjectMapper;

// Imports HTTP response handling
import org.springframework.http.ResponseEntity;

// Imports the service annotation
import org.springframework.stereotype.Service;

// Imports the REST client
import org.springframework.web.client.RestClient;

// Imports the List interface
import java.util.List;

// Imports the ArrayList implementation
import java.util.ArrayList;

// Registers this class as a Spring service
@Service
public class AuthorService {

    // Stores the REST client dependency
    private final RestClient restClient;

    // Stores the JSON mapper dependency
    private final ObjectMapper objectMapper;

    // Injects the required dependencies
    public AuthorService(RestClient restClient,
                         ObjectMapper objectMapper) {

        // Initializes the REST client
        this.restClient = restClient;

        // Initializes the JSON mapper
        this.objectMapper = objectMapper;
    }


    // PAGE 1: VIEW ALL AUTHORS

    // Retrieves author records as raw JSON
    public ResponseEntity<String> getAllAuthors() {

        // Sends a GET request
        return restClient.get()

                // Specifies the Authors API
                .uri("/authors?projection=authorDetails&size=100")

                // Retrieves the backend response
                .retrieve()

                // Returns the JSON response
                .toEntity(String.class);
    }


    // Converts backend HAL JSON into a list of authors
    public List<AuthorDto> getAuthorList() {

        // Creates an empty author list
        List<AuthorDto> authors = new ArrayList<>();

        // Starts from the first backend page
        int page = 0;

        // Stores the total number of backend pages
        int totalPages;

        // Retrieves all backend pages
        do {

            // Stores the current page number
            int currentPage = page;

            // Sends a GET request
            JsonNode response = restClient.get()

                    // Builds the API URL
                    .uri(uriBuilder -> uriBuilder

                            // Specifies the Authors endpoint
                            .path("/authors")

                            // Selects the author projection
                            .queryParam("projection", "authorDetails")

                            // Specifies the page size
                            .queryParam("size", 100)

                            // Specifies the current page
                            .queryParam("page", currentPage)

                            // Builds the final URL
                            .build())

                    // Retrieves the backend response
                    .retrieve()

                    // Converts JSON into a tree
                    .body(JsonNode.class);

            // Checks for an empty response
            if (response == null) {

                // Reports an unexpected empty response
                throw new IllegalStateException(
                        "No response received from the backend");
            }

            // Extracts the authors array
            JsonNode records = response
                    .path("_embedded")
                    .path("authors");

            // Iterates through each author
            for (JsonNode record : records) {

                // Converts JSON into an AuthorDto
                AuthorDto author = objectMapper.convertValue(
                        record, AuthorDto.class);

                // Adds the author to the list
                authors.add(author);
            }

            // Retrieves the total number of pages
            totalPages = response.path("page")
                    .path("totalPages").asInt(1);

            // Moves to the next page
            page++;

            // Continues until all pages are retrieved
        } while (page < totalPages);

        // Returns all author records
        return authors;
    }


    // PAGE 2: ADD AUTHOR

    // Sends new author details to the backend
    public ResponseEntity<String> addAuthor(AuthorDto author) {

        // Sends a POST request
        return restClient.post()

                // Specifies the Authors endpoint
                .uri("/authors")

                // Sends the new author details
                .body(author)

                // Retrieves the backend response
                .retrieve()

                // Returns the response
                .toEntity(String.class);
    }


    // PAGE 3: UPDATE AUTHOR

    // Retrieves an individual author using the author ID
    public AuthorDto getAuthorById(String auId) {

        // Sends a GET request
        AuthorDto author = restClient.get()

                // Specifies the selected author
                .uri("/authors/{auId}?projection=authorDetails", auId)

                // Retrieves the backend response
                .retrieve()

                // Converts JSON directly into AuthorDto
                .body(AuthorDto.class);

        // Checks whether the response is empty
        if (author == null) {

            // Reports an unexpected empty response
            throw new IllegalStateException(
                    "Author details were not received");
        }

        // Returns the selected author's details
        return author;
    }


    // Updates an existing author
    public ResponseEntity<String> updateAuthor(
            String auId, AuthorDto author) {

        // Prevents modification of the primary key
        if (author.auId() != null &&
                !auId.equals(author.auId())) {

            // Rejects an attempt to change the author ID
            throw new IllegalArgumentException(
                    "Author ID cannot be changed");
        }

        // Checks whether the selected author exists
        getAuthorById(auId);

        // Sends a PUT request
        return restClient.put()

                // Specifies the author to update
                .uri("/authors/{auId}", auId)

                // Sends the updated author details
                .body(author)

                // Retrieves the backend response
                .retrieve()

                // Returns the response
                .toEntity(String.class);
    }


    // PAGE 4: VIEW ASSOCIATED BOOKS

    // Retrieves associated books as raw JSON
    public ResponseEntity<String> getAssociatedBooks(
            String auId) {

        // Checks whether the author exists
        getAuthorById(auId);

        // Sends a GET request
        return restClient.get()

                // Builds the associated books API URL
                .uri(uriBuilder -> uriBuilder

                        // Specifies the search endpoint
                        .path("/titleauthors/search/findByAuId")

                        // Specifies the selected author ID
                        .queryParam("auId", auId)

                        // Selects the associated books projection
                        .queryParam("projection", "associatedBooks")

                        // Builds the final URL
                        .build())

                // Retrieves the backend response
                .retrieve()

                // Returns the associated books JSON
                .toEntity(String.class);
    }


    // Converts associated books JSON into a list
    public List<AssociatedBooksDto> getAssociatedBookList(
            String auId) {

        // Creates an empty list for associated books
        List<AssociatedBooksDto> books = new ArrayList<>();

        // Retrieves the associated books JSON
        JsonNode response = restClient.get()

                // Builds the associated books API URL
                .uri(uriBuilder -> uriBuilder

                        // Specifies the search endpoint
                        .path("/titleauthors/search/findByAuId")

                        // Specifies the selected author ID
                        .queryParam("auId", auId)

                        // Selects the associated books projection
                        .queryParam("projection", "associatedBooks")

                        // Builds the final URL
                        .build())

                // Retrieves the backend response
                .retrieve()

                // Converts the response into a JSON tree
                .body(JsonNode.class);

        // Checks whether the response is empty
        if (response == null) {

            // Reports an unexpected empty response
            throw new IllegalStateException(
                    "Associated books response was not received");
        }

        // Extracts the associated books array
        JsonNode records = response
                .path("_embedded")
                .path("titleauthors");

        // Iterates through each associated book
        for (JsonNode record : records) {

            // Converts JSON into AssociatedBooksDto
            AssociatedBooksDto book =
                    objectMapper.convertValue(
                            record, AssociatedBooksDto.class);

            // Adds the book to the list
            books.add(book);
        }

        // Returns the associated books
        return books;
    }

} // End of AuthorService