package com.example.studentfood.domain.usecase;

import com.example.studentfood.domain.model.MenuItem;
import com.example.studentfood.domain.repository.MenuItemRepository;

import io.reactivex.rxjava3.core.Completable;

public class SaveMenuItemUseCase {
    private final MenuItemRepository menuItemRepository;

    public SaveMenuItemUseCase(MenuItemRepository menuItemRepository) {
        this.menuItemRepository = menuItemRepository;
    }

    public Completable execute(MenuItem menuItem) {
        return menuItemRepository.insert(menuItem);
    }

    public Completable update(MenuItem menuItem) {
        return menuItemRepository.update(menuItem);
    }

    public Completable delete(String itemId) {
        return menuItemRepository.deleteById(itemId);
    }

    public Completable updateAvailability(String itemId, boolean available) {
        return menuItemRepository.updateAvailable(itemId, available);
    }
}