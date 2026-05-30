package com.quantester.alert.api;

import com.quantester.alert.command.AlertCommandService;
import com.quantester.alert.query.AlertQueryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/alerts")
public class AlertController {
    private final AlertCommandService commandService;
    private final AlertQueryService queryService;

    @GetMapping("/conditions")
    public List<AlertDtos.ConditionResponse> conditions(@RequestParam(required = false) String symbol,
                                                        @RequestParam(required = false) Boolean enabled) {
        return queryService.conditions(symbol, enabled);
    }

    @PostMapping("/conditions")
    @ResponseStatus(HttpStatus.CREATED)
    public AlertDtos.ConditionResponse create(@Valid @RequestBody AlertDtos.CreateRequest request) {
        return commandService.create(request);
    }

    @DeleteMapping("/conditions/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void disable(@PathVariable Long id) {
        commandService.disable(id);
    }

    @GetMapping("/history")
    public List<AlertDtos.HistoryResponse> histories() {
        return queryService.histories();
    }
}
