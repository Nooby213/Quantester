package com.quantester.price.api;

import com.quantester.price.command.PriceCommandService;
import com.quantester.price.query.PriceQueryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/prices")
public class PriceController {
    private final PriceCommandService commandService;
    private final PriceQueryService queryService;

    @GetMapping
    public List<PriceDtos.Response> search(
            @RequestParam String symbol,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        return queryService.search(symbol, from, to);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PriceDtos.Response create(@Valid @RequestBody PriceDtos.CreateRequest request) {
        return commandService.create(request);
    }
}
