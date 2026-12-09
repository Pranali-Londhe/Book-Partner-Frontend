package com.cg.frontend.service;

import com.cg.frontend.dto.StoreDTO;
import com.cg.frontend.dto.StoreDiscountDTO;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.Collections;
import java.util.List;

@Service
public class StoreService {

    private static final String BASE_URL = "http://localhost:8085/api";
    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    public StoreService(RestClient restClient, ObjectMapper objectMapper) {
        this.restClient = restClient;
        this.objectMapper = objectMapper;
    }

    // GET all stores
    public List<StoreDTO> getAllStores() {
        try {
            String json = restClient.get()
                    .uri(BASE_URL + "/stores")
                    .retrieve()
                    .body(String.class);

            JsonNode root = objectMapper.readTree(json);
            JsonNode storesNode = root.path("_embedded").path("stores");
            if (storesNode.isMissingNode() || !storesNode.isArray()) {
                return Collections.emptyList();
            }
            return objectMapper.convertValue(storesNode, new TypeReference<List<StoreDTO>>() {});
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    // GET single store by ID
    public StoreDTO getStoreById(String storId) {
        return restClient.get()
                .uri(BASE_URL + "/stores/" + storId)
                .retrieve()
                .body(StoreDTO.class);
    }

    // POST create new store
    public void createStore(StoreDTO storeDTO) {
        restClient.post()
                .uri(BASE_URL + "/stores")
                .contentType(MediaType.APPLICATION_JSON)
                .body(storeDTO)
                .retrieve()
                .toBodilessEntity();
    }

    // PUT update existing store
    public void updateStore(String storId, StoreDTO storeDTO) {
        restClient.put()
                .uri(BASE_URL + "/stores/" + storId)
                .contentType(MediaType.APPLICATION_JSON)
                .body(storeDTO)
                .retrieve()
                .toBodilessEntity();
    }

    // GET joined discounts (store-specific + global) using @EntityGraph & storeDiscount projection
    public List<StoreDiscountDTO> getJoinedDiscountsForStore(String storId) {
        try {
            String url = BASE_URL + "/discounts/search/findByStore_StorIdOrStoreIsNull?storId="
                    + storId + "&projection=storeDiscount";

            String json = restClient.get()
                    .uri(url)
                    .retrieve()
                    .body(String.class);

            JsonNode root = objectMapper.readTree(json);
            JsonNode discountsNode = root.path("_embedded").path("discounts");
            if (discountsNode.isMissingNode() || !discountsNode.isArray()) {
                return Collections.emptyList();
            }
            return objectMapper.convertValue(discountsNode, new TypeReference<List<StoreDiscountDTO>>() {});
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }
}