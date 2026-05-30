package com.quantester.watchlist.command;

import com.quantester.global.error.ApiException;
import com.quantester.watchlist.api.WatchlistDtos;
import com.quantester.watchlist.domain.WatchlistItem;
import com.quantester.watchlist.repository.WatchlistRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class WatchlistCommandService {
    private final WatchlistRepository repository;

    @Transactional
    public WatchlistDtos.Response add(WatchlistDtos.CreateRequest request) {
        if (repository.existsBySymbolIgnoreCase(request.symbol())) {
            throw new ApiException(HttpStatus.CONFLICT, "이미 등록된 종목입니다.");
        }
        return WatchlistDtos.Response.from(repository.save(WatchlistItem.builder()
                .symbol(request.symbol())
                .name(request.name())
                .market(request.market())
                .build()));
    }

    @Transactional
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "관심 종목을 찾을 수 없습니다.");
        }
        repository.deleteById(id);
    }
}
