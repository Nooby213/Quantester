package com.quantester.watchlist.query;

import com.quantester.watchlist.api.WatchlistDtos;
import com.quantester.watchlist.repository.WatchlistRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WatchlistQueryService {
    private final WatchlistRepository repository;

    @Transactional(readOnly = true)
    public List<WatchlistDtos.Response> findAll() {
        return repository.findAll().stream().map(WatchlistDtos.Response::from).toList();
    }
}
