package com.quantester.watchlist.api;

import com.quantester.watchlist.command.WatchlistCommandService;
import com.quantester.watchlist.query.WatchlistQueryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/watchlist")
public class WatchlistController {
    private final WatchlistCommandService commandService;
    private final WatchlistQueryService queryService;

    @GetMapping
    public List<WatchlistDtos.Response> list() {
        return queryService.findAll();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public WatchlistDtos.Response add(@Valid @RequestBody WatchlistDtos.CreateRequest request) {
        return commandService.add(request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        commandService.delete(id);
    }
}
