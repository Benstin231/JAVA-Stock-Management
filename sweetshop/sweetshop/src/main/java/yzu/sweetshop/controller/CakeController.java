package yzu.sweetshop.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import yzu.sweetshop.dto.request.CakeRequest;
import yzu.sweetshop.dto.request.CakeUpdateRequest;
import yzu.sweetshop.dto.response.CakeResponse;
import yzu.sweetshop.service.CakeService;

import java.util.List;

@RestController
@RequestMapping("/api/cakes")
@RequiredArgsConstructor
@Slf4j
@Validated
public class CakeController {

    private final CakeService cakeService;

    @PostMapping
    public ResponseEntity<CakeResponse> createCake(@Valid @RequestBody CakeRequest request) {
        log.info("API請求 - POST /api/cakes - 蛋糕名稱: {}", request.getName());
        CakeResponse response = cakeService.createCake(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<CakeResponse>> getAllCakes() {
        log.info("API請求 - GET /api/cakes");
        List<CakeResponse> response = cakeService.getAllCakes();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CakeResponse> getCakeById(@PathVariable Long id) {
        log.info("API請求 - GET /api/cakes/{}", id);
        CakeResponse response = cakeService.getCakeById(id);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CakeResponse> updateCake(
            @PathVariable Long id,
            @Valid @RequestBody CakeUpdateRequest request) {
        log.info("API請求 - PUT /api/cakes/{}", id);
        CakeResponse response = cakeService.updateCake(id, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCake(@PathVariable Long id) {
        log.info("API請求 - DELETE /api/cakes/{}", id);
        cakeService.deleteCake(id);
        return ResponseEntity.noContent().build();
    }
}
