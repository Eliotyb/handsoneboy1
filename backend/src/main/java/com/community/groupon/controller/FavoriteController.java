package com.community.groupon.controller;

import com.community.groupon.common.Result;
import com.community.groupon.entity.Favorite;
import com.community.groupon.service.FavoriteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/favorites")
public class FavoriteController {

    @Autowired
    private FavoriteService favoriteService;

    @GetMapping
    public Result<List<Favorite>> getFavorites(@RequestParam Long userId) {
        return Result.success(favoriteService.findByUserId(userId));
    }

    @PostMapping
    public Result<Favorite> addFavorite(@RequestBody Favorite favorite) {
        try {
            Favorite result = favoriteService.addFavorite(favorite);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public Result<Void> removeFavorite(@PathVariable Long id) {
        try {
            favoriteService.removeFavorite(id);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/batch-delete")
    public Result<Void> batchRemoveFavorites(@RequestBody Map<String, Object> request) {
        Long userId = Long.valueOf(request.get("userId").toString());
        @SuppressWarnings("unchecked")
        List<Integer> productIds = (List<Integer>) request.get("productIds");
        List<Long> ids = new java.util.ArrayList<>();
        for (Integer pid : productIds) {
            ids.add(Long.valueOf(pid));
        }

        favoriteService.batchRemoveFavorites(userId, ids);
        return Result.success();
    }
}
