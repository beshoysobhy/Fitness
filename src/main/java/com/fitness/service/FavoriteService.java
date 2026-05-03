package com.shmamsa.service;

import com.shmamsa.exception.ApiException;
import com.shmamsa.model.UserAccount;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import com.shmamsa.dto.FavoriteRequest;
import com.shmamsa.dto.FavoriteResponse;
import com.shmamsa.dto.FavoriteToggleResponse;
import com.shmamsa.model.Favorite;
import com.shmamsa.repository.FavoriteRepository;

@Service
public class FavoriteService {
    private final FavoriteRepository favoriteRepository;

    public FavoriteService(FavoriteRepository favoriteRepository) {
        this.favoriteRepository = favoriteRepository;
    }

    @Transactional(readOnly = true)
    public List<FavoriteResponse> getFavorites(UserAccount user) {
        return favoriteRepository.findByUserIdOrderByCreatedAtDesc(user.getId()).stream()
                .map(FavoriteResponse::from)
                .toList();
    }

    @Transactional
    public FavoriteToggleResponse toggleFavorite(UserAccount user, FavoriteRequest request) {
        return favoriteRepository.findByUserIdAndUrl(user.getId(), request.url())
                .map(existing -> {
                    FavoriteResponse response = FavoriteResponse.from(existing);
                    favoriteRepository.delete(existing);
                    return new FavoriteToggleResponse(false, response);
                })
                .orElseGet(() -> {
                    Favorite favorite = new Favorite();
                    favorite.setUser(user);
                    favorite.setTitle(request.title());
                    favorite.setUrl(request.url());
                    favorite.setImage(request.image());
                    favorite.setCategory(request.category());
                    Favorite saved = favoriteRepository.save(favorite);
                    return new FavoriteToggleResponse(true, FavoriteResponse.from(saved));
                });
    }

    @Transactional
    public void removeFavorite(UserAccount user, Long id) {
        Favorite favorite = favoriteRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Favorite not found"));
        if (!favorite.getUser().getId().equals(user.getId())) {
            throw ApiException.forbidden("You cannot delete this favorite");
        }
        favoriteRepository.delete(favorite);
    }

    @Transactional
    public void removeByUrl(UserAccount user, String url) {
        favoriteRepository.findByUserIdAndUrl(user.getId(), url).ifPresent(favoriteRepository::delete);
    }
}
