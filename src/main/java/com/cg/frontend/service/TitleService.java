package com.cg.frontend.service;

import com.cg.frontend.dto.*;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestTemplate;
import com.cg.frontend.dto.PageMetaDto;
import com.cg.frontend.dto.PublisherDto;
import java.util.*;

@Service
public class TitleService {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Value("${backend.base-url}")
    private String baseUrl;

    public TitleService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
        this.objectMapper = new ObjectMapper();
    }

    // â”€â”€ Titles â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€

    public List<TitleDto> getAllTitles(int page, int size) {
        try {
            String url = baseUrl + "/titles?page=" + page + "&size=" + size;
            ResponseEntity<JsonNode> resp = restTemplate.getForEntity(url, JsonNode.class);
            return parseTitles(resp.getBody().path("_embedded").path("titles"));
        } catch (Exception e) {
            System.err.println("[TitleService] getAllTitles failed: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public PageMetaDto getPageMeta(int page, int size) {
        try {
            String url = baseUrl + "/titles?page=" + page + "&size=" + size;
            ResponseEntity<JsonNode> resp = restTemplate.getForEntity(url, JsonNode.class);
            return objectMapper.treeToValue(resp.getBody().path("page"), PageMetaDto.class);
        } catch (Exception e) {
            System.err.println("[TitleService] getPageMeta failed: " + e.getMessage());
            return new PageMetaDto();
        }
    }

    public TitleDto getTitleById(String titleId) {
        try {
            String url = baseUrl + "/titles/" + titleId;
            ResponseEntity<JsonNode> resp = restTemplate.getForEntity(url, JsonNode.class);
            return parseTitle(resp.getBody());
        } catch (Exception e) {
            System.err.println("[TitleService] getTitleById failed: " + e.getMessage());
            return null;
        }
    }

    public List<TitleDto> searchTitles(String query) {
        try {
            String url = baseUrl + "/titles?page=0&size=200";
            ResponseEntity<JsonNode> resp = restTemplate.getForEntity(url, JsonNode.class);
            List<TitleDto> all = parseTitles(resp.getBody().path("_embedded").path("titles"));
            String q = query.toLowerCase();
            List<TitleDto> result = new ArrayList<>();
            for (TitleDto t : all) {
                if ((t.getTitleId() != null && t.getTitleId().toLowerCase().contains(q))
                        || (t.getTitle() != null && t.getTitle().toLowerCase().contains(q))
                        || (t.getType() != null && t.getType().toLowerCase().contains(q))
                        || (t.getResolvedPubId() != null && t.getResolvedPubId().toLowerCase().contains(q))) {
                    result.add(t);
                }
            }
            return result;
        } catch (Exception e) {
            System.err.println("[TitleService] searchTitles failed: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public String createTitle(TitleDto title) {
        try {
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("titleId", title.getTitleId());
            body.put("title", title.getTitle());
            body.put("type", title.getType());
            body.put("pubId", title.getPubId() == null || title.getPubId().isBlank() ? null : title.getPubId());
            body.put("price", title.getPrice());
            body.put("advance", title.getAdvance());
            body.put("royalty", title.getRoyalty());
            body.put("ytdSales", title.getYtdSales());
            body.put("notes", title.getNotes());
            body.put("pubdate", title.getPubdate() != null ? title.getPubdate() + "T00:00:00" : null);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<String> req = new HttpEntity<>(objectMapper.writeValueAsString(body), headers);
            restTemplate.postForEntity(baseUrl + "/titles", req, JsonNode.class);
            return null;
        } catch (HttpClientErrorException | HttpServerErrorException e) {
            System.err.println("[TitleService] createTitle HTTP error: " + e.getStatusCode());
            return "Backend error " + e.getStatusCode() + ": " + e.getResponseBodyAsString();
        } catch (Exception e) {
            System.err.println("[TitleService] createTitle exception: " + e.getMessage());
            return "Error: " + e.getMessage();
        }
    }

    public String updateTitle(String titleId, TitleDto title) {
        try {
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("titleId", titleId);
            body.put("title", title.getTitle());
            body.put("type", title.getType());
            body.put("pubId", title.getPubId() == null || title.getPubId().isBlank() ? null : title.getPubId());
            body.put("price", title.getPrice());
            body.put("advance", title.getAdvance());
            body.put("royalty", title.getRoyalty());
            body.put("ytdSales", title.getYtdSales());
            body.put("notes", title.getNotes());
            body.put("pubdate", title.getPubdate() != null ? title.getPubdate() + "T00:00:00" : null);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<String> req = new HttpEntity<>(objectMapper.writeValueAsString(body), headers);
            restTemplate.exchange(baseUrl + "/titles/" + titleId, HttpMethod.PUT, req, JsonNode.class);



            return null;
        } catch (HttpClientErrorException | HttpServerErrorException e) {
            System.err.println("[TitleService] updateTitle HTTP error: " + e.getStatusCode());
            return "Backend error " + e.getStatusCode() + ": " + e.getResponseBodyAsString();
        } catch (Exception e) {
            System.err.println("[TitleService] updateTitle exception: " + e.getMessage());
            return "Error: " + e.getMessage();
        }
    }

    // â”€â”€ Publishers â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€

    public List<PublisherDto> getAllPublishers() {
        try {
            String url = baseUrl + "/publishers?page=0&size=100";
            ResponseEntity<JsonNode> resp = restTemplate.getForEntity(url, JsonNode.class);
            JsonNode arr = resp.getBody().path("_embedded").path("publishers");
            List<PublisherDto> list = new ArrayList<>();
            if (arr.isArray()) {
                for (JsonNode n : arr) {
                    list.add(objectMapper.treeToValue(n, PublisherDto.class));
                }
            }
            return list;
        } catch (Exception e) {
            System.err.println("[TitleService] getAllPublishers failed: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    // â”€â”€ Royalty Schedule â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€

    public List<RoySchedDto> getRoySchedByTitle(String titleId) {
        try {
            String url = baseUrl + "/royscheds/search/findByTitleTitleId?titleId=" + titleId;
            ResponseEntity<JsonNode> resp = restTemplate.getForEntity(url, JsonNode.class);
            JsonNode arr = resp.getBody().path("_embedded").path("royscheds");
            List<RoySchedDto> list = new ArrayList<>();
            if (arr.isArray()) {
                for (JsonNode n : arr) {
                    RoySchedDto rs = objectMapper.treeToValue(n, RoySchedDto.class);
                    String selfHref = n.path("_links").path("self").path("href").asText(null);
                    if (selfHref != null && selfHref.contains("/royscheds/")) {
                        String id = selfHref.substring(selfHref.lastIndexOf("/royscheds/") + "/royscheds/".length());
                        try { rs.setRoySchedId(Integer.parseInt(id)); } catch (NumberFormatException ignored) {}
                    }
                    list.add(rs);
                }
            }
            return list;
        } catch (Exception e) {
            System.err.println("[TitleService] getRoySchedByTitle failed: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    private List<TitleDto> parseTitles(JsonNode arr) throws Exception {
        List<TitleDto> list = new ArrayList<>();
        if (arr.isArray()) {
            for (JsonNode n : arr) list.add(parseTitle(n));
        }
        return list;
    }

    private TitleDto parseTitle(JsonNode n) throws Exception {
        TitleDto t = objectMapper.treeToValue(n, TitleDto.class);
        String selfHref = n.path("_links").path("self").path("href").asText(null);
        if (selfHref != null && selfHref.contains("/titles/")) {
            String extractedId = selfHref.substring(
                    selfHref.lastIndexOf("/titles/") + "/titles/".length());
            t.setTitleId(extractedId);
        }
        return t;
    }
}
