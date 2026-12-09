package com.cg.bookstore_frontend.service;

import com.cg.bookstore_frontend.dto.PageMetaDto;
import com.cg.bookstore_frontend.dto.PublisherDto;
import com.cg.bookstore_frontend.dto.PublisherTitleDto;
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

    public PublisherService(RestClient.Builder builder, ObjectMapper objectMapper) {
        this.restClient = builder.build();
        this.objectMapper = objectMapper;
    }

    // Get all publishers with pagination
    public List<PublisherDto> getAllPublishers(int page, int size) {
        try {
            String url = baseUrl + "/publishers?page=" + page + "&size=" + size;
            String rawJson = restClient.get()
                    .uri(url)
                    .retrieve()
                    .body(String.class);

            if (rawJson == null || rawJson.isBlank()) {
                return new ArrayList<>();
            }

            JsonNode body = objectMapper.readTree(rawJson);
            JsonNode embedded = body.path("_embedded").path("publishers");

            List<PublisherDto> publishers = new ArrayList<>();
            if (embedded.isArray()) {
                for (JsonNode node : embedded) {
                    publishers.add(objectMapper.treeToValue(node, PublisherDto.class));
                }
            }
            return publishers;

        } catch (Exception e) {
            System.err.println("[PublisherService] getAllPublishers failed: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    // Get pagination metadata
    public PageMetaDto getPageMeta(int page, int size) {
        try {
            String url = baseUrl + "/publishers?page=" + page + "&size=" + size;
            String rawJson = restClient.get()
                    .uri(url)
                    .retrieve()
                    .body(String.class);

            if (rawJson == null || rawJson.isBlank()) {
                return new PageMetaDto();
            }

            JsonNode body = objectMapper.readTree(rawJson);
            JsonNode pageNode = body.path("page");

            if (pageNode.isMissingNode() || pageNode.isNull()) {
                return new PageMetaDto();
            }
            return objectMapper.treeToValue(pageNode, PageMetaDto.class);

        } catch (Exception e) {
            System.err.println("[PublisherService] getPageMeta failed: " + e.getMessage());
            return new PageMetaDto();
        }
    }

    // Search publishers
    public List<PublisherDto> searchPublishers(String query) {
        try {
            String url = baseUrl + "/publishers?page=0&size=100";
            String rawJson = restClient.get()
                    .uri(url)
                    .retrieve()
                    .body(String.class);

            if (rawJson == null || rawJson.isBlank()) {
                return new ArrayList<>();
            }

            JsonNode body = objectMapper.readTree(rawJson);
            JsonNode embedded = body.path("_embedded").path("publishers");

            List<PublisherDto> publishers = new ArrayList<>();
            String searchQuery = query.trim().toLowerCase();

            if (embedded.isArray()) {
                for (JsonNode node : embedded) {
                    PublisherDto publisher = objectMapper.treeToValue(node, PublisherDto.class);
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

    private boolean matchesQuery(PublisherDto publisher, String query) {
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
        return value != null && value.trim().toLowerCase().contains(query);
    }

    // Get publisher by ID (with fallback if direct endpoint returns 404)
    public PublisherDto getPublisherById(String pubId) {
        String cleanId = pubId != null ? pubId.trim() : "";
        try {
            String url = UriComponentsBuilder
                    .fromUriString(baseUrl + "/publishers/{pubId}")
                    .encode()
                    .buildAndExpand(cleanId)
                    .toUriString();

            String rawJson = restClient.get()
                    .uri(url)
                    .retrieve()
                    .body(String.class);

            if (rawJson != null && !rawJson.isBlank()) {
                return objectMapper.readValue(rawJson, PublisherDto.class);
            }
        } catch (Exception e) {
            System.err.println("[PublisherService] Direct getPublisherById failed for " + cleanId + ": " + e.getMessage());
        }

        return getAllPublishers(0, 200).stream()
                .filter(p -> p.getPubId() != null && p.getPubId().trim().equalsIgnoreCase(cleanId))
                .findFirst()
                .orElse(null);
    }

    // Get titles belonging to a publisher (with fallback across search endpoint variants)
    public List<PublisherTitleDto> getTitlesByPublisher(String pubId) {
        String cleanId = pubId != null ? pubId.trim() : "";
        String[] searchPaths = {
                "/titles/search/findByPublisherPubId",
                "/titles/search/findByPublisher_PubId",
                "/titles/search/findByPubId"
        };

        for (String path : searchPaths) {
            try {
                String url = UriComponentsBuilder
                        .fromUriString(baseUrl + path)
                        .queryParam("pubId", cleanId)
                        .encode()
                        .toUriString();

                String rawJson = restClient.get()
                        .uri(url)
                        .retrieve()
                        .body(String.class);

                if (rawJson != null && !rawJson.isBlank()) {
                    return parseTitlesFromJson(rawJson, null);
                }
            } catch (Exception ignored) {
                // Try next search endpoint variant
            }
        }

        // Final fallback: fetch all titles and filter by pubId if no search endpoint exists
        try {
            String rawJson = restClient.get()
                    .uri(baseUrl + "/titles?page=0&size=200")
                    .retrieve()
                    .body(String.class);

            if (rawJson != null && !rawJson.isBlank()) {
                return parseTitlesFromJson(rawJson, cleanId);
            }
        } catch (Exception e) {
            System.err.println("[PublisherService] getTitlesByPublisher fallback failed: " + e.getMessage());
        }

        return new ArrayList<>();
    }

    private List<PublisherTitleDto> parseTitlesFromJson(String rawJson, String filterPubId) throws Exception {
        JsonNode body = objectMapper.readTree(rawJson);
        JsonNode embedded = body.path("_embedded").path("titles");
        List<PublisherTitleDto> titles = new ArrayList<>();

        if (embedded.isArray()) {
            for (JsonNode node : embedded) {
                if (filterPubId != null) {
                    String nodePubId = node.path("pubId").asText("");
                    if (nodePubId.isBlank()) {
                        nodePubId = node.path("publisher").path("pubId").asText("");
                    }
                    if (!nodePubId.trim().equalsIgnoreCase(filterPubId)) {
                        continue;
                    }
                }

                PublisherTitleDto title = new PublisherTitleDto();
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
    }

    // Create publisher
    public String createPublisher(PublisherDto publisher) {
        try {
            String url = baseUrl + "/publishers";
            String payload = objectMapper.writeValueAsString(publisher);

            restClient.post()
                    .uri(url)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(payload)
                    .retrieve()
                    .toBodilessEntity();

            return null;

        } catch (RestClientResponseException e) {
            return "Backend error " + e.getStatusCode() + ": " + e.getResponseBodyAsString();
        } catch (Exception e) {
            return "Connection error: " + e.getMessage();
        }
    }

    // Update publisher
    public String updatePublisher(String pubId, PublisherDto publisher) {
        try {
            String cleanId = pubId != null ? pubId.trim() : "";
            String url = UriComponentsBuilder
                    .fromUriString(baseUrl + "/publishers/{pubId}")
                    .encode()
                    .buildAndExpand(cleanId)
                    .toUriString();
            String payload = objectMapper.writeValueAsString(publisher);

            restClient.put()
                    .uri(url)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(payload)
                    .retrieve()
                    .toBodilessEntity();

            return null;

        } catch (RestClientResponseException e) {
            return "Backend error " + e.getStatusCode() + ": " + e.getResponseBodyAsString();
        } catch (Exception e) {
            return "Connection error: " + e.getMessage();
        }
    }
}