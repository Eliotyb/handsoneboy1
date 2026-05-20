package com.community.groupon.service;

import com.community.groupon.entity.Favorite;
import com.community.groupon.mapper.FavoriteMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class FavoriteService {

    @Autowired
    private FavoriteMapper favoriteMapper;

    public List<Favorite> findByUserId(Long userId) {
        return favoriteMapper.findByUserId(userId);
    }

    public boolean isFavorite(Long userId, Long productId) {
        return favoriteMapper.findByUserIdAndProductId(userId, productId) != null;
    }

    public Favorite addFavorite(Favorite favorite) {
        if (isFavorite(favorite.getUserId(), favorite.getProductId())) {
            throw new RuntimeException("该商品已在收藏夹中");
        }
        favoriteMapper.insert(favorite);
        return favorite;
    }

    public void removeFavorite(Long id) {
        int result = favoriteMapper.deleteById(id);
        if (result == 0) {
            throw new RuntimeException("收藏记录不存在");
        }
    }

    public void batchRemoveFavorites(Long userId, List<Long> productIds) {
        String ids = String.join(",", productIds.stream().map(String::valueOf).toArray(String[]::new));
        favoriteMapper.batchDelete(userId, ids);
    }
}
