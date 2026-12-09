package com.cg.frontend.service;

import com.cg.frontend.dto.AssociatedBooksDto;
import com.cg.frontend.dto.AuthorDto;
import com.cg.frontend.dto.EmployeeDto;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.util.UriComponentsBuilder;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class PublisherService {

    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    @Value("${backend.base-url}")
    private String baseUrl;

    public PublisherService(
            RestClient.Builder builder,
            ObjectMapper objectMapper) {

        this.restClient = builder.build();
        this.objectMapper = objectMapper;
    }

    // Get all publishers with pagination
    public List<AssociatedBooksDto.PublisherDto> getAllPublishers(int page, int size) {

        try {
            String url = baseUrl + "/publishers?page=" + page + "&size=" + size;

            JsonNode body = restClient.get()
                    .uri(url)
                    .retrieve()
                    .body(JsonNode.class);

            if (body == null) {
                return new ArrayList<>();
            }

            JsonNode embedded = body.path("_embedded").path("publishers");

            List<AssociatedBooksDto.PublisherDto> publishers = new ArrayList<>();

            if (embedded.isArray()) {
                for (JsonNode node : embedded) {
                    AssociatedBooksDto.PublisherDto publisher =
                            objectMapper.treeToValue(node, AssociatedBooksDto.PublisherDto.class);

                    publishers.add(publisher);
                }
            }

            return publishers;

        } catch (Exception e) {
            System.err.println("[PublisherService] getAllPublishers failed: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    // Get pagination metadata
    public AuthorDto.PageMetaDto getPageMeta(int page, int size) {

        try {
            String url = baseUrl + "/publishers?page=" + page + "&size=" + size;

            JsonNode body = restClient.get()
                    .uri(url)
                    .retrieve()
                    .body(JsonNode.class);

            if (body == null) {
                return new AuthorDto.PageMetaDto();
            }

            JsonNode pageNode = body.path("page");

            if (pageNode.isMissingNode() || pageNode.isNull()) {
                return new AuthorDto.PageMetaDto();
            }

            return objectMapper.treeToValue(pageNode, AuthorDto.PageMetaDto.class);

        } catch (Exception e) {
            System.err.println("[PublisherService] getPageMeta failed: " + e.getMessage());
            return new AuthorDto.PageMetaDto();
        }
    }

    // Search publishers
    public List<AssociatedBooksDto.PublisherDto> searchPublishers(String query) {

        try {
            String url = baseUrl + "/publishers?page=0&size=100";

            JsonNode body = restClient.get()
                    .uri(url)
                    .retrieve()
                    .body(JsonNode.class);

            if (body == null) {
                return new ArrayList<>();
            }

            JsonNode embedded = body.path("_embedded").path("publishers");

            List<AssociatedBooksDto.PublisherDto> publishers = new ArrayList<>();
            String searchQuery = query.trim().toLowerCase();

            if (embedded.isArray()) {
                for (JsonNode node : embedded) {

                    AssociatedBooksDto.PublisherDto publisher =
                            objectMapper.treeToValue(node, AssociatedBooksDto.PublisherDto.class);

                    if (matchesQuery(publisher, searchQuery)) {
                        publishers.add(publisher);
                    }
                }
            }

            return publishers;

        } catch (Exception e) {
            System.err.println("[PublisherService] searchPublishers failed: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    // Check whether publisher matches search query
    private boolean matchesQuery(AssociatedBooksDto.PublisherDto publisher, String query) {

        if (publisher == null || query == null || query.isBlank()) {
            return false;
        }

        return contains(publisher.getPubId(), query)
                || contains(publisher.getPubName(), query)
                || contains(publisher.getCity(), query)
                || contains(publisher.getState(), query)
                || contains(publisher.getCountry(), query);
    }

    private boolean contains(String value, String query) {

        return value != null
                && value.trim().toLowerCase().contains(query);
    }

    // Get publisher by ID
    public AssociatedBooksDto.PublisherDto getPublisherById(String pubId) {

        try {
            String url = UriComponentsBuilder
                    .fromUriString(baseUrl + "/publishers/{pubId}")
                    .encode()
                    .buildAndExpand(pubId)
                    .toUriString();

            return restClient.get()
                    .uri(url)
                    .retrieve()
                    .body(AssociatedBooksDto.PublisherDto.class);

        } catch (Exception e) {
            System.err.println("[PublisherService] getPublisherById failed: " + e.getMessage());
            return null;
        }
    }

    // Get titles belonging to a publisher
    public List<EmployeeDto.PublisherTitleDto> getTitlesByPublisher(String pubId) {

        try {
            String url = UriComponentsBuilder
                    .fromUriString(baseUrl + "/titles/search/findByPublisherPubId")
                    .queryParam("pubId", pubId)
                    .encode()
                    .toUriString();

            JsonNode body = restClient.get()
                    .uri(url)
                    .retrieve()
                    .body(JsonNode.class);

            if (body == null) {
                return new ArrayList<>();
            }

            JsonNode embedded = body.path("_embedded").path("titles");

            List<EmployeeDto.PublisherTitleDto> titles = new ArrayList<>();

            if (embedded.isArray()) {
                for (JsonNode node : embedded) {

                    EmployeeDto.PublisherTitleDto title = new EmployeeDto.PublisherTitleDto();

                    title.setTitleId(node.path("titleId").asText(null));
                    title.setTitle(node.path("title").asText(null));
                    title.setType(node.path("type").asText(null));

                    JsonNode priceNode = node.path("price");

                    if (!priceNode.isMissingNode()
                            && !priceNode.isNull()
                            && !priceNode.asText().isBlank()) {

                        title.setPrice(new BigDecimal(priceNode.asText()));
                    }

                    title.setYtdSales(node.path("ytdSales").asInt(0));

                    titles.add(title);
                }
            }

            return titles;

        } catch (Exception e) {
            System.err.println("[PublisherService] getTitlesByPublisher failed: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    // Create publisher
    public String createPublisher(AssociatedBooksDto.PublisherDto publisher) {

        try {
            String url = baseUrl + "/publishers";

            System.out.println(
                    "[PublisherService] Creating publisher: "
                            + objectMapper.writeValueAsString(publisher)
            );

            var response = restClient.post()
                    .uri(url)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(publisher)
                    .retrieve()
                    .toEntity(AssociatedBooksDto.PublisherDto.class);

            System.out.println(
                    "[PublisherService] Create status: " + response.getStatusCode()
            );

            return null;

        } catch (RestClientResponseException e) {

            System.err.println(
                    "[PublisherService] Create HTTP error: "
                            + e.getStatusCode()
                            + " - "
                            + e.getResponseBodyAsString()
            );

            return "Backend error " + e.getStatusCode()
                    + ": " + e.getResponseBodyAsString();

        } catch (Exception e) {

            System.err.println("[PublisherService] Create failed: " + e.getMessage());

            return "Connection error: " + e.getMessage();
        }
    }

    // Update publisher
    public String updatePublisher(String pubId, AssociatedBooksDto.PublisherDto publisher) {

        try {
            String url = UriComponentsBuilder
                    .fromUriString(baseUrl + "/publishers/{pubId}")
                    .encode()
                    .buildAndExpand(pubId)
                    .toUriString();

            System.out.println(
                    "[PublisherService] Updating publisher: "
                            + objectMapper.writeValueAsString(publisher)
            );

            var response = restClient.put()
                    .uri(url)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(publisher)
                    .retrieve()
                    .toEntity(AssociatedBooksDto.PublisherDto.class);

            System.out.println(
                    "[PublisherService] Update status: " + response.getStatusCode()
            );

            return null;

        } catch (RestClientResponseException e) {

            System.err.println(
                    "[PublisherService] Update HTTP error: "
                            + e.getStatusCode()
                            + " - "
                            + e.getResponseBodyAsString()
            );

            return "Backend error " + e.getStatusCode()
                    + ": " + e.getResponseBodyAsString();

        } catch (Exception e) {

            System.err.println("[PublisherService] Update failed: " + e.getMessage());

            return "Connection error: " + e.getMessage();
        }
    }
}