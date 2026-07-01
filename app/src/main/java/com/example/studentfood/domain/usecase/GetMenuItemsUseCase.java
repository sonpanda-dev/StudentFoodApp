package com.example.studentfood.domain.usecase;

import com.example.studentfood.domain.model.MenuItem;
import com.example.studentfood.domain.repository.MenuItemRepository;

import java.util.List;

import io.reactivex.rxjava3.core.Single;

public class GetMenuItemsUseCase {
    private final MenuItemRepository menuItemRepository;

    public GetMenuItemsUseCase(MenuItemRepository menuItemRepository) {
        this.menuItemRepository = menuItemRepository;
    }

    public Single<List<MenuItem>> execute(String placeId) {
        return menuItemRepository.getByPlace(placeId);
    }
}
