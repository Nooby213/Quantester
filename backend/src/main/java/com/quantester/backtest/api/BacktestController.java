package com.quantester.backtest.api;

import com.quantester.backtest.command.BacktestCommandService;
import com.quantester.backtest.query.BacktestQueryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/backtests")
public class BacktestController {
    private final BacktestCommandService commandService;
    private final BacktestQueryService queryService;

    @GetMapping
    public List<BacktestDtos.SummaryResponse> list(@RequestParam(required = false) String symbol,
                                                   @RequestParam(defaultValue = "20") int limit) {
        return queryService.search(symbol, limit);
    }

    @GetMapping("/{id}")
    public BacktestDtos.Response get(@PathVariable Long id) {
        return queryService.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BacktestDtos.Response run(@Valid @RequestBody BacktestDtos.RunRequest request) {
        return commandService.run(request);
    }
}
