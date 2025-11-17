package com.accenture.franchise.infrastructure.controller;

import com.accenture.franchise.application.service.FranchiseService;
import com.accenture.franchise.domain.model.Branch;
import com.accenture.franchise.domain.model.Franchise;
import com.accenture.franchise.domain.model.Product;
import com.accenture.franchise.infrastructure.dto.ChangeStockRequest;
import com.accenture.franchise.infrastructure.dto.CreateBranchRequest;
import com.accenture.franchise.infrastructure.dto.CreateFranchiseRequest;
import com.accenture.franchise.infrastructure.dto.CreateProductRequest;
import com.accenture.franchise.infrastructure.dto.UpdateNameRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/franchises")
@RequiredArgsConstructor
@Validated
public class FranchiseController {

    private final FranchiseService service;

    @PostMapping
    public Mono<ResponseEntity<?>> createFranchise(@Valid @RequestBody CreateFranchiseRequest req) {
        return service.createFranchise(req.getName())
                .map(fr -> ResponseEntity.status(201).body(fr));
    }

    @PatchMapping("/{franchiseId}/name")
    public Mono<ResponseEntity<?>> updateFranchiseName(@PathVariable String franchiseId, @Valid @RequestBody UpdateNameRequest req) {
        return service.updateName(franchiseId, null, null, req.getName(), "franchise")
                .flatMap(ok -> ok ? Mono.just(ResponseEntity.ok().build()) : Mono.just(ResponseEntity.notFound().build()));
    }

    @PostMapping("/{franchiseId}/branches")
    public Mono<ResponseEntity<Branch>> addBranch(@PathVariable String franchiseId, @Valid @RequestBody CreateBranchRequest req) {
        return service.addBranch(franchiseId, req.getName())
                .map(branch -> ResponseEntity.status(201).body(branch))
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }

    @PatchMapping("/{franchiseId}/branches/{branchId}/name")
    public Mono<ResponseEntity<?>> updateBranchName(@PathVariable String franchiseId, @PathVariable String branchId,
                                                    @Valid @RequestBody UpdateNameRequest req) {
        return service.updateName(franchiseId, branchId, null, req.getName(), "branch")
                .flatMap(ok -> ok ? Mono.just(ResponseEntity.ok().build()) : Mono.just(ResponseEntity.notFound().build()));
    }

    @PostMapping("/{franchiseId}/branches/{branchId}/products")
    public Mono<ResponseEntity<Product>> addProduct(@PathVariable String franchiseId,
                                                    @PathVariable String branchId,
                                                    @Valid @RequestBody CreateProductRequest req) {
        return service.addProduct(franchiseId, branchId, req.getName(), req.getStock())
                .map(product -> ResponseEntity.status(201).body(product))
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }

    @PatchMapping("/{franchiseId}/branches/{branchId}/products/{productId}/name")
    public Mono<ResponseEntity<?>> updateProductName(@PathVariable String franchiseId,
                                                     @PathVariable String branchId,
                                                     @PathVariable String productId,
                                                     @Valid @RequestBody UpdateNameRequest req) {
        return service.updateName(franchiseId, branchId, productId, req.getName(), "product")
                .flatMap(ok -> ok ? Mono.just(ResponseEntity.ok().build()) : Mono.just(ResponseEntity.notFound().build()));
    }

    @DeleteMapping("/{franchiseId}/branches/{branchId}/products/{productId}")
    public Mono<ResponseEntity<?>> deleteProduct(@PathVariable String franchiseId,
                                                 @PathVariable String branchId,
                                                 @PathVariable String productId) {
        return service.removeProduct(franchiseId, branchId, productId)
                .map(ok -> ok ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build());
    }

    @PatchMapping("/{franchiseId}/branches/{branchId}/products/{productId}/stock")
    public Mono<ResponseEntity<?>> changeStock(@PathVariable String franchiseId,
                                               @PathVariable String branchId,
                                               @PathVariable String productId,
                                               @Valid @RequestBody ChangeStockRequest req) {
        return service.changeStock(franchiseId, branchId, productId, req.getOperation(), req.getValue())
                .flatMap(ok -> ok ? Mono.just(ResponseEntity.ok().build()) : Mono.just(ResponseEntity.badRequest().build()));
    }

    @GetMapping("/{franchiseId}/top-products")
    public Mono<ResponseEntity<?>> topProducts(@PathVariable String franchiseId) {
        return service.topProductsByBranch(franchiseId)
                .map(map -> ResponseEntity.ok(map));
    }

    @GetMapping("/{franchiseId}")
    public Mono<ResponseEntity<Franchise>> getFranchise(@PathVariable String franchiseId) {
        return service.getFranchise(franchiseId)
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }

}